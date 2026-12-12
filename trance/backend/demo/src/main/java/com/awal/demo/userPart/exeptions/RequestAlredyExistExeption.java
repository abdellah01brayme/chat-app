package com.awal.demo.userPart.exeptions;

public class RequestAlredyExistExeption extends RuntimeException{
    
    public RequestAlredyExistExeption(String message)
    {
        super(message);
    }   
}
