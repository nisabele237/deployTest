package com.tontine.userTontineservice.userTontineService;


import com.google.common.util.concurrent.AtomicDouble;
import com.google.gson.Gson;
import com.mongodb.MongoSocketException;
import com.mongodb.MongoSocketOpenException;
import com.mongodb.MongoTimeoutException;
import com.tontine.userTontineservice.dtos.CotisationWalletDTO;
import com.tontine.userTontineservice.dtos.EspaceCollecteDTO;
import com.tontine.userTontineservice.dtos.RetraitUserDTO;
import com.tontine.userTontineservice.pojo.*;
import com.tontine.userTontineservice.web.serviceRabbitMQ.messageData.consumerData.UpdateCollecteToUserDTO;
import com.tontine.userTontineservice.entities.UserTontine;
import com.tontine.userTontineservice.repository.UserTontineRepository;
import com.tontine.userTontineservice.web.Exception.CustomException.NotFindIdOrAnotherException;
import com.tontine.userTontineservice.web.serviceRabbitMQ.config.MessagingConfiguration;
import com.tontine.userTontineservice.web.serviceRabbitMQ.messageData.consumerData.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserTontineServiceImpl implements UserTontineService {

    @Autowired
    RabbitTemplate template;

    @Autowired
    UserTontineRepository userTontineRepository;

    @Value("${mobile.version}")
    private String mobileVersion;

    @Value("${url.image.tontine}")
    String urlImageTontine;

    @Value("${url.image.user}")
    private String urlImageUser;

    VerificationData verificationData =new VerificationData();
    ReponseHttpError reponseHttpError = new ReponseHttpError();

    @Override
    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class, MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void createUserTontine(CreateTontineData createTontineData) {



        //save User
        UserTontine userTontine = userTontineRepository.findByIdUser(createTontineData.getIdUser());

        try{

            if (userTontine != null) //si le user existe deja
            {

                userTontine.getEspaceTontineListId().add(createTontineData.getIdEspaceTontine());
                userTontine.getSoldesUserTontine().put(createTontineData.getIdEspaceTontine(),"0");
                userTontine.getResteSoldeUserTontine().put(createTontineData.getIdEspaceTontine(), "0");

                userTontineRepository.save(userTontine);
            }
            else {
                Map<String,String> soldeUserTontines= new HashMap<>();
                soldeUserTontines.put(createTontineData.getIdEspaceTontine(),"0");
                Map<String,String> resteSoldeUser= new HashMap<>();
                resteSoldeUser.put(createTontineData.getIdEspaceTontine(),"0");

                userTontine= userTontineRepository.save(new UserTontine(createTontineData.getIdUser(), createTontineData.getNomUser(),
                        createTontineData.getNumerouser(),createTontineData.getIdImageUser() ,new ArrayList<>(Arrays.asList(createTontineData.getIdEspaceTontine())), soldeUserTontines,resteSoldeUser,0.0));

            }


            CreateTontineData data= new CreateTontineData();
            data.setIdUser(userTontine.getIdUser());

            userTontine.getRetraitUserDTOS().clear(); // pour envoyer sans le Localdate

            data.setUserTontine(userTontine);
            log.info("id userTontine 2: "+data.getUserTontine().getIdUser());
            data.setIdEspaceTontine(createTontineData.getIdEspaceTontine());
            data.setTag("adminTontine");
            template.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,MessagingConfiguration.ROUTING_KEY_ADDMEMBERTONTINE,data);

        } catch (OptimisticLockingFailureException optimisticLockingFailureException)
        {
            log.error("Ecriture concurrente......Retry done....");
        }


    }

    //search user to add as member tontine
    @Transactional
    @Override
    public void searchUserTontine(CreateTontineData createTontineData) {

        Optional<UserTontine> userTontine= userTontineRepository.findById(createTontineData.getIdUser());

        if(userTontine.isEmpty())
        {
          userTontine= Optional.of(userTontineRepository.save(new UserTontine(createTontineData.getIdUser(), createTontineData.getNomUser() ,createTontineData.getNumerouser(),createTontineData.getIdImageUser(),new ArrayList<>(),new HashMap<>(),new HashMap<>(),0.0)));
        }

        userTontine.get().getEspaceTontineListId().add(createTontineData.getIdEspaceTontine());
        userTontine.get().getSoldesUserTontine().put(createTontineData.getIdEspaceTontine(),"0");
        userTontine.get().getResteSoldeUserTontine().put(createTontineData.getIdEspaceTontine(),"0");

        userTontineRepository.save(userTontine.get());

        userTontine.get().getRetraitUserDTOS().clear(); //pour envoyer via Rabbit

            log.info("user find : "+userTontine.get().getIdUser());
            // send data to consumer
           template.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,
                    MessagingConfiguration.ROUTING_KEY_ADDMEMBERTONTINE, new CreateTontineData(userTontine.get().getIdUser(),createTontineData.getIdEspaceTontine(),
                            "","","",userTontine.get(),""));

    }

    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public String returnTontinesUser(String idUser) {

        //find list id tontines of user
        Optional<UserTontine> userTontine= userTontineRepository.findById(idUser);
        String receive= "";


        if (userTontine.isEmpty())
        {

            this.reponseHttpError.setErrorMessageFrench("Aucune tontine existante");

            this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

            this.reponseHttpError.setInfoDev("Entrez des id valides");
            this.errorHtppResponse(reponseHttpError);

        }
        else {


            //send list id tontines and get List tontine
            receive = (String) template.convertSendAndReceive(MessagingConfiguration.TOPICEXCHANGE,
                    MessagingConfiguration.ROUTING_KEY_TONTINEUSER,userTontine.get().getEspaceTontineListId());

            log.info("receive: "+receive);


            if (receive == null )
            {
                this.reponseHttpError.setErrorMessageFrench("Veillez ressayer a nouveau");

                this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

                this.reponseHttpError.setInfoDev("Probleme avec la recption du message rabbit");
                this.errorHtppResponse(reponseHttpError);

            }
        }

        return receive;
    }

    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public UserTontine findUser(String idUser) {

        UserTontine userTontine= userTontineRepository.findByIdUser(idUser);

        return  userTontine;

    }


    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void updateSoldeUser(UpdateSoldeData soldesUserTontines) {

        Optional<UserTontine> userTontineCotise = userTontineRepository.findById(soldesUserTontines.getIdUser()); //user qui a cotise
        double montant = 0;
        log.info("solde user  ancien : "+userTontineCotise.get().getSoldesUserTontine());

        log.info("status request : "+soldesUserTontines.getStatus());

        if (soldesUserTontines.getStatus().equals("updateSolde")) //si c'est pour mettre en update le solde du user
        {
            Optional<UserTontine> userTontineEncaissement = userTontineRepository.findById(soldesUserTontines.getIdUserEncaissement());//user qui a encaisse

            log.info("solde user encaissement ancien : "+userTontineEncaissement.get().getSoldesUserTontine());

            if (soldesUserTontines.getStatusTour().equals("tourPasse"))
            {
                montant = soldesUserTontines.getMontant() + Double.parseDouble(userTontineEncaissement.get().getSoldesUserTontine().get(soldesUserTontines.getIdTontine()));

                userTontineEncaissement.get().getSoldesUserTontine().replace(soldesUserTontines.getIdTontine(), String.valueOf(montant));
                userTontineEncaissement.get().setMontantDecaissable(userTontineEncaissement.get().getMontantDecaissable() + soldesUserTontines.getMontant());

                userTontineRepository.save(userTontineEncaissement.get());

            }
            else
            {
                if (soldesUserTontines.getIdUserEncaissement().equals(soldesUserTontines.getIdUser()))
                {

                    if (userTontineEncaissement.get().getSoldesUserTontine().containsKey(soldesUserTontines.getIdTontine()))
                    {
                        montant = soldesUserTontines.getMontant() + Double.parseDouble(userTontineEncaissement.get().getSoldesUserTontine().get(soldesUserTontines.getIdTontine()));

                        userTontineEncaissement.get().getSoldesUserTontine().replace(soldesUserTontines.getIdTontine(), String.valueOf(montant));
                        userTontineEncaissement.get().getResteSoldeUserTontine().replace(soldesUserTontines.getIdTontine(), String.valueOf(soldesUserTontines.getResteMontant()));

                    }
                    else {


                        userTontineEncaissement.get().getSoldesUserTontine().put(soldesUserTontines.getIdTontine(), String.valueOf(soldesUserTontines.getMontant()));
                        userTontineEncaissement.get().getResteSoldeUserTontine().replace(soldesUserTontines.getIdTontine(), String.valueOf(soldesUserTontines.getResteMontant()));

                    }

                    log.info("new solde user: "+userTontineEncaissement.get().getSoldesUserTontine());

                    userTontineRepository.save(userTontineEncaissement.get());


                }
                else {




                    if (userTontineEncaissement.get().getSoldesUserTontine().containsKey(soldesUserTontines.getIdTontine()))
                    {
                        montant = soldesUserTontines.getMontant() + Double.parseDouble(userTontineEncaissement.get().getSoldesUserTontine().get(soldesUserTontines.getIdTontine()));
                        userTontineEncaissement.get().getSoldesUserTontine().replace(soldesUserTontines.getIdTontine(), String.valueOf(montant));
                        userTontineCotise.get().getResteSoldeUserTontine().replace(soldesUserTontines.getIdTontine(), String.valueOf(soldesUserTontines.getResteMontant()));
                    }
                    else {

                        userTontineEncaissement.get().getSoldesUserTontine().put(soldesUserTontines.getIdTontine(), String.valueOf(soldesUserTontines.getMontant()));
                        userTontineCotise.get().getResteSoldeUserTontine().replace(soldesUserTontines.getIdTontine(), String.valueOf(soldesUserTontines.getResteMontant()));

                    }

                    log.info("solde user encaissement nouveau : "+userTontineEncaissement.get().getSoldesUserTontine());
                    log.info("solde user  nouveau : "+userTontineCotise.get().getSoldesUserTontine());

                    userTontineRepository.save(userTontineEncaissement.get());
                    userTontineRepository.save(userTontineCotise.get());
                }
            }
        }
        else { //pour remettre relica d'un user apres une cotisation

            userTontineCotise =  sendRelicaToUser(userTontineCotise, soldesUserTontines);

            userTontineRepository.save(userTontineCotise.get());

        }
    }


    //pour remetre le relica du user
    public Optional<UserTontine>  sendRelicaToUser(Optional<UserTontine>  userTontineCotise, UpdateSoldeData soldesUserTontines)
    {

        double montant = 0;
        double montantDecaissable = 0;
        log.info("Ancien soldeTontine..... :"+userTontineCotise.get().getSoldesUserTontine());

        if (userTontineCotise.get().getSoldesUserTontine().containsKey(soldesUserTontines.getIdTontine()))
        {
            montant = soldesUserTontines.getMontant() + Double.parseDouble(userTontineCotise.get().getSoldesUserTontine().get(soldesUserTontines.getIdTontine()));
            montantDecaissable = userTontineCotise.get().getMontantDecaissable() + soldesUserTontines.getMontant();

            userTontineCotise.get().getSoldesUserTontine().replace(soldesUserTontines.getIdTontine(), String.valueOf(montant));
            userTontineCotise.get().setMontantDecaissable(montantDecaissable);


        }
        else {

            montantDecaissable = userTontineCotise.get().getMontantDecaissable() + soldesUserTontines.getMontant();

            userTontineCotise.get().getSoldesUserTontine().put(soldesUserTontines.getIdTontine(), String.valueOf(soldesUserTontines.getMontant()));
            userTontineCotise.get().setMontantDecaissable(montantDecaissable);
        }
        log.info("nouveau soldeTontine..... :"+userTontineCotise.get().getSoldesUserTontine());


        return userTontineCotise;

    }


    // a revoir *****pour les transactions compensatoire et aussi l'assurance de la reception des donnees
    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public LinkedHashMap<String,List> returnSoldeTontinesUser(String idUser) {

        //find user
        Optional<UserTontine> userTontine = userTontineRepository.findById(idUser);
        LinkedHashMap<String, List> dataUserTontine= new LinkedHashMap<>();

        if (userTontine.isEmpty())
        {
            this.reponseHttpError.setErrorMessageFrench("Aucun solde disponible");

            this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

            this.reponseHttpError.setInfoDev("Entrez des id valides");
            this.errorHtppResponse(reponseHttpError);

        }
        else {

            AtomicInteger n = new AtomicInteger();//utiliser comme compteur
            //extraire la liste de cle et valeur dans le map du user
            List<String> idTontines = new ArrayList<>();
            List<String> soldeTontines = new ArrayList<>();

            List<SoldeTontine> dataUser = new ArrayList<>();//contiendra les tontines du user avec les soldes
            List<String> soldePrincipalUser = new ArrayList<>();//solde principal du user
            List<String> montantRetirable = new ArrayList<>();//solde principal du user
            LocalDate date = LocalDate.now();
            AtomicDouble soldeTotal = new AtomicDouble();

            log.info("solde tontines ancien :: "+userTontine.get().getSoldesUserTontine());


            if(!userTontine.get().getSoldesUserTontine().isEmpty())
            {
                userTontine.get().getSoldesUserTontine().forEach(
                        (k,v)-> {
                            idTontines.add(k);
                            soldeTontines.add(v);
                        }
                );


                //recevoir les noms des tontines**
                String nomTontineReceive= (String) template.convertSendAndReceive(MessagingConfiguration.TOPICEXCHANGE,
                        MessagingConfiguration.ROUTING_KEY_NOM_TONTINE,idTontines);
                String firstReplace = nomTontineReceive.replace("[","");
                String secondReplace = firstReplace.replace("]","");


                List<String>  nomTontines = new ArrayList<String>(Arrays.asList(secondReplace.split(",")));


                if (nomTontineReceive == null)
                {
                    this.reponseHttpError.setErrorMessageFrench("Veillez ressayer a nouveau");

                    this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

                    this.reponseHttpError.setInfoDev("Probleme avec la reception du message rabbit");
                    this.errorHtppResponse(reponseHttpError);
                }

                if (nomTontines.contains("error"))
                {
                    this.reponseHttpError.setErrorMessageFrench("Aucun solde disponible");

                    this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

                    this.reponseHttpError.setInfoDev("error");

                    this.errorHtppResponse(reponseHttpError);

                } else {

                    //recevoir les noms des tontines**
                    String imageTontineReceive= (String) template.convertSendAndReceive(MessagingConfiguration.TOPICEXCHANGE,
                            MessagingConfiguration.ROUTING_KEY_IMAGE_TONTINE,idTontines);
                    String fReplace = imageTontineReceive.replace("[","");
                    String sReplace = fReplace.replace("]","");


                    List<String>  imageTontines = new ArrayList<String>(Arrays.asList(sReplace.split(",")));

                    log.info("image tontine: "+imageTontines);


                    for (int k=0; k < idTontines.size();k++ )
                    {
                        dataUser.add(new SoldeTontine(idTontines.get(k),nomTontines.get(k).trim(),soldeTontines.get(k),imageTontines.get(k).trim(), date));
                        soldeTotal.set(soldeTotal.get() + Double.parseDouble(soldeTontines.get(k)));
                    }
                    double truncatedSoldeTotalUser = Math.floor(soldeTotal.get()*100)/100; //tracature du montant a 2 chiffre apres la virgue
                    double truncatedMontantDecaissable = Math.floor(userTontine.get().getMontantDecaissable()*100)/100; //tracature du montant a 2 chiffre apres la virgue

                    dataUserTontine.put("tontinesList",dataUser);
                    soldePrincipalUser.add(String.valueOf(truncatedSoldeTotalUser));
                    dataUserTontine.put("soldePrincipal", soldePrincipalUser);
                    montantRetirable.add(String.valueOf(truncatedMontantDecaissable));
                    dataUserTontine.put("montantRetirable",montantRetirable );

                    log.info("nouveau dataUserTontine :: "+dataUserTontine);
                }

            }
            else {
                //cas ou le User ne possede plus de tontine
                this.reponseHttpError.setErrorMessageFrench("Aucun solde disponible");

                this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

                this.reponseHttpError.setInfoDev("Entrez des id valides");

                this.errorHtppResponse(reponseHttpError);

            }
        }
        return dataUserTontine;
    }

    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public Map<String, String> deleteMemberTontine(HashMap<String, String> id) {
        //send list id tontines and get List tontine
        String receive="";
        Map<String,String> value= new HashMap<>();
        if (!id.isEmpty() && id.containsKey("idUserPrimary") && id.containsKey("idTontine")&& id.containsKey("idUser"))
        {
            if (id.get("idUserPrimary").isEmpty() || id.get("idTontine").isEmpty() || id.get("idUser").isEmpty() ||
                    id.get("idTontine") == null || id.get("idUserPrimary") == null || id.get("idUser") == null)
            {

                this.reponseHttpError.setErrorMessageFrench("Suppression impossible");

                this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

                this.reponseHttpError.setInfoDev("Entrez des champs valides");
                this.errorHtppResponse(reponseHttpError);              }
            else
            {

                List<String> listeId= new ArrayList<>();
                listeId.add(id.get("idTontine"));
                listeId.add(id.get("idUserPrimary"));
                listeId.add("deleteMember"); //tag pour reconnaitre une suppression de tontine
                listeId.add(id.get("idUser"));
                AtomicInteger i= new AtomicInteger();
                i.set(0);

                Optional<UserTontine> userTontine=userTontineRepository.findById(listeId.get(3));

                if (userTontine.isEmpty())
                {
                    this.reponseHttpError.setErrorMessageFrench("Suppression impossible");

                    this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

                    this.reponseHttpError.setInfoDev("Entrez des id valides");
                    this.errorHtppResponse(reponseHttpError);                             }
                else {

                    //verifier si le user existe dans la tontine

                    for (int k=0; k<userTontine.get().getEspaceTontineListId().size(); k++)
                    {
                        if (userTontine.get().getEspaceTontineListId().get(k).equals(listeId.get(0)))
                        {
                            i.set(1);
                            break;
                        }
                    }

                    if (i.get()!=1)
                    {
                        this.reponseHttpError.setErrorMessageFrench("Suppression impossible");

                        this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

                        this.reponseHttpError.setInfoDev("Entrez des id valides");
                        this.errorHtppResponse(reponseHttpError);
                    }else
                    {
                        //envoi de la donnee au service espace tontine
                        receive = (String) template.convertSendAndReceive(MessagingConfiguration.TOPICEXCHANGE,
                                MessagingConfiguration.ROUTING_KEY_DELETE_tontine,listeId);
                        //conversion
                        log.info("receive: "+receive);

                        if ( receive == null)
                        {
                            this.reponseHttpError.setErrorMessageFrench("Veillez ressayer");

                            this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

                            this.reponseHttpError.setInfoDev("Probleme avec RabbitMQ");
                            this.errorHtppResponse(reponseHttpError);
                        }
                        else {

                            Map<String, String> dataReceiveActual = changeStringToMap(receive);

                            if ( dataReceiveActual.containsKey("error"))
                            {
                                this.reponseHttpError.setErrorMessageFrench("Suppression impossible");
                                this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");
                                this.reponseHttpError.setInfoDev(dataReceiveActual.get("error"));
                                this.errorHtppResponse(reponseHttpError);                                         }
                            else
                            {
                                //supprimer la tontine dans le user
                                userTontine.get().getEspaceTontineListId().remove(listeId.get(0));
                                //a revoir
                                userTontine.get().getSoldesUserTontine().remove(listeId.get(0));
                                userTontine.get().getResteSoldeUserTontine().remove(listeId.get(0));

                                userTontineRepository.save(userTontine.get());

                                value.put("status","good");
                                //**send notification
                                //trouver les users d'une tontine et le nom de la tontine

                            }

                        }

                    }
                }

            }

            }
        else {

            this.reponseHttpError.setErrorMessageFrench("Suppression impossible");
            this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");
            this.reponseHttpError.setInfoDev("Entrez des champs valides");
            this.errorHtppResponse(reponseHttpError);
        }

        return value;
    }

    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public String returnResteMontantTontine(List<String> idUserAndTontine) {

        log.info("execution reste montant ..... : "+idUserAndTontine);//verifier la coherence des donnees

        String idUser= idUserAndTontine.get(0);
        String idTontine= idUserAndTontine.get(1);

        Optional<UserTontine> userTontine= userTontineRepository.findById(idUser);

        Map<String,String> value=new HashMap<>();

        if (userTontine.isEmpty())
        {
            value.put("error","User introuvable");
        }
        else {

            value.put("montant",userTontine.get().getResteSoldeUserTontine().get(idTontine));

        }
        log.info("execution value:  ..... "+value);//verifier la coherence des donnees

        return value.toString();
    }

    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void updateDataRetrait(UpdateRetraitByUser updateRetraitByUser) {


        double montanConvert = updateRetraitByUser.getMontantRetirer();
        String numeroReceiver = updateRetraitByUser.getNumeroReceiver();

        Optional<UserTontine> userTontine= userTontineRepository.findById(updateRetraitByUser.getIdUser());

        Map<String,String> value = new HashMap<>();
        value.put("status","false");

        if (userTontine.isEmpty())
        {
            value.put("status","false");
            value.put("raison","User not find*****");

        }  else {

            if (updateRetraitByUser.getType().equals("saveNewRetrait")) {

                //save retrait by User
                LocalTime t= LocalTime.now();
                String time= t.getHour()+":"+t.getMinute()+":"+t.getSecond();
                String montantFinal= "-"+String.valueOf(updateRetraitByUser.getMontantRetirer());
                LocalDateTime localDateTime = LocalDateTime.now();
                ZonedDateTime ldtZoned = localDateTime.atZone(ZoneId.systemDefault());
                ZonedDateTime utcZoned = ldtZoned.withZoneSameInstant(ZoneOffset.UTC);

                userTontine.get().getRetraitUserDTOS().add(new RetraitUserDTO("Retrait",numeroReceiver,montantFinal,LocalDate.now(),time,utcZoned.toString(),"Pending",updateRetraitByUser.getReference()));

                //application des mises a jour
                userTontineRepository.save(userTontine.get());

            }
            else if (updateRetraitByUser.getType().equals("success")){

                double newMontantDecaissable = userTontine.get().getMontantDecaissable() - montanConvert;

                userTontine.get().setMontantDecaissable(newMontantDecaissable);//mis a jour

                //**Mettre a jour egalement les soldes tontines du User

                //Verifier s'il existe un montant tontine > ou egal au montant a retirer
                double resteMontantTontine =0;
                List<String> montantsTontines =new ArrayList<>();
                List<String> montantsKeyTontines =new ArrayList<>();
                String key ="";

                userTontine.get().getSoldesUserTontine().forEach(
                        (k,p)-> {
                            montantsKeyTontines.add(k);
                            montantsTontines.add(p);
                        });

                for (int i= 0; i< montantsTontines.size(); i++)
                {
                    if (Double.parseDouble(montantsTontines.get(i)) >= montanConvert)
                    {
                        resteMontantTontine = Double.parseDouble(montantsTontines.get(i)) - montanConvert;
                        key = montantsKeyTontines.get(i);
                        userTontine.get().getSoldesUserTontine().replace(key,String.valueOf(resteMontantTontine));
                        value.put("status","true");
                        value.put("raison","Update done*****");
                        break;
                    }
                }

                //Dans le cas ou aucun solde tontine du user n'est > ou egal au montant qu'il veut retirer
                if (value.get("status").equals("false")) {

                    double resteMontant =montanConvert;

                    for (int i= 0; i< montantsTontines.size(); i++)
                    {
                        if (resteMontant > Double.parseDouble(montantsTontines.get(i)))
                        {
                            resteMontant = resteMontant - Double.parseDouble(montantsTontines.get(i));
                            userTontine.get().getSoldesUserTontine().replace(montantsKeyTontines.get(i),String.valueOf(0));
                        }
                        else {

                            userTontine.get().getSoldesUserTontine().replace(montantsKeyTontines.get(i),String.valueOf(Double.parseDouble(montantsTontines.get(i))-resteMontant));
                            resteMontant = 0;
                            break;

                        }

                    }
                    log.error("Mise a jour data*****");

                    value.put("status","true");
                    value.put("raison","Update done*****");

                }

                //save retrait by User
                // trouver l'index du retrait via sa reference puis le modifier
                int i=0;
                RetraitUserDTO retraitUserDTO= new RetraitUserDTO();



                for (int j = 0; j < userTontine.get().getRetraitUserDTOS().size(); j++) {

                    if (userTontine.get().getRetraitUserDTOS().get(j).getReference().equals(updateRetraitByUser.getReference())) {

                        i=j;

                        retraitUserDTO.setDate(userTontine.get().getRetraitUserDTOS().get(j).getDate());
                        retraitUserDTO.setMontant(userTontine.get().getRetraitUserDTOS().get(j).getMontant());
                        retraitUserDTO.setName(userTontine.get().getRetraitUserDTOS().get(j).getName());
                        retraitUserDTO.setTime(userTontine.get().getRetraitUserDTOS().get(j).getTime());
                        retraitUserDTO.setUtc(userTontine.get().getRetraitUserDTOS().get(j).getUtc());
                        retraitUserDTO.setReference(userTontine.get().getRetraitUserDTOS().get(j).getReference());
                        retraitUserDTO.setNumeroReceiver(userTontine.get().getRetraitUserDTOS().get(j).getNumeroReceiver());
                        retraitUserDTO.setStatus("success");


                        break;
                    }
                }
                userTontine.get().getRetraitUserDTOS().set(i,retraitUserDTO);

                //application des mises a jour
                userTontineRepository.save(userTontine.get());

            } else if (updateRetraitByUser.getType().equals("failed")) {

                //save retrait by User
                // trouver l'index du retrait via sa reference puis le modifier
                int i=0;
                RetraitUserDTO retraitUserDTO= new RetraitUserDTO();

                for (int j = 0; j < userTontine.get().getRetraitUserDTOS().size(); j++) {

                    if (userTontine.get().getRetraitUserDTOS().get(j).getReference().equals(updateRetraitByUser.getReference())) {

                        i=j;

                        retraitUserDTO.setDate(userTontine.get().getRetraitUserDTOS().get(j).getDate());
                        retraitUserDTO.setMontant(userTontine.get().getRetraitUserDTOS().get(j).getMontant());
                        retraitUserDTO.setName(userTontine.get().getRetraitUserDTOS().get(j).getName());
                        retraitUserDTO.setTime(userTontine.get().getRetraitUserDTOS().get(j).getTime());
                        retraitUserDTO.setUtc(userTontine.get().getRetraitUserDTOS().get(j).getUtc());
                        retraitUserDTO.setReference(userTontine.get().getRetraitUserDTOS().get(j).getReference());
                        retraitUserDTO.setNumeroReceiver(userTontine.get().getRetraitUserDTOS().get(j).getNumeroReceiver());
                        retraitUserDTO.setStatus("failed");

                        break;
                    }
                }
                userTontine.get().getRetraitUserDTOS().set(i,retraitUserDTO);

                //application des mises a jour
                userTontineRepository.save(userTontine.get());

            }

        }
    }

    @Transactional
    public void reduireLesSoldesTonitne(double montantFinal,Optional<UserTontine> userTontine)
    {
        Map<String,String> value = new HashMap<>();
        value.put("status","false");

        userTontine.get().setMontantDecaissable(userTontine.get().getMontantDecaissable() - montantFinal);


        //**Mettre a jour egalement les soldes tontines du User

            //Verifier s'il existe un montant tontine > ou egal au montant a retirer
            double resteMontantTontine =0;
            List<String> montantsTontines =new ArrayList<>();
            List<String> montantsKeyTontines =new ArrayList<>();
            String key ="";

            userTontine.get().getSoldesUserTontine().forEach(
                    (k,p)-> {
                        montantsKeyTontines.add(k);
                        montantsTontines.add(p);
                    });

            for (int i= 0; i< montantsTontines.size(); i++)
            {
                if (Double.parseDouble(montantsTontines.get(i)) >= montantFinal)
                {
                    resteMontantTontine = Double.parseDouble(montantsTontines.get(i)) - montantFinal;
                    key = montantsKeyTontines.get(i);
                    userTontine.get().getSoldesUserTontine().replace(key,String.valueOf(resteMontantTontine));
                    value.put("status","true");
                    value.put("raison","Update done*****");
                    break;
                }
            }

            //Dans le cas ou aucun solde tontine du user n'est > ou egal au montant qu'il veut retirer
            if (value.get("status").equals("false")) {

                double resteMontant =montantFinal;

                for (int i= 0; i< montantsTontines.size(); i++)
                {
                    if (resteMontant > Double.parseDouble(montantsTontines.get(i)))
                    {
                        resteMontant = resteMontant - Double.parseDouble(montantsTontines.get(i));
                        userTontine.get().getSoldesUserTontine().replace(montantsKeyTontines.get(i),String.valueOf(0));
                    }
                    else {

                        userTontine.get().getSoldesUserTontine().replace(montantsKeyTontines.get(i),String.valueOf(Double.parseDouble(montantsTontines.get(i))-resteMontant));
                        resteMontant = 0;
                        break;

                    }

                }
                log.info("Mise a jour des soldes Tontines du User *****");

                value.put("status","true");
                value.put("raison","Update done*****");

            }

        LocalTime t= LocalTime.now();
        String time= t.getHour()+":"+t.getMinute()+":"+t.getSecond();
        String montantToSend= Double.toString(montantFinal);

        LocalDateTime localDateTime = LocalDateTime.now();
        ZonedDateTime ldtZoned = localDateTime.atZone(ZoneId.systemDefault());
        ZonedDateTime utcZoned = ldtZoned.withZoneSameInstant(ZoneOffset.UTC);

        userTontine.get().getRetraitUserDTOS().add(new RetraitUserDTO("Retrait","Moi","-"+montantToSend,LocalDate.now(),time,utcZoned.toString(),"success","freemopay"));

        //application des mises a jour
        userTontineRepository.save(userTontine.get());

    }

    @Override
    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void  updateSoldeDecaissable(UpdateSoldeDecaissable updateSoldeDecaissable)
    {
        //dans le service userTontine: trouver le user et mettre a jour le solde de la tontine chez le user via une addition
        log.info("data to update: "+updateSoldeDecaissable);
        try
        {
            Optional<UserTontine> userTontine = userTontineRepository.findById(updateSoldeDecaissable.getIdUserEncaissement());
            double newMontantDecaissable =0;
            double soldeTontineUser = 0;

            if (updateSoldeDecaissable.getGain() > updateSoldeDecaissable.getMontantDecaissable())
            {

                userTontine.get().getSoldesUserTontine().replace(updateSoldeDecaissable.getIdTontine(),String.valueOf(0));
                userTontineRepository.save(userTontine.get());
            }
            else {
                 newMontantDecaissable = userTontine.get().getMontantDecaissable() + updateSoldeDecaissable.getMontantDecaissable();
                userTontine.get().setMontantDecaissable(newMontantDecaissable);
                soldeTontineUser = Double.parseDouble(userTontine.get().getSoldesUserTontine().get(updateSoldeDecaissable.getIdTontine()));
                userTontine.get().getSoldesUserTontine().replace(updateSoldeDecaissable.getIdTontine(),String.valueOf(soldeTontineUser - updateSoldeDecaissable.getGain()));
                userTontineRepository.save(userTontine.get());

                //******save le gain dans le compte de l'entreprise pour un dashboard temporaire
                /*Optional<UserTontine> userTontineDashbord = userTontineRepository.findById("63d54cf9dfeeef3bbac28a13"); //compte user qui est utilise pour afficher le dashbord
                double soldeTontineUserDash = Double.parseDouble(userTontineDashbord.get().getSoldesUserTontine().get("66a3bd24d61ae4601d488466")); // tontine utilise pour afficher le dashbord
                userTontineDashbord.get().getSoldesUserTontine().replace("66a3bd24d61ae4601d488466",String.valueOf(soldeTontineUserDash + updateSoldeDecaissable.getGain())); // update gain
                userTontineRepository.save(userTontineDashbord.get());*/

            }


        } catch(NullPointerException exception)
        {
            log.error("Un des id n'existe pas");
        }

    }

    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public String verifySoldeDecaissable(List<String> valueData) {

        log.info("data retrait: "+valueData);

        String idUser = valueData.get(0);
        double montant =  Double.parseDouble(valueData.get(1));

        Map<String,String> value = new HashMap<>();
        value.put("status","false");

        Optional<UserTontine> userTontine = userTontineRepository.findById(idUser);

        AtomicReference<Double> montantDecaissable = new AtomicReference<>(userTontine.get().getMontantDecaissable());

        AtomicReference<Double> m = new AtomicReference<>((double) 0);
        //trouver les montant des retraits en pendings
        userTontine.get().getRetraitUserDTOS().forEach(
                p->{
                    if (p.getStatus().equals("Pending")) {
                        m.set(-Double.parseDouble(p.getMontant()));
                        montantDecaissable.set(montantDecaissable.get() - m.get());
                    }
                }
        );

       if (userTontine.isEmpty())
       {
           value.put("status","false");
           value.put("raison","User introuvable");

       }
       else if ( montantDecaissable.get() >= montant)
       {
           value.put("status","true");

       }
       else {

           value.put("status","false");
           value.put("raison","Impossible de decaisser cette somme verifier votre solde et vos retraits en cours");

       }

       return value.toString();

    }

    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public Map<String, String> deleteTontine(HashMap<String,String> id) {

        //send list id tontines and get List tontine
        String receive="";
        Map<String,String> value = new HashMap<>();

        if (!id.isEmpty() && id.containsKey("idUserPrimary") && id.containsKey("idTontine") )
        {
            if (id.get("idUserPrimary").isEmpty() || id.get("idTontine").isEmpty() ||
                    id.get("idTontine") == null || id.get("idUserPrimary") == null)
            {

                this.reponseHttpError.setErrorMessageFrench("Suppression impossible");

                this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

                this.reponseHttpError.setInfoDev("Entrez tous les champs");

                this.errorHtppResponse(reponseHttpError);
            }
            else {

                List<String> listeId= new ArrayList<>();

                listeId.add(id.get("idTontine"));
                listeId.add(id.get("idUserPrimary"));
                listeId.add("deleteTontine"); //tag pour reconnaitre une suppression de tontine

                AtomicInteger i= new AtomicInteger();
                i.set(0);

                Optional<UserTontine> userT=userTontineRepository.findById(id.get("idUserPrimary"));

                if (userT.isEmpty())
                {
                    this.reponseHttpError.setErrorMessageFrench("Suppression impossible");

                    this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

                    this.reponseHttpError.setInfoDev("Entrez des id valides");
                    this.errorHtppResponse(reponseHttpError);

                }
                else  {

                    //verifier si le user existe dans la tontine
                    for (int k=0; k < userT.get().getEspaceTontineListId().size(); k++)
                    {
                        if (userT.get().getEspaceTontineListId().get(k).equals(id.get("idTontine")))
                        {
                            i.set(1);
                            break;
                        }
                    }

                    if (i.get()!=1)
                    {
                        this.reponseHttpError.setErrorMessageFrench("Suppression impossible");

                        this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

                        this.reponseHttpError.setInfoDev("Entrez des id valides");
                        this.errorHtppResponse(reponseHttpError);
                    }
                    else {
                        //envoi data au service espace-tontine pour verification et suppression de la tontine
                        receive = (String) template.convertSendAndReceive(MessagingConfiguration.TOPICEXCHANGE,
                                MessagingConfiguration.ROUTING_KEY_DELETE_tontine,listeId);

                        if (receive == null)
                        {
                            this.reponseHttpError.setErrorMessageFrench("Veillez essayer a nouveau");

                            this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

                            this.reponseHttpError.setInfoDev("Proleme avec Rabbit");
                            this.errorHtppResponse(reponseHttpError);

                        }
                        else if (receive.isEmpty() )
                        {
                            this.reponseHttpError.setErrorMessageFrench("Veillez essayer a nouveau");

                            this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

                            this.reponseHttpError.setInfoDev("Entrez des id valide");
                            this.errorHtppResponse(reponseHttpError);

                        }
                        else {

                            //conversion
                            Map<String, String> dataReceiveActual = changeStringToMap(receive);

                            log.info("dataReceiveActual : "+dataReceiveActual);

                            if (dataReceiveActual.containsKey("error"))
                            {
                                this.reponseHttpError.setErrorMessageFrench("Suppression impossible");

                                this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

                                this.reponseHttpError.setInfoDev(dataReceiveActual.get("error"));
                                this.errorHtppResponse(reponseHttpError);                            }
                            else
                            {
                                AtomicBoolean n = new AtomicBoolean(false);//pour savoir si un user a encore de l'argent dans la tontine

                                //verifier si un user possede de l'argent dans la tontine a supprime
                                dataReceiveActual.forEach(
                                        (k,v) ->{

                                            Optional<UserTontine> userTontine= userTontineRepository.findById(v);

                                            if (Double.parseDouble(userTontine.get().getSoldesUserTontine().get(id.get("idTontine"))) > 0)
                                            {
                                                n.set(true);

                                                //Envoi un message au service Espace tontine pour activer a nouveau la tontine
                                                template.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,
                                                        MessagingConfiguration.ROUTING_KEY_ACTIVE_TONTINE,id.get("idTontine"));


                                                this.reponseHttpError.setErrorMessageFrench("Un Membre possede encore de l'argent dans cette tontine");

                                                this.reponseHttpError.setErrorMessageEnglish("Un Membre possede encore de l'argent dans cette tontine");

                                                this.reponseHttpError.setInfoDev("Un Membre possede encore de l'argent dans cette tontine");
                                                this.errorHtppResponse(reponseHttpError);

                                            }

                                        }
                                );

                                //si aucun argent trouve dans la tontine alors suppression de celle ci
                                if (n.get()==false)
                                {
                                    dataReceiveActual.forEach(
                                            (k,v) ->{

                                                Optional<UserTontine> userTontine= userTontineRepository.findById(v);


                                                userTontine.get().getEspaceTontineListId().remove(id.get("idTontine"));
                                                userTontine.get().getSoldesUserTontine().remove(id.get("idTontine"));
                                                userTontine.get().getResteSoldeUserTontine().remove(id.get("idTontine"));

                                                userTontineRepository.save(userTontine.get());
                                            }
                                    );

                                }


                                value.put("status","good");


                            }
                        }
                    }

                }


            }
        }
        else{
            this.reponseHttpError.setErrorMessageFrench("Suppression impossible");

            this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

            this.reponseHttpError.setInfoDev("Entrez des champs valides");
            this.errorHtppResponse(reponseHttpError);
        }

        return value;
    }

    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void  updateInfoUser(UpdateInfoUser updateInfoUser)
    {
        log.info("updateInfoUser receive:: "+updateInfoUser);
        Optional<UserTontine> userTontine= userTontineRepository.findById(updateInfoUser.getIdUser());

        if (userTontine.isEmpty())
        {
            log.error("User n'existe");

        }
        else
        {
            if (!updateInfoUser.getNom().isEmpty())
            {
                userTontine.get().setNom(updateInfoUser.getNom());
            }
            if (!updateInfoUser.getIdImage().isEmpty())
            {
                userTontine.get().setIdImage(updateInfoUser.getIdImage());
            }
            if (!updateInfoUser.getEmail().isEmpty())
            {
                userTontine.get().setIdImage(updateInfoUser.getIdImage());
            }

        }

        userTontineRepository.save(userTontine.get());
    }

    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void  updateCollecte(UpdateCollecteToUserDTO updateCollecteDTO)
    {
        log.info("updateCollecte receive:: "+updateCollecteDTO);

        updateCollecteDTO.getIdUsersCollecte().forEach(
                p->{

                    Optional<UserTontine> userTontine= userTontineRepository.findById(p);
                    if (userTontine.isEmpty())
                    {
                        log.error("User n'existe pas");

                    }
                    else
                    {
                        AtomicInteger compteur= new AtomicInteger();
                        AtomicInteger indexValue= new AtomicInteger();
                        EspaceCollecteDTO espaceCollecteDTO= new EspaceCollecteDTO();

                        userTontine.get().getEspaceCollecte().forEach(
                                k->{

                                    if (k.getIdCollecte().equals(updateCollecteDTO.getIdCollecte())) {

                                        espaceCollecteDTO.setIdCollecte(k.getIdCollecte());
                                        espaceCollecteDTO.setNom(updateCollecteDTO.getNom());
                                        espaceCollecteDTO.setMontant(updateCollecteDTO.getMontant());
                                        espaceCollecteDTO.setType(updateCollecteDTO.getTypeCollecte());
                                        espaceCollecteDTO.setJourRestant(updateCollecteDTO.getDateFin() - LocalDate.now().getDayOfYear());

                                        indexValue.set(compteur.get());
                                    }
                                    compteur.getAndIncrement();


                                }
                        );

                        userTontine.get().getEspaceCollecte().remove(indexValue.get());
                        userTontine.get().getEspaceCollecte().add(espaceCollecteDTO);
                        userTontineRepository.save(userTontine.get());

                    }
                }
        );




    }

    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void  updateCollecteAfterDepot(UpdateUserAfterdepot updateUserAfterdepot)
    {

        //chercher le user et ajouter son image dans les contributions
        Optional<UserTontine> userDepot= userTontineRepository.findById(updateUserAfterdepot.getIdUser());

        //ajout de l'image  chez celui qui a cotise
        for (int i = 0; i <userDepot.get().getEspaceCollecte().size() ; i++) {

            if (userDepot.get().getEspaceCollecte().get(i).getIdCollecte().equals(updateUserAfterdepot.getIdCollecte())) {

                if (!userDepot.get().getEspaceCollecte().get(i).getContribution().contains(urlImageUser+updateUserAfterdepot.getIdUser()))
                    userDepot.get().getEspaceCollecte().get(i).getContribution().add(urlImageUser+updateUserAfterdepot.getIdUser());

                userTontineRepository.save(userDepot.get());

                break;
            }

        }

        //ajout de l'image chez les autres users de la collecte
        updateUserAfterdepot.getIdUsersCollecte().forEach(
                p->{

                    Optional<UserTontine> userTontine= userTontineRepository.findById(p);

                    if (!userTontine.isEmpty()) {

                        for (int i = 0; i < userTontine.get().getEspaceCollecte().size() ; i++) {

                            if (userTontine.get().getEspaceCollecte().get(i).getIdCollecte().equals(updateUserAfterdepot.getIdCollecte())) {

                                userTontine.get().getEspaceCollecte().get(i).setSoldeTotal(updateUserAfterdepot.getMontantTotal());

                                if (!userTontine.get().getEspaceCollecte().get(i).getContribution().contains(urlImageUser+updateUserAfterdepot.getIdUser()))
                                    userTontine.get().getEspaceCollecte().get(i).getContribution().add(urlImageUser+updateUserAfterdepot.getIdUser());

                                userTontineRepository.save(userTontine.get());

                                break;
                            }
                        }
                    }

                }
        );



        log.info("Update done !!!");

    }


    public Map<String,String> changeStringToMap(String mapObject)
    {
        log.info("string receive:: "+mapObject);
        Map<String, String>  mapData  = new LinkedHashMap<>();

         mapData = Arrays.stream(mapObject.replace("{", "").replace("}", "").split(","))
                .map(arrayData-> arrayData.split("="))
                .collect(Collectors.toMap(d-> ((String)d[0]).trim(), d-> (String)d[1]));
        log.info("map data:: "+mapData);

        return  mapData;

    }

    public void  errorHtppResponse(ReponseHttpError reponseHttpError)
    {
        String jsonReponse = new Gson().toJson(reponseHttpError); //conversion en data json

        throw new NotFindIdOrAnotherException(jsonReponse);

    }

    @Transactional
    public double   totalArgentUser()
    {
        List<UserTontine> userTontineList = userTontineRepository.findAll();

        AtomicReference<Double> sommeTotal = new AtomicReference<>((double) 0);
        AtomicInteger i = new AtomicInteger();

        userTontineList.forEach(
                p-> {
                    p.getSoldesUserTontine().forEach(
                            (k,v)->{

                                if (v.equals("0") || v.equals("0.0"))
                                {
                                    i.getAndIncrement();
                                    log.info("i value:: "+i);
                                }
                                else {
                                    log.info("avant la conversion:: "+v);
                                    double convertMoney = Double.parseDouble(v);

                                    sommeTotal.set(sommeTotal.get() + convertMoney);
                                    log.info("somme total :: "+sommeTotal.get());

                                }

                            }
                    );
                }
        );

        log.info("somme total :: "+sommeTotal.get());

    return sommeTotal.get();

    }

    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public String findUserIfExist(String idUser) {

        String numeroUser = "";
        Optional<UserTontine> userTontine= userTontineRepository.findById(idUser);

        if (!userTontine.isEmpty())
            numeroUser = userTontine.get().getNumero();


        return  numeroUser;

    }

    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    @Override
    public void putUserInCollect(CreateUserOfCollecteDTO createUserOfCollecteDTO) {

        Optional<UserTontine> userTontine= userTontineRepository.findById(createUserOfCollecteDTO.getIdUser());

        if (userTontine.isEmpty())
        {
            userTontine = Optional.of(new UserTontine(createUserOfCollecteDTO.getIdUser(), createUserOfCollecteDTO.getNom(),
                    createUserOfCollecteDTO.getNumero(),createUserOfCollecteDTO.getIdImageUser(),new ArrayList<>(),new HashMap<>(),new HashMap<>(), 0.0));
            userTontine = Optional.of(userTontineRepository.save(userTontine.get()));
        }
        EspaceCollecteDTO espaceCollecteDTO = new EspaceCollecteDTO(createUserOfCollecteDTO.getIdCollecte(),
                createUserOfCollecteDTO.getNomCollecte(), createUserOfCollecteDTO.getTypeCollecte(),
                createUserOfCollecteDTO.getMontant(), createUserOfCollecteDTO.getIdImage(), createUserOfCollecteDTO.getJourRestant(),
                createUserOfCollecteDTO.getJourDelais(), 0,new ArrayList<>(), urlImageTontine +createUserOfCollecteDTO.getIdImage());

        userTontine.get().getEspaceCollecte().add(espaceCollecteDTO);

        userTontineRepository.save(userTontine.get());
    }

    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    @Override
    public List<EspaceCollecteDTO> listEspaceCollecteUser(String id) {

        //find user
        Optional<UserTontine> userTontine= userTontineRepository.findById(id);

        if (userTontine.isEmpty())
        {
            log.error("user don't exist");

            this.reponseHttpError.setErrorMessageFrench("Ce user n'existe pas");

            this.reponseHttpError.setErrorMessageEnglish("Ce user n'existe pas");

            this.reponseHttpError.setInfoDev("id incorrect");

            this.errorHtppResponse(reponseHttpError);
        }

        for (int i = 0; i < userTontine.get().getEspaceCollecte().size(); i++) {

            int jourDelais=userTontine.get().getEspaceCollecte().get(i).getJourDelais();
            if (jourDelais < LocalDate.now().getDayOfYear()) {
                userTontine.get().getEspaceCollecte().get(i).setJourRestant(0);

            } else {
                userTontine.get().getEspaceCollecte().get(i).setJourRestant(jourDelais-LocalDate.now().getDayOfYear());

            }

        }

        Collections.reverse(userTontine.get().getEspaceCollecte());


        return userTontine.get().getEspaceCollecte();
    }

    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    @Override
    public Map<String, String> cotisationWallet(CotisationWalletDTO cotisationWalletDTO) {

        Map<String,String> value = new HashMap<>();

        //verification des champs et valeur correcte
        verificationData.verificationDataWalletCotisation(cotisationWalletDTO.getIdUser(),cotisationWalletDTO.getId(),
                cotisationWalletDTO.getMontant(),cotisationWalletDTO.getType());


        // verifier s'il s'agit d'une tontine ou d'une collecte
        if (cotisationWalletDTO.getType().equals(TypeWallet.tontine.toString())) {

            // verifier le solde decaissable du User
            Optional<UserTontine> userTontine= userTontineRepository.findById(cotisationWalletDTO.getIdUser());
            if (userTontine.isEmpty())
                verificationData.messegePersonalise("aucun user","user not find","idUser incorrect");

            // definir les frais de ce type + le nouveau montant à retirer
            double frais = 0;
            double montantFinal = cotisationWalletDTO.getMontant() + frais;

            if (userTontine.get().getMontantDecaissable() >= montantFinal) {

                //reduire le montant du solde decaissable
                //reduire le montant des tontines du User
                // ajouter les donnees du Retrait chez le User
                //save user
                reduireLesSoldesTonitne(montantFinal,userTontine);

                //faire le depot dans sa tontine
                //envoyer les donnees vers le service Espace-tontine pour verifier si c'est une avance
                // et  modifier la liste de cotisation, recuperer le montant de a cotiser dans la tontine, renvoyer les donnees pour mettre
                //à jour le montant du beneficiaire et le reste solde de celui qui a cotise
                //envoyer le reste montant à cotiser du user, idTontine,idUser, montantCotiser
               String resteMontant = userTontine.get().getResteSoldeUserTontine().get(cotisationWalletDTO.getId());

                UpdateWalletCotisation updateWallet = new UpdateWalletCotisation(cotisationWalletDTO.getIdUser(),cotisationWalletDTO.getMontant(),
                        Double.parseDouble(resteMontant),cotisationWalletDTO.getId(),userTontine.get().getNom(),cotisationWalletDTO.getStatusTour());

                template.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,
                        MessagingConfiguration.ROUTING_KEY_UPDATEWALLETCOTISATION,updateWallet);



            }else {


                verificationData.messegePersonalise("solde insuffisant","wallet down","solde retirable insuffisant");



            }

        }

        value.put("status","good");

        // pour a jour la liste de cotisation et le solde tontine puis
        // verifier si la cotisation est une avance puis changer les status
        //envoyer les donnees au service User encore pour mettre à jour le solde du beneficiaire
        // envoyer les donnees vers le service Depot pour enregistrer la transaction du User comme un Depot
        //puis envoyer sa transaction vers le service Retrait pour enregistrer


        return value;
    }

    @Override
    public List<RetraitUserDTO> historiqueTontine(String idUser) {

        Optional<UserTontine> userTontine= userTontineRepository.findById(idUser);

        if (userTontine.isEmpty())
            verificationData.messegePersonalise("aucun user","user not find","idUser incorrect");

        Collections.reverse(userTontine.get().getRetraitUserDTOS());

        return userTontine.get().getRetraitUserDTOS();
    }

    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public String  dataForPageStatistic()
    {
        Map<String,String> mapData = new HashMap<>();
        LocalDate localDate =LocalDate.now();

        List<UserTontine> userTontineList= userTontineRepository.findAll();
        AtomicInteger nbreUser = new AtomicInteger();
        AtomicInteger i = new AtomicInteger(0);
        AtomicReference<Double> sommeTotal = new AtomicReference<>((double) 0);

        userTontineList.forEach(
                p->{
                    p.getSoldesUserTontine().forEach(
                            (k,v)->{

                                if (v.equals("0") || v.equals("0.0"))
                                {
                                    i.getAndIncrement();
                                    log.info("i value:: "+i);
                                }
                                else {
                                    log.info("avant la conversion:: "+v);
                                    double convertMoney = Double.parseDouble(v);

                                    sommeTotal.set(sommeTotal.get() + convertMoney);
                                    log.info("somme total :: "+sommeTotal.get());

                                }

                            }
                    );

                    nbreUser.getAndIncrement();

                }
        );

        mapData.put("montantTotalUser",String.valueOf(sommeTotal.get()));
        mapData.put("nbreUser",String.valueOf(nbreUser.get()));



        return mapData.toString();
    }

    public Map<String,String> mobileVersion()
    {
        Map<String,String> info= new HashMap<>();
        info.put("version",mobileVersion);
        return info;
    }


    public String allUserUpdate() {

      List<UserTontine> u = userTontineRepository.findAll();

      u.forEach(p->{
          p.getRetraitUserDTOS().clear();
      });

        userTontineRepository.saveAll(u);


        return "good";
    }


}
