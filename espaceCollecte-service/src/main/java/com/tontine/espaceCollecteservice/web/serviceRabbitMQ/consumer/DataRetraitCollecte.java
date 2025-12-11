package com.tontine.espaceCollecteservice.web.serviceRabbitMQ.consumer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataRetraitCollecte {

    private String idCollecte;
    private String idRetrait;
    private double montant;
    private String numero;
    private int jourDate;
    private String idUser;
    private String reference;
}
