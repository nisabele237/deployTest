package com.tontine.batchRapport.pojo.colleteData;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class DepotCollecteDTO {

    private String idDepot;
    private String idUser;
    private double montant;
    private LocalDate localDate;
}
