package com.tontine.batchRapport.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class Notification {
    private String titre;
    private String message;
    private List<String> destinataires;
}
