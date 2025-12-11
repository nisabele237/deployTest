package com.tontine.batchRapport.pojo.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MemberTontineData {

    String idUser;
    String nomUser;
    String numeroUser;
    String role;

}
