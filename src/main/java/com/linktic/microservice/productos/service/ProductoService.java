package com.linktic.microservice.productos.service;

import com.linktic.microservice.productos.model.entity.Productos;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface ProductoService {
    
    List<Productos> obtenerTodosLosProductos();
    
    Page<Productos> obtenerProductosPaginados(Pageable pageable);
    
    Optional<Productos> obtenerProductoPorId(Long id);
    
    Productos crearProducto(Productos producto);
    
    Productos actualizarProducto(Long id, Productos producto);
    
    void eliminarProducto(Long id);
    
    boolean existeProducto(Long id);
}
