package com.tontine.EspaceTontineservice.pojo.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Date;

//permettant de fournir certaines donnees de la tontine a l'app
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParamTontine {
    String idTontine;
    String idImage;
    String nomTontine;
    int nombreUser;
    double montantTontine;
    String descripion;
    int frequenceCotisation;
    int heureDelais;
    double montantAmende;
    LocalDate dateDebut;
    String idUserPrimary;

    public ParamTontine(String idTontine, String idImage, String nomTontine, int nombreUser, double montantTontine, String descripion, int frequenceCotisation, int heureDelais, double montantAmende, LocalDate dateDebut) {
        this.idTontine = idTontine;
        this.idImage = idImage;
        this.nomTontine = nomTontine;
        this.nombreUser = nombreUser;
        this.montantTontine = montantTontine;
        this.descripion = descripion;
        this.frequenceCotisation = frequenceCotisation;
        this.heureDelais = heureDelais;
        this.montantAmende = montantAmende;
        this.dateDebut = dateDebut;
    }
}
