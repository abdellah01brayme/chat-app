package com.awal.demo.userPart.exeptions;

public class InvalidRequestExeption extends RuntimeException {

    public InvalidRequestExeption(String message)
    {
        super(message);
    }

}
