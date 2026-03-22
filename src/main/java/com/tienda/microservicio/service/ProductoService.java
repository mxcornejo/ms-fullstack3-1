package com.tienda.microservicio.service;

import com.tienda.microservicio.model.Producto;

import java.util.List;

public interface ProductoService {
    List<Producto> obtenerTodos();

    Producto obtenerPorId(Long id);

    Producto guardar(Producto producto);

    Producto actualizar(Long id, Producto producto);

    void eliminar(Long id);
}
