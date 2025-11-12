package com.linktic.microservice.productos.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.linktic.microservice.productos.model.entity.Productos;
import com.linktic.microservice.productos.service.ProductoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductoController.class)
@ExtendWith(MockitoExtension.class)
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductoService productoService;

    @Autowired
    private ObjectMapper objectMapper;

    private Productos producto;

    @BeforeEach
    void setUp() {
        producto = new Productos("Laptop Gaming", new BigDecimal("1299.99"));
        producto.setId(1L);
    }

    @Test
    void crearProducto_DeberiaRetornar201() throws Exception {
        // Arrange
        when(productoService.crearProducto(any(Productos.class))).thenReturn(producto);

        // Act & Assert
        mockMvc.perform(post("/api/productos")
                .header("X-API-KEY", "product-service-key-123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(producto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.type").value("productos"))
                .andExpect(jsonPath("$.data.attributes.nombre").value("Laptop Gaming"))
                .andExpect(jsonPath("$.data.attributes.precio").value(1299.99));
    }

    @Test
    void obtenerProducto_ProductoExistente_DeberiaRetornar200() throws Exception {
        // Arrange
        when(productoService.obtenerProductoPorId(1L)).thenReturn(Optional.of(producto));

        // Act & Assert
        mockMvc.perform(get("/api/productos/1")
                .header("X-API-KEY", "product-service-key-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.attributes.nombre").value("Laptop Gaming"));
    }

    @Test
    void obtenerProducto_ProductoNoExistente_DeberiaRetornar404() throws Exception {
        // Arrange
        when(productoService.obtenerProductoPorId(99L)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/api/productos/99")
                .header("X-API-KEY", "product-service-key-123"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errors[0].status").value("404"));
    }

    @Test
    void actualizarProducto_ProductoExistente_DeberiaRetornar200() throws Exception {
        // Arrange
        Productos productoActualizado = new Productos("Laptop Gaming Pro", new BigDecimal("1499.99"));
        productoActualizado.setId(1L);
        when(productoService.actualizarProducto(eq(1L), any(Productos.class))).thenReturn(productoActualizado);

        // Act & Assert
        mockMvc.perform(put("/api/productos/1")
                .header("X-API-KEY", "product-service-key-123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productoActualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.attributes.nombre").value("Laptop Gaming Pro"));
    }

    @Test
    void eliminarProducto_ProductoExistente_DeberiaRetornar204() throws Exception {
        // Arrange
        doNothing().when(productoService).eliminarProducto(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/productos/1")
                .header("X-API-KEY", "product-service-key-123"))
                .andExpect(status().isNoContent());
    }

    @Test
    void listarProductos_DeberiaRetornar200() throws Exception {
    	 // Arrange
        Page<Productos> paginaProductos = new PageImpl<>(List.of(producto));
        when(productoService.obtenerProductosPaginados(any(Pageable.class)))
                .thenReturn(paginaProductos);

        // Act & Assert
        mockMvc.perform(get("/api/productos")
                .header("X-API-KEY", "product-service-key-123")
                .param("pagina", "0")
                .param("tamaño", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].attributes.nombre").value("Laptop Gaming"))
                .andExpect(jsonPath("$.meta.pagina").value(0))
                .andExpect(jsonPath("$.meta.tamaño").value(10))
                .andExpect(jsonPath("$.meta.totalElementos").value(1))
                .andExpect(jsonPath("$.meta.totalPaginas").value(1));
    }
}