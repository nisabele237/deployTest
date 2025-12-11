package com.tontine.userTontineservice.web.serviceRabbitMQ.messageData.consumerData;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InfoTontinePublish {

    private String idTontine;
    private String nomTontine;
    private String jourDateDebut;
    private String jourDateFin;
    private double montantCotiser; //montant a cotiser
    private String Beneficiaire;
    private double retenueCotisation;
    private double montantBeneficier;
    private double totalTourCotiser; //total tour a cotiser
    private double reste;
    private double totalPercu;
    private String numeroBeneficiaire;
    private String nomEntreprise;
    private List<ListCotisationPublish> listCotisationPublishes= new ArrayList<>();


}
