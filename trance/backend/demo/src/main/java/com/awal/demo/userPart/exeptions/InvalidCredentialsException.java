package com.awal.demo.userPart.exeptions;

public class InvalidCredentialsException extends RuntimeException {
    
    public InvalidCredentialsException(String message)
    {
        super(message);
    }

}
