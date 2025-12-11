package com.tontine.EspaceTontineservice.pojo;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ListCotisationData {
    private String idUser;
    private String nomUser;
    private double montant;
    private int date;//jour de l'annee en entier
    private String statut;

}
