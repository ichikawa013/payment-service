package com.piyush.miniPaymentService.exception;

public class ResourceNotFoundHandler extends RuntimeException{
    public ResourceNotFoundHandler(String message) {
        super(message);
    }
}
