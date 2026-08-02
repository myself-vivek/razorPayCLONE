package com.projectsByVivek.razorPayM.common.exception;

public class InvalidStateTransitionException extends RuntimeException{
    String fromState;
    String toEvent;
    public InvalidStateTransitionException(String fromState,String toEvent){
        super("Invalid transition from "+fromState+" to "+toEvent);
        this.fromState = fromState;
        this.toEvent = toEvent;
    }
}
