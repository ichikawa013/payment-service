package com.piyush.miniPaymentService.exception;

public class BadRequestHandler extends RuntimeException{
    public BadRequestHandler(String msg){
        super(msg);
    }
}
