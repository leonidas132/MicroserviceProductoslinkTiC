package com.linktic.microservice.productos.exception;

public class ProductoServiceException extends RuntimeException {
    
	private static final long serialVersionUID = 1L;
	
    public ProductoServiceException(String message) {
        super(message);
    }
    
    public ProductoServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}