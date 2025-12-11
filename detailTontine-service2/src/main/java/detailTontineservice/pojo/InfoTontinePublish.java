package detailTontineservice.pojo;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
/*
 * classe de reception des données venant du Consumer
 */
public class InfoTontinePublish {
    private String idTontine;
    private String nomTontine;
    private int    jourDateDebut;
    private int    jourDateFin;
    private Double montantCotiser;
    private double retenueCotisation;
    private double montantBeneficier;
    private double totalTourCotiser;
    private double reste;
    private double totalPercu;
    private String beneficiaire;
    private String numeroBeneficiaire;
    private String nomEntreprise;
private List<ListCotisationPublish> donneesTontine;
}
