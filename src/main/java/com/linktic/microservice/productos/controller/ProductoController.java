package com.linktic.microservice.productos.controller;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.linktic.microservice.productos.exception.ProductoServiceException;
import com.linktic.microservice.productos.model.entity.Productos;
import com.linktic.microservice.productos.service.ProductoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "API para la gestión de productos")
@SecurityRequirement(name = "apiKey")
public class ProductoController {
    
    @Autowired
    private ProductoService productoService;
    
    @Operation(summary = "Crear un nuevo producto", description = "Crea un nuevo producto en el sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Producto creado exitosamente", 
                    content = @Content(schema = @Schema(implementation = Map.class))),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
        @ApiResponse(responseCode = "401", description = "API Key no válida")
    })
    @PostMapping
    public ResponseEntity<Map<String, Object>> crearProducto(
            @Parameter(description = "Datos del producto a crear", required = true)
            @Valid @RequestBody Productos productos) {
        try {
            Productos productoCreado = productoService.crearProducto(productos);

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
    
    @Operation(summary = "Obtener producto por ID", description = "Recupera un producto específico por su ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Producto encontrado"),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
        @ApiResponse(responseCode = "401", description = "API Key no válida")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtenerProducto(
            @Parameter(description = "ID del producto", example = "1", required = true)
            @PathVariable Long id) {
        try {
            return productoService.obtenerProductoPorId(id)
                    .map(productos -> ResponseEntity.ok(crearRespuestaJsonApi(productos)))
                    .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(crearRespuestaError("Producto no encontrado", "404")));
        } catch (ProductoServiceException e) {
            return ResponseEntity.badRequest().body(crearRespuestaError(e.getMessage(), "400"));
        }
    }
    
    @Operation(summary = "Actualizar producto", description = "Actualiza un producto existente por su ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Producto actualizado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
        @ApiResponse(responseCode = "401", description = "API Key no válida")
    })
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizarProducto(
            @Parameter(description = "ID del producto a actualizar", example = "1", required = true)
            @PathVariable Long id, 
            @Parameter(description = "Nuevos datos del producto", required = true)
            @Valid @RequestBody Productos detallesProducto) {
        
        try {
            Productos productoActualizado = productoService.actualizarProducto(id, detallesProducto);
            return ResponseEntity.ok(crearRespuestaJsonApi(productoActualizado));
        } catch (ProductoServiceException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(crearRespuestaError(e.getMessage(), "404"));
        }
    }
    
    @Operation(summary = "Eliminar producto", description = "Elimina un producto por su ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Producto eliminado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
        @ApiResponse(responseCode = "401", description = "API Key no válida")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminarProducto(
            @Parameter(description = "ID del producto a eliminar", example = "1", required = true)
            @PathVariable Long id) {
        try {
            productoService.eliminarProducto(id);
            return ResponseEntity.noContent().build();
        } catch (ProductoServiceException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(crearRespuestaError(e.getMessage(), "404"));
        }
    }
    
    @Operation(summary = "Listar productos paginados", description = "Obtiene una lista paginada de todos los productos")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de productos obtenida exitosamente"),
        @ApiResponse(responseCode = "401", description = "API Key no válida")
    })
    @GetMapping
    public ResponseEntity<Map<String, Object>> listarProductos(
            @Parameter(description = "Número de página (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Tamaño de la página", example = "10")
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