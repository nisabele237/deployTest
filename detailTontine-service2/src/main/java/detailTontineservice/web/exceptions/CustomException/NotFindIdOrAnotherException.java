package detailTontineservice.web.exceptions.CustomException;

public class NotFindIdOrAnotherException extends RuntimeException{

    public NotFindIdOrAnotherException(String body)
    {
        super(body);
    }

}
