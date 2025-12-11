package com.tontine.espaceCollecteservice.dtos;

import com.tontine.espaceCollecteservice.pojo.RoleUserCollect;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MembreInfoCollecteDTO {

    private String idUser;
    private String nomUser;
    private String idImage;
    private String numerouser;
    private RoleUserCollect roleUserCollect;
    private String urlImageUser;
}
