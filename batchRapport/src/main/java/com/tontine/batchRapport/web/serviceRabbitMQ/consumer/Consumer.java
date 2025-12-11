package com.tontine.batchRapport.web.serviceRabbitMQ.consumer;

import com.tontine.batchRapport.service.EspaceTontineServiceImpl;
import com.tontine.batchRapport.web.serviceRabbitMQ.config.QueueConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
@Slf4j
public class Consumer {

    @Autowired
    private EspaceTontineServiceImpl espaceTontineService;
    @RabbitListener(queues = QueueConfiguration.QUEUEREFRESHBATCH)
    public void consumeDepotTontine(String idTontine)
    {

        log.warn("Actualisation manuelle: heure ->  ......"+ LocalDateTime.now().getHour());
        espaceTontineService.getRapportByIdTontine(idTontine);
    }

}
