package com.tienda.microservicio.service;

import com.tienda.microservicio.exception.RecursoNoEncontradoException;
import com.tienda.microservicio.model.Producto;
import com.tienda.microservicio.repository.ProductoRepository;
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
class ProductoServiceImplTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    private Producto producto;

    @BeforeEach
    void setUp() {
        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Laptop");
        producto.setDescripcion("Laptop gaming");
        producto.setPrecio(new BigDecimal("999.99"));
        producto.setStock(10);
        producto.setCategoria("Computación");
    }

    // ── obtenerTodos ──────────────────────────────────────────────────────────

    @Test
    void obtenerTodos_retornaListaDeProductos() {
        when(productoRepository.findAll()).thenReturn(List.of(producto));
        List<Producto> result = productoService.obtenerTodos();
        assertThat(result).hasSize(1).first().extracting(Producto::getNombre).isEqualTo("Laptop");
        verify(productoRepository).findAll();
    }

    @Test
    void obtenerTodos_retornaListaVacia() {
        when(productoRepository.findAll()).thenReturn(List.of());
        List<Producto> result = productoService.obtenerTodos();
        assertThat(result).isEmpty();
    }

    // ── obtenerPorId ──────────────────────────────────────────────────────────

    @Test
    void obtenerPorId_existente_retornaProducto() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        Producto result = productoService.obtenerPorId(1L);
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getNombre()).isEqualTo("Laptop");
    }

    @Test
    void obtenerPorId_inexistente_lanzaRecursoNoEncontrado() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productoService.obtenerPorId(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("99");
    }

    // ── guardar ───────────────────────────────────────────────────────────────

    @Test
    void guardar_retornaProductoGuardado() {
        when(productoRepository.save(any(Producto.class))).thenReturn(producto);
        Producto result = productoService.guardar(producto);
        assertThat(result.getId()).isEqualTo(1L);
        verify(productoRepository).save(producto);
    }

    // ── actualizar ────────────────────────────────────────────────────────────

    @Test
    void actualizar_existente_actualizaCampos() {
        Producto datos = new Producto();
        datos.setNombre("Mouse");
        datos.setDescripcion("Wireless");
        datos.setPrecio(new BigDecimal("29.99"));
        datos.setStock(50);
        datos.setCategoria("Accesorios");

        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto result = productoService.actualizar(1L, datos);
        assertThat(result.getNombre()).isEqualTo("Mouse");
        assertThat(result.getStock()).isEqualTo(50);
    }

    @Test
    void actualizar_inexistente_lanzaExcepcion() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productoService.actualizar(99L, producto))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    // ── eliminar ──────────────────────────────────────────────────────────────

    @Test
    void eliminar_existente_eliminaProducto() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        doNothing().when(productoRepository).deleteById(1L);
        assertThatCode(() -> productoService.eliminar(1L)).doesNotThrowAnyException();
        verify(productoRepository).deleteById(1L);
    }

    @Test
    void eliminar_inexistente_lanzaExcepcion() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productoService.eliminar(99L))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }
}
