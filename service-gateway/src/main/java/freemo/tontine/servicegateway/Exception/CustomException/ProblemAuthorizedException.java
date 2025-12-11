package freemo.tontine.servicegateway.Exception.CustomException;

public class ProblemAuthorizedException extends RuntimeException{

    public ProblemAuthorizedException(String body)
    {
        super(body);
    }

}
