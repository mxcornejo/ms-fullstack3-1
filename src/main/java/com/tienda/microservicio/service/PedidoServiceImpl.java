package com.tienda.microservicio.service;

import com.tienda.microservicio.exception.RecursoNoEncontradoException;
import com.tienda.microservicio.exception.SolicitudInvalidaException;
import com.tienda.microservicio.model.Pedido;
import com.tienda.microservicio.model.Producto;
import com.tienda.microservicio.model.Usuario;
import com.tienda.microservicio.repository.PedidoRepository;
import com.tienda.microservicio.repository.ProductoRepository;
import com.tienda.microservicio.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class PedidoServiceImpl implements PedidoService {

    private static final Logger log = LoggerFactory.getLogger(PedidoServiceImpl.class);

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> obtenerTodos() {
        log.info("Consultando listado completo de pedidos");
        List<Pedido> lista = pedidoRepository.findAll();
        log.info("Se encontraron {} pedidos", lista.size());
        return lista;
    }

    @Override
    @Transactional(readOnly = true)
    public Pedido obtenerPorId(Long id) {
        log.info("Buscando pedido con ID {}", id);
        return pedidoRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Pedido con ID {} no encontrado", id);
                    return new RecursoNoEncontradoException("Pedido", id);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> obtenerPorUsuario(Long usuarioId) {
        log.info("Consultando pedidos del usuario ID {}", usuarioId);
        List<Pedido> lista = pedidoRepository.findByUsuarioId(usuarioId);
        log.info("Se encontraron {} pedidos para el usuario ID {}", lista.size(), usuarioId);
        return lista;
    }

    @Override
    public Pedido crear(Long usuarioId, Long productoId, Integer cantidad) {
        log.info("Creando pedido: usuarioId={}, productoId={}, cantidad={}", usuarioId, productoId, cantidad);

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", usuarioId));

        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto", productoId));

        if (producto.getStock() < cantidad) {
            log.warn("Stock insuficiente para producto '{}': disponible={}, solicitado={}",
                    producto.getNombre(), producto.getStock(), cantidad);
            throw new SolicitudInvalidaException(
                    "Stock insuficiente para '" + producto.getNombre() + "'. Disponible: " + producto.getStock());
        }

        producto.setStock(producto.getStock() - cantidad);
        productoRepository.save(producto);

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setProducto(producto);
        pedido.setCantidad(cantidad);
        pedido.setTotal(producto.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
        pedido.setEstado("PENDIENTE");
        pedido.setFechaPedido(LocalDateTime.now());

        Pedido guardado = pedidoRepository.save(pedido);
        log.info("Pedido creado exitosamente con ID {}, total={}", guardado.getId(), guardado.getTotal());
        return guardado;
    }

    @Override
    public Pedido actualizarEstado(Long id, String estado) {
        log.info("Actualizando estado del pedido ID {} a '{}'", id, estado);
        Pedido pedido = obtenerPorId(id);
        pedido.setEstado(estado);
        Pedido actualizado = pedidoRepository.save(pedido);
        log.info("Estado del pedido ID {} actualizado a '{}'", id, estado);
        return actualizado;
    }

    @Override
    public void cancelar(Long id) {
        log.info("Cancelando pedido con ID {}", id);
        Pedido pedido = obtenerPorId(id);
        Producto producto = pedido.getProducto();
        producto.setStock(producto.getStock() + pedido.getCantidad());
        productoRepository.save(producto);
        pedidoRepository.deleteById(id);
        log.info("Pedido ID {} cancelado; stock de '{}' restaurado a {}",
                id, producto.getNombre(), producto.getStock());
    }
}
