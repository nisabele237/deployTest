package com.tontine.batchRapport.web.serviceRabbitMQ.config;


import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class QueueConfiguration {


    public static final String QUEUERAPPORTTONTINE= "queue_rapport_tontine";
    public static final String QUEUESOLDEDECAISSABLE= "queue_solde_decaissable";
    public static final String QUEUEREFRESHBATCH     = "queue_refresh_batch";
    public static final String QUEUENOTIFICATION= "queue_notification";


    //pour fournir les donnes pour un rapport de tontine
    @Bean
    public Queue queueRapportTontine()
    {
        return  new Queue(QUEUERAPPORTTONTINE);
    }

    @Bean
    public Queue queueSoldeDecaissable()
    {
        return  new Queue(QUEUESOLDEDECAISSABLE);
    }
    @Bean
    public Queue queueRefreshBatch()
    {
        return  new Queue(QUEUEREFRESHBATCH );
    }
    @Bean
    public Queue queueNotification()
    {
        return  new Queue(QUEUENOTIFICATION);
    }
}
