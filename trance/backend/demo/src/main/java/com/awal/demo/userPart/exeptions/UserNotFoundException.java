package com.awal.demo.userPart.exeptions;

public class UserNotFoundException extends RuntimeException {
    
    public UserNotFoundException(String error)
    {
        super(error);
    }
}
