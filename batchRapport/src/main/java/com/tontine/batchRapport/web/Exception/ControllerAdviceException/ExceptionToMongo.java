
package com.tontine.batchRapport.web.Exception.ControllerAdviceException;

import com.mongodb.*;
import com.tontine.batchRapport.web.Exception.CustomException.NotFindIdOrAnotherException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.mongodb.core.MongoDataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.net.ConnectException;
import java.util.Arrays;

import static org.springframework.http.HttpStatus.*;

@Slf4j
@ControllerAdvice
public class ExceptionToMongo {

/*Exception liée au path pour l'id */
    @ExceptionHandler({EmptyResultDataAccessException.class})
    public  ResponseEntity<?> handleException(EmptyResultDataAccessException exception){
        log.warn("Cause : " +exception.getCause().getMessage());
        log.trace("// Trace : "+ Arrays.stream(exception.getStackTrace()).findFirst());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage());
    }


    @ExceptionHandler({NullPointerException.class})
    public ResponseEntity<?> NullPointerException(NullPointerException exception){
        log.warn("Cause : " +exception.getCause().getMessage());
        log.trace("// Trace : "+ Arrays.stream(exception.getStackTrace()).findFirst());
        return ResponseEntity.status(NOT_FOUND).body(exception.getMessage());
    }
/*Exception liée au path pour l'url */
   /* @ResponseStatus(NOT_FOUND)
    @ExceptionHandler({NoResourceFoundException.class})
    public @ResponseBody ErrorAndException NoResourceFoundException(NoResourceFoundException exception){

        return new ErrorAndException("aucun chemin ne correspond");
    }*/
/*Exception liée a une erreur sur une donnée */
    @ExceptionHandler({MongoDataIntegrityViolationException.class})
    public  ResponseEntity<?>  mongoDataIntegrityViolationException(MongoDataIntegrityViolationException exception){

        logMessage(exception,"violation d'une donnée");

        return ResponseEntity.status(INTERNAL_SERVER_ERROR).body(exception.getMessage());
    }
    /*Exception liée aux problemes sur les requetes */
    @ExceptionHandler({MongoQueryException.class})
    public  ResponseEntity<?> mongoQueryException(MongoQueryException exception){

        log.error("probleme d'execution de la requete");
        log.warn("Cause : " +exception.getCause().getMessage());
        log.trace("// Trace : "+ Arrays.stream(exception.getStackTrace()).findFirst());

        return ResponseEntity.status(BAD_REQUEST).body(exception.getMessage());
    }
    /*Exception liée aux erreurs pendant une  modification dans la bd */
    @ResponseStatus(INTERNAL_SERVER_ERROR)
    @ExceptionHandler({MongoWriteException.class})
    public ResponseEntity<?> mongoWriteException(MongoWriteException exception){

        log.error("erreur lors de la modification dans la base de donnée");
        log.warn("Cause : " +exception.getCause().getMessage());
        log.trace("// Trace : "+ Arrays.stream(exception.getStackTrace()).findFirst());

        return ResponseEntity.status(INTERNAL_SERVER_ERROR).body(exception.getMessage());
    }

    /*Exception liée a la communication avec la bd */
    @ExceptionHandler({RuntimeException.class})
    public ResponseEntity<?> mongoSocketException(RuntimeException exception){

        log.error("communication echouée");
        log.warn("Cause : " +exception.getCause().getMessage());
        log.trace("// Trace : "+ Arrays.stream(exception.getStackTrace()).findFirst());

        return ResponseEntity.status(SERVICE_UNAVAILABLE).body(exception.getMessage());
    }

    /*Exception liée a la communication avec la bd */
    // @ResponseStatus(SERVICE_UNAVAILABLE)
    // @ExceptionHandler({MongoSocketException.class})
    // public @ResponseBody ErrorAndException mongoSocketException(MongoSocketException exception){
        
    //     return new ErrorAndException("communication echouée");
    // }

    @ExceptionHandler({MongoSocketException.class})
    public ResponseEntity<?> mongoSocketException2(MongoSocketException exception) {

    if (exception instanceof MongoSocketException) {
        MongoSocketException socketException = (MongoSocketException) exception;
        if (socketException.getMessage().contains("TIMEOUT")) {
            throw new NotFindIdOrAnotherException("Le serveur est éteint.");
        }
    }
        logMessage(exception, "Communication avec le serveur MongoDB impossible.");

    return ResponseEntity.status(SERVICE_UNAVAILABLE).body(exception.getMessage());
}

    /*Exception liée au path pour l'url */
    @ExceptionHandler({DuplicateKeyException.class})
    public ResponseEntity<?> duplicateKeyException(DuplicateKeyException exception){

        logMessage(exception, "tentative de violation d'unicité sur la clé");

        return ResponseEntity.status(CONFLICT).body(exception.getMessage());
    }
    /*Exception liée aux erreurs de syntax sur les requetes */
    @ExceptionHandler({MongoCommandException.class})
    public  ResponseEntity<?> mongoCommandException(MongoCommandException exception){

        logMessage(exception,"commande invalide");

        return ResponseEntity.status(BAD_REQUEST).body(exception.getMessage());
    }
    /*Exception liée a l'echec de connexion a la bd */
    @ExceptionHandler({MongoTimeoutException.class})
    public  ResponseEntity<?> mongoTimeoutException(MongoTimeoutException exception){

        logMessage(exception,"le serveur s'est arreté en cours de traitement");
        return ResponseEntity.status(SERVICE_UNAVAILABLE).body(exception.getMessage());
    }
     /*Exception liée a l'echec de connexion a la bd */
    @ExceptionHandler({MongoNodeIsRecoveringException.class})
    public ResponseEntity<?> mongoNodeIsRecoveringException(MongoNodeIsRecoveringException exception){
       logMessage(exception,"le serveur n'est pas encore allumé");
        return ResponseEntity.status(SERVICE_UNAVAILABLE).body(exception.getMessage());
    }
    /*Exception liée a l'echec de connexion a la bd */
    @ExceptionHandler({MongoSocketOpenException.class})
    public ResponseEntity<?> mongoSocketOpenException(MongoSocketOpenException exception){
       logMessage(exception,"le serveur s'est arrete a linstant");
        return ResponseEntity.status(SERVICE_UNAVAILABLE).body(exception.getMessage());
    }
    /*Exception liée a l'echec de connexion a la bd */
    @ExceptionHandler({DataAccessResourceFailureException.class})
    public ResponseEntity<?> dataAccessResourceFailureException(DataAccessResourceFailureException exception){
        logMessage(exception," pas de donné le serveur s'est arrete a linstant");
        return ResponseEntity.status(SERVICE_UNAVAILABLE).body(exception.getMessage());
    }
      /*Exception liée a l'echec de connexion a la bd */
    @ExceptionHandler({ConnectException.class})
    public ResponseEntity<?> connectException(ConnectException exception){
        logMessage(exception," pas de donné le serveur s'est arrete a linstant");
        return ResponseEntity.status(SERVICE_UNAVAILABLE).body(exception.getMessage());
    }

    public void logMessage(Exception exception, String message)
    {
        log.error(message);

    }

   
}
