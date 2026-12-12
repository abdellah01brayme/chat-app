package com.awal.demo.userPart.exeptions;

public class UsernameNotFoundException extends RuntimeException {
    
    public UsernameNotFoundException(String error)
    {
        super(error);
    }
}
