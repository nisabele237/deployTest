package com.tontine.batchRapport.service;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mongodb.MongoSocketException;
import com.mongodb.MongoSocketOpenException;
import com.mongodb.MongoTimeoutException;
import com.tontine.batchRapport.dao.EspaceTontineRepository;
import com.tontine.batchRapport.entities.EspaceTontine;
import com.tontine.batchRapport.pojo.ListCotisationData;
import com.tontine.batchRapport.pojo.Notification;
import com.tontine.batchRapport.web.serviceRabbitMQ.Publisher.InfoTontinePublish;
import com.tontine.batchRapport.web.serviceRabbitMQ.Publisher.ListCotisationPublish;
import com.tontine.batchRapport.web.serviceRabbitMQ.Publisher.UpdateSoldeDecaissable;
import com.tontine.batchRapport.web.serviceRabbitMQ.config.MessagingConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;




@Service
@Slf4j
public class EspaceTontineServiceImpl implements EspaceTontineService  {

    @Autowired
    EspaceTontineRepository espaceTontineRepository;
    @Autowired
    RabbitTemplate template;


    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class, MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void getRapportTontine() {
        //recuperer le date local du jour
        LocalDateTime localDateTime= LocalDateTime.now();
        log.info("Start Day of year: "+localDateTime.getDayOfYear()+" Start to Hour: "+localDateTime.getHour()+ " minutes: "+localDateTime.getMinute());

       // Optional<List<EspaceTontine>> espaceTontines= espaceTontineRepository.findByJourDelaisAndHeureDelais(localDateTime.getDayOfYear(),localDateTime.getHour()); //RQ: ecrire la requette pour recuperer les tontines directement en fonction du jour et de l'heure -> findByJourDelaisAndheureDelais
       // Optional<List<EspaceTontine>> espaceTontines= espaceTontineRepository.findByJourDelaisAndActived(localDateTime.getDayOfYear(),"TRUE"); //RQ: ecrire la requette pour recuperer les tontines directement en fonction du jour et de l'heure -> findByJourDelaisAndheureDelais
        Optional<List<EspaceTontine>> espaceTontines= espaceTontineRepository.findByActived("TRUE"); //RQ: ecrire la requette pour recuperer les tontines directement active


        if (!espaceTontines.isEmpty())
        {

            espaceTontines.get().forEach(
                    p->{


                        if (p.getJourDelais() == localDateTime.getDayOfYear() && p.getHeureDelais() == localDateTime.getHour())
                        {
                            //mettre a jour la tontine
                            //objet utiliser pour mettre a jour les donnees du montant decaissable
                            UpdateSoldeDecaissable updateSoldeDecaissable = new UpdateSoldeDecaissable();
                            List<String> idUsers = new ArrayList<>();
                                    String idUserEncaissement = "";

                            List<ListCotisationPublish> listCotisationPublishes= new ArrayList<>();
                            AtomicReference<Double> totalCotisation= new AtomicReference<>((double) 0);//pour contenir la somme total cotise dans la tontine

                            List<ListCotisationData> gsonListCotisation = convertJsonToList( p.getListCotisations().get("cotisation"));

                            //liste cotisation actuelle de la tontine
                            gsonListCotisation.forEach(

                                    cotisationData->{

                                        totalCotisation.set(cotisationData.getMontant() + totalCotisation.get());

                                        listCotisationPublishes.add(new ListCotisationPublish(
                                                cotisationData.getNomUser(), cotisationData.getMontant(),
                                                String.valueOf(cotisationData.getDate()),cotisationData.getStatut()));

                                        if (cotisationData.getMontant() < p.getMontant())//si le user n'a pas fait une cotisation complete durant le tour
                                        {
                                            idUsers.add(cotisationData.getIdUser());
                                        }


                                    }
                            );


                            listCotisationPublishes.add(new ListCotisationPublish("Total Cotisation", totalCotisation.get(),
                                    String.valueOf(localDateTime.getDayOfYear()),""));
                            double montantCotiser= p.getMontant() + p.getMontant()*p.getFraisTontine()/100; //montant a cotiser
                            double retenueCotisation = 0;
                            double montantBeneficier= 0; //montant a beneficier
                            if (totalCotisation.get() > 0){

                                retenueCotisation = p.getMontant()*p.getFraisTontine()/100 * p.getMembreTontineLits().size();
                                montantBeneficier= totalCotisation.get() - retenueCotisation; //montant a beneficier

                            }

                            if (montantBeneficier < 0){

                                montantBeneficier= 0; //montant a beneficier
                            }

                            double totalTourCotiser= (p.getMembreTontineLits().size()) * montantCotiser; //Total tour à cotiser
                            double reste= totalTourCotiser - totalCotisation.get();
                            String nomEntreprise = "FREEMO SOLUTIONS SARL";
                            String numeroBeneficiare=p.getNumeroBeneficiaire(); //


                            //int dateDebut = (String) p.getListCotisations().get("dateDebutTour").get(0);
                            //int dateFin = (String) p.getListCotisations().get("dateFinTour").get(0);
                            int jourDateDebut = p.getJourDelais() - p.getFrequenceCotisation();
                            int jourDateFin = p.getJourDelais();

                            InfoTontinePublish infoTontinePublish= new InfoTontinePublish(p.getIdTontine(),
                                    p.getNom(),jourDateDebut,jourDateFin,montantCotiser,p.getNomBeneficiaireCourant(),
                                    retenueCotisation,montantBeneficier,totalTourCotiser,reste,montantBeneficier,
                                    numeroBeneficiare,nomEntreprise, listCotisationPublishes);

                            // infoTontinePublishes.add(infoTontinePublish);

                            template.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,
                                    MessagingConfiguration.ROUTING_KEY_RAPPORT_TONTINE,infoTontinePublish);

                            //**** Mettre a jour le montant decaissable du user et le gain de l'entreprise

                            updateSoldeDecaissable.setGain(retenueCotisation);
                            updateSoldeDecaissable.setMontantDecaissable(montantBeneficier);
                            updateSoldeDecaissable.setIdTontine(p.getIdTontine());
                            //trouver l'id user encaissement a partir de son numero

                            for (int v =0; v<p.getMembreTontineLits().size(); v++)
                            {
                                if (p.getNumeroBeneficiaire().equals(p.getMembreTontineLits().get(v).getNumero())){

                                    idUserEncaissement = p.getMembreTontineLits().get(v).getIdUser();
                                    log.info("id user encaissement:: "+idUserEncaissement);

                                }
                            }

                            updateSoldeDecaissable.setIdUserEncaissement(idUserEncaissement);
                            log.info("Update solde decaissable: "+updateSoldeDecaissable);

                            //envoyer au service user pour mettre a jour le solde decaissable du user
                            template.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,
                                    MessagingConfiguration.ROUTING_KEY_SOLDE_DECAISSABLE,updateSoldeDecaissable);


                            //***********************mettre les donnees a jour pour le prochain tour ! **************//

                            p.setIdBeneficiairePasse(idUserEncaissement);//le beneficiaire actuel devient celui passe
                            p.setNumeroBeneficiairePasse(p.getNumeroBeneficiaire());//le beneficiaire actuel devient celui passe
                            p.setIdusersTourPasse(idUsers);//liste des users qui n'ont pas cotise  totalement pour le tour passe


                            int delaisNew = 0;
                            delaisNew = p.getJourDelais() + p.getFrequenceCotisation();
                            LocalDate dateDelaisNew;
                            LocalDate dateDelaisNewCyle;

                            LocalDate date = LocalDate.now();

                            if (delaisNew > 365){

                                delaisNew = delaisNew - 365;
                                dateDelaisNew= LocalDate.ofYearDay(date.getYear()+1, delaisNew);
                                dateDelaisNewCyle= LocalDate.ofYearDay(date.getYear()+1, delaisNew+1);

                            }
                            else {

                                dateDelaisNew= LocalDate.ofYearDay(date.getYear(), delaisNew);
                                dateDelaisNewCyle= LocalDate.ofYearDay(date.getYear(), delaisNew+1);
                            }



                            String numeroBeneficiaireNew = "";
                            String nomBeneficiaireNew = "";
                            List<ListCotisationData> listCotisationDataNew = new ArrayList<>();




                            //nouveau numero beneficiaire et nom beneficiaire
                            int size =  p.getOrdreEncaissementList().get("ordreEncaissement").size();
                            int n =0;
                            //recuperer l'index du beneficiaire precedant afin de definir le beneficiaire suivant et
                            // preciser que le beneficiaire precedant a deja bouffee
                            for (int i =0; i< size; i++)
                            {
                                if (p.getNumeroBeneficiaire().equals(
                                        p.getOrdreEncaissementList().get("ordreEncaissement").get(i).getNumero()
                                )){
                                    p.getOrdreEncaissementList().get("ordreEncaissement").get(i).setStatus("TRUE");//il a deja bouffee
                                    n = i;
                                    n++; //index du beneficiaire suivant

                                }
                            }

                            //verifier si ce n'est pas l'index du dernier user
                            if (n < size) //si c'est pas le dernier
                            {
                                numeroBeneficiaireNew =  p.getOrdreEncaissementList().get("ordreEncaissement").get(n).getNumero();
                                nomBeneficiaireNew = p.getOrdreEncaissementList().get("ordreEncaissement").get(n).getNomUser();

                                //envoie de la notification
                                notificationMessage("tour","","",p.getNom(),"",
                                        0,p);


                            }
                            else { //******* Dans ce cas tous les user ont deja bouffee pour ce tour et on lance le cycle  suivant


                                log.info("New tour debut: ******");
                                //Chaner les status a False de l'ordre encaissemnt
                                p.getOrdreEncaissementList().get("ordreEncaissement").forEach(
                                        o-> {

                                            o.setStatus("FALSE");

                                        }
                                );

                                //definir le premier user comme beneficiaire

                                numeroBeneficiaireNew =  p.getOrdreEncaissementList().get("ordreEncaissement").get(0).getNumero();
                                nomBeneficiaireNew = p.getOrdreEncaissementList().get("ordreEncaissement").get(0).getNomUser();

                                //remettre les cotisation a 0 ainsi les dates debut et fin tour

                                //LocalDate dateDebutT= LocalDate.ofYearDay(date.getYear(), p.getJourDelais() - p.getFrequenceCotisation());
                                LocalDate dateDebutT= LocalDate.ofYearDay(date.getYear(), p.getJourDelais());

                                List<String> dateDebutTour= new ArrayList<>();
                                List<String> dateFinTour= new ArrayList<>();
                                dateDebutTour.add(dateDebutT.getDayOfMonth()+"/"+dateDebutT.getMonthValue()+"/"+dateDebutT.getYear());
                                dateFinTour.add(dateDelaisNewCyle.getDayOfMonth()+"/"+dateDelaisNewCyle.getMonthValue()+"/"+dateDelaisNewCyle.getYear());

                                p.getListCotisations().replace("dateDebutTour",dateDebutTour);
                                p.getListCotisations().replace("dateFinTour",dateFinTour);

                                //envoie de la notification
                                notificationMessage("cycle","","",p.getNom(),"",
                                        0,p);

                            }


                            //remettre les cotisation a 0 ainsi les dates debut et fin tour


                            //LocalDate dateDebutT= LocalDate.ofYearDay(date.getYear(), p.getJourDelais() - p.getFrequenceCotisation());
                            LocalDate dateDebutT= LocalDate.ofYearDay(date.getYear(), p.getJourDelais() +1);

                            List<String> dateDebutTour= new ArrayList<>();
                            List<String> dateFinTour= new ArrayList<>();
                            dateDebutTour.add(dateDebutT.getDayOfMonth()+"/"+dateDebutT.getMonthValue()+"/"+dateDebutT.getYear());
                            dateFinTour.add(dateDelaisNew.getDayOfMonth()+"/"+dateDelaisNew.getMonthValue()+"/"+dateDelaisNew.getYear());

                            p.getListCotisations().replace("dateDebutTour",dateDebutTour);
                            p.getListCotisations().replace("dateFinTour",dateFinTour);

                            p.setJourDelais(delaisNew);
                            p.setNomBeneficiaireCourant(nomBeneficiaireNew);
                            p.setNumeroBeneficiaire(numeroBeneficiaireNew);
                            p.setSoldeCourant(0);

                            //modification des soles de la liste cotisation
                            gsonListCotisation.forEach(
                                    k->{
                                        k.setMontant(0);
                                        k.setDate(date.getDayOfYear());
                                        k.setStatut("FALSE");
                                        listCotisationDataNew.add(k);

                                    }
                            );

                            p.getListCotisations().replace("cotisation",listCotisationDataNew);

                            //enregistrer les modification
                            espaceTontineRepository.save(p);
                            log.info("info new tontine: "+p);


                        } else if (p.getJourDelais() == localDateTime.getDayOfYear()) {

                            //notification concernant le reste d'heure

                            int heureRestante  = p.getHeureDelais() - localDateTime.getHour();

                            if (heureRestante == 5){

                                //envoie de la notification
                                notificationMessage("heure","","",p.getNom(),"",
                                        heureRestante,p);
                                //envoie de la notification
                                notificationMessage("heure","","",p.getNom(),"",
                                        heureRestante,p);
                            }


                        } else if (p.getJourDelais() > localDateTime.getDayOfYear()) {

                            //notification concernant le reste de jour
                            int jourRestant  = p.getJourDelais() - localDateTime.getDayOfYear();
                            int heure = localDateTime.getHour();

                            if (jourRestant == 20 && heure == 6 )
                            {
                                notificationMessage("jour","","",p.getNom(),"",
                                        jourRestant,p);
                                log.info("Notification en terme de jour envoyee");

                            }
                             else if (jourRestant == 15  && heure == 6) {

                                notificationMessage("jour","","",p.getNom(),"",
                                        jourRestant,p);
                                log.info("Notification en terme de jour envoyee");

                            } else if (jourRestant == 10 && heure == 6) {

                                notificationMessage("jour","","",p.getNom(),"",
                                        jourRestant,p);
                                log.info("Notification en terme de jour envoyee");

                            } else if (jourRestant == 5 && heure == 6) {

                                notificationMessage("jour","","",p.getNom(),"",
                                        jourRestant,p);
                                log.info("Notification en terme de jour envoyee");

                            }

                        }
                        else {

                            log.info("Aucune notification a faire");

                        }

                    }
            );
        }
        else {

            log.warn("Aucune tontine trouvee");
        }


    }

    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class, MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void getRapportByIdTontine(String idTontine) {
        //recuperer le date local du jour
        LocalDateTime localDateTime= LocalDateTime.now();

        log.info("Actualisation manuelle: ->  ......Start Day of year: "+localDateTime.getDayOfYear()+" Start to Hour: "+localDateTime.getHour()+ " minutes: "+localDateTime.getMinute());

        EspaceTontine p = espaceTontineRepository.findByIdTontineAndActived(idTontine,"TRUE"); //RQ: ecrire la requette pour recuperer les tontines directement en fonction du jour et de l'heure -> findByJourDelaisAndheureDelais
        log.info("tontines heure delais: "+p);


        if (p != null)
        {



                        //objet utiliser pour mettre a jour les donnees du montant decaissable
                        UpdateSoldeDecaissable updateSoldeDecaissable = new UpdateSoldeDecaissable();

                        String idUserEncaissement = "";

                        List<ListCotisationPublish> listCotisationPublishes= new ArrayList<>();
                        AtomicReference<Double> totalCotisation= new AtomicReference<>((double) 0);//pour contenir la somme total cotise dans la tontine

                        List<ListCotisationData> gsonListCotisation = convertJsonToList( p.getListCotisations().get("cotisation"));

                        gsonListCotisation.forEach(

                                cotisationData->{

                                    totalCotisation.set(cotisationData.getMontant() + totalCotisation.get());

                                    listCotisationPublishes.add(new ListCotisationPublish(
                                            cotisationData.getNomUser(), cotisationData.getMontant(),
                                            String.valueOf(cotisationData.getDate()),cotisationData.getStatut()));

                                }
                        );



                        listCotisationPublishes.add(new ListCotisationPublish("Total Cotisation", totalCotisation.get(),
                                String.valueOf(localDateTime.getDayOfYear()),""));
                        double montantCotiser= p.getMontant() + p.getMontant()*p.getFraisTontine()/100; //montant a cotiser
                        double retenueCotisation = 0;
                        double montantBeneficier= 0; //montant a beneficier
                        if (totalCotisation.get() > 0){

                            retenueCotisation = p.getMontant()*p.getFraisTontine()/100 * p.getMembreTontineLits().size();;
                            montantBeneficier= totalCotisation.get() - retenueCotisation; //montant a beneficier
                        }
                        double totalTourCotiser= (p.getMembreTontineLits().size()) * montantCotiser; //Total tour à cotiser
                        double reste= totalTourCotiser - totalCotisation.get();
                        String nomEntreprise = "FREEMO SOLUTIONS SARL";
                        String numeroBeneficiare=p.getNumeroBeneficiaire(); //


                        //int dateDebut = (String) p.getListCotisations().get("dateDebutTour").get(0);
                        //int dateFin = (String) p.getListCotisations().get("dateFinTour").get(0);
                        int jourDateDebut = p.getJourDelais() - p.getFrequenceCotisation();
                        int jourDateFin = p.getJourDelais();


                        InfoTontinePublish infoTontinePublish= new InfoTontinePublish(p.getIdTontine(),
                                p.getNom(),jourDateDebut,jourDateFin,montantCotiser,p.getNomBeneficiaireCourant(),
                                retenueCotisation,montantBeneficier,totalTourCotiser,reste,montantBeneficier,
                                numeroBeneficiare,nomEntreprise, listCotisationPublishes);

                        // infoTontinePublishes.add(infoTontinePublish);

                        template.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,
                                MessagingConfiguration.ROUTING_KEY_RAPPORT_TONTINE,infoTontinePublish);


                        //**** Mettre a jour le montant decaissable du user et le gain de l'entreprise

                        updateSoldeDecaissable.setGain(retenueCotisation);
                        updateSoldeDecaissable.setMontantDecaissable(montantBeneficier);
                        updateSoldeDecaissable.setIdTontine(p.getIdTontine());
                        //trouver l'id user encaissement a partir de son numero

                        for (int v =0; v<p.getMembreTontineLits().size(); v++)
                        {
                            if (p.getNumeroBeneficiaire().equals(p.getMembreTontineLits().get(v).getNumero())){

                                idUserEncaissement = p.getMembreTontineLits().get(v).getIdUser();
                                log.info("id user encaissement:: "+idUserEncaissement);

                            }
                        }
                        updateSoldeDecaissable.setIdUserEncaissement(idUserEncaissement);
                        log.info("solde decaissable:: "+updateSoldeDecaissable);
                        //envoyer au service user pour mettre a jour le solde decaissable du user
                        template.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,
                                MessagingConfiguration.ROUTING_KEY_SOLDE_DECAISSABLE,updateSoldeDecaissable);


                        //***********************mettre les donnees a jour pour le prochain tour ! **************//

            int delaisNew = 0;
            delaisNew = p.getJourDelais() + p.getFrequenceCotisation();
            LocalDate dateDelaisNew;
            LocalDate dateDelaisNewCyle;

            LocalDate date = LocalDate.now();

            if (delaisNew > 365){

                delaisNew = delaisNew - 365;
                dateDelaisNew= LocalDate.ofYearDay(date.getYear()+1, delaisNew);
                dateDelaisNewCyle= LocalDate.ofYearDay(date.getYear()+1, delaisNew+1);

            }
            else {

                dateDelaisNew= LocalDate.ofYearDay(date.getYear(), delaisNew);
                dateDelaisNewCyle= LocalDate.ofYearDay(date.getYear(), delaisNew+1);
            }



            String numeroBeneficiaireNew = "";
            String nomBeneficiaireNew = "";
            List<ListCotisationData> listCotisationDataNew = new ArrayList<>();




            //nouveau numero beneficiaire et nom beneficiaire
            int size =  p.getOrdreEncaissementList().get("ordreEncaissement").size();
            int n =0;
            //recuperer l'index du beneficiaire precedant afin de definir le beneficiaire suivant et
            // preciser que le beneficiaire precedant a deja bouffee
            for (int i =0; i< size; i++)
            {
                if (p.getNumeroBeneficiaire().equals(
                        p.getOrdreEncaissementList().get("ordreEncaissement").get(i).getNumero()
                )){
                    p.getOrdreEncaissementList().get("ordreEncaissement").get(i).setStatus("TRUE");//il a deja bouffee
                    n = i;
                    n++; //index du beneficiaire suivant

                }
            }

            //verifier si ce n'est pas l'index du dernier user
            if (n < size) //si c'est pas le dernier
            {
                numeroBeneficiaireNew =  p.getOrdreEncaissementList().get("ordreEncaissement").get(n).getNumero();
                nomBeneficiaireNew = p.getOrdreEncaissementList().get("ordreEncaissement").get(n).getNomUser();

                //envoie de la notification
                notificationMessage("tour","","",p.getNom(),"",
                        0,p);
            }
            else { //******* Dans ce cas tous les user ont deja bouffee pour ce tour et on lance le tour  suivant


                log.info("New tour debut: ******");
                //Chaner les status a False de l'ordre encaissemnt
                p.getOrdreEncaissementList().get("ordreEncaissement").forEach(
                        o-> {

                            o.setStatus("FALSE");

                        }
                );

                //definir le premier user comme beneficiaire

                numeroBeneficiaireNew =  p.getOrdreEncaissementList().get("ordreEncaissement").get(0).getNumero();
                nomBeneficiaireNew = p.getOrdreEncaissementList().get("ordreEncaissement").get(0).getNomUser();

                //remettre les cotisation a 0 ainsi les dates debut et fin tour

                //LocalDate dateDebutT= LocalDate.ofYearDay(date.getYear(), p.getJourDelais() - p.getFrequenceCotisation());
                LocalDate dateDebutT= LocalDate.ofYearDay(date.getYear(), p.getJourDelais());

                List<String> dateDebutTour= new ArrayList<>();
                List<String> dateFinTour= new ArrayList<>();
                dateDebutTour.add(dateDebutT.getDayOfMonth()+"/"+dateDebutT.getMonthValue()+"/"+dateDebutT.getYear());
                dateFinTour.add(dateDelaisNewCyle.getDayOfMonth()+"/"+dateDelaisNewCyle.getMonthValue()+"/"+dateDelaisNewCyle.getYear());

                p.getListCotisations().replace("dateDebutTour",dateDebutTour);
                p.getListCotisations().replace("dateFinTour",dateFinTour);

                //envoie de la notification
                notificationMessage("cycle","","",p.getNom(),"",0,
                        p);

            }


            //remettre les cotisation a 0 ainsi les dates debut et fin tour


            //LocalDate dateDebutT= LocalDate.ofYearDay(date.getYear(), p.getJourDelais() - p.getFrequenceCotisation());
            LocalDate dateDebutT= LocalDate.ofYearDay(date.getYear(), p.getJourDelais() +1);

            List<String> dateDebutTour= new ArrayList<>();
            List<String> dateFinTour= new ArrayList<>();
            dateDebutTour.add(dateDebutT.getDayOfMonth()+"/"+dateDebutT.getMonthValue()+"/"+dateDebutT.getYear());
            dateFinTour.add(dateDelaisNew.getDayOfMonth()+"/"+dateDelaisNew.getMonthValue()+"/"+dateDelaisNew.getYear());

            p.getListCotisations().replace("dateDebutTour",dateDebutTour);
            p.getListCotisations().replace("dateFinTour",dateFinTour);

            p.setJourDelais(delaisNew);
            p.setNomBeneficiaireCourant(nomBeneficiaireNew);
            p.setNumeroBeneficiaire(numeroBeneficiaireNew);
            p.setSoldeCourant(0);

            //modification des soles de la liste cotisation
            gsonListCotisation.forEach(
                    k->{
                        k.setMontant(0);
                        k.setDate(date.getDayOfYear());
                        k.setStatut("FALSE");
                        listCotisationDataNew.add(k);

                    }
            );

            p.getListCotisations().replace("cotisation",listCotisationDataNew);

            //enregistrer les modification
            espaceTontineRepository.save(p);

        }
        else {

            log.warn("Aucune tontine trouvee");
        }

    }


    public List<ListCotisationData> convertJsonToList(List<ListCotisationData> listCotisationData)
    {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        String jsonStr = gson.toJson(listCotisationData); //on convertir la liste LinkedHasMap en Json String


        Type listType = new TypeToken<List<ListCotisationData>>() {}.getType();
        List<ListCotisationData> gsonListCotisation = gson.fromJson(jsonStr, listType);// convertir le JsonTring en List

        return  gsonListCotisation;
    }

    //formatage du message pour envoyer au service PushNotification
    public void notificationMessage(String tag, String nomUserPrimary, String nomUserSecond,
                                    String nomTontine, String roleUser, int temps,EspaceTontine espaceTontine) {

        String titreNotification= "";
        String message= "";
        List<String> destinataires= new ArrayList<>(); //contenant la liste des id

        if (tag.equals("tour"))
        {
            titreNotification = "Nouveau Tour";
            message = "Un nouveau Tour de cotisation a commence dans la tontine << "+nomTontine+" >> ";

        }
        else if (tag.equals("cycle")) {

            titreNotification= "Nouveau Cycle";
            message = "Un nouveau cycle de cotisation a commence dans la tontine << "+nomTontine+" >> ";
        }
        else if (tag.equals("heure")) {

            titreNotification= "Rappel delai";
            message = "Il ne reste plus que "+temps+" heures de temps pour cotiser dans la tontine << "+nomTontine+" >> et le prochain tour de cotisation debutera";
        }
        else if (tag.equals("jour")) {

            titreNotification= "Rappel delai";
            message = "Il ne reste plus que "+temps+" jours pour cotiser dans la tontine << "+nomTontine+" >> ";
        }

        //obtenir les id de tous les users de la tontine
        espaceTontine.getAccessibilite().forEach(
                (k,v)->{
                    destinataires.add(k);
                }
        );

        //send
        Notification notification= new Notification(titreNotification,message,destinataires);
        template.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,MessagingConfiguration.ROUTING_KEY_NOTIFICATION,
                notification);
    }
}
