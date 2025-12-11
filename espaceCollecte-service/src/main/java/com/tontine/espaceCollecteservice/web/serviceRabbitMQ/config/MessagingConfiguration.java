package com.tontine.espaceCollecteservice.web.serviceRabbitMQ.config;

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
    public static final String ROUTING_KEY_IFUSEREXIST =  "key.if_user_exist";
    public static final String ROUTING_KEY_IFCOLLECTEEXIST =  "key.if_collecte_exist";
    public static final String ROUTING_KEY_SENDCOLLECTTOUSER=  "key.sendCollect_to_user";
    public static final String ROUTING_KEY_DEPOTCOLLECTE =  "key.depot_collecte";

    public static final String ROUTING_KEY_RETRAITCOLLECTE =  "key.retrait_collecte";
    public static final String ROUTING_KEY_VERIFYSOLDECOLLECTE =  "key.verifySolde_collecte";
    public static final String ROUTING_KEY_UPDATECOLLECTE=  "key.update_collecte";
    public static final String ROUTING_KEY_UPDATECOLLECTEUser=  "key.update_collecteUser";
    public static final String ROUTING_KEY_NOTIFICATION = "key.notification";

    @Bean
    public TopicExchange topicExchange()
    {
        return  new TopicExchange(TOPICEXCHANGE);
    }


    @Bean
    public Declarables topicExchangeBindings(TopicExchange topicExchange, Queue queueIfUserExist,
                                             Queue queueSendCollectToUser,Queue queueIfCollecteExist,Queue queueDepotCollecte,
                                             Queue queueRetraitCollecte,Queue queueVerifySoldeCollecte,
                                             Queue queueUpdateCollecte,Queue queueUpdateCollecteUser, Queue queueNotification)
    {
        return new Declarables(
                BindingBuilder.bind(queueIfUserExist).to(topicExchange).with(ROUTING_KEY_IFUSEREXIST), //pour verifier si le user existe dans la BD
                BindingBuilder.bind(queueSendCollectToUser).to(topicExchange).with(ROUTING_KEY_SENDCOLLECTTOUSER), //pour envoyer la collecte vers le User
                BindingBuilder.bind(queueIfCollecteExist).to(topicExchange).with(ROUTING_KEY_IFCOLLECTEEXIST), //pour verifier si la collecte existe dans la BD
                BindingBuilder.bind(queueDepotCollecte).to(topicExchange).with(ROUTING_KEY_DEPOTCOLLECTE), //pour verifier si la collecte existe dans la BD
                BindingBuilder.bind(queueRetraitCollecte).to(topicExchange).with(ROUTING_KEY_RETRAITCOLLECTE), //pour verifier si la collecte existe dans la BD
                BindingBuilder.bind(queueVerifySoldeCollecte).to(topicExchange).with(ROUTING_KEY_VERIFYSOLDECOLLECTE), //pour verifier si la collecte existe dans la BD
                BindingBuilder.bind(queueUpdateCollecte).to(topicExchange).with(ROUTING_KEY_UPDATECOLLECTE),
                BindingBuilder.bind(queueUpdateCollecteUser).to(topicExchange).with(ROUTING_KEY_UPDATECOLLECTEUser),
                BindingBuilder.bind(queueNotification).to(topicExchange).with(ROUTING_KEY_NOTIFICATION)//avec le service pushNotification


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
        rabbitTemplate.setMessageConverter(converter());
        rabbitTemplate.setReplyTimeout(90000000L);
        rabbitTemplate.setReceiveTimeout(90000000L);
        return rabbitTemplate;
    }


}
