package com.tontine.EspaceTontineservice.pojo;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ListCotisationDataSend {
    private String idUser;
    private String nomUser;
    private double montant;
    private LocalDate date;//jour de l'annee en entier
    private String statut;

}
