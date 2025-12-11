package detailTontineservice.pojo;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
/*
 * Données sur le tableau du rapport pour les membres de la tontine 
 */
public class ListCotisationPublish {
    private String nomUser;
    private double montant;
    private String jourDate;
    private String statut;
}
