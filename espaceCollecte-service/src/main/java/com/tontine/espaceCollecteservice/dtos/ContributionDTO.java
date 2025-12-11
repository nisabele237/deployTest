package com.tontine.espaceCollecteservice.dtos;

import com.tontine.espaceCollecteservice.pojo.StatusContribution;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class ContributionDTO {

    private String nomUser;
    private String idUser;
    private LocalDate dateContribution;
    private double montantContribuer;
    private StatusContribution statusContribution;

}
