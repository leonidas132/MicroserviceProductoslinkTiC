package com.linktic.microservice.productos;

import com.linktic.microservice.productos.model.entity.Productos;
import com.linktic.microservice.productos.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(locations = "classpath:application.yml")
class ProductoIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ProductoRepository productoRepository;

    private HttpHeaders crearHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-API-KEY", "product-service-key-123");
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    @Test
    void crearYRecuperarProducto_FlujoCompleto() {
        // Crear producto
        Productos nuevoProducto = new Productos("Producto Integración", new BigDecimal("99.99"));
        HttpEntity<Productos> request = new HttpEntity<>(nuevoProducto, crearHeaders());

        ResponseEntity<String> crearResponse = restTemplate.postForEntity(
            "/api/productos", request, String.class);

        assertEquals(HttpStatus.CREATED, crearResponse.getStatusCode());

        // Extraer ID del producto creado
        String location = crearResponse.getHeaders().getFirst("Location");
        assertNotNull(location);

        // Recuperar producto
        HttpEntity<String> getRequest = new HttpEntity<>(crearHeaders());
        ResponseEntity<String> getResponse = restTemplate.exchange(
            "/api/productos/1", HttpMethod.GET, getRequest, String.class);

        assertEquals(HttpStatus.OK, getResponse.getStatusCode());
        assertTrue(getResponse.getBody().contains("Producto Integración"));
    }

    @Test
    void crearProducto_SinApiKey_DeberiaRetornar401() {
        Productos producto = new Productos("Producto Test", new BigDecimal("50.0"));
        HttpEntity<Productos> request = new HttpEntity<>(producto);

        ResponseEntity<String> response = restTemplate.postForEntity(
            "/api/productos", request, String.class);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }
}
