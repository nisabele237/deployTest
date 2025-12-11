package com.tontine.userTontineservice.dtos;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Data
@NoArgsConstructor
public class CotisationWalletDTO {

    private String idUser;
    private String id;// id tontine ou collecte
    private double montant;
    private String type;//tontine ou collecte
    private String statusTour = "tourActuel";


}
