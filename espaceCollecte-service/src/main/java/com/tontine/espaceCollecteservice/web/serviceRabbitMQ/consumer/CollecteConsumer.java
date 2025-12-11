package com.tontine.espaceCollecteservice.web.serviceRabbitMQ.consumer;

import com.tontine.espaceCollecteservice.service.EspaceCollecteServiceImpl;
import com.tontine.espaceCollecteservice.web.serviceRabbitMQ.config.QueueConfiguration;
import com.tontine.espaceCollecteservice.web.serviceRabbitMQ.publisherData.DepotCollecteDataDTO;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class CollecteConsumer {
    @Autowired
    EspaceCollecteServiceImpl espaceCollecteService;

    @RabbitListener(queues = QueueConfiguration.QUEUEIFCOLLECTEEXIST)
    public String consumeIdCollecte(String idCollecte)
    {
        return espaceCollecteService.idCollecetExist(idCollecte);
    }

    @RabbitListener(queues = QueueConfiguration.QUEUEDEPOTCOLLECTE)
    public void consumeDepotCollecte(DepotCollecteDataDTO depotCollecteDataDTO)
    {
         espaceCollecteService.depotCollecte(depotCollecteDataDTO);
    }

    @RabbitListener(queues = QueueConfiguration.QUEUERETRAITCOLLECTE)
    public void consumeRetraitCollecte(DataRetraitCollecte dataRetraitCollecte)
    {
        espaceCollecteService.retraitCollecte(dataRetraitCollecte);
    }

    @RabbitListener(queues = QueueConfiguration.QUEUEVERIFYSOLDECOLLECTE)
    public String consumeVerifySolde(List<String> dataCollecte)
    {
        return espaceCollecteService.verifierSoldeCollecte(dataCollecte);
    }


}