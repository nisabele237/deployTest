package com.tontine.EspaceTontineservice.pojo;

import lombok.AllArgsConstructor;

import java.util.UUID;

@AllArgsConstructor

public  class IdUnique { //classe permettante de creer un objet avec un id unique

    private String unique;
    private  int i;

    public IdUnique() {
        this.i =0;
        this.unique=UUID.randomUUID().toString();
    }

    public String getUnique() {
        this.i++;
        this.unique=UUID.randomUUID().toString();

        return unique+i;
    }
}
