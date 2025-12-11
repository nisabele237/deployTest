package com.tontine.batchRapport.service;

import com.mongodb.MongoSocketException;
import com.mongodb.MongoSocketOpenException;
import com.mongodb.MongoTimeoutException;
import com.netflix.discovery.converters.Auto;
import com.tontine.batchRapport.dao.EspaceCollecteRepository;
import com.tontine.batchRapport.entities.EspaceCollecte;
import com.tontine.batchRapport.entities.EspaceTontine;
import com.tontine.batchRapport.pojo.Notification;
import com.tontine.batchRapport.web.serviceRabbitMQ.config.MessagingConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@Slf4j
public class EspaceCollecteServiceImpl implements EspaceCollecteService {


    @Autowired
    EspaceCollecteRepository espaceCollecteRepository;

    @Autowired
    RabbitTemplate rabbitTemplate;

    @Transactional
    @Override
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class, MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void checkCollecte() {

        log.info("********* Debut execution collecte **********");
        Optional<List<EspaceCollecte>> espaceCollectes= espaceCollecteRepository.findByActivated(true);
        LocalDate date = LocalDate.now();

        espaceCollectes.get().forEach(

                p->{
                    if (p.getJourDelais() > date.getDayOfYear()) {

                        notificationMessage("rappel",p);
                    }
                }
        );

        log.info("********* Fin execution collecte **********");


    }



    //formatage du message pour envoyer au service PushNotification
    public void notificationMessage(String tag,EspaceCollecte espaceCollecte) {

        String titreNotification= "";
        String message= "";
        List<String> destinataires= new ArrayList<>(); //contenant la liste des id
        int jourRestant = espaceCollecte.getJourDelais() - LocalDate.now().getDayOfYear();
        if (tag.equals("rappel"))
        {
            titreNotification = "Rappel Collecte \uD83E\uDD29\uD83E\uDD29 ";
            message = "Une semaine vient de s'ecrouler dans la collecte <<"+espaceCollecte.getNom()+">> et il vous reste "+jourRestant+" jours pour terminer votre epargne \uD83E\uDD1D";

        }


        //obtenir les id de tous les users de la tontine
        espaceCollecte.getAccessibiliteUser().forEach(
                (k,v)->{
                    destinataires.add(k);
                }
        );

        //send
        Notification notification= new Notification(titreNotification,message,destinataires);
        rabbitTemplate.convertAndSend(MessagingConfiguration.TOPICEXCHANGE,MessagingConfiguration.ROUTING_KEY_NOTIFICATION,
                notification);
    }
}
