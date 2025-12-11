package com.tontine.espaceCollecteservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.annotation.AccessType;

import java.time.LocalDate;
import java.time.ZonedDateTime;

@Data
@AllArgsConstructor
public class HistoriqueTransactionDTO {

    private String nameTransaction;
    private String nomUser;
    private String montant;
    private LocalDate date;
    private String time;
    private String utc;
    private String status;

}
