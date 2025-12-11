package com.tontine.userTontineservice.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

//class content des infos qui seront renvoyer lors de la demande du solde d'un User
@AllArgsConstructor
@Data
@NoArgsConstructor
public class SoldeTontine {

    private String idTontine;
    private String nom;
    private String solde;
    private String image;

    private LocalDate date;

}
