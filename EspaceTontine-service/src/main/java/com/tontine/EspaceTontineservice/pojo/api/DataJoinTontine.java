package com.tontine.EspaceTontineservice.pojo.api;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@lombok.Data
@AllArgsConstructor
@NoArgsConstructor
public class DataJoinTontine {

    private String idEspaceTontine;
    private String numero;
    private String nom;
    private String idUser;
    private String idUserImage = "";


}
