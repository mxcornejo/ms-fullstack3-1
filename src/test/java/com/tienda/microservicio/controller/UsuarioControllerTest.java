package com.tienda.microservicio.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tienda.microservicio.config.SecurityConfig;
import com.tienda.microservicio.exception.GlobalExceptionHandler;
import com.tienda.microservicio.exception.RecursoNoEncontradoException;
import com.tienda.microservicio.exception.SolicitudInvalidaException;
import com.tienda.microservicio.model.Usuario;
import com.tienda.microservicio.repository.UsuarioRepository;
import com.tienda.microservicio.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UsuarioController.class)
@Import({ SecurityConfig.class, GlobalExceptionHandler.class })
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ObjectMapper objectMapper;

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Usuario usuarioEjemplo(Long id, String username, String rol) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setUsername(username);
        u.setPassword("Clave1234!");
        u.setRol(rol);
        u.setEmail(username + "@mail.com");
        return u;
    }

    /** JSON with password included (needed because of @JsonProperty WRITE_ONLY) */
    private String usuarioJson(String username, String rol) {
        return "{\"username\":\"" + username + "\",\"password\":\"Clave1234!\",\"rol\":\"" + rol + "\",\"email\":\""
                + username + "@mail.com\"}";
    }

    // ── GET /api/usuarios/login ───────────────────────────────────────────────

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void login_autenticado_retorna200ConUsuario() throws Exception {
        Usuario admin = usuarioEjemplo(1L, "admin", "ROLE_ADMIN");
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(admin));

        mockMvc.perform(get("/api/usuarios/login"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"));
    }

    @Test
    void login_sinAutenticacion_retorna401() throws Exception {
        mockMvc.perform(get("/api/usuarios/login"))
                .andExpect(status().isUnauthorized());
    }

    // ── POST /api/usuarios/registro ───────────────────────────────────────────

    @Test
    void registro_usuarioValido_retorna201() throws Exception {
        Usuario guardado = usuarioEjemplo(5L, "juan", "ROLE_CLIENTE");
        when(usuarioService.registrar(any())).thenReturn(guardado);

        mockMvc.perform(post("/api/usuarios/registro")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(usuarioJson("juan", "ROLE_CLIENTE")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    void registro_usuarioDuplicado_retorna400() throws Exception {
        when(usuarioService.registrar(any()))
                .thenThrow(new SolicitudInvalidaException("El nombre de usuario 'juan' ya está en uso"));

        mockMvc.perform(post("/api/usuarios/registro")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(usuarioJson("juan", "ROLE_CLIENTE")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void registro_camposVacios_retorna400() throws Exception {
        // Send empty JSON body - no required fields
        mockMvc.perform(post("/api/usuarios/registro")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores").isArray());
    }

    // ── GET /api/usuarios ─────────────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void obtenerTodos_comoAdmin_retorna200() throws Exception {
        when(usuarioService.obtenerTodos()).thenReturn(List.of(usuarioEjemplo(1L, "juan", "ROLE_CLIENTE")));

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("juan"));
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    void obtenerTodos_comoCliente_retorna403() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isForbidden());
    }

    // ── GET /api/usuarios/{id} ────────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void obtenerPorId_existente_retorna200() throws Exception {
        when(usuarioService.obtenerPorId(1L)).thenReturn(usuarioEjemplo(1L, "juan", "ROLE_CLIENTE"));

        mockMvc.perform(get("/api/usuarios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void obtenerPorId_inexistente_retorna404() throws Exception {
        when(usuarioService.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException("Usuario", 99L));

        mockMvc.perform(get("/api/usuarios/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // ── PUT /api/usuarios/{id} ────────────────────────────────────────────────

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void actualizar_comoAdmin_retorna200() throws Exception {
        Usuario admin = usuarioEjemplo(1L, "admin", "ROLE_ADMIN");
        Usuario actualizado = usuarioEjemplo(2L, "juan_new", "ROLE_CLIENTE");

        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(usuarioService.actualizar(eq(2L), any())).thenReturn(actualizado);

        mockMvc.perform(put("/api/usuarios/2")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(usuarioJson("juan_new", "ROLE_CLIENTE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("juan_new"));
    }

    @Test
    @WithMockUser(username = "juan", roles = "CLIENTE")
    void actualizar_clienteModificandoSuPropioUsuario_retorna200() throws Exception {
        Usuario cliente = usuarioEjemplo(5L, "juan", "ROLE_CLIENTE");

        when(usuarioRepository.findByUsername("juan")).thenReturn(Optional.of(cliente));
        when(usuarioService.actualizar(eq(5L), any())).thenReturn(cliente);

        mockMvc.perform(put("/api/usuarios/5")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(usuarioJson("juan", "ROLE_CLIENTE")))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "juan", roles = "CLIENTE")
    void actualizar_clienteModificandoOtroUsuario_retorna403() throws Exception {
        Usuario cliente = usuarioEjemplo(5L, "juan", "ROLE_CLIENTE");

        when(usuarioRepository.findByUsername("juan")).thenReturn(Optional.of(cliente));

        mockMvc.perform(put("/api/usuarios/9")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(usuarioJson("otro", "ROLE_CLIENTE")))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void actualizar_usuarioInexistente_retorna404() throws Exception {
        Usuario admin = usuarioEjemplo(1L, "admin", "ROLE_ADMIN");

        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(usuarioService.actualizar(eq(99L), any()))
                .thenThrow(new RecursoNoEncontradoException("Usuario", 99L));

        mockMvc.perform(put("/api/usuarios/99")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(usuarioJson("ghost", "ROLE_CLIENTE")))
                .andExpect(status().isNotFound());
    }
}
