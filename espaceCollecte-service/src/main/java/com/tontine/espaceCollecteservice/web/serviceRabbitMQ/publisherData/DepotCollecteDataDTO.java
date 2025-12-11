package com.tontine.espaceCollecteservice.web.serviceRabbitMQ.publisherData;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DepotCollecteDataDTO {

    private String idDepot;
    private String idCollecte;
    private String idUser;
    private double montant;
    private int dateJour;

}
