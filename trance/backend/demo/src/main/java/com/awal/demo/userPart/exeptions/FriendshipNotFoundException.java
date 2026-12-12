package com.awal.demo.userPart.exeptions;

public class FriendshipNotFoundException extends RuntimeException {
    public FriendshipNotFoundException(String msg)
    {
        super(msg);
    }
}
