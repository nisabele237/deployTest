package com.tontine.EspaceTontineservice.pojo.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrdreEncaissement { //model de donnee pour l'interface ordre encaissement

    private String idUser;
    private String nomUser;
    private String numero;
    private LocalDate date;
    private String status;


}
