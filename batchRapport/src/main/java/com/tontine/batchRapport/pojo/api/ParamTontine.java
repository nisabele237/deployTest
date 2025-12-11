package com.tontine.batchRapport.pojo.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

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
}
