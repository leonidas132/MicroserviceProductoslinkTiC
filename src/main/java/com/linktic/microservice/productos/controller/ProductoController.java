package com.linktic.microservice.productos.controller;


import com.linktic.microservice.productos.model.entity.Productos;
import com.linktic.microservice.productos.service.ProductoService;
import com.linktic.microservice.productos.exception.ProductoServiceException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {
    
    @Autowired
    private ProductoService productoService;
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> crearProducto(@Valid @RequestBody Productos productos) {
      /*  try {
            Productos productoCreado = productoService.crearProducto(productos);
            return ResponseEntity.status(HttpStatus.CREATED).body(crearRespuestaJsonApi(productoCreado));
        } catch (ProductoServiceException e) {
            return ResponseEntity.badRequest().body(crearRespuestaError(e.getMessage(), "400"));
        }*/
    	try {
            Productos productoCreado = productoService.crearProducto(productos);

            // Crear header Location
            URI location = ServletUriComponentsBuilder
                            .fromCurrentRequest()
                            .path("/{id}")
                            .buildAndExpand(productoCreado.getId())
                            .toUri();

            return ResponseEntity.created(location).body(crearRespuestaJsonApi(productoCreado));
        } catch (ProductoServiceException e) {
            return ResponseEntity.badRequest().body(crearRespuestaError(e.getMessage(), "400"));
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtenerProducto(@PathVariable Long id) {
        try {
            return productoService.obtenerProductoPorId(id)
                    .map(productos -> ResponseEntity.ok(crearRespuestaJsonApi(productos)))
                    .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(crearRespuestaError("Producto no encontrado", "404")));
        } catch (ProductoServiceException e) {
            return ResponseEntity.badRequest().body(crearRespuestaError(e.getMessage(), "400"));
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizarProducto(
            @PathVariable Long id, 
            @Valid @RequestBody Productos detallesProducto) {
        
        try {
            Productos productoActualizado = productoService.actualizarProducto(id, detallesProducto);
            return ResponseEntity.ok(crearRespuestaJsonApi(productoActualizado));
        } catch (ProductoServiceException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(crearRespuestaError(e.getMessage(), "404"));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminarProducto(@PathVariable Long id) {
        try {
            productoService.eliminarProducto(id);
            return ResponseEntity.noContent().build();
        } catch (ProductoServiceException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(crearRespuestaError(e.getMessage(), "404"));
        }
    }
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> listarProductos(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamaño) {
        
        try {
            Pageable pageable = PageRequest.of(pagina, tamaño);
            Page<Productos> paginaProductos = productoService.obtenerProductosPaginados(pageable);
            
            Map<String, Object> respuesta = new HashMap<>();
            respuesta.put("data", paginaProductos.getContent().stream()
                    .map(this::crearDatosProducto)
                    .toList());
            
            Map<String, Object> meta = new HashMap<>();
            meta.put("pagina", pagina);
            meta.put("tamaño", tamaño);
            meta.put("totalElementos", paginaProductos.getTotalElements());
            meta.put("totalPaginas", paginaProductos.getTotalPages());
            
            respuesta.put("meta", meta);
            
            return ResponseEntity.ok(respuesta);
        } catch (ProductoServiceException e) {
            return ResponseEntity.badRequest().body(crearRespuestaError(e.getMessage(), "400"));
        }
    }
    
    // Métodos auxiliares para formatear respuestas JSON API
    private Map<String, Object> crearRespuestaJsonApi(Productos producto) {
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("data", crearDatosProducto(producto));
        return respuesta;
    }
    
    private Map<String, Object> crearDatosProducto(Productos producto) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("type", "productos");
        datos.put("id", producto.getId());
        
        Map<String, Object> atributos = new HashMap<>();
        atributos.put("nombre", producto.getNombre());
        atributos.put("descripcion", producto.getDescripcion());
        atributos.put("precio", producto.getPrecio());
        
        datos.put("attributes", atributos);
        return datos;
    }
    
    private Map<String, Object> crearRespuestaError(String detalle, String status) {
        Map<String, Object> error = new HashMap<>();
        error.put("status", status);
        error.put("title", "Error");
        error.put("detail", detalle);
        
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("errors", new Object[]{error});
        return respuesta;
    }
}
