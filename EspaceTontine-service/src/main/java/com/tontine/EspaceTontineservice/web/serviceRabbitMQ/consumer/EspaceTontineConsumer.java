package com.tontine.EspaceTontineservice.web.serviceRabbitMQ.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tontine.EspaceTontineservice.EspaceTontineService.EspaceTontineServiceImpl;
import com.tontine.EspaceTontineservice.entities.EspaceTontine;
import com.tontine.EspaceTontineservice.pojo.UpdateWalletCotisation;
import com.tontine.EspaceTontineservice.web.serviceRabbitMQ.config.QueueConfiguration;
import com.tontine.EspaceTontineservice.web.serviceRabbitMQ.messageData.consumerData.DepotSend;
import com.tontine.EspaceTontineservice.web.serviceRabbitMQ.messageData.publisherData.CreateTontineData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.*;


@Component
@Slf4j
public class EspaceTontineConsumer {

    @Autowired
    EspaceTontineServiceImpl espaceTontineService;

    String urlImage = "/ESPACETONTINE-SERVICE/api/tontine/fileSystem/";



    @RabbitListener(queues = QueueConfiguration.QUEUEADDMEMBERTONTINE)
    public void consumeDataTontine(CreateTontineData createTontineData)
    {
            log.info("data ..."+createTontineData);
            espaceTontineService.ajouterMembreTontine(createTontineData);
    }

    @RabbitListener(queues = QueueConfiguration.QUEUEUPATEWALLETCOTISATION)
    public void consumeWalletCotisation(UpdateWalletCotisation updateWallet)
    {
        espaceTontineService.updateWalletCotisation(updateWallet);
    }

    @RabbitListener(queues = QueueConfiguration.QUEUEDEPOT)
    public void consumeDepotTontine(DepotSend depot)
    {
        log.info("Reception du Depot ......: "+depot); //verifier la coherence des donnees
        espaceTontineService.addDepotTontine(depot);
    }

    //recuperer le montant  de la tontine
    @RabbitListener(queues = QueueConfiguration.QUEUETONTINEGET)
    public String consumeIdTontine(String idTontine)
    {
        return espaceTontineService.getMontantTontine(idTontine);
    }

    // a supprimer
    @RabbitListener(queues = QueueConfiguration.QUEUEUPDATETONTINE)
    public String consumeUpdateTontine(String dataTontine)
    {
        return espaceTontineService.updateTontineByDepot(dataTontine) ;
    }
    @RabbitListener(queues = QueueConfiguration.QUEUEACTIVETONTINE)
    public void activedTontine(String idTontine)
    {
         espaceTontineService.activedTontine(idTontine);
    }

    //mettre ces donnees dans la partie service
/*    @RabbitListener(queues = QueueConfiguration.QUEUENOMTONTINE)
    public String consumeListTontinesId(List<String> listIdTontine)
    {

        log.info("listIdTontine arrivee: "+listIdTontine);

        LinkedHashMap<String,String> dataMap= new LinkedHashMap<>();

       for (int i = 0; i < listIdTontine.size(); i++) {
            Optional<EspaceTontine> espaceTontine = espaceTontineService.getEspaceTontineByid(listIdTontine.get(i));

            if (!espaceTontine.isEmpty()) {
                dataMap.put(espaceTontine.get().getNom(), espaceTontine.get().getImage());

            } else {

                dataMap.put("error", "certaines tontines n'existe pas");
                log.error("error message: " + dataMap);

                break;
            }

        }



        log.info("data map: "+dataMap);

        return dataMap.toString();
    }*/

    @RabbitListener(queues = QueueConfiguration.QUEUENOMTONTINE)
    public String consumeListTontinesId(List<String> listIdTontine)
    {

        log.info("listIdTontine arrivee: "+listIdTontine);
        List<String> nomTontines = new ArrayList<>();

        for (int i = 0; i < listIdTontine.size(); i++) {
            Optional<EspaceTontine> espaceTontine = espaceTontineService.getEspaceTontineByid(listIdTontine.get(i));

            if (!espaceTontine.isEmpty()) {
                nomTontines.add(espaceTontine.get().getNom());

            } else {
                nomTontines.add("error");
                log.error("error message: " );

                break;
            }

        }

        return nomTontines.toString();
    }

    @RabbitListener(queues = QueueConfiguration.QUEUEIMAGETONTINE)
    public String consumeListTontinesIdForImage(List<String> listIdTontine)
    {

        log.info("listIdTontine arrivee: "+listIdTontine);
        List<String> imageTontines = new ArrayList<>();


        for (int i = 0; i < listIdTontine.size(); i++) {
            Optional<EspaceTontine> espaceTontine = espaceTontineService.getEspaceTontineByid(listIdTontine.get(i));

            if (!espaceTontine.isEmpty()) {
                imageTontines.add(espaceTontine.get().getImage());

            } else {
                imageTontines.add("error");
                log.error("error message: " );

                break;
            }
        }

        return imageTontines.toString();
    }

    //mettre ces donnees dans la partie service

    //queue pour obtenir la liste des tontines d'un user
    @RabbitListener(queues = QueueConfiguration.QUEUETONTINEUSER)
    public  String consumeTontineUser(List<String> listIdTontine)
    {
        log.info("listIdTontine : "+listIdTontine);
        List<PartTontineData> data= new ArrayList<>();

        listIdTontine.forEach(
                p->{
                    Optional<EspaceTontine> espaceTontine= espaceTontineService.getEspaceTontineByid(p);

                    if (!espaceTontine.isEmpty())
                    {
                        double frais= espaceTontine.get().getFraisTontine()*espaceTontine.get().getMontant()/100;
                        data.add(new PartTontineData(espaceTontine.get().getIdTontine(),espaceTontine.get().getNom(),
                                espaceTontine.get().getImage(),espaceTontine.get().getMontant() + frais,
                                espaceTontine.get().getMembreTontineLits().size(),
                                espaceTontine.get().getSoldeCourant(),urlImage+espaceTontine.get().getImage()));
                    }


                }
        );

        Collections.reverse(data); // pour inverser la liste et mettre les new tontines au dessus


        return  serializedToJson(data);
    }

    @RabbitListener(queues = QueueConfiguration.Queue_data_tontine)
    public String forPageStatistic(String tontine)
    {

        return espaceTontineService.dataForPageStatistic();
    }

    @RabbitListener(queues = QueueConfiguration.QUEUEDELETETONTINE)
    public  String consumeDeleteTontine(List<String> listeId)
    {
        log.info("idTontine : "+listeId);
        Map<String,String> dataMap= new HashMap<>();
        //verifier si c est pour une suppression de tontine ou d'un membre
        if (listeId.get(2).equals("deleteTontine"))
        {
            dataMap= espaceTontineService.deleteTontine(listeId);
        }
        else {

            dataMap= espaceTontineService.deleteMemberTontine(listeId);
        }

        return  dataMap.toString();
    }

    //Queue transaction compensatoire
    @RabbitListener(queues = QueueConfiguration.QUEUECOMPENSATECHANGEROLEUSER)
    public void consumeCompensateChangeRoleUser(String dataTontine)
    {

    }

    private String serializedToJson(List<PartTontineData> partTontineDatas)
    {
        ObjectMapper mapper= new ObjectMapper();
        String jsonInString= "";
        final Map<String, List<PartTontineData>> dataMap = new HashMap<>();
        dataMap.put("ListTontine", partTontineDatas);
        try {
            jsonInString = mapper.writeValueAsString(dataMap);
        } catch (JsonProcessingException e) {
            log.info(String.valueOf(e));
        }

        log.info("jsonString: "+jsonInString);


        return jsonInString;
    }



}
