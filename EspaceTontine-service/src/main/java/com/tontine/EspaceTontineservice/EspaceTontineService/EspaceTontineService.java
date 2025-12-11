package com.tontine.EspaceTontineservice.EspaceTontineService;

import com.tontine.EspaceTontineservice.entities.EspaceTontine;
import com.tontine.EspaceTontineservice.pojo.Notification;
import com.tontine.EspaceTontineservice.pojo.PartUserData;
import com.tontine.EspaceTontineservice.pojo.RoleEnum;
import com.tontine.EspaceTontineservice.pojo.UpdateWalletCotisation;
import com.tontine.EspaceTontineservice.pojo.api.*;
import com.tontine.EspaceTontineservice.web.serviceRabbitMQ.messageData.publisherData.CreateTontineData;
import org.springframework.http.HttpStatus;

import java.util.*;

public interface EspaceTontineService {

    public LinkedHashMap<String,String> createEspaceTontine(CreateTontine createTontine);
    public HashMap<String, RoleEnum> defineAccessibiliteTontine(String numero, RoleEnum niveau);
    public void ajouterMembreTontine(CreateTontineData data);
    //a supprimer
    //public String deleteMemberTontine(Data data);

    public Map<String,String>  searchObjetUser(String idEspaceTontine, Data addMember);

    public String changeRoleMember(Data data);

    // a supprimer
  //  public  EspaceTontine getSpecifyParamEspaceTontine(String idTontine);

    Map<String,String> deleteMemberTontine(List<String> listId);

    Map<String,String> deleteTontine(List<String> listId);


    public Optional<EspaceTontine> getEspaceTontineByid(String id);


    public boolean verifyRole(EspaceTontine espaceTontine, String idUserPrimary,String tag);
    public String findUserRole(String idTontine, String idUserPrimary);

    public boolean verifyUser(String idUser);



    public String getMontantTontine(String idTontine);
    //methode pour mettre a jour une tontine apres avoir fait une cotisation
    public String updateTontineByDepot(String dataTontine);

    public Map<String, List> dataHomeApp(HashMap<String,List> tontinesId);
    public Map<String, List> dataListCotisation(String idTontine,String idUserPrimary);

    public Map<String, List> infosTontine(String idTontine);

    public void activedTontine(String idTontine);

    public Map<String, String> updateInfosTontine(ParamTontine paramTontine, String idTontine);
    public LinkedHashMap<String, List<OrdreEncaissement>> ordreEncaissementTontine(String idTontine);
    public Map<String, List> updateOrdreEncaissement(String idTontine, HashMap<String,List<OrdreEncaissement>> ordre, String aleatoire);
    public void notificationMessage(String tag,String nomUserPrimary, String nomUserSecond,String nomTontine, String roleUser, EspaceTontine espaceTontine,double montantAvance );
    public void updateWalletCotisation(UpdateWalletCotisation updateWallet);
    //pour tester les notifications
    public Notification testNotificationMessage (String idTontine);

    public LinkedHashMap<String,String>  joinTontine(String idEspaceTontine,DataJoinTontine addMember);
}
