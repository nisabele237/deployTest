package com.tontine.EspaceTontineservice.web.serviceRabbitMQ.config;


import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class QueueConfiguration {

    public static final String QUEUECREATEUSERTONTINE ="queue_create_user_tontine";
    public static final String QUEUEADDMEMBERTONTINE = "que_add_member_tontine";
    public static final String QUEUEDEPOT ="queue_depot";
    public static final String QUEUETONTINEUSER = "queue_tontine_user";
    public static final String QUEUEUSERVERIFY= "queue_user_verify";
    public static final String QUEUETONTINEGET= "queue_tontine_get";
    public static final String QUEUEUPDATETONTINE = "queue_update_tontine";
    public static final String QUEUENOMTONTINE = "queue_nom_tontine";
    public static final String QUEUEDELETETONTINE = "queue_delete_data";
    public static final String QUEUENOTIFICATION= "queue_notification";
    public static final String QUEUESOLDETOUSER = "queue_solde_user";
    public static final String QUEUEREFRESHBATCH     = "queue_refresh_batch";
    public static final String QUEUEIMAGETONTINE = "queue_image_tontine";
    public static final String QUEUEACTIVETONTINE = "queue_active_tontine";
    public static final String Queue_data_tontine= "queue_data_tontine";
    public static final String QUEUEUPATEWALLETCOTISATION = "queue_update_wallet";


    //queue de compensation
    public static final String QUEUECOMPENSATECHANGEROLEUSER = "queue_compensate_changeRoleUser"; // compensation avec le service pushNotification
    @Bean
    public Queue queueImageTontine()
    {
        return  new Queue(QUEUEIMAGETONTINE);
    }
    @Bean
    public Queue queueCreateUserTontine()
    {
        return  new Queue(QUEUECREATEUSERTONTINE);
    }

    @Bean
    public Queue queueAddMemberTontine()
    {
        return new Queue(QUEUEADDMEMBERTONTINE);
    }

    @Bean
    public Queue queueDepot()
    {
        return  new Queue(QUEUEDEPOT);
    }
    @Bean
    public Queue queueTontineUser()
    {
        return new Queue(QUEUETONTINEUSER);
    }

    @Bean
    public Queue queueUserVerify()
    {
        return new Queue(QUEUEUSERVERIFY);
    }

    @Bean
    public Queue queueTontineGet()
    {
        return  new Queue(QUEUETONTINEGET);
    }

    @Bean
    public Queue queueUpdateTontine()
    {
        return  new Queue(QUEUEUPDATETONTINE);
    }
    @Bean
    public Queue queueNomTontine()
    {
        return  new Queue(QUEUENOMTONTINE);
    }
    // QUEUE pour supprimer membre ou une tontine entierement
    @Bean
    public Queue queueDeleteTontine()
    {
        return  new Queue(QUEUEDELETETONTINE);
    }

    //pour fournir les donnes pour un rapport de tontine
    @Bean
    public Queue queueNotification()
    {
        return  new Queue(QUEUENOTIFICATION);
    }

    @Bean
    public Queue queueCompensateChangeRoleUser()
    {
        return  new Queue(QUEUECOMPENSATECHANGEROLEUSER);
    }

    @Bean
    public Queue queueSoldeToUser()
    {
        return  new Queue(QUEUESOLDETOUSER);
    }
    @Bean
    public Queue queueRefreshBatch()
    {
        return  new Queue(QUEUEREFRESHBATCH );
    }
    @Bean
    public Queue queueActiveTontine()
    {
        return  new Queue(QUEUEACTIVETONTINE);
    }
    @Bean
    public Queue queueDataTontine()
    {
        return  new Queue(Queue_data_tontine);
    }

    @Bean
    public Queue queueUpdateWalletCotisation()
    {
        return  new Queue(QUEUEUPATEWALLETCOTISATION);
    }

}

