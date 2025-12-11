package com.tontine.espaceCollecteservice.dtos;

import com.tontine.espaceCollecteservice.pojo.StatusContribution;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class UsersCollecteDTO {

   private String iduser;
   private String nomUser;
   private String numeroUser;
   private String idImageUser="";
   private LocalDate dateContribution;
   private double montant;
   private StatusContribution statusContribution;

   public UsersCollecteDTO(String iduser, String nomUser, String numeroUser,String idImageUser) {
      this.iduser = iduser;
      this.nomUser = nomUser;
      this.numeroUser = numeroUser;
      this.dateContribution = LocalDate.now();
      this.montant = 0;
      this.idImageUser = idImageUser;
      this.statusContribution = StatusContribution.FALSE;
   }
}
