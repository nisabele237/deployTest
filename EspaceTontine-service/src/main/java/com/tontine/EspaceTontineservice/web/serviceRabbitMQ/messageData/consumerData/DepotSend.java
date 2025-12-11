package com.tontine.EspaceTontineservice.web.serviceRabbitMQ.messageData.consumerData;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class DepotSend {

    private String id;
    private double montant;
    private String numeroExp;
    private String userTontineId;
    private String espaceTontineDepotId;
    private int year;
    private int month;
    private int day;
    private double resteMontant;
    private String idUserEncaissement;
    private String statusTour;

}
