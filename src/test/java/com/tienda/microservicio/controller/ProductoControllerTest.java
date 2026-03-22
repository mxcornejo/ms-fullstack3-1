package com.tienda.microservicio.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tienda.microservicio.config.SecurityConfig;
import com.tienda.microservicio.exception.GlobalExceptionHandler;
import com.tienda.microservicio.exception.RecursoNoEncontradoException;
import com.tienda.microservicio.model.Producto;
import com.tienda.microservicio.repository.UsuarioRepository;
import com.tienda.microservicio.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductoController.class)
@Import({ SecurityConfig.class, GlobalExceptionHandler.class })
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductoService productoService;

    @MockBean
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ObjectMapper objectMapper;

    // ── Helper ────────────────────────────────────────────────────────────────

    private Producto productoEjemplo(Long id) {
        Producto p = new Producto();
        p.setId(id);
        p.setNombre("Laptop Gaming ASUS ROG");
        p.setDescripcion("Laptop para gaming i7, 16 GB RAM");
        p.setPrecio(new BigDecimal("1299.99"));
        p.setStock(15);
        p.setCategoria("Computación");
        return p;
    }

    // ── Tests GET /api/productos ──────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void obtenerTodos_comoAdmin_retorna200ConListaDeProductos() throws Exception {
        when(productoService.obtenerTodos()).thenReturn(List.of(productoEjemplo(1L)));

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Laptop Gaming ASUS ROG"))
                .andExpect(jsonPath("$[0].precio").value(1299.99));
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    void obtenerTodos_comoCliente_retorna403() throws Exception {
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isForbidden());
    }

    // ── Tests GET /api/productos/{id} ─────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void obtenerPorId_existente_retorna200() throws Exception {
        when(productoService.obtenerPorId(1L)).thenReturn(productoEjemplo(1L));

        mockMvc.perform(get("/api/productos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Laptop Gaming ASUS ROG"))
                .andExpect(jsonPath("$.categoria").value("Computación"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void obtenerPorId_inexistente_retorna404() throws Exception {
        when(productoService.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException("Producto", 99L));

        mockMvc.perform(get("/api/productos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensaje").value("Producto con ID 99 no encontrado"));
    }

    // ── Tests POST /api/productos ─────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void agregar_productoValido_retorna201() throws Exception {
        Producto nuevo = productoEjemplo(null);
        Producto guardado = productoEjemplo(2L);
        when(productoService.guardar(any(Producto.class))).thenReturn(guardado);

        mockMvc.perform(post("/api/productos")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(nuevo)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void agregar_camposVacios_retorna400() throws Exception {
        // Producto sin campos obligatorios
        Producto invalido = new Producto();

        mockMvc.perform(post("/api/productos")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errores").isArray());
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    void agregar_comoCliente_retorna403() throws Exception {
        mockMvc.perform(post("/api/productos")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productoEjemplo(null))))
                .andExpect(status().isForbidden());
    }

    // ── Tests PUT /api/productos/{id} ─────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void actualizar_existente_retorna200() throws Exception {
        Producto actualizado = productoEjemplo(1L);
        when(productoService.actualizar(eq(1L), any(Producto.class))).thenReturn(actualizado);

        mockMvc.perform(put("/api/productos/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(actualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Laptop Gaming ASUS ROG"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void actualizar_inexistente_retorna404() throws Exception {
        when(productoService.actualizar(eq(99L), any(Producto.class)))
                .thenThrow(new RecursoNoEncontradoException("Producto", 99L));

        mockMvc.perform(put("/api/productos/99")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productoEjemplo(99L))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensaje").value("Producto con ID 99 no encontrado"));
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    void actualizar_comoCliente_retorna403() throws Exception {
        mockMvc.perform(put("/api/productos/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productoEjemplo(1L))))
                .andExpect(status().isForbidden());
    }

    // ── Tests DELETE /api/productos/{id} ──────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void eliminar_existente_retorna204() throws Exception {
        doNothing().when(productoService).eliminar(1L);

        mockMvc.perform(delete("/api/productos/1").with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void eliminar_inexistente_retorna404() throws Exception {
        doThrow(new RecursoNoEncontradoException("Producto", 99L))
                .when(productoService).eliminar(99L);

        mockMvc.perform(delete("/api/productos/99").with(csrf()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensaje").value("Producto con ID 99 no encontrado"));
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    void eliminar_comoCliente_retorna403() throws Exception {
        mockMvc.perform(delete("/api/productos/1").with(csrf()))
                .andExpect(status().isForbidden());
    }
}
