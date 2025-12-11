package com.tontine.userTontineservice.web.serviceRabbitMQ.consumer;

import com.tontine.userTontineservice.pojo.UpdateRetraitByUser;
import com.tontine.userTontineservice.web.serviceRabbitMQ.messageData.consumerData.UpdateCollecteToUserDTO;
import com.tontine.userTontineservice.entities.UserTontine;
import com.tontine.userTontineservice.userTontineService.UserTontineServiceImpl;
import com.tontine.userTontineservice.web.serviceRabbitMQ.config.QueueConfiguration;
import com.tontine.userTontineservice.web.serviceRabbitMQ.messageData.consumerData.*;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.logging.Logger;

@Component
public class UserEspaceTontineConsumer {

    @Autowired
    UserTontineServiceImpl userTontineService;

    Logger log=Logger.getLogger(UserEspaceTontineConsumer.class.getName());
    @RabbitListener(queues = QueueConfiguration.QUEUECREATEUSERTONTINE)
    public void consumeDataTontine(CreateTontineData createTontineData)
    {

        //compare tag value
        if (createTontineData.getTag().equals("createUser"))
        {
            //create  User
            userTontineService.createUserTontine(createTontineData);
            log.info("create User done !");
        }
        if (createTontineData.getTag().equals("serachUser"))
        {
            log.info("user to search hier : "+createTontineData);
            userTontineService.searchUserTontine(createTontineData);
        }
    }

    @RabbitListener(queues = QueueConfiguration.QUEUEUSERVERIFY)
    public String ConsumeIdUserVerification(String idUser)
    {
        UserTontine userTontine= userTontineService.findUser(idUser);
        return  userTontine.getIdUser();
    }

    @RabbitListener(queues = QueueConfiguration.QUEUESOLDETOUSER)
    public void ConsumeSoldeUserTontine(UpdateSoldeData soldesUserTontines)
    {
        log.info("soldesUserTontines:: "+soldesUserTontines);

        //dans le service userTontine: trouver le user et mettre a jour le solde de la tontine chez le user via une addition
        userTontineService.updateSoldeUser(soldesUserTontines);
    }

    @RabbitListener(queues = QueueConfiguration.QUEUERESTEMONTANT) //retourne le reste montant
    public String ConsumeToResteMontant(List<String> valueId)
    {
       String montant= userTontineService.returnResteMontantTontine(valueId);
       return  montant;
    }

    //utiliser par le service retrait pour mettre a jour les soldes user pendant une demande de Retrait
    @RabbitListener(queues = QueueConfiguration.QUEUERETRAITUPDATE) //retourne le reste montant
    public void ConsumeRetraitUpdate(UpdateRetraitByUser updateRetraitByUser)
    {
        log.info("data::"+updateRetraitByUser);

        userTontineService.updateDataRetrait(updateRetraitByUser);

    }

    //pour retourner l'argent d'un user en cas de'erreur lors du retarit
    @RabbitListener(queues = QueueConfiguration.QUEUEMONTANTVERIFY)
    public String ConsumeRetraitData(List<String> valuesData)
    {
       return userTontineService.verifySoldeDecaissable(valuesData);

    }

    @RabbitListener(queues = QueueConfiguration.QUEUESOLDEDECAISSABLE)
    public void ConsumeSoldeUser(UpdateSoldeDecaissable soldeDecaissable)
    {

        userTontineService.updateSoldeDecaissable(soldeDecaissable);
    }

    @RabbitListener(queues = QueueConfiguration.QUEUEUPDATEINFOUSER)
    public void ConsumeUpdateInfoUser(UpdateInfoUser updateInfoUser)
    {

        userTontineService.updateInfoUser(updateInfoUser);
    }

    @RabbitListener(queues = QueueConfiguration.QUEUEUPDATECOLLECTE)
    public void ConsumeUpdateCollecte(UpdateCollecteToUserDTO updateCollecte)
    {

       userTontineService.updateCollecte(updateCollecte);
    }

    @RabbitListener(queues = QueueConfiguration.QUEUEUPDATECOLLECTEUSER)
    public void ConsumeUpdateCollecteUser(UpdateUserAfterdepot updateUserAfterdepot)
    {
        log.info("updateUserAfterdepot start!!!");
        userTontineService.updateCollecteAfterDepot(updateUserAfterdepot);

    }


    @RabbitListener(queues = QueueConfiguration.QUEUEIFUSEREXIST)
    public String ConsumeUpdateInfoUser(String id)
    {

        return userTontineService.findUserIfExist(id);
    }

    @RabbitListener(queues = QueueConfiguration.QUEUESENDCOLLECTTOUSER)
    public void putUserIncollect(CreateUserOfCollecteDTO createUserOfCollecteDTO)
    {
        userTontineService.putUserInCollect(createUserOfCollecteDTO);
    }

    @RabbitListener(queues = QueueConfiguration.Queue_data_user)
    public String forPageStatistic(String user)
    {

        return userTontineService.dataForPageStatistic();
    }

}
