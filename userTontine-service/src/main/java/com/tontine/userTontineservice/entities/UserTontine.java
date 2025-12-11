package com.tontine.userTontineservice.entities;

import com.tontine.userTontineservice.dtos.EspaceCollecteDTO;
import com.tontine.userTontineservice.dtos.RetraitUserDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document
public class UserTontine {
     @Id
    private String idUser;
    private String nom ;
    @Indexed(unique = true) //pour rendre le champs unique
    private String numero;
    private String idImage ="";
    private String email;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private HashMap<Date,Boolean> dateCotiser = new HashMap<>();

    public UserTontine(String idUser, String nom, String numero, String idImageUser,List<String> espaceTontineListId, Map<String,
            String> soldesUserTontine, Map<String, String> resteSoldeUserTontine,
                       Double montantDecaissable ) {
        this.idUser = idUser;
        this.nom = nom;
        this.numero = numero;
        this.idImage = idImageUser;
        this.espaceTontineListId = espaceTontineListId;
        this.soldesUserTontine = soldesUserTontine;
        this.resteSoldeUserTontine = resteSoldeUserTontine;
        this.montantDecaissable = montantDecaissable;

    }


    private List<String> espaceTontineListId = new ArrayList<>();
    private List<EspaceCollecteDTO> espaceCollecte = new ArrayList<>();
    private List<RetraitUserDTO> retraitUserDTOS= new ArrayList<>();
    private Map<String,String> soldesUserTontine = new HashMap<>(); //solde du user pour chaque tontine
    private  Map<String,String> resteSoldeUserTontine= new HashMap<>(); //reste des montant a cotiser dans chaque tontine par le user
    private double montantDecaissable; //montant qui peut etre enleve du solde du User

    @Version
    private int version;
}
