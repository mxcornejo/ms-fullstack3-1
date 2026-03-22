package com.tienda.microservicio.controller;

import com.tienda.microservicio.model.Producto;
import com.tienda.microservicio.service.ProductoService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private static final Logger log = LoggerFactory.getLogger(ProductoController.class);

    @Autowired
    private ProductoService productoService;

    @GetMapping
    public ResponseEntity<List<Producto>> obtenerTodos() {
        log.info("GET /api/productos - Solicitud de listado completo");
        return ResponseEntity.ok(productoService.obtenerTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> obtenerPorId(@PathVariable Long id) {
        log.info("GET /api/productos/{} - Solicitud de producto por ID", id);
        return ResponseEntity.ok(productoService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<Producto> agregar(@Valid @RequestBody Producto producto) {
        log.info("POST /api/productos - Creando producto: '{}'", producto.getNombre());
        Producto nuevo = productoService.guardar(producto);
        log.info("POST /api/productos - Producto creado con ID {}", nuevo.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Producto> actualizar(@PathVariable Long id,
            @Valid @RequestBody Producto producto) {
        log.info("PUT /api/productos/{} - Actualizando producto", id);
        Producto actualizado = productoService.actualizar(id, producto);
        log.info("PUT /api/productos/{} - Producto actualizado exitosamente", id);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/productos/{} - Eliminando producto", id);
        productoService.eliminar(id);
        log.info("DELETE /api/productos/{} - Producto eliminado exitosamente", id);
        return ResponseEntity.noContent().build();
    }
}
