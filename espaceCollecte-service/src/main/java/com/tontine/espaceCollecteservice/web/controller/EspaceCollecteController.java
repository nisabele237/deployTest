package com.tontine.espaceCollecteservice.web.controller;

import com.tontine.espaceCollecteservice.dtos.AddUserCollecteDTO;
import com.tontine.espaceCollecteservice.dtos.ChangeRoleUserDTO;
import com.tontine.espaceCollecteservice.dtos.UpdateCollecteDTO;
import com.tontine.espaceCollecteservice.service.EspaceCollecteServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/collecte")

public class EspaceCollecteController {

    @Autowired
    private EspaceCollecteServiceImpl espaceCollecteService;

    HttpHeaders responseHeaders = new  HttpHeaders ();

    public EspaceCollecteController() {
        responseHeaders. set ( "version" , "2.1.5" );
    }


    @Tag(name = "***********************API COLLECTE**************************", description = "Contient les differentes routes d'utilisation de la collecte.")
    @Operation(summary = "Pour creer une collecte",
            description = "Tous les champs sont obligatoire pour la creation de la collecte. a droite de certain champ, il y'a une description. NB: le montant de la collecte doit etre egal a zero si le type de la collecte est:  MAIN_LEVEE")
    @RequestMapping(value = "/create", method = RequestMethod.POST)
    public ResponseEntity<?> createEspaceCollecte(@RequestParam(value = "image",required = false) MultipartFile file,
                                                  @RequestParam("nom") String nom, @RequestParam("montant") double montant,@RequestParam(value = "rappel",required = false) boolean rappel,
                                                  @Parameter(description = "La date est sous le format : AA-MM-JJ ; exemple : 2024-12-15", required = true) @RequestParam("dateDebut") LocalDate dateDebut, @RequestParam("idUser") String idUser,@RequestParam("nomUser") String nomUser,
                                                  @RequestParam("numeroUser") String numeroUser,@RequestParam(value = "idImageUser",required = false) String idImageUser,@Parameter(description = "La date est sous le format : AA-MM-JJ ; exemple : 2024-12-15", required = true)@RequestParam("dateFin") LocalDate dateFin,
                                                  @Parameter(description = "Deux valeurs possible pour le type de la collecte : MAIN_LEVEE  ou MONTANT_FIXE", required = true) @RequestParam("type") String type) throws IOException
    {
        return ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders)
                .body(espaceCollecteService.createEspaceCollecte(
                idUser,file,nom,type,montant,dateDebut,dateFin,nomUser,numeroUser,idImageUser ));
    }

    @Tag(name = "***********************API COLLECTE**************************")
    @Operation(summary = "Pour obtenir les infos d'une collecte comme dans l'application",
            description = "Passer l'idUser et idCollecte dans la requette")
    @RequestMapping(value = "/home/{idUser}/{idCollecte}", method = RequestMethod.GET)
    public ResponseEntity<?> homeEspaceCollecte(@Parameter(
            description = "ID  du User",
            required = true) @PathVariable("idUser")String idUser,@Parameter(description = "ID Collecte", required = true) @PathVariable("idCollecte")String idCollecte)
    {
        return ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders).body(espaceCollecteService.homeInfoCollecte(idUser,idCollecte));
    }
    @Tag(name = "***********************API COLLECTE**************************")
    @Operation(summary = "Pour obtenir les parametres d'une collecte comme dans l'application",
            description = "Passer l'idCollecte dans la requette")
    @RequestMapping(value = "/info/{idCollecte}", method = RequestMethod.GET)
    public ResponseEntity<?> infoEspaceCollecte(@PathVariable("idCollecte")String idCollecte)
    {
        return ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders).body(espaceCollecteService.infoCollecte(idCollecte));
    }

    @Tag(name = "***********************API COLLECTE**************************")
    @Operation(summary = "Pour modifier les parametres d'une collecte comme dans l'application",
            description = "Passer l'idCollecte dans la requette")
    @RequestMapping(value = "/update/{idCollecte}", method = RequestMethod.POST)
    public ResponseEntity<?> updateEspaceCollecte(@RequestBody UpdateCollecteDTO updateCollecteDTO, @PathVariable("idCollecte")String idCollecte)
    {
        return ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders).body(espaceCollecteService.updtaeInfoCollecte(updateCollecteDTO,idCollecte));
    }

    @Tag(name = "***********************API COLLECTE**************************")
    @Operation(summary = "Change role user",
            description = "Pour nommer un User en tant que Tresorier. IdAdmin correspond a l'admin de la collete, idUser est le User qui doit etre nommer Tresorier")
    @RequestMapping(value = "/changeRole", method = RequestMethod.POST)
    public ResponseEntity<?> chnageRoleEspaceCollecte(@RequestBody ChangeRoleUserDTO changeRoleUserDTO)
    {
        return ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders).body(espaceCollecteService.chooseTresorierCollecte(changeRoleUserDTO));
    }
    @Tag(name = "***********************API COLLECTE**************************")
    @Operation(summary = "Ajouter un user dans la collecte",
            description = "Pour Ajouter un user dans la collecte. IdAdmin correspond a l'admin de la collete, idUser est le User qui doit etre nommer Tresorier")
    @RequestMapping(value = "/addUser", method = RequestMethod.POST)
    public ResponseEntity<?> addUserInCollecte(@RequestBody AddUserCollecteDTO addUserCollecteDTO)
    {
        return ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders).body(espaceCollecteService.addUserInCollecte(addUserCollecteDTO));
    }

    @Tag(name = "***********************API COLLECTE**************************")
    @Operation(summary = "Afficher l'historique des retraits",
            description = "Pour afficher la liste des historique dans la collecte")
    @RequestMapping(value = "/historique/{idCollecte}", method = RequestMethod.GET)
    public ResponseEntity<?> historiqueCollecte(@PathVariable String idCollecte)
    {
        return ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders).body(espaceCollecteService.historiqueTransaction(idCollecte));
    }

    //download images
    @Tag(name = "***********************API COLLECTE**************************")
    @Operation(summary = "Obtenir l'image de la collecte",
            description = "Pour l'imqge d'une colllecte a partir de l'id")
    @GetMapping("/fileSystem/{fileId}")
    public ResponseEntity<?> downloadImageToFileSystem(@PathVariable String fileId) throws IOException {

        return  ResponseEntity.status(HttpStatus.OK)
                .contentType(MediaType.valueOf("image/png"))
                .headers(responseHeaders)
                .body(espaceCollecteService.downloadImageFromFileSystem(fileId));
    }

    //rejoindre une collecte
    @Tag(name = "***********************API COLLECTE**************************")
    @Operation(summary = "rejoindre une collecte",
            description = "permettant au user de rejoindre une collecte a partir du lien")
    @RequestMapping(value = "/join", method = RequestMethod.POST)
    public ResponseEntity<?> joinCollecte(@RequestBody AddUserCollecteDTO addUserCollecteDTO)
    {
        return ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders).body(espaceCollecteService.joinInCollecte(addUserCollecteDTO));
    }

    //avoir une data de la collecte
    @Tag(name = "***********************API COLLECTE**************************")
    @Operation(summary = "get  data collecte",
            description = "data a afficher au user de rejoindre une collecte a partir du lien")
    @RequestMapping(value = "/data/{idCollecte}", method = RequestMethod.POST)
    public ResponseEntity<?> getDataToJoinCollecte(@PathVariable String idCollecte)
    {
        return ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders).body(espaceCollecteService.joinCollecetDataToUser(idCollecte));
    }

    @GetMapping("/api/collecte/image")
    public ResponseEntity<?>  modifyImageTontine(){


        return  ResponseEntity.status(HttpStatus.OK)
                .headers(responseHeaders)
                .body(espaceCollecteService.modifyAllTontine());
    }





}
