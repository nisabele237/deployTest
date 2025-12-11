package com.tontine.userTontineservice.web.serviceRabbitMQ.messageData.consumerData;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateCollecteToUserDTO {

    private String idCollecte;
    @Schema(description = "This is the name",example = "ABC")
    @Size(min = 0,max = 20)
    private String nom;
    @NotBlank
    private String typeCollecte;
    private double montant;
    private int dateDebut;
    private int dateFin;
    private List<String> idUsersCollecte;


}
