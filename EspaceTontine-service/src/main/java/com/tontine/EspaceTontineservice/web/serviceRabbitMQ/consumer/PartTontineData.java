package com.tontine.EspaceTontineservice.web.serviceRabbitMQ.consumer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

//utiliser pour certaines donnees de la tontine qui vont transister sur rabbit
@Data
@NoArgsConstructor
class PartTontineData {


    private String id;
    private String nomTontine;
    private String imageId;
    private double montantTontine;
    private int nombreMembreTontine;
    private double soldeCourantTontine;
    private String urlImage;


    public PartTontineData(String id, String nomTontine, String imageId, double montantTontine,
                           int nombreMembreTontine, double soldeCourantTontine,String urlImage) {
        this.id = id;
        this.nomTontine = nomTontine;
        this.imageId = imageId;
        this.montantTontine = montantTontine;
        this.nombreMembreTontine = nombreMembreTontine;
        this.soldeCourantTontine = soldeCourantTontine;
        this.urlImage = urlImage;
    }

}
