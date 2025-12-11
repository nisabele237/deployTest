package com.tontine.userTontineservice.pojo;

import com.google.gson.Gson;
import com.tontine.userTontineservice.web.Exception.CustomException.NotFindIdOrAnotherException;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;

@Slf4j
public class VerificationData {

    ReponseHttpError reponseHttpError = new ReponseHttpError();


    public void  verificationDataWalletCotisation(String idUser, String id, double montant, String type)
    {


        if (   idUser == null || id == null || type == null)
        {
            log.error("Une valeur est null::");

            this.reponseHttpError.setErrorMessageFrench("Veillez remplir tous les champs avec des valeurs valides");

            this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la collecte");

            this.errorHtppResponse(reponseHttpError);

        } else if (montant < 50) {

            this.reponseHttpError.setErrorMessageFrench("Veillez entrer un montant superieur ou egal à 50Fc ");

            this.reponseHttpError.setErrorMessageEnglish("Veillez entrer un montant superieur ou egal à 50Fc");

            this.reponseHttpError.setInfoDev("le montant entre est inferieur a 50 Fc");

            this.errorHtppResponse(reponseHttpError);

        } else if (idUser.isEmpty() || id.isEmpty() || type.isEmpty()) {

            log.error("Une valeur est vide::");

            this.reponseHttpError.setErrorMessageFrench("Veillez remplir tous les champs avec des valeurs valides");

            this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la tontine");

            this.errorHtppResponse(reponseHttpError);
        }
        else if (!type.equals(TypeWallet.tontine.toString())  && !type.equals(TypeWallet.collecte.toString())) {

            log.error("type incorrect::");

            this.reponseHttpError.setErrorMessageFrench("type incorrect");

            this.reponseHttpError.setErrorMessageEnglish("incorrect type");

            this.reponseHttpError.setInfoDev("type collecte incorrect");

            this.errorHtppResponse(reponseHttpError);
        }
        else{
            log.info("All verification done");
        }

    }


    public void  messegePersonalise(String frenchMessage,String englishMessage, String devMessage)
    {
        this.reponseHttpError.setErrorMessageFrench(frenchMessage);

        this.reponseHttpError.setErrorMessageEnglish(englishMessage);

        this.reponseHttpError.setInfoDev(devMessage);

        this.errorHtppResponse(reponseHttpError);
    }

    public void  errorHtppResponse(ReponseHttpError reponseHttpError)
    {
        String jsonReponse = new Gson().toJson(reponseHttpError); //conversion en data json
        throw new NotFindIdOrAnotherException(jsonReponse);
    }


}
