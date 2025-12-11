package com.tontine.userTontineservice.web.serviceRabbitMQ.messageData.consumerData;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateUserAfterdepot {

    private String idCollecte;
    private String idUser;

    private double montantTotal;
    private List<String> idUsersCollecte;
}
