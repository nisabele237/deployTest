package com.tontine.espaceCollecteservice.dtos;

import com.tontine.espaceCollecteservice.pojo.RoleUserCollect;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HomeInfoCollecteDTO {
    private String nomCollecte;
    private String idImageCollecte;
    private String typeCollecte;
    private double montantContribution;
    private double soldeTotal;
    private RoleUserCollect roleUserCollecte;
    private List<ContributionDTO> listContributions = new ArrayList<>();
    private List<HistoriqueTransactionDTO> historiqueTransactionDTOS= new ArrayList<>();
    private String urlImageCollecte;

    public HomeInfoCollecteDTO(String nomCollecte, String idImageCollecte, String typeCollecte,
                               double montantContribution, double soldeTotal,
                               RoleUserCollect roleUserCollecte, String urlImageCollecte) {
        this.nomCollecte = nomCollecte;
        this.idImageCollecte = idImageCollecte;
        this.typeCollecte = typeCollecte;
        this.montantContribution = montantContribution;
        this.soldeTotal = soldeTotal;
        this.roleUserCollecte = roleUserCollecte;
        this.urlImageCollecte = urlImageCollecte;

    }
}
