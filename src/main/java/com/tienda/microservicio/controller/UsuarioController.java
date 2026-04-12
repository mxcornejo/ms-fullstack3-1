package com.tienda.microservicio.controller;

import com.tienda.microservicio.model.Usuario;
import com.tienda.microservicio.repository.UsuarioRepository;
import com.tienda.microservicio.service.UsuarioService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private static final Logger log = LoggerFactory.getLogger(UsuarioController.class);

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // Endpoint de autenticación: cualquier usuario autenticado puede llamarlo.
    // Spring Security verifica las credenciales Basic Auth antes de que llegue
    // aquí.
    @GetMapping("/login")
    public ResponseEntity<Usuario> login(Principal principal) {
        log.info("GET /api/usuarios/login - Autenticando usuario: '{}'", principal.getName());
        Usuario usuario = usuarioRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        return ResponseEntity.ok(usuario);
    }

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

    // ADMIN puede actualizar cualquier usuario; CLIENTE solo puede actualizar su
    // propio perfil
    @PutMapping("/{id}")
    public ResponseEntity<Usuario> actualizar(@PathVariable Long id,
            @Valid @RequestBody Usuario usuario, Principal principal) {
        log.info("PUT /api/usuarios/{} - Actualizando usuario", id);
        Usuario solicitante = usuarioRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        if (solicitante.getRol().equals("ROLE_CLIENTE") && !solicitante.getId().equals(id)) {
            log.warn("PUT /api/usuarios/{} - CLIENTE '{}' intentó modificar otro usuario", id, principal.getName());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Usuario actualizado = usuarioService.actualizar(id, usuario);
        log.info("PUT /api/usuarios/{} - Usuario actualizado exitosamente", id);
        return ResponseEntity.ok(actualizado);
    }

    // Solo ADMIN
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/usuarios/{} - Eliminando usuario", id);
        usuarioService.eliminar(id);
        log.info("DELETE /api/usuarios/{} - Usuario eliminado exitosamente", id);
        return ResponseEntity.noContent().build();
    }
}
