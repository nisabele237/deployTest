package com.tontine.userTontineservice.web.serviceRabbitMQ.messageData.consumerData;

import lombok.Data;

@Data
public class UpdateInfoUser {

    private String idUser;
    private String nom;
    private String idImage;
    private String email;

}
