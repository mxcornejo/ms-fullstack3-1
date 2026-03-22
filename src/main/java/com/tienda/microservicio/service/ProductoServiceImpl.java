package com.tienda.microservicio.service;

import com.tienda.microservicio.exception.RecursoNoEncontradoException;
import com.tienda.microservicio.model.Producto;
import com.tienda.microservicio.repository.ProductoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductoServiceImpl implements ProductoService {

    private static final Logger log = LoggerFactory.getLogger(ProductoServiceImpl.class);

    @Autowired
    private ProductoRepository productoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Producto> obtenerTodos() {
        log.info("Consultando listado completo de productos");
        List<Producto> lista = productoRepository.findAll();
        log.info("Se encontraron {} productos", lista.size());
        return lista;
    }

    @Override
    @Transactional(readOnly = true)
    public Producto obtenerPorId(Long id) {
        log.info("Buscando producto con ID {}", id);
        return productoRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Producto con ID {} no encontrado", id);
                    return new RecursoNoEncontradoException("Producto", id);
                });
    }

    @Override
    public Producto guardar(Producto producto) {
        log.info("Creando nuevo producto: '{}'", producto.getNombre());
        Producto guardado = productoRepository.save(producto);
        log.info("Producto creado exitosamente con ID {}", guardado.getId());
        return guardado;
    }

    @Override
    public Producto actualizar(Long id, Producto producto) {
        log.info("Actualizando producto con ID {}", id);
        Producto existente = obtenerPorId(id);
        existente.setNombre(producto.getNombre());
        existente.setDescripcion(producto.getDescripcion());
        existente.setPrecio(producto.getPrecio());
        existente.setStock(producto.getStock());
        existente.setCategoria(producto.getCategoria());
        Producto actualizado = productoRepository.save(existente);
        log.info("Producto con ID {} actualizado exitosamente", id);
        return actualizado;
    }

    @Override
    public void eliminar(Long id) {
        log.info("Eliminando producto con ID {}", id);
        obtenerPorId(id);
        productoRepository.deleteById(id);
        log.info("Producto con ID {} eliminado exitosamente", id);
    }
}
