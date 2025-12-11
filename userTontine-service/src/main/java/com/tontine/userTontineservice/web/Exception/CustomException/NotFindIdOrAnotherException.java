package com.tontine.userTontineservice.web.Exception.CustomException;

public class NotFindIdOrAnotherException extends RuntimeException{

    public NotFindIdOrAnotherException(String body)
    {
        super(body);
    }

}
