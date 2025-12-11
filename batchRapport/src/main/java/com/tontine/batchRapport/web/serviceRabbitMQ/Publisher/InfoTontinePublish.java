package com.tontine.batchRapport.web.serviceRabbitMQ.Publisher;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InfoTontinePublish {

    private String idTontine; //id de la tontine
    private String nomTontine;
    private int jourDateDebut;
    private int jourDateFin;
    private double montantCotiser; //montant a cotiser
    private String beneficiaire;
    private double retenueCotisation;
    private double montantBeneficier;
    private double totalTourCotiser; //total tour a cotiser
    private double reste;
    private double totalPercu;
    private String numeroBeneficiaire;
    private String nomEntreprise;
    private List<ListCotisationPublish> donneesTontine;


}
