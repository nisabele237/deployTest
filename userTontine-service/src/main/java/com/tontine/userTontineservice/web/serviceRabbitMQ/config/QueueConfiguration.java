package com.tontine.userTontineservice.web.serviceRabbitMQ.config;


import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QueueConfiguration {

    public static final String QUEUECREATEUSERTONTINE ="queue_create_user_tontine";
    public static final String QUEUEADDMEMBERTONTINE = "que_add_member_tontine";
    public static final String QUEUETONTINEUSER = "queue_tontine_user";
    public static final String QUEUEUSERVERIFY= "queue_user_verify";
    public static final String QUEUESOLDETOUSER = "queue_solde_user";
    public static final String QUEUENOMTONTINE = "queue_nom_tontine";
    public static final String QUEUEDELETETONTINE = "queue_delete_data";
    public static final String QUEUERESTEMONTANT= "queue_reste_montant";
    public static final String QUEUERETRAITUPDATE ="queue_retrait_update";
    public static final String QUEUESOLDEDECAISSABLE= "queue_solde_decaissable";
    public static final String QUEUEIMAGETONTINE = "queue_image_tontine";
    public static final String QUEUEACTIVETONTINE = "queue_active_tontine";

    public static final String QUEUEMONTANTVERIFY = "queue_montant_verify";
    public static final String QUEUEUPDATEINFOUSER = "queue_update_infoUser";
    public static final String QUEUEIFUSEREXIST ="queue_if_user_exist";
    public static final String QUEUESENDCOLLECTTOUSER ="queue_sendCollect_to_user";

    public static final String Queue_data_user= "queue_data_user";
    public static final String QUEUEUPDATECOLLECTE ="queue_update_collecte";
    public static final String QUEUEUPDATECOLLECTEUSER ="queue_update_collecteUser";
    public static final String QUEUEUPATEWALLETCOTISATION = "queue_update_wallet";


    @Bean
    public Queue queueUpdateCollecteUser()
    {
        return  new Queue(QUEUEUPDATECOLLECTEUSER);
    }

    @Bean
    public Queue queueUpdateWalletCotisation()
    {
        return  new Queue(QUEUEUPATEWALLETCOTISATION);
    }

    @Bean
    public Queue queueUpdateCollecte()
    {
        return  new Queue(QUEUEUPDATECOLLECTE);
    }

    //utiliser pour verifier l'argent decaissable du Use
    @Bean
    public Queue queueMontantVerify()
    {
        return  new Queue(QUEUEMONTANTVERIFY);
    }
    // QUEUE pour supprimer membre ou une tontine entierement
    @Bean
    public Queue queueDeleteTontine()
    {
        return  new Queue(QUEUEDELETETONTINE);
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
    public Queue queueSoldeToUser()
    {
        return  new Queue(QUEUESOLDETOUSER);
    }
    @Bean
    public Queue queueNomTontine()
    {
        return  new Queue(QUEUENOMTONTINE);
    }

    @Bean
    public Queue queueResteMontant()
    {
        return  new Queue(QUEUERESTEMONTANT);
    }

    // utiliser avec le service retrait pour mettre a jpur le solde du user apres un retrait
    @Bean
    public Queue queueRetraitUpdate()
    {
        return  new Queue(QUEUERETRAITUPDATE);
    }

    //pour mettre a jour le solde decaissable venant du service batch-rapport
    @Bean
    public Queue queueSoldeDecaissable()
    {
        return  new Queue(QUEUESOLDEDECAISSABLE);
    }

    @Bean
    public Queue queueImageTontine()
    {
        return  new Queue(QUEUEIMAGETONTINE);
    }
    @Bean
    public Queue queueActiveTontine()
    {
        return  new Queue(QUEUEACTIVETONTINE);
    }

    @Bean
    public Queue queueUpdateInfoUser()
    {
        return  new Queue(QUEUEUPDATEINFOUSER);
    }
    @Bean
    public Queue queueIfUserExist()
    {
        return  new Queue(QUEUEIFUSEREXIST);
    }
    @Bean
    public Queue queueDataUser()
    {
        return  new Queue(Queue_data_user);
    }
    @Bean
    public Queue queueSendCollectToUser()
    {
        return  new Queue(QUEUESENDCOLLECTTOUSER);
    }
    //utiliser pour enregister le retrait dans le User


}
