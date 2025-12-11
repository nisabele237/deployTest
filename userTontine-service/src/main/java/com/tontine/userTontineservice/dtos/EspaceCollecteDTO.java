package com.tontine.userTontineservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@AllArgsConstructor
@NoArgsConstructor
@Data
public class EspaceCollecteDTO {

    private String idCollecte;
    private String nom;
    private String type;
    private double montant;
    private String idImage;
    private int jourRestant;
    private  int jourDelais;

    private double soldeTotal;
    private List<String> contribution;
    private String urlImage;
}
