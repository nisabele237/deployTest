package com.tontine.userTontineservice.web.serviceRabbitMQ.messageData.consumerData;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//utiliser pour certaines donnees de la tontine qui vont transister sur rabbit
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PartTontineData {

    private String id;
    private String nomTontine;
    private String description;
    private String image;
    private String amendeMontant;

}
