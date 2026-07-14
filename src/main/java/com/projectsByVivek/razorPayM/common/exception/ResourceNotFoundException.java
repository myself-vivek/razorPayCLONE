package com.projectsByVivek.razorPayM.common.exception;

import lombok.Getter;

@Getter
public class ResourceNotFoundException extends RuntimeException{

    private final String resourceName;
    private final String identifier;

    public ResourceNotFoundException(String resourceName, String identifier){
        super(resourceName+" Not found "+identifier);
        this.resourceName = resourceName;
        this.identifier = identifier;
    }
}
