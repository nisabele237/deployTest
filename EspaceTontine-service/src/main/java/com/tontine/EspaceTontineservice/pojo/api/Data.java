package com.tontine.EspaceTontineservice.pojo.api;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@lombok.Data
@AllArgsConstructor
@NoArgsConstructor
public class Data {

    private String idEspaceTontine;
    private String idUserPrimary;
    private String numero;
    private String nom;
    private String idUser;
    private String idUserImage = "";
    private String newRole;

}
