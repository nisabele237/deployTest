package detailTontineservice.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
/*
 * objet qui servira a renvoyer la liste des rapport dans le bon format
 */
public class SendDataRapport { 
    private String idTontine;
    private int jour;
    private int mois;
    private int annee;
}
