package com.tienda.microservicio.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tienda.microservicio.config.SecurityConfig;
import com.tienda.microservicio.exception.GlobalExceptionHandler;
import com.tienda.microservicio.exception.RecursoNoEncontradoException;
import com.tienda.microservicio.exception.SolicitudInvalidaException;
import com.tienda.microservicio.model.Pedido;
import com.tienda.microservicio.model.Producto;
import com.tienda.microservicio.model.Usuario;
import com.tienda.microservicio.repository.UsuarioRepository;
import com.tienda.microservicio.service.PedidoService;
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
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CatalogoController.class)
@Import({ SecurityConfig.class, GlobalExceptionHandler.class })
class CatalogoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductoService productoService;

    @MockBean
    private PedidoService pedidoService;

    @MockBean
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ObjectMapper objectMapper;

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Producto productoEjemplo(Long id) {
        Producto p = new Producto();
        p.setId(id);
        p.setNombre("Laptop");
        p.setDescripcion("Gaming laptop");
        p.setPrecio(new BigDecimal("999.99"));
        p.setStock(10);
        p.setCategoria("Computación");
        return p;
    }

    private Pedido pedidoEjemplo(Long id) {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setUsername("juan");
        u.setRol("ROLE_CLIENTE");
        u.setEmail("juan@mail.com");

        Pedido p = new Pedido();
        p.setId(id);
        p.setUsuario(u);
        p.setProducto(productoEjemplo(2L));
        p.setCantidad(1);
        p.setTotal(new BigDecimal("999.99"));
        p.setEstado("PENDIENTE");
        return p;
    }

    // ── GET /api/catalogo ─────────────────────────────────────────────────────

    @Test
    void listarProductos_publico_retorna200() throws Exception {
        when(productoService.obtenerTodos()).thenReturn(List.of(productoEjemplo(1L)));

        mockMvc.perform(get("/api/catalogo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Laptop"));
    }

    // ── GET /api/catalogo/{id} ────────────────────────────────────────────────

    @Test
    void verProducto_existente_retorna200() throws Exception {
        when(productoService.obtenerPorId(1L)).thenReturn(productoEjemplo(1L));

        mockMvc.perform(get("/api/catalogo/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void verProducto_inexistente_retorna404() throws Exception {
        when(productoService.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException("Producto", 99L));

        mockMvc.perform(get("/api/catalogo/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // ── POST /api/catalogo/comprar ────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "CLIENTE")
    void comprar_pedidoValido_retorna201() throws Exception {
        when(pedidoService.crear(1L, 2L, 2)).thenReturn(pedidoEjemplo(10L));

        Map<String, Object> body = Map.of("usuarioId", 1, "productoId", 2, "cantidad", 2);

        mockMvc.perform(post("/api/catalogo/comprar")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    void comprar_stockInsuficiente_retorna400() throws Exception {
        when(pedidoService.crear(anyLong(), anyLong(), anyInt()))
                .thenThrow(new SolicitudInvalidaException("Stock insuficiente para 'Laptop'. Disponible: 10"));

        Map<String, Object> body = Map.of("usuarioId", 1, "productoId", 2, "cantidad", 100);

        mockMvc.perform(post("/api/catalogo/comprar")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void comprar_sinAutenticacion_retorna401() throws Exception {
        Map<String, Object> body = Map.of("usuarioId", 1, "productoId", 2, "cantidad", 1);

        mockMvc.perform(post("/api/catalogo/comprar")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isUnauthorized());
    }

    // ── GET /api/catalogo/mis-compras/{usuarioId} ─────────────────────────────

    @Test
    @WithMockUser(roles = "CLIENTE")
    void misCompras_autenticado_retorna200() throws Exception {
        when(pedidoService.obtenerPorUsuario(1L)).thenReturn(List.of(pedidoEjemplo(10L)));

        mockMvc.perform(get("/api/catalogo/mis-compras/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10));
    }

    @Test
    void misCompras_sinAutenticacion_retorna401() throws Exception {
        mockMvc.perform(get("/api/catalogo/mis-compras/1"))
                .andExpect(status().isUnauthorized());
    }

    // ── GET /api/catalogo/compras ─────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void listarTodasLasCompras_comoAdmin_retorna200() throws Exception {
        when(pedidoService.obtenerTodos()).thenReturn(List.of(pedidoEjemplo(10L), pedidoEjemplo(11L)));

        mockMvc.perform(get("/api/catalogo/compras"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    void listarTodasLasCompras_comoCliente_retorna403() throws Exception {
        mockMvc.perform(get("/api/catalogo/compras"))
                .andExpect(status().isForbidden());
    }

    // ── PUT /api/catalogo/compras/{id}/estado ─────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void actualizarEstadoCompra_comoAdmin_retorna200() throws Exception {
        Pedido actualizado = pedidoEjemplo(10L);
        actualizado.setEstado("ENVIADO");
        when(pedidoService.actualizarEstado(10L, "ENVIADO")).thenReturn(actualizado);

        Map<String, String> body = Map.of("estado", "ENVIADO");

        mockMvc.perform(put("/api/catalogo/compras/10/estado")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ENVIADO"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void actualizarEstadoCompra_pedidoInexistente_retorna404() throws Exception {
        when(pedidoService.actualizarEstado(eq(99L), any()))
                .thenThrow(new RecursoNoEncontradoException("Pedido", 99L));

        Map<String, String> body = Map.of("estado", "ENVIADO");

        mockMvc.perform(put("/api/catalogo/compras/99/estado")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isNotFound());
    }

    // ── DELETE /api/catalogo/compras/{id} ─────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void cancelarCompra_comoAdmin_retorna204() throws Exception {
        doNothing().when(pedidoService).cancelar(10L);

        mockMvc.perform(delete("/api/catalogo/compras/10").with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void cancelarCompra_pedidoInexistente_retorna404() throws Exception {
        doThrow(new RecursoNoEncontradoException("Pedido", 99L)).when(pedidoService).cancelar(99L);

        mockMvc.perform(delete("/api/catalogo/compras/99").with(csrf()))
                .andExpect(status().isNotFound());
    }
}
