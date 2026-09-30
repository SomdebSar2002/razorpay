package com.somdeb.razorpay.common.exception;

import lombok.Getter;

@Getter
public class ResourceNotFoundException extends RuntimeException {
    private final String resourceName;
    private final Object identifierName;
    public ResourceNotFoundException(String resourceName, Object identifierName) {
        super("Resource not found: " + resourceName + " with identifier: " + identifierName);
        this.resourceName = resourceName;
        this.identifierName = identifierName;
    }
}
