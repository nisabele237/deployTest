package com.tontine.batchRapport.pojo.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTontine {


    private String idUser;
    private String nomUser;
    private String numeroUser;
    private String nomTontine;
    private String description;
    private double montant;
    private int mois;
    private int jour;
    private int annee;
    private int heureDelais;
    private String image;
    private double amendeMontant;
    private int frequenceCotisation;


}
