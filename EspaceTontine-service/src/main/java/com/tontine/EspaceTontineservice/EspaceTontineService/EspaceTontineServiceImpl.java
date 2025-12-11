package com.tontine.EspaceTontineservice.EspaceTontineService;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mongodb.MongoSocketException;
import com.mongodb.MongoSocketOpenException;
import com.mongodb.MongoTimeoutException;
import com.tontine.EspaceTontineservice.dao.EspaceTontineRepository;
import com.tontine.EspaceTontineservice.entities.EspaceTontine;
import com.tontine.EspaceTontineservice.pojo.*;
import com.tontine.EspaceTontineservice.pojo.api.*;

import com.tontine.EspaceTontineservice.web.Exception.CustomException.NotFindIdOrAnotherException;
import com.tontine.EspaceTontineservice.web.serviceRabbitMQ.Publisher.UpdateSoldeData;
import com.tontine.EspaceTontineservice.web.serviceRabbitMQ.config.MessagingConfiguration;
import com.tontine.EspaceTontineservice.web.serviceRabbitMQ.messageData.consumerData.DepotSend;
import com.tontine.EspaceTontineservice.web.serviceRabbitMQ.messageData.publisherData.CreateTontineData;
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

import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Service
@Slf4j
public class EspaceTontineServiceImpl implements EspaceTontineService{
    @Autowired
    RabbitTemplate template;
    @Autowired
    EspaceTontineRepository espaceTontineRepository;
    LinkedHashMap<String,String> infoData;

    ReponseHttpError reponseHttpError = new ReponseHttpError();
    @Value("${url.image.tontine}")
    String urlImageTontine;

    @Value("${url.image.user}")
    private String urlImageUser;

    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class, MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public LinkedHashMap<String, String> createEspaceTontine(CreateTontine createTontine) {

        infoData = new LinkedHashMap<>();

        //date du jour
        LocalDate date= LocalDate.now();
        log.info("create tontine::"+createTontine);

        if (createTontine.getIdUser() == null || createTontine.getNomUser() == null || createTontine.getNumeroUser() == null
                || createTontine.getNomTontine() == null || createTontine.getDescription() == null )
        {
            log.error("Une valeur est null::");


            this.reponseHttpError.setErrorMessageFrench("Veillez remplir tous les champs avec des valeurs valides");

            this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la tontine");

            this.errorHtppResponse(reponseHttpError);

        }else if (createTontine.getMontant() < 50) {

            this.reponseHttpError.setErrorMessageFrench("Veillez entrer au minimum un montant de 50Fc");

            this.reponseHttpError.setErrorMessageEnglish("Veillez entrer au minimum un montant de 50Fc");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la tontine");

            this.errorHtppResponse(reponseHttpError);
        }
        else if (createTontine.getAnnee() < date.getYear() || createTontine.getAnnee() > date.getYear()) {

            this.reponseHttpError.setErrorMessageFrench("Veillez entrer l'annee en cours");

            this.reponseHttpError.setErrorMessageEnglish("Veillez entrer l'annee en cours");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la tontine");

            this.errorHtppResponse(reponseHttpError);
        }
        else if (createTontine.getMois() < 1 ) {

            this.reponseHttpError.setErrorMessageFrench("Veillez entrer un mois valide");

            this.reponseHttpError.setErrorMessageEnglish("Veillez entrer un mois valide");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la tontine");

            this.errorHtppResponse(reponseHttpError);
        }
        else if (createTontine.getMois() > 12) {

            this.reponseHttpError.setErrorMessageFrench("Veillez entrer un mois valide");

            this.reponseHttpError.setErrorMessageEnglish("Veillez entrer un mois valide");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la tontine");

            this.errorHtppResponse(reponseHttpError);
        }
        else if (createTontine.getMois() < date.getMonthValue()) {

            this.reponseHttpError.setErrorMessageFrench("Ce mois est deja passe");

            this.reponseHttpError.setErrorMessageEnglish("Ce mois est deja passe");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la tontine");

            this.errorHtppResponse(reponseHttpError);
        }
        else if (createTontine.getJour() > 31) {

            this.reponseHttpError.setErrorMessageFrench("Veillez entrer un jour valide");

            this.reponseHttpError.setErrorMessageEnglish("Veillez entrer un jour valide");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la tontine");

            this.errorHtppResponse(reponseHttpError);
        }
        else if (createTontine.getJour() < 1 ) {

            this.reponseHttpError.setErrorMessageFrench("Veillez entrer un jour valide");

            this.reponseHttpError.setErrorMessageEnglish("Veillez entrer un jour valide");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la tontine");

            this.errorHtppResponse(reponseHttpError);
        }
        else if (createTontine.getHeureDelais() > 24 ) {

            this.reponseHttpError.setErrorMessageFrench("Veillez entrer une heure valide");

            this.reponseHttpError.setErrorMessageEnglish("Veillez entrer une heure valide");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la tontine");

            this.errorHtppResponse(reponseHttpError);
        }
        else if (createTontine.getFrequenceCotisation() < 1) {

            this.reponseHttpError.setErrorMessageFrench("Veillez entrer une frequence de cotisation superieur a 1");

            this.reponseHttpError.setErrorMessageEnglish("Veillez entrer une frequence de cotisation superieur a 1");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la tontine");

            this.errorHtppResponse(reponseHttpError);
        }
        else if ( createTontine.getAmendeMontant() < 0) {

            this.reponseHttpError.setErrorMessageFrench("Veillez entrer une amende superieur ou egal a 0");

            this.reponseHttpError.setErrorMessageEnglish("Veillez entrer une amende superieur ou egal a 0");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la tontine");

            this.errorHtppResponse(reponseHttpError);
        }
        else if (createTontine.getIdUser().isEmpty() || createTontine.getNomUser().isEmpty() || createTontine.getNumeroUser().isEmpty()
                || createTontine.getNomTontine().isEmpty() || createTontine.getDescription().isEmpty()) {

            log.error("Une valeur est vide::");

            this.reponseHttpError.setErrorMessageFrench("Veillez remplir tous les champs avec des valeurs valides");

            this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la tontine");

            this.errorHtppResponse(reponseHttpError);
        }
        else {
            //replacer le point existant  dans le nom
            String nom  = createTontine.getNomUser().replace('.',' ');
            createTontine.setNomUser(nom);

            //create accessibility user
            LinkedHashMap<String,RoleEnum> accessibilite=defineAccessibiliteTontine(createTontine.getIdUser(),RoleEnum.SUPER_ADMIN);
            LinkedHashMap<String, String> ordreEncaissement = new LinkedHashMap<>();
            LinkedHashMap<String,String> bouffeurStatus  = new LinkedHashMap<>();
            LinkedHashMap<String, List> listCotisations= new LinkedHashMap<>(); //liste contenant  ceux qui ont deja cotise ou pas
            List<ListCotisationData> listCotisationData= new ArrayList<>();//contenant la liste des User ayant deja cotiser ou pas
            List<String> dateDebutTour= new ArrayList<>();
            List<String> dateFinTour= new ArrayList<>();
            int jourDelais = 0;
            LocalDate dateDelais;
            LocalDate localDateEncaissement;

            ordreEncaissement.put(createTontine.getIdUser(),"0");
            bouffeurStatus.put(createTontine.getNomUser(),"FALSE");
            List<Integer> dateEncaissement= new ArrayList<>();
            LinkedHashMap<String,List<OrdreEncaissement>> ordreEncaissementList= new LinkedHashMap<>();
            listCotisationData.add(new ListCotisationData(createTontine.getIdUser(),
                    createTontine.getNomUser(),0, date.getDayOfYear(),"FALSE"));
            dateDebutTour.add(createTontine.getJour()+"/"+createTontine.getMois()+"/"+createTontine.getAnnee());
            listCotisations.put("cotisation",listCotisationData);
            listCotisations.put("dateDebutTour",dateDebutTour);

            //create Date debut
            LocalDate dateDebut = LocalDate.of(createTontine.getAnnee(),createTontine.getMois(),createTontine.getJour());
            jourDelais = dateDebut.getDayOfYear() + createTontine.getFrequenceCotisation(); //delais en fonction du jour de l'annee et non au jour du mois

            if (jourDelais > 365) //si le delais correspond a l'annee suivante
            {
                jourDelais = jourDelais - 365;
                dateDelais=LocalDate.ofYearDay(createTontine.getAnnee()+1,jourDelais);
                localDateEncaissement=LocalDate.ofYearDay(createTontine.getAnnee()+1,jourDelais);
            }
            else {

                dateDelais=LocalDate.ofYearDay(createTontine.getAnnee(),jourDelais);
                localDateEncaissement=LocalDate.ofYearDay(createTontine.getAnnee(),jourDelais);
            }


            int jourTourCourant  = dateDebut.getDayOfYear();
            dateFinTour.add(dateDelais.getDayOfMonth()+"/"+dateDelais.getMonthValue()+"/"+dateDelais.getYear());
            listCotisations.put("dateFinTour",dateFinTour);

            //definir la date encaissement et ordre encaissement
            dateEncaissement.add(jourDelais);
            OrdreEncaissement ordre= new OrdreEncaissement(createTontine.getIdUser(), createTontine.getNomUser(), createTontine.getNumeroUser(),
                    localDateEncaissement,"FALSE");
            ordreEncaissementList.put("ordreEncaissement",new ArrayList<OrdreEncaissement>(
                    Arrays.asList(ordre)));

            //save tontine
            //on ajoute +1 a l'heure delai a cause du fuseau horaire
            EspaceTontine espaceTontine= espaceTontineRepository.save(new EspaceTontine(createTontine.getNomTontine(),
                    createTontine.getDescription(),createTontine.getMontant(),dateDebut,createTontine.getHeureDelais(),
                    accessibilite,ordreEncaissement, "688b09be648963797cdf1c99",
                    createTontine.getAmendeMontant(), createTontine.getFrequenceCotisation(),jourDelais,0,
                    bouffeurStatus, jourTourCourant,listCotisations,dateEncaissement,ordreEncaissementList,
                    createTontine.getNomUser(), ordre.getNumero()
            ));


            log.info("Envoi des donnees aux services User-tontine pour la creation du User");
            //send data to  consumer
            //verifier aussi le user existe deja dans la BD
            template.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,
                    MessagingConfiguration.ROUTING_KEY_CREATEUSERTONTINE, new CreateTontineData(createTontine.getIdUser(),espaceTontine.getIdTontine(), createTontine.getNomUser(),createTontine.getNumeroUser(),createTontine.getIdImageUser(),new UserTontine(),"createUser"));

            infoData.put("status","good");
            infoData.put("idEspaceTontine",espaceTontine.getIdTontine());
        }


        return  infoData;
    }



    @Override
    public LinkedHashMap<String,RoleEnum> defineAccessibiliteTontine(String numero, RoleEnum niveau)
    {
        LinkedHashMap<String, RoleEnum> accessibilite = new LinkedHashMap<>();

        accessibilite.put(numero,niveau);
        return accessibilite;
    }

    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void ajouterMembreTontine(CreateTontineData createTontineData) {

        if (createTontineData.getTag().equals("adminTontine"))
        {
            Optional<EspaceTontine> espaceTontine= espaceTontineRepository.findById(createTontineData.getIdEspaceTontine());
            espaceTontine.get().getMembreTontineLits().add(createTontineData.getUserTontine());
            espaceTontine.get().getBouffeurStatus().put(createTontineData.getUserTontine().getNom(),"FALSE");

            espaceTontineRepository.save(espaceTontine.get());
            log.info("add");

        }
        else {

            Optional<EspaceTontine> espaceTontine= espaceTontineRepository.findById(createTontineData.getIdEspaceTontine());
            espaceTontine.get().getAccessibilite().put(createTontineData.getUserTontine().getIdUser(),RoleEnum.USER);
            espaceTontine.get().getMembreTontineLits().add(createTontineData.getUserTontine());
            espaceTontine.get().getBouffeurStatus().put(createTontineData.getUserTontine().getNom(),"FALSE");
            String size= String.valueOf(espaceTontine.get().getOrdreEncaissement().size());
            //a supprimer
            espaceTontine.get().getOrdreEncaissement().put(createTontineData.getUserTontine().getIdUser(), size);
            //ajout du user a liste de cotisation
            espaceTontine.get().getListCotisations().get("cotisation").add(new ListCotisationData(createTontineData.getUserTontine().getIdUser(),
                            createTontineData.getUserTontine().getNom(),0, LocalDate.now().getDayOfYear(),"FALSE"));
            //definir date encaissement et ordre encaissement
            int jourDate=espaceTontine.get().getDateEncaissement().get(espaceTontine.get().getDateEncaissement().size()-1) +espaceTontine.get().getFrequenceCotisation();

            espaceTontine.get().getDateEncaissement().add(jourDate);
            LocalDate localDate=LocalDate.now();
            if (jourDate > 365) //si le jourDate correspond a l'annee suivante
            {
                jourDate = jourDate - 365;
                int anneeSuivante = localDate.getYear() + 1;

                espaceTontine.get().getOrdreEncaissementList().get("ordreEncaissement").add(
                        new OrdreEncaissement(createTontineData.getIdUser(), createTontineData.getUserTontine().getNom(),createTontineData.getUserTontine().getNumero(),LocalDate.ofYearDay(anneeSuivante,jourDate),"FALSE")
                );
            }
            else {

                espaceTontine.get().getOrdreEncaissementList().get("ordreEncaissement").add(
                        new OrdreEncaissement(createTontineData.getIdUser(), createTontineData.getUserTontine().getNom(),createTontineData.getUserTontine().getNumero(),localDate.withDayOfYear(jourDate),"FALSE")
                );

            }


            log.info("save tontine ....");
            espaceTontineRepository.save(espaceTontine.get());

            //**send notification to all Users
            notificationMessage("ajout user","",createTontineData.getUserTontine().getNom(),
                    espaceTontine.get().getNom(),"",espaceTontine.get(),0);



        }


    }


    //search user in user service
    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public LinkedHashMap<String,String> searchObjetUser(String idEspaceTontine, Data addMember) {

        String status="";
        infoData = new LinkedHashMap<>();
        //final boolean[] isAlreadyMember = {false}; //pour verifier si le membre existe deja
        if (idEspaceTontine == null || addMember.getIdUser()== null || addMember.getNom() == null
                || addMember.getNumero() == null || addMember.getIdUserPrimary() == null)
        {

            log.error("Une valeur est null::");

            this.reponseHttpError.setErrorMessageFrench("Verifier la validite de tous les champs pour creer la tontine");

            this.reponseHttpError.setErrorMessageEnglish("Verifier la validite de tous les champs pour creer la tontine");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la tontine");

            this.errorHtppResponse(reponseHttpError);


        } else if (idEspaceTontine.isEmpty() || addMember.getIdUser().isEmpty() || addMember.getNom().isEmpty()
                || addMember.getNumero().isEmpty() || addMember.getIdUserPrimary().isEmpty()) {

            log.error("Une valeur est vide::");

            this.reponseHttpError.setErrorMessageFrench("Verifier la validite de tous les champs pour creer la tontine");

            this.reponseHttpError.setErrorMessageEnglish("Verifier la validite de tous les champs pour creer la tontine");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la tontine");

            this.errorHtppResponse(reponseHttpError);
        }
        else {
            //retierer le point dans le nom d'un user
            String nom  = addMember.getNom().replace('.',' ');
            addMember.setNom(nom);
            //Optional<EspaceTontine> espaceTontine = espaceTontineRepository.findById(idEspaceTontine);
            Optional<EspaceTontine> espaceTontine = espaceTontineRepository.findByIdTontineAndActived(idEspaceTontine,"TRUE");

            if (espaceTontine.isEmpty())
            {
                log.error("id tontine incorrect::");

                this.reponseHttpError.setErrorMessageFrench("Cette tontine est indisponible");

                this.reponseHttpError.setErrorMessageEnglish("Cette tontine est indisponible");

                this.reponseHttpError.setInfoDev("id tontine incorrect::");

                this.errorHtppResponse(reponseHttpError);
            }
            else {

                //verification de l'existance du User qu'on souhaite ajouter
                if (espaceTontine.get().getAccessibilite().containsKey(addMember.getIdUser()))
                {
                    log.error("cet utilisateur est deja membre dans cette tontine::");

                    this.reponseHttpError.setErrorMessageFrench("cet utilisateur est deja membre dans cette tontine");

                    this.reponseHttpError.setErrorMessageEnglish("cet utilisateur est deja membre dans cette tontine");

                    this.reponseHttpError.setInfoDev("cet utilisateur est deja membre dans cette tontine");

                    this.errorHtppResponse(reponseHttpError);
                }

                if (!espaceTontine.get().getAccessibilite().containsKey(addMember.getIdUserPrimary()))
                {
                    log.error("cet id user primary n'existe pas::");

                    this.reponseHttpError.setErrorMessageFrench("Impossible de modifier la tontine");

                    this.reponseHttpError.setErrorMessageEnglish("Impossible de modifier la tontine");

                    this.reponseHttpError.setInfoDev("cet id user primary n'existe pas");

                    this.errorHtppResponse(reponseHttpError);
                }


                if (verifyRole(espaceTontine.get(),addMember.getIdUserPrimary(),"addUser"))
                {

                    template.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,MessagingConfiguration.ROUTING_KEY_CREATEUSERTONTINE,
                            new CreateTontineData(addMember.getIdUser(),idEspaceTontine, addMember.getNom(), addMember.getNumero(),addMember.getIdUserImage(),new UserTontine(), "serachUser"));
                    status = "good";
                    log.info("user add in Tontine done! .....");

                }else
                {
                    log.error("vous n'avez aucun droit d'ajout::");

                    this.reponseHttpError.setErrorMessageFrench("vous n'avez aucun droit d'ajout");

                    this.reponseHttpError.setErrorMessageEnglish("vous n'avez aucun droit d'ajout");

                    this.reponseHttpError.setInfoDev("vous n'avez aucun droit d'ajout");

                    this.errorHtppResponse(reponseHttpError);

                }

            }

        }


        infoData.put("status", status);

        //verifier si le user a le role pour faire l'action
        return  infoData;
    }

    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public String changeRoleMember(Data data) {
        //verifier si le user existe dans la tontine
        String value = "";



        if (data.getIdEspaceTontine() == null || data.getIdUser()== null  || data.getIdUserPrimary() == null)
        {
            log.error("valeur null::");

            this.reponseHttpError.setErrorMessageFrench("Verifier la validite de tous les champs pour creer la tontine");

            this.reponseHttpError.setErrorMessageEnglish("Verifier la validite de tous les champs pour creer la tontine");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la tontine");

            this.errorHtppResponse(reponseHttpError);


        } else if (data.getIdEspaceTontine().isEmpty() || data.getIdUser().isEmpty() || data.getIdUserPrimary().isEmpty()) {

            log.error("valeur vide::");

            this.reponseHttpError.setErrorMessageFrench("Verifier la validite de tous les champs pour creer la tontine");

            this.reponseHttpError.setErrorMessageEnglish("Verifier la validite de tous les champs pour creer la tontine");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la tontine");

            this.errorHtppResponse(reponseHttpError);
        }
        else {

            //Optional<EspaceTontine> espaceTontine=espaceTontineRepository.findById(data.getIdEspaceTontine());
            Optional<EspaceTontine> espaceTontine = espaceTontineRepository.findByIdTontineAndActived(data.getIdEspaceTontine(),"TRUE");

            if (espaceTontine.isEmpty())
            {
                log.error("id tontine incorrect::");

                this.reponseHttpError.setErrorMessageFrench("Tontine indisponible");

                this.reponseHttpError.setErrorMessageEnglish("Tontine indisponible");

                this.reponseHttpError.setInfoDev("id tontine incorrect");

                this.errorHtppResponse(reponseHttpError);

            }
            else {

                //verification de l'existance du User qu'on souhaite ajouter
                if (!espaceTontine.get().getAccessibilite().containsKey(data.getIdUser()))
                {
                    log.error("cet utilisateur n'est pas membre de la tontine::");

                    this.reponseHttpError.setErrorMessageFrench("cet utilisateur n'est pas membre de la tontine");

                    this.reponseHttpError.setErrorMessageEnglish("cet utilisateur n'est pas membre de la tontine");

                    this.reponseHttpError.setInfoDev("cet utilisateur n'est pas membre de la tontine");

                    this.errorHtppResponse(reponseHttpError);

                }

                if (!espaceTontine.get().getAccessibilite().containsKey(data.getIdUserPrimary()))
                {
                    log.error("id user primary n'existe pas::");

                    this.reponseHttpError.setErrorMessageFrench("Ajout impossible");

                    this.reponseHttpError.setErrorMessageEnglish("Ajout impossible");

                    this.reponseHttpError.setInfoDev("id user primary n'existe pas");

                    this.errorHtppResponse(reponseHttpError);

                }


                if (verifyRole(espaceTontine.get(),data.getIdUserPrimary(),"changeRole"))
                {

                    if ( RoleEnum.ADMIN.toString().equals(data.getNewRole()) )
                    {
                        espaceTontine.get().getAccessibilite().replace(data.getIdUser(), RoleEnum.ADMIN);

                    } else if ( RoleEnum.USER.toString().equals(data.getNewRole()) ) {

                        espaceTontine.get().getAccessibilite().replace(data.getIdUser(), RoleEnum.USER);
                    }else {

                        log.error("Impossible d'ajouter ce droit::");

                        this.reponseHttpError.setErrorMessageFrench("Impossible d'ajouter ce droit");

                        this.reponseHttpError.setErrorMessageEnglish("Impossible d'ajouter ce droit");

                        this.reponseHttpError.setInfoDev("Impossible d'ajouter ce droit");

                        this.errorHtppResponse(reponseHttpError);
                    }

                    espaceTontineRepository.save(espaceTontine.get());
                    value= "good";

                    //**send notification
                    AtomicReference<String> nomUserSecond= new AtomicReference<>("");

                    espaceTontine.get().getMembreTontineLits().forEach(
                            p->{
                                if (p.getIdUser().equals(data.getIdUser()))
                                {
                                    nomUserSecond.set(p.getNom());
                                }
                            }
                    );
                    log.info("change role User  done! ....");

                    notificationMessage("change role","",nomUserSecond.get(),espaceTontine.get().getNom(),
                            data.getNewRole(),espaceTontine.get(),0);
                }
                else
                {
                    log.error("Vous n'avez pas le droit de nommination::");

                    this.reponseHttpError.setErrorMessageFrench("Vous n'avez pas le droit de nommination");

                    this.reponseHttpError.setErrorMessageEnglish("Vous n'avez pas le droit de nommination");

                    this.reponseHttpError.setInfoDev("Vous n'avez pas le droit de nommination");

                    this.errorHtppResponse(reponseHttpError);

                }
            }
        }

        return  value;
    }

    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public Map<String, String> deleteMemberTontine(List<String> listId) {

        String idTontine= listId.get(0);
        String idUserPrimary= listId.get(1);
        String idUser= listId.get(3);

        AtomicInteger i = new AtomicInteger();
        Map<String,String> idMemeberTontine= new HashMap<>();
        UserTontine userTontine= new UserTontine();
        //regarder le role du user
        String value = "";
        Optional<EspaceTontine> espaceTontine=espaceTontineRepository.findById(idTontine);

        //verifier si la tontine existe
        if (espaceTontine.isEmpty())
        {
            idMemeberTontine.put("error", "Aucun droit de suppression");
           // throw new NotFindIdOrAnotherException("{\"errorMessage\" : \"Veillez entrer une tontine valide\" }");

        } else if (!espaceTontine.get().getAccessibilite().containsKey(idUser)) {
            idMemeberTontine.put("error", "Aucun droit de suppression");

            // throw new NotFindIdOrAnotherException("{\"errorMessage\" : \"cet utilisateur n'est pas membre de la tontine\" }");

        }
        else if (!espaceTontine.get().getAccessibilite().containsKey(idUserPrimary)) {
            idMemeberTontine.put("error", "Aucun droit de suppression");

            //  throw new NotFindIdOrAnotherException("{\"errorMessage\" : \"id user primary n'existe pas\" }");
        }
        else
        {

            if (verifyRole(espaceTontine.get(),idUserPrimary,"deleteMember"))
            {
                //verifier si le user qu'on veut supprimer est un super admin
                String roleIdUser =espaceTontine.get().getAccessibilite().get(idUser).toString();

                if (roleIdUser.equals("SUPER_ADMIN"))//si le user est un super admin
                {
                    idMemeberTontine.put("error", "Aucun droit de suppression");
                    //throw new ProblemAuthorizedException("{\"errorMessage\" : \"Vous n'avez pas le droit de nommination\" }");
                }
                else
                {

                    for (int k=0; k<espaceTontine.get().getMembreTontineLits().size(); k++)
                    {
                        if (espaceTontine.get().getMembreTontineLits().get(k).getIdUser().equals(idUser))
                        {
                            userTontine = espaceTontine.get().getMembreTontineLits().get(k);//le user qu'on souhaite supprime

                            espaceTontine.get().getMembreTontineLits().remove(k);
                            break;
                        }
                    }

                    espaceTontine.get().getAccessibilite().remove(idUser);

                    // supprimer le user dans la liste des cotisation
                   // List<ListCotisationData>  cotisationData=espaceTontine.get().getListCotisations().get("cotisation");
                    List<ListCotisationData> cotisationData = convertJsonToList( espaceTontine.get().getListCotisations().get("cotisation"));//contenant la liste des User ayant deja cotiser ou pas

                    AtomicInteger n= new AtomicInteger();
                    i.set(0);
                    n.set(0);

                    log.info("List cotisation data: 1:"+cotisationData);

                    for (int k=0; k<cotisationData.size(); k++)
                    {
                        if (cotisationData.get(k).getIdUser().equals(idUser))
                        {
                            log.info("+++"+i.get());
                            n.set(i.get());

                            break;
                        }
                        i.getAndIncrement();
                    }

                    espaceTontine.get().getListCotisations().get("cotisation").remove(n.get());

                    int size= espaceTontine.get().getDateEncaissement().size()-1;
                    if (size==0)
                    {
                        size=0;
                    }
                    log.info("size: "+size);
                    espaceTontine.get().getDateEncaissement().remove(size);

                    //supprimer le user das la liste ordre encaissement
                    List<OrdreEncaissement> ordreEncaissementList= espaceTontine.get().getOrdreEncaissementList().get("ordreEncaissement");
                    log.info("ordre encaissement list: "+ordreEncaissementList);

                    //remettre les valeurs des index a zero
                    i.set(0);
                    log.info("i egal "+i.get());
                    n.set(0);

                    for (int k=0; k < ordreEncaissementList.size(); k++)
                    {
                        if (ordreEncaissementList.get(k).getIdUser().equals(idUser))
                        {
                            log.info("+++"+i.get());
                            n.set(i.get());

                            break;
                        }
                        i.getAndIncrement();
                    }

                    espaceTontine.get().getOrdreEncaissementList().get("ordreEncaissement").remove(n.get());

                    //update
                    espaceTontineRepository.save(espaceTontine.get());
                    idMemeberTontine.put("status","good");


                    //*send notification **
                    notificationMessage("delete member","",userTontine.getNom(),espaceTontine.get().getNom(),"",
                            espaceTontine.get(),0);

                }

            }
            else {

                idMemeberTontine.put("error", "Aucun droit de suppression");
                //throw new ProblemAuthorizedException("{\"errorMessage\" : \"Vous n'avez pas le droit de nommination\" }");
            }

        }

        return idMemeberTontine;
    }

    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public Map<String,String> deleteTontine(List<String> listId) {

        String idTontine= listId.get(0);
        String idUserPrimary= listId.get(1);
        Map<String,String> idMemeberTontine= new HashMap<>();
        //regarder le role du user
        Optional<EspaceTontine> espaceTontine=espaceTontineRepository.findById(idTontine);

        //verifier si la tontine existe
        if (espaceTontine.isEmpty())
        {
            idMemeberTontine.put("error", "Entrez des id valides");
            //enlever l'exception pour eviter que Rabbit souleve une exception du cote publisher et consumer
           // throw new NotFindIdOrAnotherException("{\"errorMessage\" : \"Entrez des id valides\" }");
        }
        else {

            if (!espaceTontine.get().getAccessibilite().containsKey(idUserPrimary))
            {
                idMemeberTontine.put("error", "Entrez des id valides");

               // throw new NotFindIdOrAnotherException("{\"errorMessage\" : \"Entrez des id valides\" }");
                //idMemeberTontine.put("0","error");
            }
            else  {

                if (verifyRole(espaceTontine.get(),idUserPrimary,"deleteTontine"))
                {
                    espaceTontine.get().getMembreTontineLits().forEach(
                            p->{
                                idMemeberTontine.put(p.getNom(),p.getIdUser());
                            }
                    );
                   // espaceTontineRepository.delete(espaceTontine.get());
                    //desactivaton de la tontine
                    espaceTontine.get().setActived("FALSE");
                    espaceTontineRepository.save(espaceTontine.get());

                    //**send notification **
                    notificationMessage("delete tontine","","",espaceTontine.get().getNom(),"",
                            espaceTontine.get(),0);

                }
                else {

                    idMemeberTontine.put("error", "Entrez des id valides");
                   // throw new ProblemAuthorizedException("{\"errorMessage\" : \"Aucun droit de suppression\" }");
                }
            }

        }

        return  idMemeberTontine;
    }

    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void addDepotTontine(DepotSend depot)
    {
        Optional<EspaceTontine> espaceTontine= espaceTontineRepository.findById(depot.getEspaceTontineDepotId());
        UpdateSoldeData updateSoldeData = new UpdateSoldeData(); //utiliser pour mettre a jour les soldes utilisateurs

        String nomUser= "";
        //recuperation du nom du user pour former plus tard la notification
        for (int i=0; i<espaceTontine.get().getMembreTontineLits().size();i++)
        {
            if (depot.getUserTontineId().equals(espaceTontine.get().getMembreTontineLits().get(i).getIdUser()))
            {
                nomUser= espaceTontine.get().getMembreTontineLits().get(i).getNom();
            }
        }

        if (depot.getStatusTour().equals("tourPasse"))//si la cotisation est pour le compte du tour passe
        {
            //transferer l'argent au beneficiaire du tour passe
            //MISE a jour du solde de l'utilisateur qui doit encaisser l'argent
            updateSoldeData  = new UpdateSoldeData(depot.getEspaceTontineDepotId(), depot.getMontant(),
                    espaceTontine.get().getIdBeneficiairePasse() ,depot.getUserTontineId(),depot.getResteMontant(),"updateSolde","tourPasse");

            log.info("send data for user encaissement..... :"+updateSoldeData);

            template.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,
                    MessagingConfiguration.ROUTING_KEY_SOLDE_USER, updateSoldeData );

            //notiication
            notificationMessage("tourPasse","",nomUser,espaceTontine.get().getNom(),"",
                    espaceTontine.get(),depot.getMontant());


        }
        else {

            double montantFinalTontine= espaceTontine.get().getMontant() + espaceTontine.get().getMontant()*espaceTontine.get().getFraisTontine()/100 ; //montant de la tontine + frais
            double amountToAdd=0; //montant qui sera ajoute au solde de la tontine
            LocalDate date= LocalDate.of(depot.getYear(), depot.getMonth(),depot.getDay());

            Depot d = new Depot(depot.getId(),depot.getMontant(),depot.getNumeroExp(),date,
                    depot.getEspaceTontineDepotId(), depot.getUserTontineId());

            //ajouter le depot effectuer tontine
            espaceTontine.get().getDepotListTontine().add(d);

            List<ListCotisationData> gsonListCotisation = convertJsonToList( espaceTontine.get().getListCotisations().get("cotisation"));//contenant la liste des User ayant deja cotiser ou pas
            double somme = 0;
            log.info("Avant la modification: "+gsonListCotisation);

            //Modification de la liste de transaction , du solde tontine et envoi du reste d'argent au user qui a cotise
            for (int i=0; i<gsonListCotisation.size();i++)
            {

                if (gsonListCotisation.get(i).getIdUser().equals(depot.getUserTontineId()))
                {
                    double ancineCotisationUser = gsonListCotisation.get(i).getMontant();
                    somme = depot.getMontant() + ancineCotisationUser;

                    if (somme < montantFinalTontine)//dans le cas ou le depot est une avance d'argent
                    {

                        gsonListCotisation.get(i).setDate(date.getDayOfYear());
                        gsonListCotisation.get(i).setStatut("PENDING");
                        gsonListCotisation.get(i).setMontant(somme);
                        amountToAdd = depot.getMontant();


                    } else if (somme > montantFinalTontine) {

                        double relica= somme - montantFinalTontine;

                        gsonListCotisation.get(i).setDate(date.getDayOfYear());
                        gsonListCotisation.get(i).setStatut("TRUE");
                        gsonListCotisation.get(i).setMontant(montantFinalTontine);

                        amountToAdd = montantFinalTontine - ancineCotisationUser;

                        //on envoi son relica au service user afin de l'ajouter a son solde
                        //  ****on a besion juste de l'idTontine, le relica du user, l'id user  ****************** //
                        updateSoldeData  = new UpdateSoldeData(depot.getEspaceTontineDepotId(), relica,
                                ""  ,depot.getUserTontineId(),0,"sendRelica","tourActuel");

                        log.info("send data..... :"+updateSoldeData);

                        template.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,
                                MessagingConfiguration.ROUTING_KEY_SOLDE_USER, updateSoldeData );

                    } else { //dans le cas ou le depot est la somme totale

                        gsonListCotisation.get(i).setDate(date.getDayOfYear());
                        gsonListCotisation.get(i).setMontant(somme);
                        gsonListCotisation.get(i).setStatut("TRUE");

                        amountToAdd = depot.getMontant();

                    }

                    break; //fermeture de la boucle
                }
            }

            espaceTontine.get().getListCotisations().replace("cotisation",gsonListCotisation);

            //mettre a jour le solde courant de la tontine
            double soldeTontine = espaceTontine.get().getSoldeCourant();
            espaceTontine.get().setSoldeCourant(soldeTontine + amountToAdd);

            ////

            //MISE a jour du solde de l'utilisateur qui doit encaisser l'argent
            updateSoldeData  = new UpdateSoldeData(depot.getEspaceTontineDepotId(), amountToAdd,
                    depot.getIdUserEncaissement() ,depot.getUserTontineId(),depot.getResteMontant(),"updateSolde","tourActuel");


            log.info("send data for user encaissement..... :"+updateSoldeData);

            template.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,
                    MessagingConfiguration.ROUTING_KEY_SOLDE_USER, updateSoldeData );


            espaceTontineRepository.save(espaceTontine.get());

            //**send notification
            //personnaliser la notif en fonction des cas
            if (espaceTontine.get().getMontant() > somme)//cas d'une avance
            {
                double avance =  somme;
                notificationMessage("depotAvance","",nomUser,espaceTontine.get().getNom(),"",
                        espaceTontine.get(),avance);
            }
            else {
                notificationMessage("depot","",nomUser,espaceTontine.get().getNom(),"",
                        espaceTontine.get(), somme);
            }



        }

    }


    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public Optional<EspaceTontine> getEspaceTontineByid(String id) {

        return espaceTontineRepository.findById(id);
    }


    @Override
    public boolean verifyRole(EspaceTontine espaceTontine, String idUserPrimary,String tag) {

        boolean value = true;
        String roleUser = "";

        roleUser  = espaceTontine.getAccessibilite().get(idUserPrimary).toString();

            if (tag.equals("addUser"))
            {
                if (roleUser.equals("ADMIN") || roleUser.equals("SUPER_ADMIN"))
                {
                    value= true;
                }
                else {
                    value = false;
                }
            } else if (tag.equals("changeRole")) {

                if (roleUser.equals("ADMIN") || roleUser.equals("SUPER_ADMIN"))
                {
                    value = true;
                }
                else {
                    value = false;
                }

            } else if (tag.equals("deleteMember")) {

                if (roleUser.equals("ADMIN") || roleUser.equals("SUPER_ADMIN"))
                {
                    value = true;
                }
                else {
                    value = false;
                }
            } else if (tag.equals("deleteTontine")) {

                // a revoir
                if (roleUser.equals("ADMIN") || roleUser.equals("SUPER_ADMIN"))
                {
                    value = true;
                }
                else {
                    value = false;
                }
                log.info("roleUser: "+roleUser);
            }
            else if (tag.equals("classementTontine")) {

                if (roleUser.equals("ADMIN") || roleUser.equals("SUPER_ADMIN"))
                {
                    value = true;
                }
                else {
                    value = false;
                }
            }
            else if (tag.equals("updateTontine")) {

                if (roleUser.equals("ADMIN") || roleUser.equals("SUPER_ADMIN"))
                {
                    value = true;
                }
                else {
                    value = false;
                }
            }
        return value;
    }


    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public String findUserRole(String idTontine, String idUserPrimary) {
        EspaceTontine espaceTontine= espaceTontineRepository.findByIdTontine(idTontine);

        return espaceTontine.getAccessibilite().get(idUserPrimary).toString();
    }

    @Override
    public boolean verifyUser(String idUser) {

        boolean value =false;
        String idUserReceive= (String) template.convertSendAndReceive(MessagingConfiguration.TOPICEXCHANGE,
                MessagingConfiguration.ROUTING_KEY_USERVERIFY, idUser);

        if (idUser.equals(idUserReceive))
        {
            value= true;
        }
        return  value;
    }


    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public String getMontantTontine(String idTontine) {

        Optional<EspaceTontine> espaceTontine= espaceTontineRepository.findById(idTontine);
        Map<String,String> dataTontine= new HashMap<>();
        String value = "";
        String montant = "";
        //revoir cette partie
        if (espaceTontine.isEmpty())
        {
            dataTontine.put("error","toninre n'existe pas");
        }
        else {

            //supprimer certains elements

             montant = String.valueOf(espaceTontine.get().getMontant() + espaceTontine.get().getMontant()*espaceTontine.get().getFraisTontine()/100.0);
             dataTontine.put("montant",montant);

            //envoyer numero bouffeur
            dataTontine.put("numeroEncaissement", String.valueOf(espaceTontine.get().getNumeroEncaissement()));
            //envoyer la taille OdreEncaissement
            //dataTontine.put("nombreUser", String.valueOf(espaceTontine.get().getOrdreEncaissement().size()-1));
            dataTontine.put("nombreUser", String.valueOf(espaceTontine.get().getOrdreEncaissement().size()));

            //envoyer id bouffeur
            espaceTontine.get().getOrdreEncaissementList().get("ordreEncaissement").forEach(
                    v->{
                        if (v.getNumero().equals(espaceTontine.get().getNumeroBeneficiaire()))
                        {
                            dataTontine.put("idUserEncaissement",v.getIdUser());
                        }
                    }
            );

        }

        return dataTontine.toString();
    }

    // a supprimer
    //methode pour mettre a jour une tontine apres avoir fait une cotisation
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public String updateTontineByDepot(String dataTontine) {

        Map<String, String> dataTontineActual = changeStringToMap(dataTontine);

        //get espaceTontine
        Optional<EspaceTontine> espaceTontine= espaceTontineRepository.findById(dataTontineActual.get("idTontine"));
        //set data espacetontine
        espaceTontine.get().setJourDelais(Integer.parseInt(dataTontineActual.get("jourDelais")));
        espaceTontine.get().setJourTourPrecedent(espaceTontine.get().getJourTourCourant());
        espaceTontine.get().setJourTourCourant(Integer.parseInt(dataTontineActual.get("newjourTourCourant")));
        espaceTontine.get().setNumeroEncaissement(Integer.parseInt(dataTontineActual.get("numeroEncaissement")));
        espaceTontine.get().getStatusTourReunion().replace(Integer.parseInt(dataTontineActual.get("numeroAncienTour")),"END");
        espaceTontine.get().getStatusTourReunion().put(Integer.parseInt(dataTontineActual.get("numeroNouveauTour")),"STARTING");
        //search and return idUserEncaissement
        espaceTontine.get().getOrdreEncaissement().forEach(
                (k,v)->{
                    if (v.equals(String.valueOf(espaceTontine.get().getNumeroEncaissement())))
                    {
                       dataTontineActual.put("newIdUserEncaissement",k);
                    }
                }
        );
        espaceTontine.get().getBouffeurStatus().replace(dataTontineActual.get(dataTontineActual.get("idUserEncaissementAncien")),
                "TRUE");
                espaceTontine.get().getBouffeurStatus().replace(dataTontineActual.get(dataTontineActual.get("newIdUserEncaissement")),
                "PENDING");
        LocalDate date= LocalDate.now();
        LocalDate dateDelais= LocalDate.ofYearDay(date.getYear(), espaceTontine.get().getJourDelais());
        LocalDate dateDebut= LocalDate.ofYearDay(date.getYear(), espaceTontine.get().getJourDelais() - espaceTontine.get().getFrequenceCotisation());
        List<String> dateDebutTour= new ArrayList<>();
        List<String> dateFinTour= new ArrayList<>();

        List<ListCotisationData> listCotisationData= espaceTontine.get().getListCotisations().get("cotisation");//contenant la liste des User ayant deja cotiser ou pas
        dateDebutTour.add(dateDebut.getDayOfMonth()+"/"+dateDebut.getMonthValue()+"/"+dateDebut.getYear());
        dateFinTour.add(dateDelais.getDayOfMonth()+"/"+dateDelais.getMonthValue()+"/"+dateDelais.getYear());

        log.info("listCotisationData: "+listCotisationData);
        listCotisationData.forEach(
                p->{
                    ListCotisationData cotisationData= p;
                    log.info("cotisation data: "+cotisationData);

                        espaceTontine.get().getListCotisations().get("cotisation").remove(p);
                        cotisationData.setDate(date.getDayOfYear());
                        cotisationData.setMontant(0);
                        espaceTontine.get().getListCotisations().get("cotisation").add(cotisationData);

                }
        );
        espaceTontine.get().getListCotisations().replace("dateDebutTour",dateDebutTour);
        espaceTontine.get().getListCotisations().replace("dateFinTour",dateFinTour);


        //enregistrer les modification
        espaceTontineRepository.save(espaceTontine.get());

        return dataTontineActual.get("newIdUserEncaissement");
    }

    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public Map<String, List> dataHomeApp(HashMap<String, List> tontinesId) {

        Map<String, List> dataTontines= new HashMap<>();
        List<CotisationProchaine> cotisationProchaines= new ArrayList<>();
        List<ActionProchaine> actionProchaines= new ArrayList<>();
        List<GrilleTarifaire> grilleTarifaires=new ArrayList<>();

        List<GrilleTarifaire> grilleTarifairesWallet=new ArrayList<>();


        //creation de la grille tarifaire

        if ( !tontinesId.isEmpty() && !tontinesId.get("tontine").isEmpty()) //verification de l'existance des donnees
        {
            List<EspaceTontine> espaceTontinesList= new ArrayList<>();//contient les listes des tontines via les id

            LocalDateTime date = LocalDateTime.now();

            Map<String,String> tontines= changeStringToMap(tontinesId.get("tontine").toString());//conversion de la liste recu en map pour obtenir les id des Tontines

            //on retrouve les tontines
            tontines.forEach(
                    (k,v)->{
                        Optional<EspaceTontine> espaceTontine=espaceTontineRepository.findById(v.replace("]",""));
                       // Optional<EspaceTontine> espaceTontine = espaceTontineRepository.findByIdTontineAndActived(v.replace("]",""),"TRUE");

                        if (!espaceTontine.isEmpty())
                        {
                            espaceTontinesList.add(espaceTontine.get());
                        }
                        else {

                            this.reponseHttpError.setErrorMessageFrench("Vous n'avez aucune tontine cree");

                            this.reponseHttpError.setErrorMessageEnglish("Vous n'avez aucune tontine cree");

                            this.reponseHttpError.setInfoDev("Veillez entrer des id valides");

                            this.errorHtppResponse(reponseHttpError);


                        }
                    }
            );

            //on forme la liste de la cotisation a venir
            espaceTontinesList.forEach(
                    p->{
                        //frais  tontine
                        double frais = p.getMontant()*p.getFraisTontine()/100;

                        LocalDate dateDelais=LocalDate.ofYearDay(date.getYear(),p.getJourDelais());
                        int annee = dateDelais.getYear();
                        //verifier si la cotisation prochaine est pour l'annee suivante ou en cours
                        if (p.getJourDelais() < date.getDayOfYear()) {
                            annee = annee+1;
                        }


                        cotisationProchaines.add(new CotisationProchaine(p.getNom(),p.getMontant() + frais
                                ,p.getHeureDelais()-1, dateDelais.getDayOfMonth(), dateDelais.getMonth().toString(),annee, p.getIdTontine() ));

                        int jourRestant  = p.getJourDelais()-date.getDayOfYear();
                        //int jourVirtuel = p.getFrequenceCotisation() + date.getDayOfYear();//pour verifier l'annee en cours
                        //*****verifier si le jour restant est negatif
                      /*  if (jourVirtuel >= 365) // a revoir...../*******
                        {
                            actionProchaines.add(new ActionProchaine(p.getNom(),p.getImage(),p.getMontant() * p.getAccessibilite().size() + frais*p.getAccessibilite().size() ,p.getFrequenceCotisation(),
                                    p.getHeureDelais()-date.getHour(),p.getNomBeneficiaireCourant(), p.getIdTontine()));
                        }*/
                        if (p.getJourDelais() < date.getDayOfYear()) // a revoir...../*******
                        {
                            int nbreJour = 365 - date.getDayOfYear() +p.getJourDelais();

                            actionProchaines.add(new ActionProchaine(p.getNom(),p.getImage(),p.getMontant() * p.getAccessibilite().size() + frais*p.getAccessibilite().size() ,nbreJour,
                                    p.getHeureDelais()-date.getHour(),
                                    p.getNomBeneficiaireCourant(), p.getIdTontine(), urlImageTontine +p.getImage()));
                        }
                        else if (jourRestant >= 0)
                        {
                            actionProchaines.add(new ActionProchaine(p.getNom(),p.getImage(),p.getMontant() * p.getAccessibilite().size() + frais*p.getAccessibilite().size() ,jourRestant,
                                    p.getHeureDelais()-date.getHour(),
                                    p.getNomBeneficiaireCourant(), p.getIdTontine(), urlImageTontine +p.getImage()));
                        }
                        else
                        {

                            //changer de maniere statique le jour restant exact a envoye au User
                            int delaisStatic  =  p.getJourDelais() + p.getFrequenceCotisation();
                            jourRestant  = delaisStatic - date.getDayOfYear();
                            actionProchaines.add(new ActionProchaine(p.getNom(),p.getImage(),p.getMontant() * p.getAccessibilite().size() + frais*p.getAccessibilite().size() ,jourRestant,
                                    p.getHeureDelais()-date.getHour(),
                                    p.getNomBeneficiaireCourant(),p.getIdTontine(), urlImageTontine +p.getImage()));

                            //utiliser rabbit poutr mettre a jour les donnes dans le service batch
                            template.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,
                                    MessagingConfiguration.ROUTING_KEY_REFRESH_BATCH,p.getIdTontine());


                        }



                    }
            );
        }
        else {

            this.reponseHttpError.setErrorMessageFrench("Vous n'avez aucune tontine cree");

            this.reponseHttpError.setErrorMessageEnglish("Vous n'avez aucune tontine cree");

            this.reponseHttpError.setInfoDev("Remplissez les donnees necessaires");

            this.errorHtppResponse(reponseHttpError);

        }

        //grille tariffaire
        grilleTarifaires.add(new GrilleTarifaire(50,2000,50,0));
        grilleTarifaires.add(new GrilleTarifaire(2001,5000,100,0));
        grilleTarifaires.add(new GrilleTarifaire(5001,10000,0,1.5));
        grilleTarifaires.add(new GrilleTarifaire(10001,0,0,1.5));

        //grille tariffaire
        grilleTarifairesWallet.add(new GrilleTarifaire(50,2000,0,0));
        grilleTarifairesWallet.add(new GrilleTarifaire(2001,5000,0,0));
        grilleTarifairesWallet.add(new GrilleTarifaire(5001,10000,0,0));
        grilleTarifairesWallet.add(new GrilleTarifaire(10001,0,0,0));

        //ajout des donnees finaux
        dataTontines.put("cotisation",cotisationProchaines);
        dataTontines.put("action",actionProchaines);
        dataTontines.put("grilleTarifaire",grilleTarifaires);
        dataTontines.put("grilleTarifaireWallet",grilleTarifairesWallet);

        log.info("cotisation::"+dataTontines);

        return dataTontines;
    }

    @Transactional
    @Override
    public Map<String, List> dataListCotisation(String idTontine,String idUserPrimary) {

        Map<String,List> listCotisations = new HashMap<>();

        //Optional<EspaceTontine> espaceTontine= espaceTontineRepository.findById(idTontine);
        Optional<EspaceTontine> espaceTontine = espaceTontineRepository.findByIdTontineAndActived(idTontine,"TRUE");

        if (espaceTontine.isEmpty() || !espaceTontine.get().getAccessibilite().containsKey(idUserPrimary))
        {

            this.reponseHttpError.setErrorMessageFrench("Cette tontine n'existe pas");

            this.reponseHttpError.setErrorMessageEnglish("Cette tontine n'existe pas");

            this.reponseHttpError.setInfoDev("Entrez les id  valides");

            this.errorHtppResponse(reponseHttpError);

        }
        else {

            List<ListCotisationData> gsonListCotisation = convertJsonToList( espaceTontine.get().getListCotisations().get("cotisation"));

            List<ListCotisationDataSend> listCotisationDataSends= new ArrayList<>();

            gsonListCotisation.forEach(
                    p->{
                        listCotisationDataSends.add(
                                new ListCotisationDataSend(p.getIdUser(),p.getNomUser(),
                                        p.getMontant(),LocalDate.ofYearDay(LocalDate.now().getYear(), p.getDate()),p.getStatut())
                        );
                    }
            );

            listCotisations= espaceTontine.get().getListCotisations();

            listCotisations.replace("cotisation",listCotisationDataSends);
            //ajouter dans la liste le role du User et le montant qu'il doit cotiser
            listCotisations.put("role",new ArrayList<String>(
                    Arrays.asList(espaceTontine.get().getAccessibilite().get(idUserPrimary).toString())));
            //montant a cotiser
            LocalDate localDate=LocalDate.now();
            //a revoir
            double frais=espaceTontine.get().getMontant()*espaceTontine.get().getFraisTontine()/100;

            String montant=String.valueOf(espaceTontine.get().getMontant() + frais);

            listCotisations.put("montantFinalACotise",new ArrayList<String>(
                    Arrays.asList(String.valueOf(montant))));
            double truncatedSoldeCourantT = Math.floor(espaceTontine.get().getSoldeCourant()*100)/100; //tracature du montant a 2 chiffre apres la virgue

            listCotisations.put("soldeCourantTontine",new ArrayList<String>(
                    Arrays.asList(String.valueOf(truncatedSoldeCourantT))));

            //marquer le user s'il n'a pas cotise pour le tour passe
            AtomicReference<String> isPresent = new AtomicReference<>("FALSE");

            if (espaceTontine.get().getIdusersTourPasse()== null)
                espaceTontine.get().setIdusersTourPasse(new ArrayList<>());

            if (!espaceTontine.get().getIdusersTourPasse().isEmpty())
            {
                espaceTontine.get().getIdusersTourPasse().forEach(
                        p->
                        {
                            if (p.equals(idUserPrimary))
                            {
                                isPresent.set("TRUE");
                            }
                        }
                );
            }



            if (isPresent.get().equals("TRUE"))//s'il n'a pas cotise
            {
                listCotisations.put("tourPasse",new ArrayList<String>(
                        Arrays.asList("FALSE"))
                );

            }
            else {
                listCotisations.put("tourPasse",new ArrayList<String>(
                        Arrays.asList("TRUE"))
                );

            }
        }

        return listCotisations;
    }

    //retourne les donnees de l'interface infos sur la tontine
    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public LinkedHashMap<String, List> infosTontine(String idTontine) {

       // Optional<EspaceTontine> espaceTontine= espaceTontineRepository.findById(idTontine);
        Optional<EspaceTontine> espaceTontine = espaceTontineRepository.findByIdTontineAndActived(idTontine,"TRUE");

        LinkedHashMap<String,List> infosTontines= new LinkedHashMap<>();

        if (espaceTontine.isEmpty())
        {
            this.reponseHttpError.setErrorMessageFrench("Cette tontine n'existe pas");

            this.reponseHttpError.setErrorMessageEnglish("Cette tontine n'existe pas");

            this.reponseHttpError.setInfoDev("Veillez entrer un id valide");

            this.errorHtppResponse(reponseHttpError);


        }
        else {

            List<ParamTontine> paramTontines= new ArrayList<>();
            double frais = espaceTontine.get().getMontant()* espaceTontine.get().getFraisTontine()/100;
            //on fait -1 dans l'heure delai pour donner l'heure d'origine entree par le user
            paramTontines.add(new ParamTontine(espaceTontine.get().getIdTontine(),espaceTontine.get().getImage(),espaceTontine.get().getNom(),
                    espaceTontine.get().getMembreTontineLits().size(),espaceTontine.get().getMontant()+frais,
                    espaceTontine.get().getDescription(),espaceTontine.get().getFrequenceCotisation(),
                    espaceTontine.get().getHeureDelais(),espaceTontine.get().getAmendeMontant(),espaceTontine.get().getDateDebut()));
            infosTontines.put("paramTontine",paramTontines);

            List<MemberTontineData> memberTontineDataList= new ArrayList<>();

            espaceTontine.get().getMembreTontineLits().forEach(
                    p->{
                        memberTontineDataList.add(new MemberTontineData(p.getIdUser(),
                                p.getNom(),p.getNumero(),
                                espaceTontine.get().getAccessibilite().get(p.getIdUser()).toString(),
                                urlImageUser+p.getIdUser()));
                    }  );

            infosTontines.put("memberTontine", memberTontineDataList);
        }

        return infosTontines;
    }



    @Override
    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void activedTontine(String idTontine) {
        Optional<EspaceTontine> espaceTontine= espaceTontineRepository.findById(idTontine);
        espaceTontine.get().setActived("TRUE");
        espaceTontineRepository.save(espaceTontine.get());

    }

    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))    public Map<String, String> updateInfosTontine(ParamTontine paramTontine, String idTontine) {
        //Optional<EspaceTontine> espaceTontine= espaceTontineRepository.findById(idTontine);
        Optional<EspaceTontine> espaceTontine = espaceTontineRepository.findByIdTontineAndActived(idTontine,"TRUE");

        Map<String,String> value= new HashMap<>();
        AtomicReference<Boolean> verify = new AtomicReference<>(false);
        LocalDate dateJour = LocalDate.now();
        log.info("Prarametre: "+paramTontine);


        try{

            if (espaceTontine.isEmpty())
            {
                this.reponseHttpError.setErrorMessageFrench("Cette tontine n'existe pas");

                this.reponseHttpError.setErrorMessageEnglish("Cette tontine n'existe pas");

                this.reponseHttpError.setInfoDev("Veillez entrer un id valide");

                this.errorHtppResponse(reponseHttpError);
            }
            else if ( paramTontine.getNomTontine() == null || paramTontine.getIdUserPrimary() == null  ||
                    paramTontine.getDescripion() == null || paramTontine.getDateDebut() == null) {
                log.error("Valeur null");

                this.reponseHttpError.setErrorMessageFrench("Verifiez la validite de tous les champs");

                this.reponseHttpError.setErrorMessageEnglish("Verifiez la validite de tous les champs");

                this.reponseHttpError.setInfoDev("Verifiez la validite de tous les champs");

                this.errorHtppResponse(reponseHttpError);
            }
            else if (paramTontine.getMontantTontine() < 50) {

                this.reponseHttpError.setErrorMessageFrench("Entrez un montant superieur a 50Fc");

                this.reponseHttpError.setErrorMessageEnglish("Entrez un montant superieur a 50Fc");

                this.reponseHttpError.setInfoDev("Entrez un montant superieur a 50Fc");

                this.errorHtppResponse(reponseHttpError);
            }else if (paramTontine.getFrequenceCotisation() < 1) {

                this.reponseHttpError.setErrorMessageFrench("Entrez une frequence de cotisation superieur a 1");

                this.reponseHttpError.setErrorMessageEnglish("Entrez une frequence de cotisation superieur a 1");

                this.reponseHttpError.setInfoDev("Entrez une frequence de cotisation superieur a 1");

                this.errorHtppResponse(reponseHttpError);
            }
            else if (paramTontine.getMontantAmende() < 0) {

                this.reponseHttpError.setErrorMessageFrench("Entrez une amende superieur ou egal a 0");

                this.reponseHttpError.setErrorMessageEnglish("Entrez une amende superieur ou egal a 0");

                this.reponseHttpError.setInfoDev("Entrez une amende superieur ou egal a 0");

                this.errorHtppResponse(reponseHttpError);
            }
            else if (paramTontine.getHeureDelais() < 1) {

                this.reponseHttpError.setErrorMessageFrench("Entrez une heure superieur ou egal a 1");

                this.reponseHttpError.setErrorMessageEnglish("Entrez une heure superieur ou egal a 1");

                this.reponseHttpError.setInfoDev("Entrez une amende superieur ou egal a 0");

                this.errorHtppResponse(reponseHttpError);
            }
            else if ( paramTontine.getHeureDelais() > 24) {

                this.reponseHttpError.setErrorMessageFrench("Entrez une heure superieur ou egal a 24");

                this.reponseHttpError.setErrorMessageEnglish("Entrez une heure superieur ou egal a 24");

                this.reponseHttpError.setInfoDev("Entrez une amende superieur ou egal a 0");

                this.errorHtppResponse(reponseHttpError);
            }else if ( paramTontine.getDateDebut().getYear() < dateJour.getYear() || paramTontine.getDateDebut().getDayOfYear() > dateJour.getYear()  ) {

                this.reponseHttpError.setErrorMessageFrench("Entrez la date en cours");

                this.reponseHttpError.setErrorMessageEnglish("Entrez la date en cours");

                this.reponseHttpError.setInfoDev("Entrez une date valide");

                this.errorHtppResponse(reponseHttpError);
            }
            else if ( paramTontine.getNomTontine().isEmpty()  || paramTontine.getIdUserPrimary().isEmpty()  ||
                    paramTontine.getDescripion().isEmpty() || paramTontine.getDateDebut().toString().isEmpty()
            ) {
                log.error("Valeur vide");

                this.reponseHttpError.setErrorMessageFrench("Remplissez tous les champs");

                this.reponseHttpError.setErrorMessageEnglish("Remplissez tous les champs");

                this.reponseHttpError.setInfoDev("Remplissez tous les champs");

                this.errorHtppResponse(reponseHttpError);
            }
            else {

                if (verifyRole(espaceTontine.get(),paramTontine.getIdUserPrimary(),"updateTontine"))
                {


                    if ( espaceTontine.get().getFrequenceCotisation() == paramTontine.getFrequenceCotisation() &&
                            espaceTontine.get().getDateDebut().getDayOfYear() == paramTontine.getDateDebut().getDayOfYear() ){

                        double frais = espaceTontine.get().getMontant()* espaceTontine.get().getFraisTontine()/100;//frais de la tontine
                        double montantSansFraisRecu = paramTontine.getMontantTontine() - frais;
                        int heureDelaisSansAjout = espaceTontine.get().getHeureDelais() -1;

                        if (montantSansFraisRecu == espaceTontine.get().getMontant()) //si le montant tontine n'a pas ete modifie
                        {
                            espaceTontine.get().setNom(paramTontine.getNomTontine());
                            espaceTontine.get().setAmendeMontant(paramTontine.getMontantAmende());
                            espaceTontine.get().setDescription(paramTontine.getDescripion());

                            //verifier si l'heure delai a ete modifiee
                            if (heureDelaisSansAjout !=paramTontine.getHeureDelais() )
                            {
                                //on fait +1  a cause du fuseau horaire
                                espaceTontine.get().setHeureDelais(paramTontine.getHeureDelais()+1);

                            }

                        }
                        else {
                            espaceTontine.get().setNom(paramTontine.getNomTontine());
                            espaceTontine.get().setAmendeMontant(paramTontine.getMontantAmende());
                            espaceTontine.get().setDescription(paramTontine.getDescripion());
                            espaceTontine.get().setMontant(paramTontine.getMontantTontine());
                          //  espaceTontine.get().setHeureDelais(paramTontine.getHeureDelais());

                        }



                    }
                    else
                    {
                        //on cherche a verifier si tous les User n'ont pas encore bouffee avant d'effectuer une telle modification
                        for (int i= 0; i< espaceTontine.get().getOrdreEncaissementList().get("ordreEncaissement").size(); i++)
                        {
                            if (espaceTontine.get().getOrdreEncaissementList().get("ordreEncaissement").get(i).getStatus().equals("TRUE"))
                            {
                                verify.set(true);
                                break;

                            }
                        }

                        if (verify.get()) // s'il existe une personne ayant deja bouffe
                        {
                            this.reponseHttpError.setErrorMessageFrench("Veillez attendre la fin du cycle avant d'effectuer cette modification");

                            this.reponseHttpError.setErrorMessageEnglish("Veillez attendre la fin du cycle avant d'effectuer cette modification");

                            this.reponseHttpError.setInfoDev("Veillez attendre la fin du cycle avant d'effectuer cette modification");

                            this.errorHtppResponse(reponseHttpError);

                        }
                        else {


                            int newJourDelais = 0;
                            LocalDate newDateFin = null;
                            LocalDate newDateDebut = paramTontine.getDateDebut();
                            LocalDate actualDate =LocalDate.now();
                                    //mettre a jour le jour delais en fonction de la nouvelle frequence de cotisation ou de la nouvelle date debut
                            newJourDelais = paramTontine.getDateDebut().getDayOfYear() + paramTontine.getFrequenceCotisation();

                            if (newJourDelais < actualDate.getDayOfYear() )
                            {
                                log.error("new jour delais inferieur a jour d'aujourd'hui");

                                this.reponseHttpError.setErrorMessageFrench("Utilisez un cycle de cotisation plus grand");

                                this.reponseHttpError.setErrorMessageEnglish("Utilisez un cycle de cotisation plus grand");

                                this.reponseHttpError.setInfoDev("new jour delais inferieur a jour d'aujourd'hui");

                                this.errorHtppResponse(reponseHttpError);

                            }
                            else if (newJourDelais > 365)
                            {
                                newJourDelais = newJourDelais - 365;
                                newDateFin = LocalDate.ofYearDay(newDateDebut.getYear()+1,newJourDelais);
                            }
                            else {
                                newDateFin = LocalDate.ofYearDay(newDateDebut.getYear(),newJourDelais);
                            }

                            espaceTontine.get().setNom(paramTontine.getNomTontine());
                            espaceTontine.get().setAmendeMontant(paramTontine.getMontantAmende());
                            espaceTontine.get().setDescription(paramTontine.getDescripion());
//                            espaceTontine.get().setHeureDelais(paramTontine.getHeureDelais());
                            espaceTontine.get().setDateDebut(paramTontine.getDateDebut());
                            espaceTontine.get().setFrequenceCotisation(paramTontine.getFrequenceCotisation());

                            //mettre a jour la date debut et la date fin de la reunion en fonction de la nouvelle frequence de cotisation ou de la nouvelle date debut
                            List<String> dateDebutTour= new ArrayList<>();
                            List<String> dateFinTour= new ArrayList<>();
                            dateDebutTour.add(newDateDebut.toString());
                            dateFinTour.add(newDateFin.toString());

                            espaceTontine.get().getListCotisations().replace("dateDebutTour", dateDebutTour);
                            espaceTontine.get().getListCotisations().replace("dateFinTour", dateFinTour);
                            espaceTontine.get().setJourDelais(newJourDelais);

                        }

                    }

                    espaceTontineRepository.save(espaceTontine.get());
                    value.put("status","good");
                }
                else {

                    this.reponseHttpError.setErrorMessageFrench("Seul les ADMIN de la tontine ont droit a la modification");

                    this.reponseHttpError.setErrorMessageEnglish("Seul les ADMIN de la tontine ont droit a la modification");

                    this.reponseHttpError.setInfoDev("Vous n'avez pas ce droit d'acces");

                    this.errorHtppResponse(reponseHttpError);

                }
            }

        } catch (OptimisticLockingFailureException optimisticLockingFailureException)
        {
            log.error("Ecriture concurrente....Retry ");

            this.reponseHttpError.setErrorMessageFrench("Veillez ressayer votre operation");

            this.reponseHttpError.setErrorMessageEnglish("Veillez ressayer votre operation");

            this.reponseHttpError.setInfoDev("Ecriture concurrente....Retry ");

            this.errorHtppResponse(reponseHttpError);
        }

        return value;
    }

    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public LinkedHashMap<String, List<OrdreEncaissement>> ordreEncaissementTontine(String idTontine) {
        //Optional<EspaceTontine> espaceTontine= espaceTontineRepository.findById(idTontine);
        Optional<EspaceTontine> espaceTontine = espaceTontineRepository.findByIdTontineAndActived(idTontine,"TRUE");

        LinkedHashMap<String,List<OrdreEncaissement>> ordreEncaissementTontines = new LinkedHashMap<>();
        if (espaceTontine.isEmpty())
        {
            log.error("tontine indisponible");

            this.reponseHttpError.setErrorMessageFrench("Tontine indisponible");

            this.reponseHttpError.setErrorMessageEnglish("Tontine indisponible");

            this.reponseHttpError.setInfoDev("Tontine indisponible");

            this.errorHtppResponse(reponseHttpError);

        }
        else {
            ordreEncaissementTontines=espaceTontine.get().getOrdreEncaissementList();
        }

        return  ordreEncaissementTontines;
    }



    // mettre a jour l'ordre encaissement d'une tontine
    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public Map<String, List> updateOrdreEncaissement(String idTontine, HashMap<String, List<OrdreEncaissement>> ordre, String aleatoire) {

        //verifier si le User possede le role pour faire ce update
        //Optional<EspaceTontine> espaceTontine = espaceTontineRepository.findById(idTontine);
        Optional<EspaceTontine> espaceTontine = espaceTontineRepository.findByIdTontineAndActived(idTontine,"TRUE");
        Map<String,List> ordreEncaissementTontines= new HashMap<>();
        AtomicBoolean verify= new AtomicBoolean(false);
        AtomicBoolean verifyField= new AtomicBoolean(false);//pour verifier si tous les champs ont ete entre



        if (espaceTontine.isEmpty())
        {
            throw new NotFindIdOrAnotherException("{\"errorMessage\" : \"Veillez entrer un id valide\" }");

        } else if ( ordre.isEmpty() ||ordre.get("ordreEncaissement").isEmpty() || ordre.get("ordreEncaissement").size() != espaceTontine.get().getOrdreEncaissementList().get("ordreEncaissement").size()) {

            throw new NotFindIdOrAnotherException("{\"errorMessage\" : \"Veillez entrer toutes les donnees necessaires\" }");


        } else {

            //verifier si l'un parametre de la liste est non valide
            for (int k= 0; k< ordre.size(); k++)
            {
                if (ordre.get("ordreEncaissement").get(k).getNomUser().isEmpty() || ordre.get("ordreEncaissement").get(k).getNumero().isEmpty()
                || ordre.get("ordreEncaissement").get(k).getNomUser() == null || ordre.get("ordreEncaissement").get(k).getNumero() == null   )
                {
                    verifyField.set(true);
                    break;

                }
            }

            if (verifyField.get())
            {
                throw new NotFindIdOrAnotherException("{\"errorMessage\" : \"Veillez entrer toutes les donnees necessaires\" }");

            }
            else {

                List<OrdreEncaissement> encaissementList = espaceTontine.get().getOrdreEncaissementList().get("ordreEncaissement");
                //verifier si uncun l'user a deja cotise
                if (espaceTontine.get().getSoldeCourant() > 0)
                {
                    log.error("un usera deja cotise");

                    this.reponseHttpError.setErrorMessageFrench("Un membre a deja cotise, veillez attendre la fin du cycle");

                    this.reponseHttpError.setErrorMessageEnglish("Un membre a deja cotise,veillez atteindre la fin du cycle");

                    this.reponseHttpError.setInfoDev("Un membre a deja cotise");

                    this.errorHtppResponse(reponseHttpError);

                }

                //verifier aucun utilisateur n'a deja bouffe
                for (int k= 0; k< espaceTontine.get().getOrdreEncaissementList().get("ordreEncaissement").size(); k++)
                {
                    if (espaceTontine.get().getOrdreEncaissementList().get("ordreEncaissement").get(k).getStatus().equals("TRUE"))
                    {
                        verify.set(true);
                        break;

                    }
                }


                if (verify.get())
                {
                    log.error("un user a deja bouffe");

                    this.reponseHttpError.setErrorMessageFrench("Un membre a deja bouffe,veillez atteindre la fin du cycle");

                    this.reponseHttpError.setErrorMessageEnglish("Un membre a deja bouffe,veillez atteindre la fin du cycle");

                    this.reponseHttpError.setInfoDev("Un membre a deja bouffe,veillez atteindre la fin du cycle");

                    this.errorHtppResponse(reponseHttpError);
                }
                else {



                    List<OrdreEncaissement> newOdreFirst = ordre.get("ordreEncaissement");
                    List<OrdreEncaissement> newOdreSecond = new ArrayList<>();
                    List<OrdreEncaissement> newOdreThird = new ArrayList<>();
                    AtomicInteger i= new AtomicInteger(0); //pour les iterations
                    LocalDate date= LocalDate.now();

                    log.info("first order::"+newOdreFirst);

                     if (aleatoire.equals("true")) {

                        //faire le tri
                        Collections.shuffle(newOdreFirst);

                     }


                        //on ajoute les dates pour le update de l'ordre
                        newOdreFirst.forEach(
                                p->{

                                   // LocalDate localDate=date.withDayOfYear(espaceTontine.get().);

                                    p.setDate(encaissementList.get(i.get()).getDate());

                                    newOdreSecond.add(p);

                                    i.getAndIncrement();

                                }
                        );

                        log.info("newOdreSecond: "+newOdreSecond);
                        log.info("encaissement list: "+ encaissementList);
                        //on ajoute les statuts et les id pour le update de l'ordre
                        newOdreSecond.forEach(
                                p->{
                                    encaissementList.forEach(
                                            v->{
                                                if (p.getNumero().equals(v.getNumero()))
                                                {
                                                    p.setStatus(v.getStatus());
                                                    p.setIdUser(v.getIdUser());
                                                    newOdreThird.add(p);

                                                }
                                            }
                                    );
                                }
                        );

                        log.info("newOdre Third: "+newOdreThird);

                        espaceTontine.get().getOrdreEncaissementList().replace("ordreEncaissement",newOdreThird);
                        //ordreEncaissementTontines = espaceTontine.get().getOrdreEncaissementList();

                        espaceTontine.get().setNomBeneficiaireCourant(newOdreFirst.get(0).getNomUser()); //on change aussi le beneficiaire courant
                        espaceTontine.get().setNumeroBeneficiaire(newOdreFirst.get(0).getNumero());

                    ordreEncaissementTontines.put("ordreEncaissement",espaceTontine.get().getOrdreEncaissementList().get("ordreEncaissement"));
                    ordreEncaissementTontines.put("statuts",new ArrayList<String>(
                            Arrays.asList("good")));

                    log.info("save...");

                    espaceTontineRepository.save(espaceTontine.get());

                    //**send notification
                    notificationMessage("change classement","","",espaceTontine.get().getNom(),"",
                            espaceTontine.get(),0);


                }

            }
        }


        return ordreEncaissementTontines;
    }

    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public String  dataForPageStatistic()
    {
        Map<String,String> mapData = new HashMap<>();
        LocalDate localDate =LocalDate.now();
        List<EspaceTontine> espaceTontines= espaceTontineRepository.findByActived("TRUE");

        log.info("put data tontine");
        AtomicInteger nbreTontineCourant = new AtomicInteger();
        AtomicInteger nbreTontineAnnee = new AtomicInteger(0);

        espaceTontines.forEach(
                p->{
                    if (p.getDateDebut().getYear() == localDate.getYear() && p.getDateDebut().getMonthValue() == localDate.getMonthValue())
                    {
                        nbreTontineCourant.getAndIncrement();
                    }
                    nbreTontineAnnee.getAndIncrement();
                }
        );


        mapData.put("nbreTontineCourant",String.valueOf(nbreTontineCourant.get()));
        mapData.put("nbreTontineAnnee",String.valueOf(nbreTontineAnnee.get()));


        return mapData.toString();
    }

    //formatage du message pour envoyer au service PushNotification
    @Override
    public void notificationMessage(String tag, String nomUserPrimary, String nomUserSecond, String nomTontine, String roleUser, EspaceTontine espaceTontine,
                                    double montantCotise) {

        String titreNotification= "";
        String message= "";
        List<String> destinataires= new ArrayList<>(); //contenant la liste des id

        if (tag.equals("ajout user"))
        {
            titreNotification = "Nouveau membre";
            message = "L'utilisateur "+nomUserSecond+" a été ajouté à la tontine << "+nomTontine+" >>";

        } else if (tag.equals("change role")) {

            titreNotification = "Ajout rôle ";
            message = nomUserSecond+" a été ajouté "+" comme "+roleUser+" dans la tontine "+nomTontine;

        } else if (tag.equals("change classement")) {

            titreNotification= "Ordre de classement";
            message = "L'ordre de classement des utilisateurs a été changé dans la tontine "+nomTontine;
        }
        else if (tag.equals("delete tontine")) {

            titreNotification= "Tontine supprimé";
            message ="La tontine"+nomTontine+"a été supprimeé...";
        }
        else if (tag.equals("delete member")) {

            titreNotification= "Membre supprimé";
            message = "L'utilisateur "+nomUserSecond+" a été supprimé de la tontine << "+nomTontine+" >>";
        }
        else if (tag.equals("depot")) {

            titreNotification= "Nouvelle cotisation";
            message = "L'utilisateur "+nomUserSecond+" a cotisé une somme de "+ montantCotise+"FC dans la tontine << "+nomTontine+" >>";
        }
        else if (tag.equals("depotAvance")) {

            titreNotification= "Nouvelle cotisation";
            double resteMontant =espaceTontine.getMontant() -montantCotise;
            message = "L'utilisateur "+nomUserSecond+" a fait une avance d'une somme de "+montantCotise+"Fc dans la tontine << "+nomTontine+" >> et il lui reste << "+resteMontant+" >>Fc a cotiser.";
        }
        else if (tag.equals("tourPasse")) {

            titreNotification= "Nouvelle cotisation";
            message = "L'utilisateur "+nomUserSecond+" a cotisé une somme de "+ montantCotise+"FC dans la tontine << "+nomTontine+" >> pour le compte du tour precedent.";
        }

        log.info("notification:: "+message);

        //obtenir les id de tous les users de la tontine
        espaceTontine.getAccessibilite().forEach(
                (k,v)->{
                    destinataires.add(k);
                }
        );

        //send
        Payload payload = new Payload("SUCCESS");
        Notification notification= new Notification(titreNotification,message,destinataires,payload);
        template.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,MessagingConfiguration.ROUTING_KEY_NOTIFICATION,
                notification);
    }

    @Override
    public void updateWalletCotisation(UpdateWalletCotisation updateWallet) {

        Optional<EspaceTontine> espaceTontine= espaceTontineRepository.findById(updateWallet.getIdTontine());

        double montantTontine = espaceTontine.get().getMontant(); // montant a cotise dans la tontine
        double resteMontantUser = updateWallet.getAncienResteMontant();
        String numeroBeneficiaire = espaceTontine.get().getNumeroBeneficiaire();
        UpdateSoldeData updateSoldeData = new UpdateSoldeData(); //utiliser pour mettre a jour les soldes utilisateurs

        //verifier si la cotisation est une avance ou pas ensuite

        if(resteMontantUser == 0)
        {
            log.info("Execute 1");

            //premiere fois de cotiser
            if (updateWallet.getMontantCotiser() < espaceTontine.get().getMontant()){
                log.info("Execute 2");

                resteMontantUser = espaceTontine.get().getMontant() - updateWallet.getMontantCotiser();

            }else {
                log.info("Execute 3");
                resteMontantUser=0;
            }
        }
        else { //il avait deja fait une avance et veut terminer ou avancer a nouveau
            log.info("Execute 4");

           double NewMontantFinal = resteMontantUser;

            if (updateWallet.getMontantCotiser() < NewMontantFinal){

                log.info("Execute 5");
                resteMontantUser = NewMontantFinal - updateWallet.getMontantCotiser();

            }else { //on remet le reste a zero parce que dans ce cas il a tout cotise
                log.info("Execute 6");
                resteMontantUser=0;
            }

        }


        log.info("nouveau reste montant courant: "+resteMontantUser);

        // verifier le tour
        if (updateWallet.getStatusTour().equals("tourPasse"))//si la cotisation est pour le compte du tour passe
        {
            //transferer l'argent au beneficiaire du tour passe
            //MISE a jour du solde de l'utilisateur qui doit encaisser l'argent
            updateSoldeData  = new UpdateSoldeData(updateWallet.getIdTontine(), updateWallet.getMontantCotiser(),
                    espaceTontine.get().getIdBeneficiairePasse() ,updateWallet.getIdUser()
                    ,resteMontantUser,"updateSolde","tourPasse");

            log.info("send data for user encaissement..... :"+updateSoldeData);

            template.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,
                    MessagingConfiguration.ROUTING_KEY_SOLDE_USER, updateSoldeData );

            //notiication
            notificationMessage("tourPasse","",updateWallet.getNomUser(),espaceTontine.get().getNom(),"",
                    espaceTontine.get(),updateWallet.getMontantCotiser());


        }else {

            // mise a jour du solde tontine
            espaceTontine.get().setSoldeCourant(espaceTontine.get().getSoldeCourant() + updateWallet.getMontantCotiser());

            //mettre la liste de cotisation et le statut à jour

            List<ListCotisationData> gsonListCotisation = convertJsonToList( espaceTontine.get().getListCotisations().get("cotisation"));//contenant la liste des User ayant deja cotiser ou pas
            double somme = 0;
            double amountToAdd = 0;
            AtomicReference<String> idUserEncaissement= new AtomicReference<>("");

            log.info("Avant la modification: "+gsonListCotisation);

            //Modification de la liste de transaction , du solde tontine et envoi du reste d'argent au user qui a cotise
            for (int i=0; i<gsonListCotisation.size();i++)
            {

                if (gsonListCotisation.get(i).getIdUser().equals(updateWallet.getIdUser()))
                {
                    double ancineCotisationUser = gsonListCotisation.get(i).getMontant();
                    somme = updateWallet.getMontantCotiser() + ancineCotisationUser;

                    if (somme < montantTontine)//dans le cas ou le depot est une avance d'argent
                    {

                        gsonListCotisation.get(i).setDate(LocalDate.now().getDayOfYear());
                        gsonListCotisation.get(i).setStatut("PENDING");
                        gsonListCotisation.get(i).setMontant(somme);
                        amountToAdd = updateWallet.getMontantCotiser();

                    } else if (somme > montantTontine) {

                        double relica= somme - montantTontine;

                        gsonListCotisation.get(i).setDate(LocalDate.now().getDayOfYear());
                        gsonListCotisation.get(i).setStatut("TRUE");
                        gsonListCotisation.get(i).setMontant(montantTontine);

                        amountToAdd = montantTontine - ancineCotisationUser;

                        //on envoi son relica au service user afin de l'ajouter a son solde
                        //  ****on a besion juste de l'idTontine, le relica du user, l'id user  ****************** //
                        updateSoldeData  = new UpdateSoldeData(updateWallet.getIdTontine(), relica,
                                ""  ,updateWallet.getIdUser(),0,"sendRelica","tourActuel");

                        template.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,
                                MessagingConfiguration.ROUTING_KEY_SOLDE_USER, updateSoldeData );

                    } else { //dans le cas ou le depot est la somme totale

                        gsonListCotisation.get(i).setDate(LocalDate.now().getDayOfYear());
                        gsonListCotisation.get(i).setMontant(somme);
                        gsonListCotisation.get(i).setStatut("TRUE");
                        amountToAdd = updateWallet.getMontantCotiser();


                    }

                    break; //fermeture de la boucle
                }
            }

            espaceTontine.get().getListCotisations().replace("cotisation",gsonListCotisation);

            //trouver l'id du UserEncaissement a partir de son numero
            espaceTontine.get().getMembreTontineLits().forEach(
                    p->{

                        if (p.getNumero().equals(numeroBeneficiaire))
                        {
                            idUserEncaissement.set(p.getIdUser());
                        }

                    }
            );


            //MISE a jour du solde de l'utilisateur qui doit encaisser l'argent
            updateSoldeData  = new UpdateSoldeData(updateWallet.getIdTontine(), amountToAdd,
                    idUserEncaissement.get(),updateWallet.getIdUser(),resteMontantUser,"updateSolde","tourActuel");


            log.info("send data for user encaissement..... :"+updateSoldeData);

            template.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,
                    MessagingConfiguration.ROUTING_KEY_SOLDE_USER, updateSoldeData );

            espaceTontineRepository.save(espaceTontine.get());

            //**send notification
            //personnaliser la notif en fonction des cas
            if (espaceTontine.get().getMontant() > somme)//cas d'une avance
            {
                double avance = somme;
                notificationMessage("depotAvance","",updateWallet.getNomUser(),espaceTontine.get().getNom(),"",
                        espaceTontine.get(),avance);
            }
            else {
                notificationMessage("depot","",updateWallet.getNomUser(),espaceTontine.get().getNom(),"",
                        espaceTontine.get(), somme);
            }

        }

        //Envoyer les donnees pour enregistrer le Depot
        //UpdateWalletUser updateWalletUser= new UpdateWalletUser(updateWallet.getIdUser(),resteMontantUser,numeroBeneficiaire);
        //envoie de la donnee via le service Depot


    }

    public JoinTontineData joinTontineLink(String idTontine) {

        Optional<EspaceTontine> espaceTontine= espaceTontineRepository.findByIdTontineAndActived(idTontine,"TRUE");

        if (espaceTontine.isEmpty()){
            log.error("tontine indisponible");

            this.reponseHttpError.setErrorMessageFrench("Tontine indisponible");

            this.reponseHttpError.setErrorMessageEnglish("Tontine indisponible");

            this.reponseHttpError.setInfoDev("Tontine indisponible");

            this.errorHtppResponse(reponseHttpError);
        }

        JoinTontineData joinTontineData= new JoinTontineData(espaceTontine.get().getNom());

        return  joinTontineData;


    }

    // a supprimer apres
    @Transactional
    @Override
    public Notification testNotificationMessage(String idTontine) {
        Optional<EspaceTontine> espaceTontine = espaceTontineRepository.findById(idTontine);

        List<String> listIdUser= new ArrayList<>();

        espaceTontine.get().getAccessibilite().forEach(
                (k,v)->{

                    listIdUser.add(k);
                }
        );

        Payload payload = new Payload("");

        Notification notification= new Notification( "ordre de classement","L'ordre de classement des utilisateurs a été changé dans la tontine << Les Hommes Grands >> ",listIdUser,payload);
        template.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,MessagingConfiguration.ROUTING_KEY_NOTIFICATION,
                notification);


        return notification;
    }

    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    @Override
    public LinkedHashMap<String,String>  joinTontine(String idEspaceTontine,DataJoinTontine addMember) {

        infoData = new LinkedHashMap<>();
        String status="";
        //final boolean[] isAlreadyMember = {false}; //pour verifier si le membre existe deja
        if (idEspaceTontine == null || addMember.getIdUser()== null || addMember.getNom() == null
                || addMember.getNumero() == null)
        {

            log.error("Une valeur est null::");

            this.reponseHttpError.setErrorMessageFrench("Verifier la validite de tous les champs pour creer la tontine");

            this.reponseHttpError.setErrorMessageEnglish("Verifier la validite de tous les champs pour creer la tontine");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la tontine");

            this.errorHtppResponse(reponseHttpError);


        } else if (idEspaceTontine.isEmpty() || addMember.getIdUser().isEmpty() || addMember.getNom().isEmpty()
                || addMember.getNumero().isEmpty() ) {

            log.error("Une valeur est vide::");

            this.reponseHttpError.setErrorMessageFrench("Verifier la validite de tous les champs pour creer la tontine");

            this.reponseHttpError.setErrorMessageEnglish("Verifier la validite de tous les champs pour creer la tontine");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la tontine");

            this.errorHtppResponse(reponseHttpError);
        }
        else {

            //retierer le point dans le nom d'un user
            String nom  = addMember.getNom().replace('.',' ');
            addMember.setNom(nom);
            //Optional<EspaceTontine> espaceTontine = espaceTontineRepository.findById(idEspaceTontine);
            Optional<EspaceTontine> espaceTontine = espaceTontineRepository.findByIdTontineAndActived(idEspaceTontine,"TRUE");

            if (espaceTontine.isEmpty())
            {
                log.error("id tontine incorrect::");

                this.reponseHttpError.setErrorMessageFrench("Cette tontine est indisponible");

                this.reponseHttpError.setErrorMessageEnglish("Cette tontine est indisponible");

                this.reponseHttpError.setInfoDev("id tontine incorrect::");

                this.errorHtppResponse(reponseHttpError);
            }else {

                //verification de l'existance du User qu'on souhaite ajouter
                if (espaceTontine.get().getAccessibilite().containsKey(addMember.getIdUser()))
                {
                    log.error("cet utilisateur est deja membre dans cette tontine::");

                    this.reponseHttpError.setErrorMessageFrench("cet utilisateur est deja membre dans cette tontine");

                    this.reponseHttpError.setErrorMessageEnglish("cet utilisateur est deja membre dans cette tontine");

                    this.reponseHttpError.setInfoDev("cet utilisateur est deja membre dans cette tontine");

                    this.errorHtppResponse(reponseHttpError);
                }

                template.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,MessagingConfiguration.ROUTING_KEY_CREATEUSERTONTINE,
                        new CreateTontineData(addMember.getIdUser(),idEspaceTontine, addMember.getNom(), addMember.getNumero(),addMember.getIdUserImage(),new UserTontine(), "serachUser"));
                status = "good";
                log.info("user add in Tontine done! .....");

            }

        }
        infoData.put("status", status);


        return infoData;
    }

    @Transactional
    public Map<String,String> modifyFraisTontine()
    {
        Map<String,String> value = new HashMap<>();
        List<EspaceTontine> espaceTontine = espaceTontineRepository.findAll();

        espaceTontine.forEach(
                p->{
                    p.setFraisTontine(0);
                    espaceTontineRepository.save(p);
                    log.info("Good");
                }
        );

        value.put("status","Good");
        return  value;

    }

    @Transactional
    public Map<String,String> modifyAllTontine()
    {
        Map<String,String> value = new HashMap<>();
        List<EspaceTontine> espaceTontine = espaceTontineRepository.findAll();

        espaceTontine.forEach(
                p->{
                    p.setImage("688b09be648963797cdf1c99");
                    espaceTontineRepository.save(p);
                    log.info("Good");
                }
        );

        value.put("status","Good");
        return  value;

    }

    public Map<String,String> changeStringToMap(String mapObject)
    {
        Map<String, String>  mapData = Arrays.stream(mapObject.replace("{", "").replace("}", "").split(","))
                .map(arrayData-> arrayData.split("="))
                .collect(Collectors.toMap(d-> ((String)d[0]).trim(), d-> (String)d[1]));
        return  mapData;

    }
    public List<ListCotisationData> convertJsonToList(List<ListCotisationData> listCotisationData)
    {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        String jsonStr = gson.toJson(listCotisationData); //on convertir la liste LinkedHasMap en Json String

        System.out.println("JsonString: "+jsonStr);

        Type listType = new TypeToken<List<ListCotisationData>>() {}.getType();
        List<ListCotisationData> gsonListCotisation = gson.fromJson(jsonStr, listType);// convertir le JsonTring en List

        return  gsonListCotisation;
    }

    public void  errorHtppResponse(ReponseHttpError reponseHttpError)
    {
        String jsonReponse = new Gson().toJson(reponseHttpError); //conversion en data json
        throw new NotFindIdOrAnotherException(jsonReponse);
    }



}
