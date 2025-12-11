package com.tontine.batchRapport.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;


@NoArgsConstructor
@AllArgsConstructor
@Data
public class Retrait {


    private String id;
    private double montant;
    private String numeroExp;
    private  String numeroDest;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private Date dateRetrait;

   // private String retraituseId;

    private String espaceTontineId;


}
