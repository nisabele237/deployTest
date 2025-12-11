package com.tontine.userTontineservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZonedDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RetraitUserDTO {

    private String name;
    private String numeroReceiver;
    private String montant;
    private LocalDate date;
    private String time;
    private String utc;
    private String status;
    private String reference;

}
