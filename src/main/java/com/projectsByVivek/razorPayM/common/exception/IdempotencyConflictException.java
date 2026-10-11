package com.projectsByVivek.razorPayM.common.exception;

public class IdempotencyConflictException extends RuntimeException{
    public IdempotencyConflictException(String message){
        super(message);
    }
}
