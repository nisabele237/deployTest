package com.tontine.userTontineservice.web.Exception.ControllerAdviceException;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.*;
import org.springframework.amqp.rabbit.support.ListenerExecutionFailedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Arrays;

import static org.springframework.http.HttpStatus.*;

@Slf4j
@ControllerAdvice
public class ExceptionToRabbit {

    /*Exception liée au probleme de connectivité*/
    @ExceptionHandler({AmqpConnectException.class})
    public ResponseEntity<?> handleException(AmqpConnectException exception){

        return ResponseEntity.status(SERVICE_UNAVAILABLE).body(exception.getMessage());
    }

     /*Exception liée au probleme d'echange ave le serveur  */
    
    @ExceptionHandler({AmqpIOException.class})
    public ResponseEntity<?> AmqpIOException(AmqpIOException exception){

        return ResponseEntity.status(INTERNAL_SERVER_ERROR).body(exception.getMessage());
    }
     /*Exception liée au probleme de configuration,
       publication ou consommation des messages */
    
    @ExceptionHandler({AmqpException.class})
    public ResponseEntity<?> AmqpException(AmqpException exception){

        return ResponseEntity.status(INTERNAL_SERVER_ERROR).body(exception.getMessage());
    }

     /*Exception liée au delai d'attente trop long */
    @ExceptionHandler({AmqpTimeoutException.class})
    public ResponseEntity<?> AmqpTimeout(AmqpTimeoutException exception){

        return ResponseEntity.status(REQUEST_TIMEOUT).body(exception.getMessage());
    }

     /*Exception liée aux entités d'authentification a rabbit*/
    @ExceptionHandler({AmqpAuthenticationException.class})
    public ResponseEntity<?> AmqpAuthentication(AmqpAuthenticationException exception){

        return ResponseEntity.status(UNAUTHORIZED).body(exception.getMessage());
    }

    @ExceptionHandler({ListenerExecutionFailedException.class})
    public ResponseEntity<?> listenerExecutionFailedException(ListenerExecutionFailedException exception)
    {
        log.error(" Probleme avec Rabbit lors de l'envoie du message" );
        return   ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage());
    }

    @ExceptionHandler({AmqpRejectAndDontRequeueException.class})
    public ResponseEntity<?> failedProcessException(AmqpRejectAndDontRequeueException exception)
    {
        log.error(" Probleme avec Rabbit lors de l'envoie du message" );
        return   ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage());
    }




}