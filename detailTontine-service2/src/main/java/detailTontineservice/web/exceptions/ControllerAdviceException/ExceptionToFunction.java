package detailTontineservice.web.exceptions.ControllerAdviceException;
import detailTontineservice.web.exceptions.CustomException.NotFindIdOrAnotherException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@ControllerAdvice
public class ExceptionToFunction {

    @ExceptionHandler({NotFindIdOrAnotherException.class})
    public ResponseEntity<?> handleNotFindUIdOrAnother(NotFindIdOrAnotherException notFindIdOrAnother)
    {
        return   ResponseEntity.status(HttpStatus.BAD_REQUEST).body(notFindIdOrAnother.getMessage());

    }

    @ExceptionHandler({IllegalArgumentException.class})
    public ResponseEntity<?> illegalArgumentException(IllegalArgumentException exception)
    {
        return   ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage());

    }

}
