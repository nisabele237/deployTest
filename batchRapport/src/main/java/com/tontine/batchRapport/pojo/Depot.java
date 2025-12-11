package com.tontine.batchRapport.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class Depot {


    private String id;
    private double montant;
    private String numeroExp;

    //@DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
   // private Date dateDepot;
    private LocalDate dateDepot;
    private String espaceTontineDepotId;

    private String userTontineId;


}
