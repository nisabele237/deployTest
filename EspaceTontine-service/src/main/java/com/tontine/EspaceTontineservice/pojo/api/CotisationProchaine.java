package com.tontine.EspaceTontineservice.pojo.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CotisationProchaine { //servira a renvoyer les donnees au niveau du Home de l'application pour les cotisation avenir
    private String nomTontine;
    private double montant;
    private int heureDelais;
    private int jour;
    private String mois;
    private int annee;
    private String idTontine;
}
