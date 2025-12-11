package com.tontine.espaceCollecteservice.service;

import com.tontine.espaceCollecteservice.dtos.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;

public interface EspaceCollecteService {


    //create collecte
    public LinkedHashMap<String,String> createEspaceCollecte(String idUser, MultipartFile file, String nom, String type, double montant, LocalDate dateDebut, LocalDate dateFin,String nomUser,String numeroUser,String idImageUser)  throws IOException;


    //get list collecte

    //get home collecte
    public HomeInfoCollecteDTO homeInfoCollecte(String idUser,String idCollecte);
    //get infos collecte
    public InfoCollecteDTO infoCollecte(String idCollecte);

    //add user dans la collecte
    public LinkedHashMap<String,String> addUserInCollecte(AddUserCollecteDTO addUserCollecteDTO);

    //delete une collecte

    //nommer user Tresorier
    public LinkedHashMap<String,String> chooseTresorierCollecte(ChangeRoleUserDTO changeRoleUserDTO);
    public UpdateCollecteDTO updtaeInfoCollecte(UpdateCollecteDTO updateCollecteDTO,String idCollecte);

    public List<HistoriqueTransactionDTO> historiqueTransaction(String idCollecte);
}
