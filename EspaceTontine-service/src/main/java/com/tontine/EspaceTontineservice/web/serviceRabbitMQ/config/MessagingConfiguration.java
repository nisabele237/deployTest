package com.tontine.EspaceTontineservice.web.serviceRabbitMQ.config;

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
    public static final String ROUTING_KEY_CREATE_DEPOT =  "key.create_depot";
    public static final String ROUTING_KEY_TONTINEUSER =  "key.tontine_user";

    public static final String ROUTING_KEY_USERVERIFY =  "key.user_verify";
    public static final String ROUTING_KEY_GET_TONTINE =  "key.get_tontine";
    public static final String ROUTING_KEY_UPDATE_TONTINE = "key.update_tontine";
    public static final String ROUTING_KEY_NOM_TONTINE = "key.nom_tontine";
    public static final String ROUTING_KEY_DELETE_tontine = "key.delete_tontine";
    public static final String ROUTING_KEY_NOTIFICATION = "key.notification";
    //donnee pour une transaction compensatoire
    public static final String ROUTING_KEY_COMPENSATE_CHANGEROLEUSER= "key.compensate_changeRoleUser"; //transaction avec le service pushNotification
    public static final String ROUTING_KEY_SOLDE_USER = "key.solde_user";
    public static final String ROUTING_KEY_REFRESH_BATCH = "key.refresh_batch";
    public static final String ROUTING_KEY_IMAGE_TONTINE = "key.image_tontine";
    public static final String ROUTING_KEY_ACTIVE_TONTINE = "key.active_tontine";
    public static final String ROUTING_KEY_DATATONTINE=  "key.data_tontine";
    public static final String ROUTING_KEY_UPDATEWALLETCOTISATION=  "key.update_wallet_cotisation";

    @Bean
    public TopicExchange topicExchange()
    {
        return  new TopicExchange(TOPICEXCHANGE);
    }

    @Bean
    public Declarables topicExchangeBindings(TopicExchange topicExchange,
                                             Queue queueCreateUserTontine, Queue queueAddMemberTontine,
                                             Queue queueDepot, Queue queueTontineUser,
                                             Queue queueUserVerify, Queue queueTontineGet,
                                             Queue queueUpdateTontine, Queue queueNomTontine,
                                             Queue queueDeleteTontine, Queue queueNotification,
                                             Queue queueCompensateChangeRoleUser,Queue queueActiveTontine,
                                             Queue queueSoldeToUser, Queue queueRefreshBatch,Queue queueImageTontine,
                                             Queue queueDataTontine,Queue queueUpdateWalletCotisation)
    {

        return new Declarables(

                BindingBuilder.bind(queueCreateUserTontine).to(topicExchange).with(ROUTING_KEY_CREATEUSERTONTINE),// binding avec le service User
                BindingBuilder.bind(queueAddMemberTontine).to(topicExchange).with(ROUTING_KEY_ADDMEMBERTONTINE),//avec le service User
                BindingBuilder.bind(queueDepot).to(topicExchange).with(ROUTING_KEY_CREATE_DEPOT),//avec le service depot
                BindingBuilder.bind(queueTontineUser).to(topicExchange).with(ROUTING_KEY_TONTINEUSER),//avec le service User
                BindingBuilder.bind(queueUserVerify).to(topicExchange).with(ROUTING_KEY_USERVERIFY),//avec le service User
                BindingBuilder.bind(queueTontineGet).to(topicExchange).with(ROUTING_KEY_GET_TONTINE),//avec le service Depot
                BindingBuilder.bind(queueUpdateTontine).to(topicExchange).with(ROUTING_KEY_UPDATE_TONTINE), //avec le service Depot
                BindingBuilder.bind(queueNomTontine).to(topicExchange).with(ROUTING_KEY_NOM_TONTINE), //avec le service User
                BindingBuilder.bind(queueDeleteTontine).to(topicExchange).with(ROUTING_KEY_DELETE_tontine), //avec le service User
                BindingBuilder.bind(queueNotification).to(topicExchange).with(ROUTING_KEY_NOTIFICATION),//avec le service pushNotification
                BindingBuilder.bind(queueSoldeToUser).to(topicExchange).with(ROUTING_KEY_SOLDE_USER), // binding avec le service User
                BindingBuilder.bind(queueActiveTontine).to(topicExchange).with(ROUTING_KEY_ACTIVE_TONTINE), // binding avec le service user-tontine
                BindingBuilder.bind(queueImageTontine).to(topicExchange).with(ROUTING_KEY_IMAGE_TONTINE), // binding avec le service Espace-tontine
                BindingBuilder.bind(queueDataTontine).to(topicExchange).with(ROUTING_KEY_DATATONTINE),
                BindingBuilder.bind(queueUpdateWalletCotisation).to(topicExchange).with(ROUTING_KEY_UPDATEWALLETCOTISATION),

                //queue de compensation
                BindingBuilder.bind(queueCompensateChangeRoleUser).to(topicExchange).with(ROUTING_KEY_COMPENSATE_CHANGEROLEUSER),//avec le service pushNotification
                BindingBuilder.bind(queueRefreshBatch).to(topicExchange).with(ROUTING_KEY_REFRESH_BATCH)//mettre a jour une tontine lorsque le service batch ne l'a pas fait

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
