package com.tontine.batchRapport.web.Exception.CustomException;

public class ProblemWithRabbitMessageException extends RuntimeException{

    public ProblemWithRabbitMessageException(String body)
    {
        super(body);
    }

}
