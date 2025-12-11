package detailTontineservice.web.rabbitmq.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.amqp.core.Queue;

@Configuration
public class QueueConfiguration {
    public static final String Queue_tontine= "queue_rapport_tontine";
    public static final String Queue_data_Depot= "queue_data_depot";
    public static final String Queue_data_Retrait= "queue_data_retrait";
    public static final String Queue_data_tontine= "queue_data_tontine";
    public static final String Queue_data_user= "queue_data_user";


    //pour fournir les donnes pour un rapport de tontine
    @Bean
    public Queue queueRapportTontine()
    {
        return  new Queue(Queue_tontine);
    }

    @Bean
    public Queue queueDataDepot()
    {
        return  new Queue(Queue_data_Depot);
    }

    @Bean
    public Queue queueDataRetrait()
    {
        return  new Queue(Queue_data_Retrait);
    }

    @Bean
    public Queue queueDataTontine()
    {
        return  new Queue(Queue_data_tontine);
    }

    @Bean
    public Queue queueDataUser()
    {
        return  new Queue(Queue_data_user);
    }
}
