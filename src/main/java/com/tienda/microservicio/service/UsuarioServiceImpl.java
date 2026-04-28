package com.tienda.microservicio.service;

import com.tienda.microservicio.exception.RecursoNoEncontradoException;
import com.tienda.microservicio.exception.SolicitudInvalidaException;
import com.tienda.microservicio.model.Usuario;
import com.tienda.microservicio.repository.PedidoRepository;
import com.tienda.microservicio.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UsuarioServiceImpl implements UsuarioService {

    private static final Logger log = LoggerFactory.getLogger(UsuarioServiceImpl.class);

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> obtenerTodos() {
        log.info("Consultando listado completo de usuarios");
        List<Usuario> lista = usuarioRepository.findAll();
        log.info("Se encontraron {} usuarios", lista.size());
        return lista;
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario obtenerPorId(Long id) {
        log.info("Buscando usuario con ID {}", id);
        return usuarioRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Usuario con ID {} no encontrado", id);
                    return new RecursoNoEncontradoException("Usuario", id);
                });
    }

    @Override
    public Usuario registrar(Usuario usuario) {
        log.info("Registrando nuevo usuario: '{}'", usuario.getUsername());
        if (usuarioRepository.existsByUsername(usuario.getUsername())) {
            log.warn("Username '{}' ya está en uso", usuario.getUsername());
            throw new SolicitudInvalidaException("El nombre de usuario '" + usuario.getUsername() + "' ya está en uso");
        }
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            log.warn("Email '{}' ya está registrado", usuario.getEmail());
            throw new SolicitudInvalidaException("El correo '" + usuario.getEmail() + "' ya está registrado");
        }
        if (usuario.getRol() == null || usuario.getRol().isBlank()) {
            usuario.setRol("ROLE_CLIENTE");
        }
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        Usuario guardado = usuarioRepository.save(usuario);
        log.info("Usuario '{}' registrado con ID {} y rol {}",
                guardado.getUsername(), guardado.getId(), guardado.getRol());
        return guardado;
    }

    @Override
    public Usuario actualizar(Long id, Usuario datos) {
        log.info("Actualizando usuario con ID {}", id);
        Usuario existente = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));

        if (!existente.getUsername().equals(datos.getUsername())
                && usuarioRepository.existsByUsername(datos.getUsername())) {
            throw new SolicitudInvalidaException("El nombre de usuario '" + datos.getUsername() + "' ya está en uso");
        }
        if (!existente.getEmail().equals(datos.getEmail())
                && usuarioRepository.existsByEmail(datos.getEmail())) {
            throw new SolicitudInvalidaException("El correo '" + datos.getEmail() + "' ya está registrado");
        }

        existente.setUsername(datos.getUsername());
        existente.setEmail(datos.getEmail());
        if (datos.getRol() != null && !datos.getRol().isBlank()) {
            existente.setRol(datos.getRol());
        }
        if (datos.getPassword() != null && !datos.getPassword().isBlank()) {
            existente.setPassword(passwordEncoder.encode(datos.getPassword()));
        }
        Usuario guardado = usuarioRepository.save(existente);
        log.info("Usuario ID {} actualizado exitosamente", id);
        return guardado;
    }

    @Override
    public void eliminar(Long id) {
        log.info("Eliminando usuario con ID {}", id);
        if (!usuarioRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Usuario", id);
        }
        pedidoRepository.deleteAll(pedidoRepository.findByUsuarioId(id));
        usuarioRepository.deleteById(id);
        log.info("Usuario ID {} eliminado exitosamente", id);
    }
}
