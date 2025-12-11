package detailTontineservice.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

import detailTontineservice.pojo.ListCotisationPublish;
import detailTontineservice.pojo.SendDataRapport;

import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
//@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@Document(collection = "rapportTontine")
/*
 *Unique classe qui est chargé de porter les données vers la bd 
 *Elle porte tous les elements du rapport 
 */

public class TransfertData {
    @Id
    private String idRapport; 
    private String idTontine;
    private String nomTontine;
    private int    jourDateDebut;
    private int    jourDateFin;
    private Double montantCotiser;
    private String beneficiaire;
    private double retenueCotisation;
    private double montantBeneficier;
    private double totalTourCotiser;
    private double reste;
    private double totalPercu;
    private String numeroBeneficiaire;
    private String nomEntreprise;
    private SendDataRapport sendDataRapport;
    private List<ListCotisationPublish> donneesTontine;

    public TransfertData(String idTontine, String nomTontine, int jourDateDebut, int jourDateFin, Double montantCotiser,
            String beneficiaire, double retenueCotisation, double montantBeneficier, double totalTourCotiser,
            double reste, double totalPercu, String numeroBeneficiaire, String nomEntreprise,SendDataRapport sendDataRapport,
            List<ListCotisationPublish> donneesTontine) 
            {
        this.idTontine = idTontine;
        this.nomTontine = nomTontine;
        this.jourDateDebut = jourDateDebut;
        this.jourDateFin = jourDateFin;
        this.montantCotiser = montantCotiser;
        this.beneficiaire = beneficiaire;
        this.retenueCotisation = retenueCotisation;
        this.montantBeneficier = montantBeneficier;
        this.totalTourCotiser = totalTourCotiser;
        this.reste = reste;
        this.totalPercu = totalPercu;
        this.numeroBeneficiaire = numeroBeneficiaire;
        this.nomEntreprise = nomEntreprise;
        this.sendDataRapport= sendDataRapport;
        this.donneesTontine = donneesTontine;
    }
    @Version
    private int version;
}


