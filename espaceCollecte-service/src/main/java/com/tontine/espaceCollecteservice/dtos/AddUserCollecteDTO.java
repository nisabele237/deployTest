package com.tontine.espaceCollecteservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class AddUserCollecteDTO {

    private String idCollecte;
    private String idUserAdmin;
    private String idUser;
    private String nomUser;
    private String numeroUser;
    private String idImageUser;
}
