package com.tienda.microservicio.service;

import com.tienda.microservicio.exception.RecursoNoEncontradoException;
import com.tienda.microservicio.exception.SolicitudInvalidaException;
import com.tienda.microservicio.model.Usuario;
import com.tienda.microservicio.repository.PedidoRepository;
import com.tienda.microservicio.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("juan");
        usuario.setPassword("encoded_pass");
        usuario.setRol("ROLE_CLIENTE");
        usuario.setEmail("juan@mail.com");
    }

    // ── obtenerTodos ──────────────────────────────────────────────────────────

    @Test
    void obtenerTodos_retornaListaDeUsuarios() {
        when(usuarioRepository.findAll()).thenReturn(List.of(usuario));
        List<Usuario> result = usuarioService.obtenerTodos();
        assertThat(result).hasSize(1);
    }

    // ── obtenerPorId ──────────────────────────────────────────────────────────

    @Test
    void obtenerPorId_existente_retornaUsuario() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        Usuario result = usuarioService.obtenerPorId(1L);
        assertThat(result.getUsername()).isEqualTo("juan");
    }

    @Test
    void obtenerPorId_inexistente_lanzaExcepcion() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> usuarioService.obtenerPorId(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("99");
    }

    // ── registrar ─────────────────────────────────────────────────────────────

    @Test
    void registrar_usuarioValido_retornaUsuarioGuardado() {
        when(usuarioRepository.existsByUsername("juan")).thenReturn(false);
        when(usuarioRepository.existsByEmail("juan@mail.com")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded");
        when(usuarioRepository.save(any())).thenReturn(usuario);

        Usuario result = usuarioService.registrar(usuario);
        assertThat(result).isNotNull();
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void registrar_usernameDuplicado_lanzaExcepcion() {
        when(usuarioRepository.existsByUsername("juan")).thenReturn(true);
        assertThatThrownBy(() -> usuarioService.registrar(usuario))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("juan");
    }

    @Test
    void registrar_emailDuplicado_lanzaExcepcion() {
        when(usuarioRepository.existsByUsername("juan")).thenReturn(false);
        when(usuarioRepository.existsByEmail("juan@mail.com")).thenReturn(true);
        assertThatThrownBy(() -> usuarioService.registrar(usuario))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("juan@mail.com");
    }

    @Test
    void registrar_rolNulo_asignaRolCliente() {
        usuario.setRol(null);
        when(usuarioRepository.existsByUsername("juan")).thenReturn(false);
        when(usuarioRepository.existsByEmail("juan@mail.com")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded");
        when(usuarioRepository.save(any())).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            assertThat(u.getRol()).isEqualTo("ROLE_CLIENTE");
            return u;
        });
        usuarioService.registrar(usuario);
    }

    @Test
    void registrar_rolBlanco_asignaRolCliente() {
        usuario.setRol("   ");
        when(usuarioRepository.existsByUsername("juan")).thenReturn(false);
        when(usuarioRepository.existsByEmail("juan@mail.com")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded");
        when(usuarioRepository.save(any())).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            assertThat(u.getRol()).isEqualTo("ROLE_CLIENTE");
            return u;
        });
        usuarioService.registrar(usuario);
    }

    // ── actualizar ────────────────────────────────────────────────────────────

    @Test
    void actualizar_datosValidos_actualizaUsuario() {
        Usuario datos = new Usuario();
        datos.setUsername("juanNuevo");
        datos.setEmail("nuevo@mail.com");
        datos.setRol("ROLE_ADMIN");
        datos.setPassword("nuevaPass");

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.existsByUsername("juanNuevo")).thenReturn(false);
        when(usuarioRepository.existsByEmail("nuevo@mail.com")).thenReturn(false);
        when(passwordEncoder.encode("nuevaPass")).thenReturn("encoded_new");
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Usuario result = usuarioService.actualizar(1L, datos);
        assertThat(result.getUsername()).isEqualTo("juanNuevo");
        assertThat(result.getRol()).isEqualTo("ROLE_ADMIN");
    }

    @Test
    void actualizar_mismoUsernameYEmail_noVerificaDuplicados() {
        Usuario datos = new Usuario();
        datos.setUsername("juan"); // mismo username
        datos.setEmail("juan@mail.com"); // mismo email
        datos.setRol(null);
        datos.setPassword(null);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Usuario result = usuarioService.actualizar(1L, datos);
        assertThat(result.getUsername()).isEqualTo("juan");
        verify(usuarioRepository, never()).existsByUsername(any());
        verify(usuarioRepository, never()).existsByEmail(any());
    }

    @Test
    void actualizar_usernameDuplicado_lanzaExcepcion() {
        Usuario datos = new Usuario();
        datos.setUsername("otro");
        datos.setEmail("juan@mail.com");
        datos.setRol(null);
        datos.setPassword(null);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.existsByUsername("otro")).thenReturn(true);

        assertThatThrownBy(() -> usuarioService.actualizar(1L, datos))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("otro");
    }

    @Test
    void actualizar_emailDuplicado_lanzaExcepcion() {
        Usuario datos = new Usuario();
        datos.setUsername("juan");
        datos.setEmail("otro@mail.com");
        datos.setRol(null);
        datos.setPassword(null);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.existsByEmail("otro@mail.com")).thenReturn(true);

        assertThatThrownBy(() -> usuarioService.actualizar(1L, datos))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("otro@mail.com");
    }

    @Test
    void actualizar_rolBlanco_mantienRolExistente() {
        Usuario datos = new Usuario();
        datos.setUsername("juan");
        datos.setEmail("juan@mail.com");
        datos.setRol("  ");
        datos.setPassword(null);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Usuario result = usuarioService.actualizar(1L, datos);
        assertThat(result.getRol()).isEqualTo("ROLE_CLIENTE"); // unchanged
    }

    @Test
    void actualizar_passBlanca_mantienPasswordExistente() {
        Usuario datos = new Usuario();
        datos.setUsername("juan");
        datos.setEmail("juan@mail.com");
        datos.setRol("ROLE_CLIENTE");
        datos.setPassword("  ");

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        usuarioService.actualizar(1L, datos);
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void actualizar_inexistente_lanzaExcepcion() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> usuarioService.actualizar(99L, usuario))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    // ── eliminar ──────────────────────────────────────────────────────────────

    @Test
    void eliminar_existente_eliminaUsuario() {
        when(usuarioRepository.existsById(1L)).thenReturn(true);
        when(pedidoRepository.findByUsuarioId(1L)).thenReturn(List.of());
        doNothing().when(pedidoRepository).deleteAll(any());
        doNothing().when(usuarioRepository).deleteById(1L);

        assertThatCode(() -> usuarioService.eliminar(1L)).doesNotThrowAnyException();
        verify(usuarioRepository).deleteById(1L);
    }

    @Test
    void eliminar_inexistente_lanzaExcepcion() {
        when(usuarioRepository.existsById(99L)).thenReturn(false);
        assertThatThrownBy(() -> usuarioService.eliminar(99L))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }
}
