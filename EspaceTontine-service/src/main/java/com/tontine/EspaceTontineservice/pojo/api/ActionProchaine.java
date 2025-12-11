package com.tontine.EspaceTontineservice.pojo.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ActionProchaine { //donnee pour la partie action a venir de l'application

    private String nomTontine;
    private String idImage;
    private double montant;
    private int jourRestant;
    private int heureRestante;
    private String nomBeneficiaire;
    private String idTontine;
    private String urlImage;

}
