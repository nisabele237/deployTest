package com.tontine.EspaceTontineservice.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class GrilleTarifaire {

    private int debut;
    private int fin;
    private int frais;
    private double pourcentage;

}
