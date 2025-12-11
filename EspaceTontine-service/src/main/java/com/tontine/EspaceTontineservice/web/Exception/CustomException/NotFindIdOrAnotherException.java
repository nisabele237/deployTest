package com.tontine.EspaceTontineservice.web.Exception.CustomException;

import java.util.Map;

public class NotFindIdOrAnotherException extends RuntimeException{

    public NotFindIdOrAnotherException(String body)
    {
        super(body);
    }

}
