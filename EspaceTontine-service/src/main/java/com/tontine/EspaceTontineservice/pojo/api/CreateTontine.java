package com.tontine.EspaceTontineservice.pojo.api;

import com.tontine.EspaceTontineservice.pojo.Depot;
import com.tontine.EspaceTontineservice.pojo.Retrait;
import com.tontine.EspaceTontineservice.pojo.UserTontine;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTontine {

    private String idUser;
    private String nomUser;
    private String numeroUser;
    private String idImageUser ="";
    private String nomTontine;
    private String description;
    private double montant;
    private int mois;
    private int jour;
    private int annee;
    private int heureDelais;
    private String image;
    private double amendeMontant;
    private int frequenceCotisation;

}
