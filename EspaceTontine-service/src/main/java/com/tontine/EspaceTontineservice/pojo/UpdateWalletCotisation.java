package com.tontine.EspaceTontineservice.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateWalletCotisation {

    private String idUser;
    private double montantCotiser;
    private double ancienResteMontant;
    private String idTontine;
    private String nomUser;
    private String statusTour;


}
