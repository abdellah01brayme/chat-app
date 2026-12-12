package com.awal.demo.userPart.exeptions;

public class InvalidToken extends RuntimeException {
    
    public InvalidToken(String msg)
    {
        super(msg);
    }
}
