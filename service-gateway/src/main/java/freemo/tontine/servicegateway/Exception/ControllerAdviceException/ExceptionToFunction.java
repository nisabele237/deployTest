package freemo.tontine.servicegateway.Exception.ControllerAdviceException;

import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.exceptions.SignatureVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import freemo.tontine.servicegateway.Exception.CustomException.NotFindIdOrAnotherException;
import freemo.tontine.servicegateway.Exception.CustomException.ProblemAuthorizedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Arrays;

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
        return   ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage());

    }

    //lorsque le token a expire
    @ExceptionHandler({TokenExpiredException.class})
    public ResponseEntity<?> tokenExpiredException(TokenExpiredException exception)
    {
        return   ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage());

    }

    //probleme dans le format du token
    @ExceptionHandler({JWTDecodeException.class})
    public ResponseEntity<?> jwtDecodeException(JWTDecodeException exception)
    {
        return   ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage());

    }

    //signature du token false
    @ExceptionHandler({SignatureVerificationException.class})
    public ResponseEntity<?> signatureVerificationException(SignatureVerificationException exception)
    {
        return   ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage());

    }

    //header authorisation est null
    @ExceptionHandler({NullPointerException.class})
    public ResponseEntity<?> nullPointerException(NullPointerException exception)
    {
        return   ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage());

    }



}
