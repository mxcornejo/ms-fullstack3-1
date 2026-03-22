package com.tienda.microservicio.service;

import com.tienda.microservicio.model.Usuario;

import java.util.List;

public interface UsuarioService {
    List<Usuario> obtenerTodos();

    Usuario obtenerPorId(Long id);

    Usuario registrar(Usuario usuario);
}
