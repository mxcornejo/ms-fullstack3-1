package com.tienda.microservicio.service;

import com.tienda.microservicio.model.Pedido;

import java.util.List;

public interface PedidoService {
    List<Pedido> obtenerTodos();

    Pedido obtenerPorId(Long id);

    List<Pedido> obtenerPorUsuario(Long usuarioId);

    Pedido crear(Long usuarioId, Long productoId, Integer cantidad);

    Pedido actualizarEstado(Long id, String estado);

    void cancelar(Long id);
}
