package com.tontine.espaceCollecteservice.web.serviceRabbitMQ.publisherData;


import com.tontine.espaceCollecteservice.entities.EspaceCollecte;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateUserAfterdepot {

    private String idCollecte;
    private String idUser;

    private double montantTotal;
    private List<String> idUsersCollecte=new ArrayList<>();
}
