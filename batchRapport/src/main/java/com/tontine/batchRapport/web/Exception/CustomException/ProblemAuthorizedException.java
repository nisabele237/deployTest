package com.tontine.batchRapport.web.Exception.CustomException;

public class ProblemAuthorizedException extends RuntimeException{

    public ProblemAuthorizedException(String body)
    {
        super(body);
    }

}
