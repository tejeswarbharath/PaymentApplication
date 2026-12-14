package com.practical.paymentapplication.exception;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ErrorResponse {
    private String message;
    private LocalDateTime localDateTime;
    private int status;
    private String error;

    private ErrorResponse(String message,int status,String error){
        this.message = message;
        this.status = status;
        this.error = error;
        this.localDateTime = LocalDateTime.now();
    }
}
