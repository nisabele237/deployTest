package com.tontine.espaceCollecteservice.web.Exception.CustomException;

public class NotFindIdOrAnotherException extends RuntimeException{

    public NotFindIdOrAnotherException(String body)
    {
        super(body);
    }

}
