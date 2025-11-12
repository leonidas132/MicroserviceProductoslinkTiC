package com.linktic.microservice.productos.service;

import com.linktic.microservice.productos.exception.ProductoServiceException;
import com.linktic.microservice.productos.model.entity.Productos;
import com.linktic.microservice.productos.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProductoServiceImpl implements ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Productos> obtenerTodosLosProductos() {
        return productoRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Productos> obtenerProductosPaginados(Pageable pageable) {
        return productoRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Productos> obtenerProductoPorId(Long id) {
        return productoRepository.findById(id);
    }

    @Override
    public Productos crearProducto(Productos producto) {
        // Validaciones de negocio
        if (producto.getPrecio().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new ProductoServiceException("El precio debe ser mayor a cero");
        }
        
        // Validar si ya existe un producto con el mismo nombre
        // (ejemplo de validación adicional)
        
        try {
            return productoRepository.save(producto);
        } catch (Exception e) {
            throw new ProductoServiceException("Error al crear el producto: " + e.getMessage(), e);
        }
    }

    @Override
    public Productos actualizarProducto(Long id, Productos productoDetalles) {
        Optional<Productos> productoExistente = productoRepository.findById(id);
        
        if (productoExistente.isPresent()) {
            Productos producto = productoExistente.get();
            
            // Validaciones de negocio
            if (productoDetalles.getPrecio().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                throw new ProductoServiceException("El precio debe ser mayor a cero");
            }
            
            // Actualizar solo los campos permitidos
            producto.setNombre(productoDetalles.getNombre());
            producto.setPrecio(productoDetalles.getPrecio());
            
            try {
                return productoRepository.save(producto);
            } catch (Exception e) {
                throw new ProductoServiceException("Error al actualizar el producto: " + e.getMessage(), e);
            }
        } else {
            throw new ProductoServiceException("Producto no encontrado con ID: " + id);
        }
    }

    @Override
    public void eliminarProducto(Long id) {
        if (productoRepository.existsById(id)) {
            try {
                productoRepository.deleteById(id);
            } catch (Exception e) {
                throw new ProductoServiceException("Error al eliminar el producto: " + e.getMessage(), e);
            }
        } else {
            throw new ProductoServiceException("Producto no encontrado con ID: " + id);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeProducto(Long id) {
        return productoRepository.existsById(id);
    }
}
