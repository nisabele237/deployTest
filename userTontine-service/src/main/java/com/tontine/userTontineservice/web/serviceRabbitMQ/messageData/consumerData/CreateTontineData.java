package com.tontine.userTontineservice.web.serviceRabbitMQ.messageData.consumerData;

import com.tontine.userTontineservice.entities.UserTontine;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class CreateTontineData {

    private String idUser;
    private String idEspaceTontine;
    private String nomUser;
    private String numerouser;
    private String idImageUser="";
    private UserTontine userTontine;
    private String tag;


}
