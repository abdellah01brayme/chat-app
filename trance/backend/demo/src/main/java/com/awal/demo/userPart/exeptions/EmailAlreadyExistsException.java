package com.awal.demo.userPart.exeptions;

public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(String message)
    {
        super(message);
    }
}
