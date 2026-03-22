package com.tienda.microservicio.controller;

import com.tienda.microservicio.model.Pedido;
import com.tienda.microservicio.model.Producto;
import com.tienda.microservicio.service.PedidoService;
import com.tienda.microservicio.service.ProductoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Microservicio 2: Búsqueda, visualización y compra de productos.
 * Orientado al cliente para explorar el catálogo y realizar compras.
 */
@RestController
@RequestMapping("/api/catalogo")
public class CatalogoController {

    private static final Logger log = LoggerFactory.getLogger(CatalogoController.class);

    @Autowired
    private ProductoService productoService;

    @Autowired
    private PedidoService pedidoService;

    // ── Búsqueda y visualización ──────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<List<Producto>> listarProductos() {
        log.info("GET /api/catalogo - Listando productos disponibles");
        return ResponseEntity.ok(productoService.obtenerTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> verProducto(@PathVariable Long id) {
        log.info("GET /api/catalogo/{} - Visualizando producto", id);
        return ResponseEntity.ok(productoService.obtenerPorId(id));
    }

    // ── Compra ────────────────────────────────────────────────────────────────

    @PostMapping("/comprar")
    public ResponseEntity<Pedido> comprar(@RequestBody Map<String, Object> body) {
        Long usuarioId = Long.valueOf(body.get("usuarioId").toString());
        Long productoId = Long.valueOf(body.get("productoId").toString());
        Integer cantidad = Integer.valueOf(body.get("cantidad").toString());
        log.info("POST /api/catalogo/comprar - usuarioId={}, productoId={}, cantidad={}",
                usuarioId, productoId, cantidad);
        Pedido compra = pedidoService.crear(usuarioId, productoId, cantidad);
        log.info("POST /api/catalogo/comprar - Compra registrada con ID {}", compra.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(compra);
    }

    @GetMapping("/mis-compras/{usuarioId}")
    public ResponseEntity<List<Pedido>> misCompras(@PathVariable Long usuarioId) {
        log.info("GET /api/catalogo/mis-compras/{} - Consulta de compras del usuario", usuarioId);
        return ResponseEntity.ok(pedidoService.obtenerPorUsuario(usuarioId));
    }

    // ── Gestión de compras (solo ADMIN) ───────────────────────────────────────

    @GetMapping("/compras")
    public ResponseEntity<List<Pedido>> listarTodasLasCompras() {
        log.info("GET /api/catalogo/compras - Listado completo de compras (admin)");
        return ResponseEntity.ok(pedidoService.obtenerTodos());
    }

    @PutMapping("/compras/{id}/estado")
    public ResponseEntity<Pedido> actualizarEstadoCompra(@PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String estado = body.get("estado");
        log.info("PUT /api/catalogo/compras/{}/estado - Nuevo estado: '{}'", id, estado);
        Pedido actualizado = pedidoService.actualizarEstado(id, estado);
        log.info("PUT /api/catalogo/compras/{}/estado - Estado actualizado exitosamente", id);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/compras/{id}")
    public ResponseEntity<Void> cancelarCompra(@PathVariable Long id) {
        log.info("DELETE /api/catalogo/compras/{} - Cancelando compra", id);
        pedidoService.cancelar(id);
        log.info("DELETE /api/catalogo/compras/{} - Compra cancelada exitosamente", id);
        return ResponseEntity.noContent().build();
    }
}
