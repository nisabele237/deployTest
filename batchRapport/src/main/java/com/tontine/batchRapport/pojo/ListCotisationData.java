package com.tontine.batchRapport.pojo;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ListCotisationData {
    private String idUser;
    private String nomUser;
    private double montant;
    private int date; //jour de la date de l'annee
    private String statut;

}
