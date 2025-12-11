package com.tontine.batchRapport.entities;

import com.tontine.batchRapport.pojo.colleteData.DepotCollecteDTO;
import com.tontine.batchRapport.pojo.colleteData.RetraitCollecteDTO;
import com.tontine.batchRapport.pojo.colleteData.RoleUserCollect;
import com.tontine.batchRapport.pojo.colleteData.UsersCollecteDTO;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

@Data
@NoArgsConstructor
@Document

public class EspaceCollecte {

    @Id
    private String idCollecte;
    private String nom;
    private String typeCollecte;
    private double montant;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String idImage;
    private double soldeCourant;
    private HashMap<String, RoleUserCollect> accessibiliteUser = new HashMap<>();
    private double fraisPaiement;
    private int jourRestant;
    private String idTresorier;
    private int jourDelais;
    private List<UsersCollecteDTO> usersCollecteDTOS;
    private List<DepotCollecteDTO> depotCollecteDTOS;
    private List<RetraitCollecteDTO> retraitCollecetDTO;
    private boolean activated;
    @Version
    private int version;

    public EspaceCollecte(String nom, String typeCollecte, double montant, LocalDate dateDebut,
                          LocalDate dateFin, String idImage, HashMap<String, RoleUserCollect> accessibiliteUser,
                          String idTresorier, UsersCollecteDTO usersCollecteDTOS) {
        this.nom = nom;
        this.typeCollecte = typeCollecte;
        this.montant = montant;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.idImage = idImage;
        this.accessibiliteUser = accessibiliteUser;
        this.idTresorier = idTresorier;
        this.fraisPaiement = 0;
        this.soldeCourant = 0;
        this.jourRestant = dateFin.getDayOfYear() - LocalDate.now().getDayOfYear();
        this.usersCollecteDTOS = new ArrayList<UsersCollecteDTO>(Arrays.asList(usersCollecteDTOS));
        this.depotCollecteDTOS = new ArrayList<>();
        this.retraitCollecetDTO = new ArrayList<>();
        this.jourDelais = dateFin.getDayOfYear();

        this.activated = true;
    }
}
