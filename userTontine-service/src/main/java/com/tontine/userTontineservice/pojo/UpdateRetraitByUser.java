package com.tontine.userTontineservice.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data

public class UpdateRetraitByUser {

    private String idUser;
    private double montantRetirer;
    private String numeroReceiver;
    private String type;
    private String reference;
}
