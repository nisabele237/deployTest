package com.tontine.userTontineservice.web.serviceRabbitMQ.messageData.consumerData;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateUserOfCollecteDTO {

    private String idCollecte;
    private String idUser;
    private String nom;
    private String numero;
    private String idImageUser;
    private String nomCollecte;
    private String typeCollecte;
    private double montant;
    private String idImage;
    private int jourRestant;
    private  int jourDelais;

}
