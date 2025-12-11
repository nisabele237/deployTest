package com.tontine.EspaceTontineservice.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserTontine {

    private String idUser;
    private String nom ;
    private String numero;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private HashMap<Date,Boolean> dateCotiser = new HashMap<>();


    private List<String> espaceTontineListId = new ArrayList<>();
    private Map<String,String> soldesUserTontine = new HashMap<>(); //solde du user pour chaque tontine

    //  private List<Depot> depotList = new ArrayList<>();
   // private List<Retrait> retraitList = new ArrayList<>();




}
