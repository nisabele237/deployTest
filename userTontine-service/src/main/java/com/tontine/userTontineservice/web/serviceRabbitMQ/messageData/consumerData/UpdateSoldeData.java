package com.tontine.userTontineservice.web.serviceRabbitMQ.messageData.consumerData;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateSoldeData {

    private String idTontine;
    private double montant; //montant qui a ete cotise
    private String idUserEncaissement; //user qui encaisse
    private String idUser;// User qui a cotise
    private double resteMontant; //reste d'argent a cotiser
    private String status; // pour differencier la remise d'un relica pour le solde du user et le virement d'un depot pour un user encaisseur
    private String statusTour;
}
