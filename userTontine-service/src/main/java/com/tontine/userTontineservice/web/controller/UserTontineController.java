package com.tontine.userTontineservice.web.controller;
import com.tontine.userTontineservice.dtos.CotisationWalletDTO;
import com.tontine.userTontineservice.userTontineService.UserTontineServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@RestController
public class UserTontineController {

    @Autowired
    UserTontineServiceImpl userTontineService;
    Logger log= Logger.getLogger(UserTontineController.class.getName());
    HttpHeaders responseHeaders = new  HttpHeaders ();

    public UserTontineController() {

        responseHeaders. set ( "version" , "2.1.5" );
    }

    //renvoi la liste des tontine d'un user
    @Tag(name = "***********************API USER**************************", description = "Contient les differentes routes du User.")
    @Operation(summary = "Pour avoir la liste des tontines du User",
            description = "Tous les champs sont obligatoire")
    @RequestMapping(value = "/api/user/tontine/{idUser}", method = RequestMethod.GET)
    public ResponseEntity<?> findTontinesUser(@PathVariable("idUser")String idUser)
    {

        String data=userTontineService.returnTontinesUser(idUser);

        return ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders)
                .body(data);
    }

    @Tag(name = "***********************API USER**************************")
    @Operation(summary = "Pour avoir le solde du User",
            description = "Tous les champs sont obligatoire")
    @RequestMapping(value = "/api/user/tontine/solde/{idUser}", method = RequestMethod.GET)
    public ResponseEntity<?> findSoldeUser(@PathVariable("idUser")String idUser)
    {
        LinkedHashMap<String,List> data=userTontineService.returnSoldeTontinesUser(idUser);
        return ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders)
                .body(data);
    }

    //supprimer une tontine
    @Tag(name = "***********************API USER**************************")
    @Operation(summary = "Pour supprimer une tontine du User",
            description = "Tous les champs sont obligatoire")
    @RequestMapping(value = "/api/user/tontine/delete", method = RequestMethod.DELETE)
    public ResponseEntity<?> deleteTontine(@RequestBody HashMap<String,String>  id)
    {
        log.info("id:"+id);
        Map<String,String> data=userTontineService.deleteTontine(id);
        return ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders).body(data);
    }

    //SUPPRIMER UN USER DASN UNE TONTINE
    @Tag(name = "***********************API USER**************************")
    @Operation(summary = "Pour avoir supprimer un membre de la tontine du User",
            description = "Tous les champs sont obligatoire")
    @RequestMapping(value = "/api/user/tontine/member/delete", method = RequestMethod.DELETE)
    public ResponseEntity<?> deleteMemberTontine(@RequestBody HashMap<String,String>  id)
    {

        Map<String,String> data=userTontineService.deleteMemberTontine(id);
        return ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders)
                .body(data);
    }


    @Tag(name = "***********************API USER**************************")
    @Operation(summary = "Pour avoir le solde total des User",
            description = "Tous les champs sont obligatoire")
    @RequestMapping(value = "/api/user/tontine/soldeTotal", method = RequestMethod.GET)
    public ResponseEntity<?> findSoldeTotalUser()
    {
        double data=userTontineService.totalArgentUser();
        return ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders).body(data);
    }

    @Tag(name = "***********************API USER**************************")
    @Operation(summary = "Pour avoir l'historique des retraits tontines du User",
            description = "Tous les champs sont obligatoire")
    @RequestMapping(value = "/api/user/historique/{idUser}", method = RequestMethod.GET)
    public ResponseEntity<?> historiqueRetraits(@PathVariable String idUser)
    {

        return ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders).body(userTontineService.historiqueTontine(idUser));
    }

    @Tag(name = "***********************API USER**************************", description = "Contient les differentes routes du User.")
    @Operation(summary = "Pour trouver la version de l'app mobile",
            description = "Tous les champs sont obligatoire")
    @RequestMapping(value = "/api/user/mobile/version", method = RequestMethod.GET)
    public ResponseEntity<?> mobileVersion()
    {
        return ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders).body(userTontineService.mobileVersion());
    }

    @Tag(name = "***********************API USER**************************", description = "Contient les differentes routes du User.")
    @Operation(summary = "Pour trouver cotiser depuis son wallet freemopay",
            description = "Tous les champs sont obligatoire")
    @RequestMapping(value = "/api/user/wallet/cotisation", method = RequestMethod.POST)
    public ResponseEntity<?> cotisationWallet( @RequestBody CotisationWalletDTO cotisationWalletDTO) {

        return ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders).body(userTontineService.cotisationWallet(cotisationWalletDTO));
    }

    @Tag(name = "***********************API USER**************************")
    @Operation(summary = "Pour avoir la liste des collectes du User",
            description = "Tous les champs sont obligatoire")
    @RequestMapping(value = "/api/user/collect/{idUser}", method = RequestMethod.GET)
    public ResponseEntity<?> listCollectUser(@PathVariable String idUser)
    {

        return ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders).body(userTontineService.listEspaceCollecteUser(idUser));
    }

    @Tag(name = "***********************API USER**************************")
    @Operation(summary = "modify all data user",
            description = "Tous les champs sont obligatoire")
    @RequestMapping(value = "/api/user/all/update", method = RequestMethod.GET)
    public ResponseEntity<?> allUserUpdate()
    {

        return ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders).body(userTontineService.allUserUpdate());
    }



}
