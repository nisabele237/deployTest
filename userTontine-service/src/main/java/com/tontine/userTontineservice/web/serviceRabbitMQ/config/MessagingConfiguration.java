package com.tontine.userTontineservice.web.serviceRabbitMQ.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class MessagingConfiguration {

    public static final String TOPICEXCHANGE = "exchange.Tontine";
    public static final String ROUTING_KEY_CREATEUSERTONTINE =  "key.create_user_tontine";

    public static final String ROUTING_KEY_ADDMEMBERTONTINE =  "key.add_member_tontine";
    public static final String ROUTING_KEY_TONTINEUSER =  "key.tontine_user";
    public static final String ROUTING_KEY_USERVERIFY =  "key.user_verify";
    public static final String ROUTING_KEY_SOLDE_USER = "key.solde_user";
    public static final String ROUTING_KEY_NOM_TONTINE = "key.nom_tontine";
    public static final String ROUTING_KEY_DELETE_tontine = "key.delete_tontine";
    public static final String ROUTING_KEY_RESTE_MONTANT= "key.reste_montant";
    public static final String ROUTING_KEY_RETRAIT_UPDATE =  "key.retrait_update";
    public static final String ROUTING_KEY_SOLDE_DECAISSABLE = "key.solde_decaissable";
    public static final String ROUTING_KEY_IMAGE_TONTINE = "key.image_tontine";
    public static final String ROUTING_KEY_ACTIVE_TONTINE = "key.active_tontine";

    public static final String ROUTING_KEY_VERIFY_MONTANT =  "key.verify_montant";
    public static final String ROUTING_UPDATE_INFOUSER =  "key.update_infoUser";
    public static final String ROUTING_KEY_IFUSEREXIST =  "key.if_user_exist";

    public static final String ROUTING_KEY_SENDCOLLECTTOUSER=  "key.sendCollect_to_user";
    public static final String ROUTING_KEY_DATAUSER=  "key.data_user";
    public static final String ROUTING_KEY_UPDATECOLLECTE=  "key.update_collecte";
    public static final String ROUTING_KEY_UPDATECOLLECTEUser=  "key.update_collecteUser";
    public static final String ROUTING_KEY_UPDATEWALLETCOTISATION=  "key.update_wallet_cotisation";


    @Bean
    public TopicExchange topicExchange()
    {
        return  new TopicExchange(TOPICEXCHANGE);
    }


    @Bean
    public Declarables topicExchangeBindings(TopicExchange topicExchange,
                                             Queue queueCreateUserTontine,
                                             Queue queueAddMemberTontine,
                                             Queue queueTontineUser,
                                             Queue queueUserVerify, Queue queueSoldeToUser,
                                             Queue queueNomTontine,Queue queueDeleteTontine,
                                             Queue queueResteMontant,
                                             Queue queueRetraitUpdate, Queue queueSoldeDecaissable,
                                             Queue queueImageTontine, Queue queueMontantVerify,
                                             Queue queueActiveTontine, Queue queueUpdateInfoUser, Queue queueIfUserExist, Queue queueSendCollectToUser,
                                             Queue queueDataUser,Queue queueUpdateCollecte,Queue queueUpdateCollecteUser,
                                             Queue queueUpdateWalletCotisation)
    {
        return new Declarables(
                BindingBuilder.bind(queueCreateUserTontine).to(topicExchange).with(ROUTING_KEY_CREATEUSERTONTINE), // binding avec le service Espace-tontine
                BindingBuilder.bind(queueAddMemberTontine).to(topicExchange).with(ROUTING_KEY_ADDMEMBERTONTINE), // binding avec le service Espace-tontine
                BindingBuilder.bind(queueTontineUser).to(topicExchange).with(ROUTING_KEY_TONTINEUSER), // binding avec le service Espace-tontine
                BindingBuilder.bind(queueUserVerify).to(topicExchange).with(ROUTING_KEY_USERVERIFY), // binding avec le service Espace-tontine
                BindingBuilder.bind(queueSoldeToUser).to(topicExchange).with(ROUTING_KEY_SOLDE_USER), // binding avec le service Depot
                BindingBuilder.bind(queueNomTontine).to(topicExchange).with(ROUTING_KEY_NOM_TONTINE), // binding avec le service Espace-tontine
                BindingBuilder.bind(queueDeleteTontine).to(topicExchange).with(ROUTING_KEY_DELETE_tontine),// binding avec le service Espace-tontine
                BindingBuilder.bind(queueResteMontant).to(topicExchange).with(ROUTING_KEY_RESTE_MONTANT), // binding avec le service User
                BindingBuilder.bind(queueRetraitUpdate).to(topicExchange).with(ROUTING_KEY_RETRAIT_UPDATE),// binding avec le service user-tontine
                BindingBuilder.bind(queueSoldeDecaissable).to(topicExchange).with(ROUTING_KEY_SOLDE_DECAISSABLE),
                BindingBuilder.bind(queueImageTontine).to(topicExchange).with(ROUTING_KEY_IMAGE_TONTINE), // binding avec le service Espace-tontine
                BindingBuilder.bind(queueActiveTontine).to(topicExchange).with(ROUTING_KEY_ACTIVE_TONTINE), // binding avec le service Espace-tontine
                BindingBuilder.bind(queueMontantVerify).to(topicExchange).with(ROUTING_KEY_VERIFY_MONTANT), //route de compensation avec le service retrait
                BindingBuilder.bind(queueUpdateInfoUser).to(topicExchange).with(ROUTING_UPDATE_INFOUSER), //route de compensation avec le service retrait
                BindingBuilder.bind(queueIfUserExist).to(topicExchange).with(ROUTING_KEY_IFUSEREXIST), //pour verifier si le user existe dans la BD
                BindingBuilder.bind(queueSendCollectToUser).to(topicExchange).with(ROUTING_KEY_SENDCOLLECTTOUSER), //pour envoyer la collecte vers le User
                BindingBuilder.bind(queueDataUser).to(topicExchange).with(ROUTING_KEY_DATAUSER),
                BindingBuilder.bind(queueUpdateCollecte).to(topicExchange).with(ROUTING_KEY_UPDATECOLLECTE),
                BindingBuilder.bind(queueUpdateCollecteUser).to(topicExchange).with(ROUTING_KEY_UPDATECOLLECTEUser),
                BindingBuilder.bind(queueUpdateWalletCotisation).to(topicExchange).with(ROUTING_KEY_UPDATEWALLETCOTISATION)


        );
    }
    @Bean
    public MessageConverter converter()
    {
        return new Jackson2JsonMessageConverter();
    }

    //personalisation de la config rabbit
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(converter());
        factory.setPrefetchCount(0); //traiter un message par consomer pour les consomer concurrent
        factory.setConcurrentConsumers(3); //initialiser 5 consomurs par queue au demarrage
        factory.setMaxConcurrentConsumers(10);

        return factory;

    }

    //en cas d'exception, faire juste 3 publish et ensuite passee a l'intercepteur pour passer a une autre action
    //le recover de l'interceptor sera appele si les 3 tentives echoues
/*    @Bean
    public StatefulRetryOperationsInterceptor messageRetryInterceptor(){
        return RetryInterceptorBuilder.StatefulRetryInterceptorBuilder
                .stateful()
                .maxAttempts(3)
                .backOffOptions(
                      1000,
                        2,
                       5000
                )
                .recoverer(new RejectAndDontRequeueRecoverer())
                .build();
    }*/


   /* @Bean
    public MessageRecoverer messageRecoverer(RabbitTemplate template, AppProperties properties, ObjectMapper objectMapper){
        return new ErrorMessageResolver(
                template,
                properties,
                messageConverter(objectMapper)
        );
    }*/

    @Bean
    public AmqpTemplate template(ConnectionFactory connectionFactory)
    {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setConnectionFactory(connectionFactory);
        rabbitTemplate.setMessageConverter(converter());
        rabbitTemplate.setReplyTimeout(100000000000000L);
        rabbitTemplate.setReceiveTimeout(100000000000000L);

        return rabbitTemplate;
    }


}
