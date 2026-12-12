package com.awal.demo.userPart.exeptions;

public class InvalidFriendshipStatusException extends RuntimeException 
{
    public InvalidFriendshipStatusException(String msg)
    {
        super(msg);
    }   
}
