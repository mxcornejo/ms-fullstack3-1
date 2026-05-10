package com.tienda.microservicio.service;

import com.tienda.microservicio.exception.RecursoNoEncontradoException;
import com.tienda.microservicio.exception.SolicitudInvalidaException;
import com.tienda.microservicio.model.Pedido;
import com.tienda.microservicio.model.Producto;
import com.tienda.microservicio.model.Usuario;
import com.tienda.microservicio.repository.PedidoRepository;
import com.tienda.microservicio.repository.ProductoRepository;
import com.tienda.microservicio.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceImplTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private PedidoServiceImpl pedidoService;

    private Usuario usuario;
    private Producto producto;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("juan");
        usuario.setEmail("juan@mail.com");
        usuario.setRol("ROLE_CLIENTE");

        producto = new Producto();
        producto.setId(2L);
        producto.setNombre("Laptop");
        producto.setDescripcion("Gaming");
        producto.setPrecio(new BigDecimal("999.99"));
        producto.setStock(10);
        producto.setCategoria("Computación");
    }

    private Pedido pedidoEjemplo() {
        Pedido p = new Pedido();
        p.setId(10L);
        p.setUsuario(usuario);
        p.setProducto(producto);
        p.setCantidad(2);
        p.setTotal(producto.getPrecio().multiply(BigDecimal.valueOf(2)));
        p.setEstado("PENDIENTE");
        return p;
    }

    // ── obtenerTodos ──────────────────────────────────────────────────────────

    @Test
    void obtenerTodos_retornaListaDePedidos() {
        when(pedidoRepository.findAll()).thenReturn(List.of(pedidoEjemplo()));
        List<Pedido> result = pedidoService.obtenerTodos();
        assertThat(result).hasSize(1);
    }

    // ── obtenerPorId ──────────────────────────────────────────────────────────

    @Test
    void obtenerPorId_existente_retornaPedido() {
        when(pedidoRepository.findById(10L)).thenReturn(Optional.of(pedidoEjemplo()));
        Pedido result = pedidoService.obtenerPorId(10L);
        assertThat(result.getId()).isEqualTo(10L);
    }

    @Test
    void obtenerPorId_inexistente_lanzaExcepcion() {
        when(pedidoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> pedidoService.obtenerPorId(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("99");
    }

    // ── obtenerPorUsuario ─────────────────────────────────────────────────────

    @Test
    void obtenerPorUsuario_retornaListaDePedidos() {
        when(pedidoRepository.findByUsuarioId(1L)).thenReturn(List.of(pedidoEjemplo()));
        List<Pedido> result = pedidoService.obtenerPorUsuario(1L);
        assertThat(result).hasSize(1);
    }

    // ── crear ─────────────────────────────────────────────────────────────────

    @Test
    void crear_pedidoValido_retornaPedidoGuardado() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(2L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(any())).thenReturn(producto);
        Pedido guardado = pedidoEjemplo();
        when(pedidoRepository.save(any())).thenReturn(guardado);

        Pedido result = pedidoService.crear(1L, 2L, 2);
        assertThat(result.getEstado()).isEqualTo("PENDIENTE");
        assertThat(result.getCantidad()).isEqualTo(2);
        verify(productoRepository).save(producto); // stock decremented
        assertThat(producto.getStock()).isEqualTo(8); // 10 - 2
    }

    @Test
    void crear_usuarioInexistente_lanzaExcepcion() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> pedidoService.crear(99L, 2L, 1))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("99");
    }

    @Test
    void crear_productoInexistente_lanzaExcepcion() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> pedidoService.crear(1L, 99L, 1))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("99");
    }

    @Test
    void crear_stockInsuficiente_lanzaExcepcion() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(2L)).thenReturn(Optional.of(producto));
        // producto.getStock() = 10, solicitamos 20
        assertThatThrownBy(() -> pedidoService.crear(1L, 2L, 20))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("Stock insuficiente");
    }

    // ── actualizarEstado ──────────────────────────────────────────────────────

    @Test
    void actualizarEstado_pedidoExistente_actualizaEstado() {
        Pedido pedido = pedidoEjemplo();
        when(pedidoRepository.findById(10L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Pedido result = pedidoService.actualizarEstado(10L, "ENVIADO");
        assertThat(result.getEstado()).isEqualTo("ENVIADO");
    }

    @Test
    void actualizarEstado_pedidoInexistente_lanzaExcepcion() {
        when(pedidoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> pedidoService.actualizarEstado(99L, "ENVIADO"))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    // ── cancelar ──────────────────────────────────────────────────────────────

    @Test
    void cancelar_pedidoExistente_restauraStock() {
        Pedido pedido = pedidoEjemplo();
        when(pedidoRepository.findById(10L)).thenReturn(Optional.of(pedido));
        when(productoRepository.save(any())).thenReturn(producto);
        doNothing().when(pedidoRepository).deleteById(10L);

        pedidoService.cancelar(10L);

        // stock should be restored: 10 + 2 = 12
        assertThat(producto.getStock()).isEqualTo(12);
        verify(pedidoRepository).deleteById(10L);
    }

    @Test
    void cancelar_pedidoInexistente_lanzaExcepcion() {
        when(pedidoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> pedidoService.cancelar(99L))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }
}
