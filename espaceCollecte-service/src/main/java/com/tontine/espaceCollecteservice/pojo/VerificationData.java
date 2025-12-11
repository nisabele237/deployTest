package com.tontine.espaceCollecteservice.pojo;

import com.google.gson.Gson;
import com.tontine.espaceCollecteservice.web.Exception.CustomException.NotFindIdOrAnotherException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Slf4j
public class VerificationData {

    ReponseHttpError reponseHttpError = new ReponseHttpError();

    public void  verificationDataToCreateCollecte(String idUser, String nom, String type,
                                                  double montant, LocalDate dateDebut, LocalDate dateFin,String nomUser,String numeroUser
                                                  )
    {
        LocalDate date= LocalDate.now();


        if (  idUser == null || nom == null || type == null || dateDebut == null || dateFin == null || nomUser == null || numeroUser == null
        )
        {
            log.error("Une valeur est null::");

            this.reponseHttpError.setErrorMessageFrench("Veillez remplir tous les champs avec des valeurs valides");

            this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la collecte");

            this.errorHtppResponse(reponseHttpError);

        } else if (dateDebut.getYear() < date.getYear() || dateFin.getYear() < date.getYear()) {

            this.reponseHttpError.setErrorMessageFrench("Veillez entrer une annee superieur ou egale a celle en cours");

            this.reponseHttpError.setErrorMessageEnglish("Veillez entrer une annee superieur ou egale a celle en cours");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs date");

            this.errorHtppResponse(reponseHttpError);
        } else if (idUser.isEmpty() || nom.isEmpty() || type.isEmpty()) {

            log.error("Une valeur est vide::");

            this.reponseHttpError.setErrorMessageFrench("Veillez remplir tous les champs avec des valeurs valides");

            this.reponseHttpError.setErrorMessageEnglish("Veillez remplir tous les champs avec des valeurs valides");

            this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la tontine");

            this.errorHtppResponse(reponseHttpError);
        }
        else if (!type.equals(TypeEnum.MONTANT_FIXE.toString())  && !type.equals(TypeEnum.MAIN_LEVEE.toString())) {

            log.error("type incorrect::");

            this.reponseHttpError.setErrorMessageFrench("type incorrect");

            this.reponseHttpError.setErrorMessageEnglish("incorrect type");

            this.reponseHttpError.setInfoDev("type collecte incorrect");

            this.errorHtppResponse(reponseHttpError);
        }
        else if (type.equals(TypeEnum.MONTANT_FIXE.toString())) {

            if (montant == 0 ) {

                this.reponseHttpError.setErrorMessageFrench("Veillez entrer au minimum un montant de 50Fc");

                this.reponseHttpError.setErrorMessageEnglish("Veillez entrer au minimum un montant de 50Fc");

                this.reponseHttpError.setInfoDev("Verifier la validite de tous les champs pour creer la tontine");

                this.errorHtppResponse(reponseHttpError);
            }

        }else{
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
