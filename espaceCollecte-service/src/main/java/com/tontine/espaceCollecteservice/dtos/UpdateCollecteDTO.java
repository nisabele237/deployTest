package com.tontine.espaceCollecteservice.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateCollecteDTO {

    private String idCollecte;
    @Schema(description = "This is the name",example = "ABC")
    @Size(min = 0,max = 20)
    private String nom;
    @NotBlank
    private String typeCollecte;
    private double montant;
    private LocalDate dateDebut;
    private LocalDate dateFin;

}
