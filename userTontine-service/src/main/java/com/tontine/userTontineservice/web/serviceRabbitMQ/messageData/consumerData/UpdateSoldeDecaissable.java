package com.tontine.userTontineservice.web.serviceRabbitMQ.messageData.consumerData;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateSoldeDecaissable {

    private String idUserEncaissement;
    private String idTontine;
    private double gain;
    private double montantDecaissable;


}
