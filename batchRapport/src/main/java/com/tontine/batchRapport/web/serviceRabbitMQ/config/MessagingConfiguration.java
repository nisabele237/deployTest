package com.tontine.batchRapport.web.serviceRabbitMQ.config;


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

    public static final String ROUTING_KEY_RAPPORT_TONTINE = "key.rapport_tontine";
    public static final String ROUTING_KEY_SOLDE_DECAISSABLE = "key.solde_decaissable";
    public static final String ROUTING_KEY_REFRESH_BATCH = "key.refresh_batch";
    public static final String ROUTING_KEY_NOTIFICATION = "key.notification";


    @Bean
    public TopicExchange topicExchange()
    {
        return  new TopicExchange(TOPICEXCHANGE);
    }


    @Bean
    public Declarables topicExchangeBindings(TopicExchange topicExchange,
                                             Queue queueSoldeDecaissable,
                                             Queue queueRapportTontine, Queue queueRefreshBatch,
                                             Queue queueNotification)
    {
        return new Declarables(
                BindingBuilder.bind(queueRapportTontine).to(topicExchange).with(ROUTING_KEY_RAPPORT_TONTINE),//Binding avec le service detail-tontine
                BindingBuilder.bind(queueSoldeDecaissable).to(topicExchange).with(ROUTING_KEY_SOLDE_DECAISSABLE), //    //pour mettre a jour le solde decaissable venant dans le service user
                BindingBuilder.bind(queueRefreshBatch).to(topicExchange).with(ROUTING_KEY_REFRESH_BATCH),//mettre a jour une tontine lorsque le service batch ne l'a pas fait
                BindingBuilder.bind(queueNotification).to(topicExchange).with(ROUTING_KEY_NOTIFICATION)//Envoyer les notifications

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
        rabbitTemplate.setMessageConverter(converter());
        rabbitTemplate.setReplyTimeout(500000L);
        rabbitTemplate.setReceiveTimeout(500000L);
        return rabbitTemplate;
    }


}
