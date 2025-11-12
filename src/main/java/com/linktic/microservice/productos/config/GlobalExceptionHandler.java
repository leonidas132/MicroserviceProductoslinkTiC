package com.linktic.microservice.productos.config;

import com.linktic.microservice.productos.exception.ProductoServiceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductoServiceException.class)
    public ResponseEntity<Map<String, Object>> handleProductoServiceException(ProductoServiceException ex) {
        Map<String, Object> errorResponse = new HashMap<>();
        Map<String, Object> error = new HashMap<>();
        
        error.put("status", "400");
        error.put("title", "Error de negocio");
        error.put("detail", ex.getMessage());
        
        errorResponse.put("errors", new Object[]{error});
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgumentException(IllegalArgumentException ex) {
        Map<String, Object> errorResponse = new HashMap<>();
        Map<String, Object> error = new HashMap<>();
        
        error.put("status", "400");
        error.put("title", "Solicitud inválida");
        error.put("detail", ex.getMessage());
        
        errorResponse.put("errors", new Object[]{error});
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        Map<String, Object> errorResponse = new HashMap<>();
        Map<String, Object> error = new HashMap<>();
        
        error.put("status", "500");
        error.put("title", "Error interno del servidor");
        error.put("detail", "Ocurrió un error inesperado");
        
        errorResponse.put("errors", new Object[]{error});
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}
