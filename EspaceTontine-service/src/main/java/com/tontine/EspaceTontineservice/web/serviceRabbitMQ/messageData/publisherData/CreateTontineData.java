package com.tontine.EspaceTontineservice.web.serviceRabbitMQ.messageData.publisherData;

import com.tontine.EspaceTontineservice.pojo.UserTontine;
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

