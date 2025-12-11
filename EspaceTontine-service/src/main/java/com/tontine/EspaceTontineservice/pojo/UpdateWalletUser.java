package com.tontine.EspaceTontineservice.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UpdateWalletUser {

    private String idUser; // user qui cotise
    private double resteMontant;
    private String numeroBeneficiaire;
}
