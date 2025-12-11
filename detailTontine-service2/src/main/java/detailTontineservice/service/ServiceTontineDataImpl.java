package detailTontineservice.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import com.mongodb.MongoSocketException;
import com.mongodb.MongoSocketOpenException;
import com.mongodb.MongoTimeoutException;
import detailTontineservice.web.exceptions.CustomException.NotFindIdOrAnotherException;
import detailTontineservice.web.rabbitmq.configuration.CommonConfig;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import detailTontineservice.model.TransfertData;
import detailTontineservice.pojo.InfoTontinePublish;
import detailTontineservice.pojo.SendDataRapport;
import detailTontineservice.repository.TransfertDataRepository;
import org.springframework.ui.Model;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Service
@Slf4j
public class ServiceTontineDataImpl  implements ServiceTontineData{
    
    @Autowired
    private TransfertDataRepository repository;
    @Autowired
    private SpringTemplateEngine temp;
    @Autowired
    private RabbitTemplate template;

    //liste de rapport correspondant a l'idTontine en prenant juste l'id et les dates
   @Override
   @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
           MongoSocketOpenException.class, MongoSocketException.class, MongoTimeoutException.class,}
           , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public Map<String, List<SendDataRapport>> searchRapportTontines(String idTontine) {

      Optional< List<TransfertData> >rapportTontineList= repository.findByIdTontine(idTontine);
      Map<String,List<SendDataRapport>> value= new HashMap<>();
      log.info("rapport: "+rapportTontineList);
       List<SendDataRapport> sendDataRapportList= new ArrayList<>();

        if (rapportTontineList.isEmpty())
        {
            throw new NotFindIdOrAnotherException("{\"errorMessage\" : \"Entrez des champs valides\" }");

        }
        else {

            rapportTontineList.get().forEach(
                    p->{

                        sendDataRapportList.add(p.getSendDataRapport());
                    }
            );

            value.put("rapportTontine", sendDataRapportList);

        }

        return value;
    }

    //sauvegarde d'un rapport 
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void saveRapportTontine(InfoTontinePublish infoTontinePublish) {

        LocalDate date= LocalDate.ofYearDay(LocalDate.now().getYear(), infoTontinePublish.getJourDateFin());
        SendDataRapport sendDataRapport= new SendDataRapport(infoTontinePublish.getIdTontine(),date.getDayOfMonth(),
                date.getMonthValue(),date.getYear());

            repository.save(new TransfertData(infoTontinePublish.getIdTontine(),infoTontinePublish.getNomTontine(),
                infoTontinePublish.getJourDateDebut(),infoTontinePublish.getJourDateFin(), infoTontinePublish.getMontantCotiser(),
                infoTontinePublish.getBeneficiaire(),infoTontinePublish.getRetenueCotisation(),infoTontinePublish.getMontantBeneficier(),
                infoTontinePublish.getTotalTourCotiser(),infoTontinePublish.getReste(),infoTontinePublish.getTotalPercu(),infoTontinePublish.getNumeroBeneficiaire(),
                infoTontinePublish.getNomEntreprise(),sendDataRapport,infoTontinePublish.getDonneesTontine()));

    }




    /*
    affichage du Rapport de la tontine
     */
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void getList(String idTontine, int jourDateFin, int mois , int annee, Model model){

        //recuperation du localDate pour trouver le jour de l'annee
       LocalDate localDateJourFin= LocalDate.of(annee,mois,jourDateFin);
        //log.info("jour of year: "+localDateJourFin.getDayOfYear());

        TransfertData listTontine= repository.findByIdTontineAndJourDateFin(idTontine,localDateJourFin.getDayOfYear());
        Integer dateDebut= listTontine.getJourDateDebut();
        Integer dateFin= listTontine.getJourDateFin();
        LocalDate localDate= LocalDate.now(); //date courante
        List<LocalDate> dates = listTontine.getDonneesTontine().stream()
                .map(donnee -> {
                    try {
                        int jour = Integer.parseInt(donnee.getJourDate().trim());
                        if (jour >= 1 && jour <= 365) {
                            return LocalDate.ofYearDay(localDate.getYear(), jour);
                        }
                    } catch (NumberFormatException e) {
                        log.error("Valeur non numérique ignorée: " + donnee.getJourDate());
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        /*
         * les modeles attribute sont utilisés pour recuperer la donnée dans la bd
         * et la donner a thymeleaf qui l'affichera sur le template html
         */
        model.addAttribute("dates", dates);

        if (dateDebut >0  && dateDebut <= 365) {
            LocalDate dateD = LocalDate.ofYearDay(localDate.getYear(), dateDebut);
            model.addAttribute("dateD", dateD);
        } else {
            log.error("erreur date"+dateDebut);
        }

        if (dateFin >= 1 && dateFin <= 365) {
            LocalDate dateF= LocalDate.ofYearDay(2024, dateFin);
            model.addAttribute("dateF", dateF);
        } else {
            log.error("erreur date fin"+dateFin);
        }

        model.addAttribute("listTontine",listTontine);

    }

/*
    generation du fichier html pour visualisation du rapport
    le touché du titre permet de telecharger le dpf correspondant
*/
@Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
        MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
        , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void Download(Model model, String idTontine, int jourDateFin, int mois , int annee, HttpServletResponse response)throws Exception {
        getList( idTontine,jourDateFin,mois ,annee,model);
        Context context = new Context();
        context.setVariables(model.asMap());
        String htmlContent = temp.process("rapport.html", context);
        try{
            File fileTemp=File.createTempFile("fileTemp", ".html");
            FileWriter fileWriter=new FileWriter(fileTemp);
            fileWriter.write(htmlContent);
            fileWriter.close();
            response.setContentType("application/octet-stream");
            String headerKey="Content-Disposition";
            String headerValue="attachment;filename=visualisation du rapport"+".html";
            response.setHeader(headerKey, headerValue);
            FileInputStream fileOutputStream=new FileInputStream(fileTemp);
            IOUtils.copy(fileOutputStream,response.getOutputStream());
            response.flushBuffer();
            fileTemp.delete(); }
        catch(java.io.IOException e){
            log.info("erreur de telechargement");
            e.printStackTrace();
        }
    }

    @Override
    public String pageStatistic(Model model) {

        //***** Search data ***** //
        LocalDate localDate=LocalDate.now();
        String mois="Transaction of month of "+localDate.getMonth();

        //data depot
        String depot= "depot";

        String dataDepot = (String) template.convertSendAndReceive(CommonConfig.TOPICEXCHANGE,CommonConfig.ROUTING_KEY_DATADEPOT,
                depot);

        String dataRetrait = (String) template.convertSendAndReceive(CommonConfig.TOPICEXCHANGE,CommonConfig.ROUTING_KEY_DATARETRAIT,
                "retrait");

        String dataTontine = (String) template.convertSendAndReceive(CommonConfig.TOPICEXCHANGE,CommonConfig.ROUTING_KEY_DATATONTINE,
                "tontine");
        String dataUser = (String) template.convertSendAndReceive(CommonConfig.TOPICEXCHANGE,CommonConfig.ROUTING_KEY_DATAUSER,
                "user");


        log.info("Data depot:: "+dataDepot);

        Map<String, String> dataDepotActual = changeStringToMap(dataDepot);
        Map<String, String> dataRetraitActual = changeStringToMap(dataRetrait);
        Map<String, String> dataTontineActual = changeStringToMap(dataTontine);

        String periode="01 "+localDate.getMonth()+" -- "+localDate.getDayOfMonth()+" "+localDate.getMonth();

        model.addAttribute("mois",mois);
        model.addAttribute("periode",periode);
        model.addAttribute("message", "Bienvenue dans les statistiques!");

        // data depot et commission
        model.addAttribute("nbreDepot",dataDepotActual.get("nbreDepot"));
        model.addAttribute("nbreDepotAnnee",dataDepotActual.get("nbreDepotAnnee"));
        model.addAttribute("moisCourant",dataDepotActual.get("moisCourant"));
        model.addAttribute("montantTotalAnnee",dataDepotActual.get("montantTotalAnnee"));
        model.addAttribute("montantComissionCourant",dataDepotActual.get("montantComissionCourant"));
        model.addAttribute("montantComissionTotale",dataDepotActual.get("montantComissionTotale"));

        //data retrait
        model.addAttribute("nbreRetrait",dataRetraitActual.get("nbreRetrait"));
        model.addAttribute("moisCourantRetrait",dataRetraitActual.get("moisCourantRetrait"));
        model.addAttribute("montantTotalAnneeRetrait",dataRetraitActual.get("montantTotalAnneeRetrait"));
        model.addAttribute("nbreRetraitAnnee",dataRetraitActual.get("nbreRetraitAnnee"));

        //data tontine
        model.addAttribute("nbreTontineCourant",dataRetraitActual.get("nbreTontineCourant"));
        model.addAttribute("nbreTontineAnnee",dataRetraitActual.get("nbreTontineAnnee"));

        //data user
        model.addAttribute("montantTotalUser",dataRetraitActual.get("montantTotalUser"));
        model.addAttribute("nbreUser",dataRetraitActual.get("nbreUser"));



        return  "index";
    }

    public Map<String,String> changeStringToMap(String mapObject)
    {
        log.info("map:: "+mapObject);
        Map<String, String>  mapData = Arrays.stream(mapObject.replace("{", "").replace("}", "").split(","))
                .map(arrayData-> arrayData.split("="))
                .collect(Collectors.toMap(d-> ((String)d[0]).trim(), d-> (String)d[1]));
        return  mapData;

    }

}
