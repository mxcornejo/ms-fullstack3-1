package com.tienda.microservicio.controller;

import com.tienda.microservicio.model.Usuario;
import com.tienda.microservicio.service.UsuarioService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private static final Logger log = LoggerFactory.getLogger(UsuarioController.class);

    @Autowired
    private UsuarioService usuarioService;

    // Endpoint público: registro de nuevos usuarios (CLIENTE por defecto)
    @PostMapping("/registro")
    public ResponseEntity<Usuario> registrar(@Valid @RequestBody Usuario usuario) {
        log.info("POST /api/usuarios/registro - Registrando usuario: '{}'", usuario.getUsername());
        Usuario nuevo = usuarioService.registrar(usuario);
        log.info("POST /api/usuarios/registro - Usuario '{}' registrado con ID {}",
                nuevo.getUsername(), nuevo.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    // Solo ADMIN
    @GetMapping
    public ResponseEntity<List<Usuario>> obtenerTodos() {
        log.info("GET /api/usuarios - Listado completo de usuarios");
        return ResponseEntity.ok(usuarioService.obtenerTodos());
    }

    // Solo ADMIN
    @GetMapping("/{id}")
    public ResponseEntity<Usuario> obtenerPorId(@PathVariable Long id) {
        log.info("GET /api/usuarios/{} - Solicitud de usuario por ID", id);
        return ResponseEntity.ok(usuarioService.obtenerPorId(id));
    }
}
