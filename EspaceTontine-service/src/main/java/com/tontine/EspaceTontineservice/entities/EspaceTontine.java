package com.tontine.EspaceTontineservice.entities;


import com.tontine.EspaceTontineservice.pojo.Depot;
import com.tontine.EspaceTontineservice.pojo.Retrait;
import com.tontine.EspaceTontineservice.pojo.RoleEnum;
import com.tontine.EspaceTontineservice.pojo.UserTontine;
import com.tontine.EspaceTontineservice.pojo.api.OrdreEncaissement;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.*;

@Data
@NoArgsConstructor
@Document
public class EspaceTontine {

    public EspaceTontine(String nom, String description, double montant, LocalDate dateDebut, int heureDelais,
                         HashMap<String, RoleEnum> accessibilite,
                         HashMap<String, String> ordreEncaissement, String image,
                         double amendeMontant,int frequenceCotisation, int jourDelais ,int numeroEncaissement,
                         HashMap<String, String> bouffeurStatus, int jourTourCourant
            ,Map<String, List> listCotisations, List<Integer> dateEncaissement,
                         LinkedHashMap<String,List<OrdreEncaissement>> ordreEncaissementList, String nomBeneficiaireCourant
                         , String numeroBeneficiaire) {
        this.nom = nom;
        this.description = description;
        this.montant = montant;
        this.dateDebut = dateDebut;
        this.heureDelais = heureDelais;
        this.accessibilite = accessibilite;
        this.ordreEncaissement = ordreEncaissement;
        this.image = image;
        this.amendeMontant = amendeMontant;
        this.frequenceCotisation = frequenceCotisation;
        this.jourDelais = jourDelais;
        this.numeroEncaissement = numeroEncaissement;
        this.bouffeurStatus  = bouffeurStatus;
        this.jourTourCourant  = jourTourCourant;
        this.listCotisations =listCotisations;
        this.dateEncaissement = dateEncaissement;
        this.ordreEncaissementList= ordreEncaissementList;
        this.nomBeneficiaireCourant= nomBeneficiaireCourant;
        this.numeroBeneficiaire= numeroBeneficiaire;
        this.actived="TRUE";
        this.idusersTourPasse = new ArrayList<>();
    }

    @Id
    private String idTontine;
    private String nom;
    private String description;
    private double montant;
    //@DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDate dateDebut;
    private int heureDelais;
    private String image;
    private double amendeMontant;

    private List<UserTontine> membreTontineLits = new ArrayList<>();
    private List<Depot> depotListTontine= new ArrayList<>();
    private List<Retrait> retraitListTontine= new ArrayList<>();

    private HashMap<String, RoleEnum> accessibilite = new HashMap<>();
   //a supprimer pour utiliser la seconde methode
    private HashMap<String, String> ordreEncaissement = new HashMap<>();
    private int frequenceCotisation;
    //private LocalDate dateFin;
    private HashMap<String, String> bouffeurStatus= new HashMap<>();//ceux qui ont deja bouffe et qui n'ont pas encore pouvant prendre 3 valeurs : TRUE, FALSE, PENDING
    private Map<Integer, String> statusTourReunion= new HashMap<>();//les statuts de chaque tour de la reunion (Start, pending, end)
    private int jourDelais; // dernier jour de cotisation pour une tontine
   //  a supprimer
    private int numeroEncaissement; //nbre correspondant a l'index du user qui va encaisser
    private int jourTourCourant; //le jour de l'annee correspondant au debut d'un des tours de la reunion
    private int jourTourPrecedent; //le jour precedent au jour du tour courant
    // a supprimer pour utiliser la nouvelle facon avec la variable en dessous
    private Map<Integer,List<String>> userAlreadyPay; //contenant la liste des users ayant cotise pour un tour defini et dont
    private Map<String,List> listCotisations;
    //mettre le beneficiaire courant
    private String nomBeneficiaireCourant; //nomou id du beneficiaire actuel de la tontine
    private String numeroBeneficiaire;// numero mobile
    private double soldeCourant; //solde courant present dans la tontine
    private List<Integer> dateEncaissement= new ArrayList<>(); //contenant les dates encaissmenets sous forme de jour de l'annee
    private LinkedHashMap<String,List<OrdreEncaissement>> ordreEncaissementList= new LinkedHashMap<>();// une liste avec l'ordre des encaissements
    private double fraisTontine =0; //pourcentage frais tontine
    private String numeroBeneficiairePasse; //pour le beneficiaire du tour passe
    private String idBeneficiairePasse;//pour le beneficiaire du tour passe
    List<String> idusersTourPasse= new ArrayList<>();//id des users qui n'ont pas cotise pour le tour passe

    private String actived;
    @Version
    private int version;
}
