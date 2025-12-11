package com.tontine.EspaceTontineservice.web.controller;

import com.tontine.EspaceTontineservice.EspaceTontineService.EspaceTontineServiceImpl;
import com.tontine.EspaceTontineservice.EspaceTontineService.StockageService;

import com.tontine.EspaceTontineservice.pojo.Notification;
import com.tontine.EspaceTontineservice.pojo.api.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@RestController
public class EspaceTontineController {


    @Autowired
    EspaceTontineServiceImpl espaceTontineService;
    @Autowired
    StockageService stockageService;
    LinkedHashMap<String,String> infoData;

    HttpHeaders responseHeaders = new  HttpHeaders ();

    public EspaceTontineController() {
        responseHeaders. set ( "version" , "v1" );
    }


    @Tag(name = "***********************API TONTINE**************************", description = "Contient les differentes routes de la Tontine.")
    @Operation(summary = "Pour creer une tontine",
            description = "Tous les champs sont obligatoire")
    //cet endPoind sera ouvert
    @RequestMapping(value = "/api/tontine/creates", method = RequestMethod.POST)
    public ResponseEntity<?> createEspaceTontine(@RequestBody CreateTontine createTontine)
    {
        infoData = new LinkedHashMap<>();
        infoData = espaceTontineService.createEspaceTontine(createTontine);

        return  ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders)
                .body(infoData);

    }


    @Tag(name = "***********************API TONTINE**************************")
    @Operation(summary = "Pour ajouter une tontine",
            description = "Tous les champs sont obligatoire")
    @RequestMapping(value = "/api/tontine/addUser", method = RequestMethod.POST)
    public ResponseEntity<?> addMemberTontine(@RequestBody Data addMember)
    {

        infoData = new LinkedHashMap<>();

        infoData = espaceTontineService.searchObjetUser(addMember.getIdEspaceTontine(), addMember);

        return  ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders)
                .body(infoData);

    }

    @Tag(name = "***********************API TONTINE**************************")
    @Operation(summary = "Pour changer le role d'un User dans  une tontine",
            description = "Tous les champs sont obligatoire")
    @RequestMapping(value = "/api/tontine/changeRole", method = RequestMethod.POST)
    public ResponseEntity<?> changeRoleUserTontine(@RequestBody Data changeRole)
    {
        infoData = new LinkedHashMap<>();
        String value = espaceTontineService.changeRoleMember(changeRole);
        infoData.put("status",value);
        return  ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders)
                .body(infoData);
    }

    @Tag(name = "***********************API TONTINE**************************")
    @Operation(summary = "Pour uploader l'image d'une tontine",
            description = "Tous les champs sont obligatoire")
    //upload images
    @PostMapping("/api/tontine/fileSystem/{idTontine}")
    public ResponseEntity<?> uploadImageToFileSystem(@RequestParam("image")MultipartFile file, @PathVariable(value = "idTontine")String idTontine) throws IOException {
        infoData = new LinkedHashMap<>();
        //verifier si une image pareille existe deja dans db
        String uploadImage  = stockageService.uploadImageToFileSystem(file,idTontine);
        infoData.put("idImage",uploadImage);
        return  ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders)
                .body(infoData);
    }

    //download images
    @Tag(name = "***********************API TONTINE**************************")
    @Operation(summary = "Pour telecharger l'image d'une tontine",
            description = "Tous les champs sont obligatoire")
    @GetMapping("/api/tontine/fileSystem/{fileId}")
    public ResponseEntity<?> downloadImageToFileSystem(@PathVariable String fileId) throws IOException {
        byte[] imageData  = stockageService.downloadImageFromFileSystem(fileId);

        return  ResponseEntity.status(HttpStatus.OK)
                .contentType(MediaType.valueOf("image/png"))
                .headers(responseHeaders)
                .body(imageData);
    }


    //obtenir les donnees de l'interface home de l'application
    @Tag(name = "***********************API TONTINE**************************")
    @Operation(summary = "Pour afficher  l'interface home de l'application",
            description = "Tous les champs sont obligatoire")
    @RequestMapping(value = "/api/tontine/home", method = RequestMethod.POST)
    public ResponseEntity<?> home(@RequestBody HashMap<String,List> tontinesId)
    {
        return   ResponseEntity.status(HttpStatus.OK)
            .headers(responseHeaders)
            .body( espaceTontineService.dataHomeApp(tontinesId));
    }

    //obtenir la liste des cotisations de l'application
    @Tag(name = "***********************API TONTINE**************************")
    @Operation(summary = "Pour obtenir la liste des cotisations de l'application",
            description = "Tous les champs sont obligatoire")
    @GetMapping("/api/tontine/cotisations/{idTontine}/{idUserPrimary}")
    public ResponseEntity<?> getLisCotisation(@PathVariable(name = "idTontine")String idTontine,@PathVariable(name = "idUserPrimary")String idUserPrimary) {

        Map<String, List> listCiotisations= espaceTontineService.dataListCotisation(idTontine,idUserPrimary);
        return  ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders)
                .body(listCiotisations);

    }

    //obtenir les infos tontine de l'application
    @Tag(name = "***********************API TONTINE**************************")
    @Operation(summary = "Pour obtenir les infos tontine de l'application",
            description = "Tous les champs sont obligatoire")
    @GetMapping("/api/tontine/infos/{idTontine}")
    public ResponseEntity<?> getInfosTontinesData(@PathVariable String idTontine){

        LinkedHashMap<String, List> infosTontine= espaceTontineService.infosTontine(idTontine);

        return  ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders)
                .body(infosTontine);
    }

    //modifier une tontine
    @Tag(name = "***********************API TONTINE**************************")
    @Operation(summary = "Pour modifier une tontine",
            description = "Tous les champs sont obligatoire")
    @PostMapping("/api/tontine/update/{idTontine}")
    public ResponseEntity<?> updateInfosTontinesData(@RequestBody ParamTontine paramTontine,@PathVariable(name = "idTontine")String idTontine)  {

        Map<String,String> value= espaceTontineService.updateInfosTontine(paramTontine,idTontine);

        return  ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders)
                .body(value);
    }

    //obtenir l'ordre encaissement tontine de l'application
    @Tag(name = "***********************API TONTINE**************************")
    @Operation(summary = "Pour obtenir l'ordre encaissement tontine de l'application",
            description = "Tous les champs sont obligatoire")
    @GetMapping("/api/tontine/ordre/{idTontine}")
    public ResponseEntity<?> getOrdreEncaissementTontines(@PathVariable String idTontine){

        LinkedHashMap<String, List<OrdreEncaissement>> ordreEncaissementTontine= espaceTontineService.ordreEncaissementTontine(idTontine);

        return  ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders)
                .body(ordreEncaissementTontine);
    }

    //mettre a jour l'ordre encaissement de la tontine
    @Tag(name = "***********************API TONTINE**************************")
    @Operation(summary = "Pour mettre a jour l'ordre encaissement de la tontine",
            description = "Tous les champs sont obligatoire")
    @RequestMapping(value = "/api/tontine/update/ordre/{idTontine}/{aleatoire}", method = RequestMethod.POST)
    public ResponseEntity<?> updateOrdreEncaissement(@RequestBody HashMap<String,List<OrdreEncaissement>> ordre,@PathVariable(name = "idTontine")String idTontine,
                                                     @PathVariable(name = "aleatoire")String aleatoire)
    {
        Map<String,List> newOdre=espaceTontineService.updateOrdreEncaissement(idTontine,ordre, aleatoire);
        return  ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders)
                .body(newOdre);
    }


    @Tag(name = "***********************API TONTINE**************************")
    @Operation(summary = "get  data tontine",
            description = "data a afficher au user de rejoindre une tontine a partir du lien")
    @RequestMapping(value = "/api/data/{idTontine}", method = RequestMethod.POST)
    public ResponseEntity<?> getDataToJoinTontine(@PathVariable String idTontine)
    {
        return ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders).body(espaceTontineService.joinTontineLink(idTontine));
    }

    //rejoindre une collecte
    @Tag(name = "***********************API TONTINE**************************")
    @Operation(summary = "rejoindre une tontine",
            description = "permettant au user de rejoindre une tontine a partir du lien")
    @RequestMapping(value = "/api/join", method = RequestMethod.POST)
    public ResponseEntity<?> joinTontine(@RequestBody DataJoinTontine addMember)
    {
        return ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders).body(espaceTontineService.joinTontine(addMember.getIdEspaceTontine(),addMember));
    }



    // a supprimer
    // pour tester la messagerie du service notification
    @GetMapping("/api/tontine/frais")
    public ResponseEntity<?>  modifyFraisTontine(){


        return  ResponseEntity.status(HttpStatus.OK)
                .body(espaceTontineService.modifyFraisTontine());
    }

    // a supprimer
    // pour tester la messagerie du service notification
    @GetMapping("/api/tontine/image")
    public ResponseEntity<?>  modifyImageTontine(){


        return  ResponseEntity.status(HttpStatus.OK)
                .body(espaceTontineService.modifyAllTontine());
    }



}
