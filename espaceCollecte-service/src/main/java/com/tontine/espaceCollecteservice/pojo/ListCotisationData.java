package com.tontine.espaceCollecteservice.pojo;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ListCotisationData {

    private String idUser;
    private String nomUser;
    private double montant;
    private int date;//jour de l'annee en entier
    private TypeStatut statut;

}
