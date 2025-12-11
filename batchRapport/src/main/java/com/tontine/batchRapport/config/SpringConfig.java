package com.tontine.batchRapport.config;

import com.tontine.batchRapport.service.EspaceCollecteServiceImpl;
import com.tontine.batchRapport.service.EspaceTontineServiceImpl;
import lombok.extern.java.Log;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.concurrent.TimeUnit;

@Configuration
@EnableScheduling
@Slf4j
public class SpringConfig {

    @Autowired
    EspaceTontineServiceImpl espaceTontineService;
    @Autowired
    EspaceCollecteServiceImpl espaceCollecteService;


    //planification de la tache pour envoyer le rapport le rapport
    //@Scheduled(fixedDelay = 62, timeUnit = TimeUnit.DAYS)
    @Scheduled(cron = "0 0 * * * *",  zone = "Europe/Paris")
    public void scheduleFixedDelay()
    {
        espaceTontineService.getRapportTontine(); //generation du rapport de la tontine et mise a jour des donnees de la tontine

        // mise a jour des donnees de la tontine
    }

    @Scheduled(cron = "@midnight",  zone = "Europe/Paris")
    public void scheduleFixedDelayForCollecte()
    {
        log.info("schedule collecte execute once more per days");
        //espaceCollecteService.checkCollecte();

        // mise a jour des donnees de la tontine
    }



}
