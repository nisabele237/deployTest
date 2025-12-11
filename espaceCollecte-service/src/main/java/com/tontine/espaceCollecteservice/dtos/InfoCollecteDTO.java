package com.tontine.espaceCollecteservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InfoCollecteDTO {

    private String idCollecte;
    private String nomCollecte;
    private String typeCollecte;
    private double montant;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private int nbreMembre;
    private List<MembreInfoCollecteDTO> membreInfoCollecteDTOS = new ArrayList<>();

    public InfoCollecteDTO(String idCollecte, String nomCollecte, String typeCollecte, double montant, LocalDate dateDebut, LocalDate dateFin, int nbreMembre) {
        this.idCollecte = idCollecte;
        this.nomCollecte = nomCollecte;
        this.typeCollecte = typeCollecte;
        this.montant = montant;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.nbreMembre = nbreMembre;
    }
}
