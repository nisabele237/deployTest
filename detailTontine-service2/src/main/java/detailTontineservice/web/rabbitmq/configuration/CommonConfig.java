package detailTontineservice.web.rabbitmq.configuration;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.MessageConverter;
import com.fasterxml.jackson.databind.ObjectMapper;
@Configuration
public class CommonConfig {
    public static final String TOPICEXCHANGE = "exchange.Tontine";

        public static final String routing_key="key.rapport_tontine";
    public static final String ROUTING_KEY_DATADEPOT =  "key.data_depot";
    public static final String ROUTING_KEY_DATARETRAIT=  "key.data_retrait";
    public static final String ROUTING_KEY_DATATONTINE=  "key.data_tontine";
    public static final String ROUTING_KEY_DATAUSER=  "key.data_user";



    @Bean
    public MessageConverter jsonMessageConverter(){

        return new Jackson2JsonMessageConverter();
    }

    //personalisation de la config rabbit
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        factory.setPrefetchCount(0); //traiter un message par consomer pour les consomer concurrent
        factory.setConcurrentConsumers(3); //initialiser 5 consomurs par queue au demarrage
        factory.setMaxConcurrentConsumers(10);

        return factory;

    }

    @Bean
    public AmqpTemplate template(ConnectionFactory connectionFactory)
    {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        rabbitTemplate.setReplyTimeout(900000000L);
        rabbitTemplate.setReceiveTimeout(900000000L);

        return rabbitTemplate;
    }
    @Bean
        public TopicExchange exchange() {
            return new TopicExchange(TOPICEXCHANGE);
        }

     @Bean
    public Declarables topicExchangeBindings(TopicExchange topicExchange, Queue queueRapportTontine,
                                             Queue queueDataDepot, Queue queueDataRetrait,Queue queueDataTontine,
                                             Queue queueDataUser)
    {
        return new Declarables(
                BindingBuilder.bind(queueRapportTontine).to(topicExchange).with(routing_key),
                BindingBuilder.bind(queueDataDepot).to(topicExchange).with(ROUTING_KEY_DATADEPOT),
                BindingBuilder.bind(queueDataRetrait).to(topicExchange).with(ROUTING_KEY_DATARETRAIT),
                BindingBuilder.bind(queueDataTontine).to(topicExchange).with(ROUTING_KEY_DATATONTINE),
                BindingBuilder.bind(queueDataUser).to(topicExchange).with(ROUTING_KEY_DATAUSER)





        );
    }
}
