package com.tontine.espaceCollecteservice.web.Exception.ControllerAdviceException;

import com.tontine.espaceCollecteservice.web.Exception.CustomException.NotFindIdOrAnotherException;
import com.tontine.espaceCollecteservice.web.Exception.CustomException.ProblemAuthorizedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@ControllerAdvice
public class ExceptionToFunction  {

    @ExceptionHandler({NotFindIdOrAnotherException.class})
    public ResponseEntity<?> handleNotFindUIdOrAnother(NotFindIdOrAnotherException notFindIdOrAnother)
    {
        return   ResponseEntity.status(HttpStatus.BAD_REQUEST).body(notFindIdOrAnother.getMessage());

    }

    @ExceptionHandler({ProblemAuthorizedException.class})
    public ResponseEntity<?> handleProblemAuthorizedException(NotFindIdOrAnotherException notFindIdOrAnother)
    {
        return   ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(notFindIdOrAnother.getMessage());

    }

    @ExceptionHandler({IllegalArgumentException.class})
    public ResponseEntity<?> illegalArgumentException(IllegalArgumentException exception)
    {
                logMessage(exception," Utilisez une requette http et non https " );
        return   ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage());

    }
    public void logMessage(Exception exception, String message)
    {
        log.error(message);

    }

}
