package com.tontine.userTontineservice.web.serviceRabbitMQ.messageData.consumerData;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@AllArgsConstructor
@NoArgsConstructor
@Data
public class ListCotisationPublish {
    private String nomUser;
    private double montant;
    private String jourDate; //correspond au jour de l'annee qui servira a obtenir la date
    private String Statut;

}

//cotisation
//infoTontine
