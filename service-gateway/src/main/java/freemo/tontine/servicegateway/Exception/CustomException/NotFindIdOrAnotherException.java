package freemo.tontine.servicegateway.Exception.CustomException;

public class NotFindIdOrAnotherException extends RuntimeException{

    public NotFindIdOrAnotherException(String body)
    {
        super(body);
    }

}
