package com.tontine.batchRapport.pojo.colleteData;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class RetraitCollecteDTO {

    private String idRetrait;
    private double montant;
    private String numero;
    private LocalDate jourDate;
    private String idUser;
    private String reference;

}
