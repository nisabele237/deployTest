package com.tontine.espaceCollecteservice.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class Notification {
    private String titre;
    private String message;
    private List<String> destinataires;
    private Payload payload;



}
