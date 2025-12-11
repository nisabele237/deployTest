package com.tontine.userTontineservice.userTontineService;

import com.tontine.userTontineservice.dtos.CotisationWalletDTO;
import com.tontine.userTontineservice.dtos.EspaceCollecteDTO;
import com.tontine.userTontineservice.dtos.RetraitUserDTO;
import com.tontine.userTontineservice.entities.UserTontine;
import com.tontine.userTontineservice.pojo.EspaceTontine;
import com.tontine.userTontineservice.pojo.UpdateRetraitByUser;
import com.tontine.userTontineservice.web.serviceRabbitMQ.messageData.consumerData.CreateTontineData;
import com.tontine.userTontineservice.web.serviceRabbitMQ.messageData.consumerData.CreateUserOfCollecteDTO;
import com.tontine.userTontineservice.web.serviceRabbitMQ.messageData.consumerData.UpdateSoldeData;
import com.tontine.userTontineservice.web.serviceRabbitMQ.messageData.consumerData.UpdateSoldeDecaissable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


public interface UserTontineService {

    public void createUserTontine(CreateTontineData createTontineData);
    public  void searchUserTontine(CreateTontineData createTontineData);

    public String  returnTontinesUser(String idUser);

    public UserTontine findUser(String idUser);

    public void updateSoldeUser(UpdateSoldeData soldesUserTontines);
    public Map<String, List> returnSoldeTontinesUser(String idUser);

    public Map<String,String> deleteTontine(HashMap<String,String> id);//supprimer une tontine
    public Map<String,String> deleteMemberTontine(HashMap<String,String> id);//supprimer une tontine

    public String returnResteMontantTontine(List<String> idUserAndTontine); //retourne le reste de montant qu'un user doit cotiser pour une tontine
    public void updateDataRetrait(UpdateRetraitByUser updateRetraitByUser);
    public void  updateSoldeDecaissable(UpdateSoldeDecaissable soldeDecaissable);
    public String verifySoldeDecaissable(List<String> valueData);

    public void  putUserInCollect(CreateUserOfCollecteDTO createUserOfCollecteDTO);
    public List<EspaceCollecteDTO> listEspaceCollecteUser(String id);

    public Map<String,String> cotisationWallet(CotisationWalletDTO cotisationWalletDTO);

    public List<RetraitUserDTO> historiqueTontine(String idTontine);
}
