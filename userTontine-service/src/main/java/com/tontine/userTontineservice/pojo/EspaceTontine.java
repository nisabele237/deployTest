package com.tontine.userTontineservice.pojo;

import com.tontine.userTontineservice.entities.UserTontine;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EspaceTontine {


    private String idTontine;
    private String nom;
    private String description;
    private double montant;
    //@DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDate dateDebut;
    private int heureDelais;

    private List<UserTontine> membreTontineLits = new ArrayList<>();
    private List<Depot> depotListTontine= new ArrayList<>();
    private List<Retrait> retraitListTontine= new ArrayList<>();
    private HashMap<String, RoleEnum> accessibilite = new HashMap<>();
    private HashMap<String, String> ordreEncaissement = new HashMap<>();

    //private LocalDate dateFin;
    private Map<String, Boolean> bouffeurStatus= new HashMap<>();//ceux qui ont deja bouffe et qui n'ont pas encore
    private Map<Integer, String> statusTourReunion= new HashMap<>();//les statuts de chaque tour de la reunion (Start, pending, end)

}
