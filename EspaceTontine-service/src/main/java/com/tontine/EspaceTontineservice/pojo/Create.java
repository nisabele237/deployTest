package com.tontine.EspaceTontineservice.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.swing.event.DocumentEvent;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Create {

    private String name;
    private int age;
    private String ville;
    private Depot depot;
}
