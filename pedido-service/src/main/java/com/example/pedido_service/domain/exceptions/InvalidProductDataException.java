package com.example.pedido_service.domain.exceptions;

public class InvalidProductDataException extends DomainException{
    public InvalidProductDataException(String message) {
        super(message);
    }
}
