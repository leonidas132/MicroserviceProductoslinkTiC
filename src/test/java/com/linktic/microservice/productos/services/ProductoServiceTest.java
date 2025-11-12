package com.linktic.microservice.productos.services;

import com.linktic.microservice.productos.exception.ProductoServiceException;
import com.linktic.microservice.productos.model.entity.Productos;
import com.linktic.microservice.productos.repository.ProductoRepository;
import com.linktic.microservice.productos.service.ProductoServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    private Productos producto;
    private Productos producto2;

    @BeforeEach
    void setUp() {
    	  producto = new Productos("Laptop Gaming", new BigDecimal("1299.99"));
          producto.setId(1L);
          
          producto2 = new Productos("Tablet iPad", new BigDecimal("399.99"));
          producto2.setId(2L);
    }

    @Test
    void crearProducto_DeberiaRetornarProductoCreado() {
        // Arrange
        when(productoRepository.save(any(Productos.class))).thenReturn(producto);

        // Act
        Productos resultado = productoService.crearProducto(producto);

        // Assert
        assertNotNull(resultado);
        assertEquals("Laptop Gaming", resultado.getNombre());
        assertEquals(new BigDecimal("1299.99"), resultado.getPrecio());
        verify(productoRepository, times(1)).save(producto);
    }

    @Test
    void crearProducto_PrecioInvalido_DeberiaLanzarExcepcion() {
        // Arrange
        Productos productoInvalido = new Productos("Producto Inválido", new BigDecimal("-10.0"));

        // Act & Assert
        assertThrows(ProductoServiceException.class, () -> {
            productoService.crearProducto(productoInvalido);
        });
        verify(productoRepository, never()).save(any());
    }

    @Test
    void actualizarProducto_ProductoExistente_DeberiaActualizarCorrectamente() {
        // Arrange
        Productos productoActualizado = new Productos("Laptop Gaming Pro", new BigDecimal("1499.99"));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Productos.class))).thenReturn(productoActualizado);

        // Act
        Productos resultado = productoService.actualizarProducto(1L, productoActualizado);

        // Assert
        assertNotNull(resultado);
        assertEquals("Laptop Gaming Pro", resultado.getNombre());
        assertEquals(new BigDecimal("1499.99"), resultado.getPrecio());
        verify(productoRepository, times(1)).findById(1L);
        verify(productoRepository, times(1)).save(any(Productos.class));
    }

    @Test
    void actualizarProducto_ProductoNoExistente_DeberiaLanzarExcepcion() {
        // Arrange
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            productoService.actualizarProducto(99L, producto);
        });
        verify(productoRepository, never()).save(any());
    }

    @Test
    void obtenerProductoPorId_ProductoExistente_DeberiaRetornarProducto() {
        // Arrange
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        // Act
        Optional<Productos> resultado = productoService.obtenerProductoPorId(1L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals("Laptop Gaming", resultado.get().getNombre());
        verify(productoRepository, times(1)).findById(1L);
    }

    @Test
    void obtenerProductoPorId_ProductoNoExistente_DeberiaRetornarVacio() {
        // Arrange
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        Optional<Productos> resultado = productoService.obtenerProductoPorId(99L);

        // Assert
        assertFalse(resultado.isPresent());
        verify(productoRepository, times(1)).findById(99L);
    }

    @Test
    void eliminarProducto_ProductoExistente_DeberiaEliminarCorrectamente() {
        // Arrange
        when(productoRepository.existsById(1L)).thenReturn(true);

        // Act
        productoService.eliminarProducto(1L);

        // Assert
        verify(productoRepository, times(1)).deleteById(1L);
    }

    @Test
    void eliminarProducto_ProductoNoExistente_DeberiaLanzarExcepcion() {
        // Arrange
        when(productoRepository.existsById(99L)).thenReturn(false);

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            productoService.eliminarProducto(99L);
        });
        verify(productoRepository, never()).deleteById(any());
    }

    @Test
    void obtenerTodosLosProductos_DeberiaRetornarListaProductos() {
        // Arrange
        List<Productos> productos = Arrays.asList(producto, producto2);
        when(productoRepository.findAll()).thenReturn(productos);

        // Act
        List<Productos> resultado = productoService.obtenerTodosLosProductos();

        // Assert
        assertEquals(2, resultado.size());
        verify(productoRepository, times(1)).findAll();
    }
}