package com.tontine.EspaceTontineservice.pojo.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class AlreadyPayData {
    String idTontine;
    int annee;
    int mois;
    int jour;
}
