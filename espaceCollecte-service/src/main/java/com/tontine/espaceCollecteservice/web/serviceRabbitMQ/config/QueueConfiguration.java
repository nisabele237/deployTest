package com.tontine.espaceCollecteservice.web.serviceRabbitMQ.config;


import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QueueConfiguration {

    public static final String QUEUEIFUSEREXIST ="queue_if_user_exist";
    public static final String QUEUESENDCOLLECTTOUSER ="queue_sendCollect_to_user";
    public static final String QUEUEIFCOLLECTEEXIST ="queue_if_collecte_exist";
    public static final String QUEUEDEPOTCOLLECTE ="queue_depot_collecte";
    public static final String QUEUEUPDATECOLLECTEUSER ="queue_update_collecteUser";

    public static final String QUEUERETRAITCOLLECTE ="queue_retrait_collecte";
    public static final String QUEUEVERIFYSOLDECOLLECTE ="queue_verifySolde_collecte";
    public static final String QUEUEUPDATECOLLECTE ="queue_update_collecte";
    public static final String QUEUENOTIFICATION= "queue_notification";

    @Bean
    public Queue queueUpdateCollecteUser()
    {
        return  new Queue(QUEUEUPDATECOLLECTEUSER);
    }
    @Bean
    public Queue queueUpdateCollecte()
    {
        return  new Queue(QUEUEUPDATECOLLECTE);
    }
    @Bean
    public Queue queueRetraitCollecte()
    {
        return  new Queue(QUEUERETRAITCOLLECTE);
    }
    @Bean
    public Queue queueIfUserExist()
    {
        return  new Queue(QUEUEIFUSEREXIST);
    }
    @Bean
    public Queue queueDepotCollecte()
    {
        return  new Queue(QUEUEDEPOTCOLLECTE);
    }
    @Bean
    public Queue queueIfCollecteExist()
    {
        return  new Queue(QUEUEIFCOLLECTEEXIST);
    }

    @Bean
    public Queue queueSendCollectToUser()
    {
        return  new Queue(QUEUESENDCOLLECTTOUSER);
    }

    @Bean
    public Queue queueVerifySoldeCollecte()
    {
        return  new Queue(QUEUEVERIFYSOLDECOLLECTE);
    }
    //pour fournir les donnes pour un rapport de tontine
    @Bean
    public Queue queueNotification()
    {
        return  new Queue(QUEUENOTIFICATION);
    }

}
