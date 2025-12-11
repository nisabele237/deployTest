package com.tontine.espaceCollecteservice.service;

import com.google.gson.Gson;
import com.mongodb.MongoSocketException;
import com.mongodb.MongoSocketOpenException;
import com.mongodb.MongoTimeoutException;
import com.tontine.espaceCollecteservice.dtos.*;
import com.tontine.espaceCollecteservice.entities.EspaceCollecte;
import com.tontine.espaceCollecteservice.entities.ImageData;
import com.tontine.espaceCollecteservice.pojo.*;
import com.tontine.espaceCollecteservice.repository.EspaceCollecteRepository;
import com.tontine.espaceCollecteservice.repository.ImageDataRepository;
import com.tontine.espaceCollecteservice.web.Exception.CustomException.NotFindIdOrAnotherException;
import com.tontine.espaceCollecteservice.web.serviceRabbitMQ.config.MessagingConfiguration;
import com.tontine.espaceCollecteservice.web.serviceRabbitMQ.consumer.DataRetraitCollecte;
import com.tontine.espaceCollecteservice.web.serviceRabbitMQ.publisherData.CreateUserOfCollecteDTO;
import com.tontine.espaceCollecteservice.web.serviceRabbitMQ.publisherData.DepotCollecteDataDTO;
import com.tontine.espaceCollecteservice.web.serviceRabbitMQ.publisherData.UpdateUserAfterdepot;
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
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.*;
import java.util.*;
import java.util.List;

@Service
@Slf4j
public class EspaceCollecteServiceImpl implements EspaceCollecteService{

    @Autowired
    private EspaceCollecteRepository espaceCollecteRepository;
    @Autowired
    private ImageDataRepository imageDataRepository;
    private String FOLDER_PATH="/home/blanc/Documents/Images/";

    @Value("${url.image.collecte}")
    private String urlImageCollecte;
    @Value("${url.image.user}")
    private String urlImageUser;

    private LinkedHashMap<String,String> infoData;
    VerificationData verificationData =new VerificationData();
    ReponseHttpError reponseHttpError = new ReponseHttpError();

    @Autowired
    RabbitTemplate rabbitTemplate;

    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class, MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public LinkedHashMap<String, String> createEspaceCollecte(String idUser, MultipartFile file, String nom, String type,
                                                              double montant, LocalDate dateDebut, LocalDate dateFin,String nomUser,String numeroUser,String idImageUser)  throws IOException {

        LocalDate date= LocalDate.now();
        infoData = new LinkedHashMap<>();

        //**** verification des donnees *****//
        verificationData.verificationDataToCreateCollecte(idUser,nom,type,montant,dateDebut,dateFin,nomUser,numeroUser);

        //enregistrer l'image s'il a ete entre sinon image par defaut
        String idImage ="688b09be648963797cdf1c99"; //id image par defaut
        if (file!=null)
            idImage = uploadImageCollecte(file);
        //verifier si l'image du user est okay
        if (idImageUser==null)
            idImageUser= "";

        log.info("image user ::"+idImageUser);

        //enregistrer la collecte

        HashMap<String, RoleUserCollect> accessibiliteUser = new HashMap<>();
        accessibiliteUser.put(idUser, RoleUserCollect.ADMIN);
        UsersCollecteDTO usersCollecteDTO = new UsersCollecteDTO(idUser,nomUser,numeroUser,idImageUser);

        EspaceCollecte espaceCollecte = new EspaceCollecte(nom,type,montant,dateDebut,
                dateFin,idImage,accessibiliteUser,idUser,usersCollecteDTO);
        EspaceCollecte espaceCollecteCreated= espaceCollecteRepository.save(espaceCollecte);

        //envoyer les donnes de la collecte chez le user
        CreateUserOfCollecteDTO createUserOfCollecteDTO  = new CreateUserOfCollecteDTO(
                espaceCollecteCreated.getIdCollecte(), idUser,nomUser,numeroUser,idImageUser,nom,type,
                montant,idImage,espaceCollecteCreated.getJourRestant(), espaceCollecteCreated.getJourDelais()
        );

       rabbitTemplate.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,
                MessagingConfiguration.ROUTING_KEY_SENDCOLLECTTOUSER,createUserOfCollecteDTO);
       //****enregistrer l'id de la collecte dans L'api user****

        infoData.put("status","good");
        return infoData;
    }

    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class, MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public HomeInfoCollecteDTO homeInfoCollecte(String idUser, String idCollecte) {

        //verified collect and user
        Optional<EspaceCollecte> espaceCollecte = espaceCollecteRepository.findByIdCollecteAndActivated(idCollecte,true);

        if (espaceCollecte.isEmpty())
            verificationData.messegePersonalise("collecte incorrect","collecte don't exist","collecte incorrect");


        //verified user
        if (!espaceCollecte.get().getAccessibiliteUser().containsKey(idUser))
            verificationData.messegePersonalise("user incorrect","userdon't exist","idUser incorrect");

        //find data and return
        HomeInfoCollecteDTO homeInfoCollecteDTO = new HomeInfoCollecteDTO(espaceCollecte.get().getNom(),espaceCollecte.get().getIdImage(),
                espaceCollecte.get().getTypeCollecte(),espaceCollecte.get().getMontant(),espaceCollecte.get().getSoldeCourant(),
                espaceCollecte.get().getAccessibiliteUser().get(idUser),urlImageCollecte+espaceCollecte.get().getIdImage());

        espaceCollecte.get().getUsersCollecteDTOS().forEach(
                p->{
                    homeInfoCollecteDTO.getListContributions().add(new ContributionDTO(p.getNomUser(),p.getIduser(),p.getDateContribution(),
                            p.getMontant(),p.getStatusContribution()));
                }
        );

        return homeInfoCollecteDTO;
    }


    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class, MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public InfoCollecteDTO infoCollecte(String idCollecte) {

        //verified collect
        Optional<EspaceCollecte> espaceCollecte = espaceCollecteRepository.findByIdCollecteAndActivated(idCollecte,true);

        if (espaceCollecte.isEmpty())
            verificationData.messegePersonalise("aucune collecte","collecte don't exist","idCollecte incorrect");

        // find data
        InfoCollecteDTO infoCollecteDTO = new InfoCollecteDTO(espaceCollecte.get().getIdCollecte(),espaceCollecte.get().getNom(),espaceCollecte.get().getTypeCollecte(),espaceCollecte.get().getMontant(),
                espaceCollecte.get().getDateDebut(),espaceCollecte.get().getDateFin(),espaceCollecte.get().getUsersCollecteDTOS().size());


        espaceCollecte.get().getUsersCollecteDTOS().forEach(
                p->{
                    infoCollecteDTO.getMembreInfoCollecteDTOS().add(new MembreInfoCollecteDTO(
                            p.getIduser(),p.getNomUser(),p.getIdImageUser(),p.getNumeroUser(),
                            espaceCollecte.get().getAccessibiliteUser().get(p.getIduser()),
                            urlImageUser+p.getIduser()
                    ));
                }
        );

        return infoCollecteDTO;
    }

    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class, MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public JoinCollecetData joinCollecetDataToUser(String idCollecte) {

        //verified collect
        Optional<EspaceCollecte> espaceCollecte = espaceCollecteRepository.findByIdCollecteAndActivated(idCollecte,true);

        if (espaceCollecte.isEmpty())
            verificationData.messegePersonalise("aucune collecte","collecte don't exist","idCollecte incorrect");


        JoinCollecetData joinCollecetData = new JoinCollecetData(espaceCollecte.get().getNom());

        return joinCollecetData;
    }

    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class, MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public UpdateCollecteDTO updtaeInfoCollecte(UpdateCollecteDTO updateCollecteDTO,String idCollecte) {

        //verified collect
        Optional<EspaceCollecte> espaceCollecte = espaceCollecteRepository.findByIdCollecteAndActivated(idCollecte,true);

        if (espaceCollecte.isEmpty())
            verificationData.messegePersonalise("aucune collecte","collecte don't exist","idCollecte incorrect");

        //chercher la donnee a modifier

        return methodToUpdate(updateCollecteDTO,espaceCollecte.get());
    }

    @Override
    public List<HistoriqueTransactionDTO> historiqueTransaction(String idCollecte) {

        Optional<EspaceCollecte> espaceCollecte = espaceCollecteRepository.findByIdCollecteAndActivated(idCollecte,true);

        if (espaceCollecte.isEmpty())
            verificationData.messegePersonalise("aucune collecte","collecte don't exist","idCollecte incorrect");

        Collections.reverse(espaceCollecte.get().getHistoriqueTransactionDTOS());
        return espaceCollecte.get().getHistoriqueTransactionDTOS();
    }


    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class, MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public LinkedHashMap<String, String> addUserInCollecte(AddUserCollecteDTO addUserCollecteDTO) {

        //verifier les champs
        infoData = new LinkedHashMap<>();

        //verifier id collecte
        Optional<EspaceCollecte> espaceCollecte = espaceCollecteRepository.findByIdCollecteAndActivated(addUserCollecteDTO.getIdCollecte(),true);

        if (espaceCollecte.isEmpty())
            verificationData.messegePersonalise("aucune collecte","collecte don't exist","idCollecte incorrect");
        //verfier idAdmin and role
        if (!espaceCollecte.get().getAccessibiliteUser().containsKey(addUserCollecteDTO.getIdUserAdmin()))
            verificationData.messegePersonalise("user admin incorrect","user admin don't exist","idUser admin incorrect");

        if (!espaceCollecte.get().getAccessibiliteUser().get(addUserCollecteDTO.getIdUserAdmin()).equals(RoleUserCollect.ADMIN))
            verificationData.messegePersonalise("aucun droit d'acces","you cannot do that","vous n'etes pas un admin");

        //verifier idUser if already exit
        if (espaceCollecte.get().getAccessibiliteUser().containsKey(addUserCollecteDTO.getIdUser()))
            verificationData.messegePersonalise("ce user existe deja","this user is already in Collecte","idUser  exist");

        //ajout du user in collecte
        espaceCollecte.get().getAccessibiliteUser().put(addUserCollecteDTO.getIdUser(), RoleUserCollect.USER);
        espaceCollecte.get().getUsersCollecteDTOS().add(new UsersCollecteDTO(
                addUserCollecteDTO.getIdUser(),addUserCollecteDTO.getNomUser(),addUserCollecteDTO.getNumeroUser(),addUserCollecteDTO.getIdImageUser()
        ));

        EspaceCollecte espaceCollecteCreated= espaceCollecteRepository.save(espaceCollecte.get());

        //envoyer les donnes de la collecte chez le user

        CreateUserOfCollecteDTO createUserOfCollecteDTO  = new CreateUserOfCollecteDTO(
                espaceCollecteCreated.getIdCollecte(), addUserCollecteDTO.getIdUser(),addUserCollecteDTO.getNomUser(),
                addUserCollecteDTO.getNumeroUser(),addUserCollecteDTO.getIdImageUser(),espaceCollecte.get().getNom(),espaceCollecte.get().getTypeCollecte(),
                espaceCollecte.get().getMontant(),espaceCollecte.get().getIdImage(),espaceCollecteCreated.getJourRestant(),espaceCollecteCreated.getJourDelais()
        );

        rabbitTemplate.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,
                MessagingConfiguration.ROUTING_KEY_SENDCOLLECTTOUSER,createUserOfCollecteDTO);

        infoData.put("status","good");

        //**send notification to all Users
        notificationMessage("ajout user","",addUserCollecteDTO.getNomUser(),
                espaceCollecte.get().getNom(),"",espaceCollecte.get(),0);




        return infoData;
    }

    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class, MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public LinkedHashMap<String, String> chooseTresorierCollecte(ChangeRoleUserDTO changeRoleUserDTO) {
        //verifier les champs

        infoData = new LinkedHashMap<>();

        //verifir la collecte
        Optional<EspaceCollecte> espaceCollecte = espaceCollecteRepository.findByIdCollecteAndActivated(changeRoleUserDTO.getIdCollecte(), true);
        if (espaceCollecte.isEmpty())
            verificationData.messegePersonalise("aucune collecte","collecte don't exist","idCollecte incorrect");
        //verifier le user admin
        if (!espaceCollecte.get().getAccessibiliteUser().containsKey(changeRoleUserDTO.getIdAdmin()))
            verificationData.messegePersonalise("user admin incorrect","user admin don't exist","idUser admin incorrect");

        if (!espaceCollecte.get().getAccessibiliteUser().get(changeRoleUserDTO.getIdAdmin()).equals(RoleUserCollect.ADMIN))
            verificationData.messegePersonalise("aucun droit d'acces","you cannot do that","vous n'etes pas un admin");

        //verifier le simple user
        if (!espaceCollecte.get().getAccessibiliteUser().containsKey(changeRoleUserDTO.getIdUser()))
            verificationData.messegePersonalise("ce l'user n'existe pas ","user  don't exist","idUser  incorrect");

        if(changeRoleUserDTO.getIdUser().equals(changeRoleUserDTO.getIdAdmin()))
            verificationData.messegePersonalise("Ce User est deja ADMIN ","Ce User est deja ADMIN ","Ce User est deja ADMIN ");

        //ajouter le user comme tresorier
        espaceCollecte.get().getAccessibiliteUser().replace(changeRoleUserDTO.getIdUser(), RoleUserCollect.TRESORIER);
        espaceCollecte.get().setIdTresorier(changeRoleUserDTO.getIdUser());

        espaceCollecteRepository.save(espaceCollecte.get());

        infoData.put("status","good");


        return infoData;
    }

    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class, MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public String idCollecetExist(String idCollecte)
    {
        Map<String,String> dataTontine= new HashMap<>();

        Optional<EspaceCollecte> espaceCollecte = espaceCollecteRepository.findByIdCollecteAndActivated(idCollecte, true);
        if (espaceCollecte.isEmpty())
            dataTontine.put("error","toninre n'existe pas");
        dataTontine.put("success","toninre exite");

        return  dataTontine.toString();
    }

    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class, MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void depotCollecte(DepotCollecteDataDTO depotCollecteDataDTO)
    {
        //search collecte
        Optional<EspaceCollecte> espaceCollecte = espaceCollecteRepository.findByIdCollecteAndActivated(depotCollecteDataDTO.getIdCollecte(),true);
        //trouver date correspondant au jour de la l'annee
        LocalDate localDate  = LocalDate.ofYearDay(LocalDate.now().getYear(),depotCollecteDataDTO.getDateJour());

        //put depot in collecte
        /*espaceCollecte.get().getDepotCollecteDTOS().add(new DepotCollecteDTO(depotCollecteDataDTO.getIdDepot(),
                depotCollecteDataDTO.getIdUser(), depotCollecteDataDTO.getMontant(),localDate)); */




        //data user after depot
        UpdateUserAfterdepot updateUserAfterdepot=new UpdateUserAfterdepot();

        //search nom user for notification
        String nomUser="";

        //changer le status de paiement du User dans la collecte

        for (int i=0; i<espaceCollecte.get().getUsersCollecteDTOS().size();i++)
        {
            //add idUser
            updateUserAfterdepot.getIdUsersCollecte().add(espaceCollecte.get().getUsersCollecteDTOS().get(i).getIduser());

            if (espaceCollecte.get().getUsersCollecteDTOS().get(i).getIduser().equals(depotCollecteDataDTO.getIdUser())) {

                espaceCollecte.get().getUsersCollecteDTOS().get(i).setDateContribution(LocalDate.ofYearDay(LocalDate.now().getYear(), depotCollecteDataDTO.getDateJour()));
                espaceCollecte.get().getUsersCollecteDTOS().get(i).setMontant(espaceCollecte.get().getUsersCollecteDTOS().get(i).getMontant()+depotCollecteDataDTO.getMontant());
                nomUser =  espaceCollecte.get().getUsersCollecteDTOS().get(i).getNomUser();
                if (espaceCollecte.get().getTypeCollecte().equals(TypeEnum.MONTANT_FIXE.toString())) {

                    if (espaceCollecte.get().getUsersCollecteDTOS().get(i).getMontant() < espaceCollecte.get().getMontant())
                    {
                        espaceCollecte.get().getUsersCollecteDTOS().get(i).setStatusContribution(StatusContribution.PENDING);
                    }else {
                        espaceCollecte.get().getUsersCollecteDTOS().get(i).setStatusContribution(StatusContribution.TRUE);
                    }
                }
                else {
                    espaceCollecte.get().getUsersCollecteDTOS().get(i).setStatusContribution(StatusContribution.TRUE);
                }


            }



        }

        //change solde courant collecte
        espaceCollecte.get().setSoldeCourant(espaceCollecte.get().getSoldeCourant()+ depotCollecteDataDTO.getMontant());

        // put historique transaction...
        LocalTime t= LocalTime.now();
        String time= t.getHour()+":"+t.getMinute()+":"+t.getSecond();
        String montantToSend= Double.toString(depotCollecteDataDTO.getMontant());

        LocalDateTime localDateTime = LocalDateTime.now();
        ZonedDateTime ldtZoned = localDateTime.atZone(ZoneId.systemDefault());
        ZonedDateTime utcZoned = ldtZoned.withZoneSameInstant(ZoneOffset.UTC);


        espaceCollecte.get().getHistoriqueTransactionDTOS().add(
                new HistoriqueTransactionDTO("Depot",nomUser,"+"+montantToSend,
                        LocalDate.now(),time,utcZoned.toString(),"Succes")
        );


        //save new collecte
        espaceCollecteRepository.save(espaceCollecte.get());

        updateUserAfterdepot.setIdCollecte(espaceCollecte.get().getIdCollecte());
        updateUserAfterdepot.setIdUser(depotCollecteDataDTO.getIdUser());
        updateUserAfterdepot.setMontantTotal(espaceCollecte.get().getSoldeCourant());

        log.info("update data depot::"+updateUserAfterdepot);

        //pub dans le service user
        rabbitTemplate.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,
                MessagingConfiguration.ROUTING_KEY_UPDATECOLLECTEUser,updateUserAfterdepot
                );

        //send notification
        notificationMessage("depot","",nomUser,espaceCollecte.get().getNom(),"",
                espaceCollecte.get(), depotCollecteDataDTO.getMontant());

    }


        public String uploadImageCollecte(MultipartFile file) throws IOException
    {
        String var = UUID.randomUUID().toString();
        String filePath= FOLDER_PATH+var+file.getOriginalFilename();
        ImageData imageData = imageDataRepository.save(ImageData.builder()
                .name(file.getOriginalFilename())
                .type(file.getContentType())
                .filePath(filePath).build());

        file.transferTo(new File(filePath));
        log.info(" id image : " +imageData.getId()+" nom : " +imageData.getName());

        return imageData.getId();

    }

    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class, MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void retraitCollecte(DataRetraitCollecte dataRetraitCollecte)
    {
        log.info(" start :: ");

        //search collecte
        Optional<EspaceCollecte> espaceCollecte =espaceCollecteRepository.findByIdCollecteAndActivated(dataRetraitCollecte.getIdCollecte(), true);

        //deduit solde
        //double newSolde = espaceCollecte.get().getSoldeCourant() - dataRetraitCollecte.getMontant();
        //espaceCollecte.get().setSoldeCourant(newSolde );
        log.info("new solde :: "+espaceCollecte.get().getSoldeCourant());

        //add retrait
        /* espaceCollecte.get().getRetraitCollecetDTO().add(new RetraitCollecteDTO(dataRetraitCollecte.getIdRetrait(), dataRetraitCollecte.getMontant(), dataRetraitCollecte.getNumero(),
               LocalDate.now(), dataRetraitCollecte.getIdUser(), dataRetraitCollecte.getReference())); */

        //search name of user
        String nomUser ="";
        for (int i = 0; i < espaceCollecte.get().getUsersCollecteDTOS().size(); i++) {

            if (espaceCollecte.get().getUsersCollecteDTOS().get(i).getIduser().equals(dataRetraitCollecte.getIdUser())) {

                nomUser = espaceCollecte.get().getUsersCollecteDTOS().get(i).getNomUser();
                break;
            }

        }

        // put historique transaction...
        LocalTime t= LocalTime.now();
        String time= t.getHour()+":"+t.getMinute()+":"+t.getSecond();
        String montantToSend= Double.toString(dataRetraitCollecte.getMontant());

        LocalDateTime localDateTime = LocalDateTime.now();
        ZonedDateTime ldtZoned = localDateTime.atZone(ZoneId.systemDefault());
        ZonedDateTime utcZoned = ldtZoned.withZoneSameInstant(ZoneOffset.UTC);

        espaceCollecte.get().getHistoriqueTransactionDTOS().add(
                new HistoriqueTransactionDTO("Retrait",nomUser,"-"+montantToSend,
                        LocalDate.now(),time,utcZoned.toString(),"Succes")
        );


        //save new info collecte
        log.info("Retrait save.....send data to collecte ####");

        espaceCollecteRepository.save(espaceCollecte.get());

        //send notification
        notificationMessage("retrait","",nomUser,espaceCollecte.get().getNom(),"",
                espaceCollecte.get(), dataRetraitCollecte.getMontant());


    }

    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class, MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public String verifierSoldeCollecte( List<String> dataCollecte)
    {
        String reponse = "";
        LocalDate date = LocalDate.now(); //to verify jourDelais
        double montant = Double.parseDouble(dataCollecte.get(2));

        //verify id collecte
        Optional<EspaceCollecte> espaceCollecte = espaceCollecteRepository.findByIdCollecteAndActivated(dataCollecte.get(0),true);

        if (espaceCollecte.isEmpty())
        {
            reponse = "collecteError";
        } else if (!espaceCollecte.get().getAccessibiliteUser().containsKey(dataCollecte.get(1))){
            reponse = "userError";

        } else if (espaceCollecte.get().getAccessibiliteUser().get(dataCollecte.get(1)).equals(RoleUserCollect.USER) )
        {
            reponse = "userError";

        } else if (espaceCollecte.get().getSoldeCourant() < montant){
            reponse = "soldeError";

        } else if ( espaceCollecte.get().getJourDelais() >= date.getDayOfYear() ){
            reponse = "DelayError";

        }
        else {
            reponse = "good";
            //###### reduire le montant
            double newSolde = espaceCollecte.get().getSoldeCourant();
            espaceCollecte.get().setSoldeCourant(newSolde-montant);
            espaceCollecteRepository.save(espaceCollecte.get());
            log.info("new solde after verify::"+espaceCollecte.get().getSoldeCourant());

        }
log.info("reponse::"+reponse);

        return reponse;
    }


    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public byte[] downloadImageFromFileSystem(String fileId) throws IOException {
        Optional<ImageData> fileData= imageDataRepository.findById(fileId);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        byte[] bytes =baos.toByteArray();
        if (fileData.isEmpty())
        {
            log.error("id image incorrect::");

            this.reponseHttpError.setErrorMessageFrench("image indisponible");

            this.reponseHttpError.setErrorMessageEnglish("Image indisponible");

            this.reponseHttpError.setInfoDev("id image incorrect");

            this.errorHtppResponse(reponseHttpError);
        }
        else {

            log.info(" id image : "+fileData.get().getId());
            String filePath = fileData.get().getFilePath();
            byte[] images = Files.readAllBytes(new File(filePath).toPath());

            BufferedImage bi = ImageIO.read(new File(filePath));
            //redimenssioner l'image avec les tailles en pixel
            BufferedImage newImage = resizeImage(bi, 150,140);
            // convert BufferedImage to byte[]
            ImageIO.write(newImage, "png", baos);
            bytes = baos.toByteArray();

        }

        return  bytes;
    }


    // rejoindre une collecte
    @Transactional

    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class, MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public LinkedHashMap<String, String> joinInCollecte(AddUserCollecteDTO addUserCollecteDTO) {

        //verifier les champs
        infoData = new LinkedHashMap<>();

        //verifier id collecte
        Optional<EspaceCollecte> espaceCollecte = espaceCollecteRepository.findByIdCollecteAndActivated(addUserCollecteDTO.getIdCollecte(),true);

        if (espaceCollecte.isEmpty())
            verificationData.messegePersonalise("aucune collecte","collecte don't exist","idCollecte incorrect");

        //verifier idUser if already exit
        if (espaceCollecte.get().getAccessibiliteUser().containsKey(addUserCollecteDTO.getIdUser()))
            verificationData.messegePersonalise("ce user existe deja","this user is already in Collecte","idUser  exist");

        //ajout du user in collecte
        espaceCollecte.get().getAccessibiliteUser().put(addUserCollecteDTO.getIdUser(), RoleUserCollect.USER);

        espaceCollecte.get().getUsersCollecteDTOS().add(new UsersCollecteDTO(
                addUserCollecteDTO.getIdUser(),addUserCollecteDTO.getNomUser(),addUserCollecteDTO.getNumeroUser(),addUserCollecteDTO.getIdImageUser()
        ));

        EspaceCollecte espaceCollecteCreated= espaceCollecteRepository.save(espaceCollecte.get());

        //envoyer les donnes de la collecte chez le user

        CreateUserOfCollecteDTO createUserOfCollecteDTO  = new CreateUserOfCollecteDTO(
                espaceCollecteCreated.getIdCollecte(), addUserCollecteDTO.getIdUser(),addUserCollecteDTO.getNomUser(),
                addUserCollecteDTO.getNumeroUser(),addUserCollecteDTO.getIdImageUser(),espaceCollecte.get().getNom(),espaceCollecte.get().getTypeCollecte(),
                espaceCollecte.get().getMontant(),espaceCollecte.get().getIdImage(),espaceCollecteCreated.getJourRestant(),espaceCollecteCreated.getJourDelais()
        );

        rabbitTemplate.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,
                MessagingConfiguration.ROUTING_KEY_SENDCOLLECTTOUSER,createUserOfCollecteDTO);

        infoData.put("status","good");

        //**send notification to all Users
        notificationMessage("ajout user","",addUserCollecteDTO.getNomUser(),
                espaceCollecte.get().getNom(),"",espaceCollecte.get(),0);



        return infoData;
    }


    public UpdateCollecteDTO methodToUpdate(UpdateCollecteDTO updateCollecteDTO,EspaceCollecte espaceCollecte) {


        //chercher la donnee a modifier
        if (updateCollecteDTO.getTypeCollecte() != null || !updateCollecteDTO.getTypeCollecte().isEmpty() )
            espaceCollecte.setTypeCollecte(updateCollecteDTO.getTypeCollecte().toUpperCase());

        if (updateCollecteDTO.getNom() != null || !updateCollecteDTO.getNom().isEmpty() )
            espaceCollecte.setNom(updateCollecteDTO.getNom());

        if (updateCollecteDTO.getMontant() != 0)
            espaceCollecte.setMontant(updateCollecteDTO.getMontant());

        if (updateCollecteDTO.getDateDebut() != null)
            espaceCollecte.setDateDebut(updateCollecteDTO.getDateDebut());

        if (updateCollecteDTO.getDateFin() != null)
            espaceCollecte.setDateFin(updateCollecteDTO.getDateFin());

        //search all idUsers in collecte

        List<String> listIdUsers= new ArrayList<>();
        espaceCollecte.getUsersCollecteDTOS().forEach(
                p->{
                    listIdUsers.add(p.getIduser());
                }
        );

        //objet a retourner
        UpdateCollecteToUserDTO data= new UpdateCollecteToUserDTO(espaceCollecte.getIdCollecte(),espaceCollecte.getNom(),espaceCollecte.getTypeCollecte(),espaceCollecte.getMontant(),
                espaceCollecte.getDateDebut().getDayOfYear(),espaceCollecte.getDateFin().getDayOfYear(),listIdUsers);
        //save
        espaceCollecteRepository.save(espaceCollecte);

        //***********send data to user-side*********
        rabbitTemplate.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,
                MessagingConfiguration.ROUTING_KEY_UPDATECOLLECTE,data);


        return updateCollecteDTO;
    }

    //redimenssioner une image
    BufferedImage resizeImage(BufferedImage originalImage, int targetWidth, int targetHeight) throws IOException {
        Image resultingImage = originalImage.getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);
        BufferedImage outputImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
        outputImage.getGraphics().drawImage(resultingImage, 0, 0, null);
        return outputImage;
    }



    public void  errorHtppResponse(ReponseHttpError reponseHttpError)
    {
        String jsonReponse = new Gson().toJson(reponseHttpError); //conversion en data json
        throw new NotFindIdOrAnotherException(jsonReponse);
    }

    //formatage du message pour envoyer au service PushNotification

    public void notificationMessage(String tag, String nomUserPrimary, String nomUserSecond, String nomCollecte, String roleUser, EspaceCollecte espaceCollecte,
                                    double montantCotise) {

        String titreNotification= "";
        String message= "";
        List<String> destinataires= new ArrayList<>(); //contenant la liste des id

        if (tag.equals("ajout user"))
        {
            titreNotification = "Nouveau membre";
            message = "L'utilisateur "+nomUserSecond+" a été ajouté à la collecte << "+nomCollecte+" >>";

        } else if (tag.equals("change role")) {

            titreNotification = "Ajout rôle ";
            message = nomUserSecond+" a été ajouté "+" comme "+roleUser+" dans la collecte "+nomCollecte;

        }
        else if (tag.equals("delete collecte")) {

            titreNotification= "collecte supprimé";
            message ="La collecte"+nomCollecte+"a été supprimeé...";
        }
        else if (tag.equals("delete member")) {

            titreNotification= "Membre supprimé";
            message = "L'utilisateur "+nomUserSecond+" a été supprimé de la collecte << "+nomCollecte+" >>";
        }
        else if (tag.equals("depot")) {

            titreNotification= "Nouvelle cotisation";
            message = "L'utilisateur "+nomUserSecond+" a cotisé une somme de "+ montantCotise+"FC dans la collecte << "+nomCollecte+" >>";
        }
        else if (tag.equals("depotAvance")) {

            titreNotification= "Nouvelle cotisation";
            double resteMontant =espaceCollecte.getMontant() -montantCotise;
            message = "L'utilisateur "+nomUserSecond+" a fait une avance d'une somme de "+montantCotise+"Fc dans la collecte << "+nomCollecte+" >> et il lui reste << "+resteMontant+" >>Fc a cotiser.";
        }
        else if (tag.equals("tourPasse")) {

            titreNotification= "Nouvelle cotisation";
            message = "L'utilisateur "+nomUserSecond+" a cotisé une somme de "+ montantCotise+"FC dans la collecte << "+nomCollecte+" >> pour le compte du tour precedent.";
        }else if (tag.equals("retrait")) {

            titreNotification= "Nouvelle retrait";
            message = "L'utilisateur "+nomUserSecond+" a retire une somme de "+ montantCotise+"FC dans la collecte << "+nomCollecte+" >>";
        }

        //obtenir les id de tous les users de la tontine
        espaceCollecte.getAccessibiliteUser().forEach(
                (k,v)->{
                    destinataires.add(k);
                }
        );

        //send
        Payload payload= new Payload("SUCCESS");
        Notification notification= new Notification(titreNotification,message,destinataires,payload);
        rabbitTemplate.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,MessagingConfiguration.ROUTING_KEY_NOTIFICATION,
                notification);
    }

    @Transactional
    public Map<String,String> modifyAllTontine()
    {
        Map<String,String> value = new HashMap<>();
        List<EspaceCollecte> espaceTontine = espaceCollecteRepository.findAll();

        espaceTontine.forEach(
                p->{
                    p.setIdImage("688b09be648963797cdf1c99");
                    espaceCollecteRepository.save(p);
                    log.info("Good");
                }
        );

        value.put("status","Good");
        return  value;

    }




}
