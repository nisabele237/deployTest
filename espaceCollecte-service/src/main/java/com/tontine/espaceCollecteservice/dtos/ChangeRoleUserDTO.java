package com.tontine.espaceCollecteservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ChangeRoleUserDTO {

    private String idCollecte;
    private String idAdmin;
    private String idUser;

}
