package com.tontine.userTontineservice.web.Exception.CustomException;

public class ProblemWithRabbitMessageException extends RuntimeException{

    public ProblemWithRabbitMessageException(String body)
    {
        super(body);
    }

}
