package com.awal.demo.userPart.exeptions;

public class UnauthorizedFriendshipActionException extends RuntimeException {
    public UnauthorizedFriendshipActionException(String msg)
    {
        super(msg);
    }
}       
