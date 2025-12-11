package detailTontineservice.web.rabbitmq.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Component;
import detailTontineservice.pojo.InfoTontinePublish;
import detailTontineservice.service.ServiceTontineDataImpl;
import detailTontineservice.web.rabbitmq.configuration.QueueConfiguration;

@Component
public class Consumer {
    
    @Autowired
    private ServiceTontineDataImpl dataService;

    @RabbitListener(queues = QueueConfiguration.Queue_tontine)
    public void receiveInfoRapport(InfoTontinePublish tontine)
    {
        //***A revoir.... pas de throw dans un consumer mais plutot gerer la compensation
        if(tontine.getJourDateFin()== 0 && tontine.getJourDateDebut()==0 && tontine.getDonneesTontine().isEmpty()){
            throw new EmptyResultDataAccessException("Données vides ou incompletes",1);
        }
        dataService.saveRapportTontine(tontine);
    }
}
