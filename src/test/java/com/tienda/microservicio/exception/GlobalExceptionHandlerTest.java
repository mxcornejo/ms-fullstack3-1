package com.tienda.microservicio.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for GlobalExceptionHandler — no Spring context needed.
 * Calls handler methods directly and verifies the response.
 */
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    // ── 404 RecursoNoEncontradoException ──────────────────────────────────────

    @Test
    void handleRecursoNoEncontrado_retorna404ConMensaje() {
        RecursoNoEncontradoException ex = new RecursoNoEncontradoException("Producto", 1L);
        ResponseEntity<Map<String, Object>> response = handler.handleRecursoNoEncontrado(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("status")).isEqualTo(404);
        assertThat(response.getBody().get("mensaje").toString()).contains("Producto");
    }

    @Test
    void handleRecursoNoEncontrado_mensajeLibre_retorna404() {
        RecursoNoEncontradoException ex = new RecursoNoEncontradoException("Recurso libre no encontrado");
        ResponseEntity<Map<String, Object>> response = handler.handleRecursoNoEncontrado(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assertThat(response.getBody().get("error")).isEqualTo("Not Found");
    }

    // ── 400 SolicitudInvalidaException ────────────────────────────────────────

    @Test
    void handleSolicitudInvalida_retorna400ConMensaje() {
        SolicitudInvalidaException ex = new SolicitudInvalidaException("Stock insuficiente");
        ResponseEntity<Map<String, Object>> response = handler.handleSolicitudInvalida(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody().get("status")).isEqualTo(400);
        assertThat(response.getBody().get("mensaje")).isEqualTo("Stock insuficiente");
    }

    // ── 400 MethodArgumentNotValidException ───────────────────────────────────

    @Test
    @SuppressWarnings("unchecked")
    void handleValidacion_retorna400ConListaDeErrores() throws Exception {
        // Build a BindingResult with one field error
        Object target = new Object();
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(target, "target");
        bindingResult.addError(new FieldError("target", "campo", "El campo no puede estar vacío"));

        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);
        ResponseEntity<Map<String, Object>> response = handler.handleValidacion(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody().get("status")).isEqualTo(400);
        java.util.List<String> errores = (java.util.List<String>) response.getBody().get("errores");
        assertThat(errores).contains("El campo no puede estar vacío");
    }

    // ── 500 Generic Exception ─────────────────────────────────────────────────

    @Test
    void handleGeneral_retorna500() {
        RuntimeException ex = new RuntimeException("Error inesperado");
        ResponseEntity<Map<String, Object>> response = handler.handleGeneral(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().get("status")).isEqualTo(500);
        assertThat(response.getBody().get("error")).isEqualTo("Internal Server Error");
    }

    // ── errorBody helper (via responses) ──────────────────────────────────────

    @Test
    void responseBody_contieneTimestamp() {
        RecursoNoEncontradoException ex = new RecursoNoEncontradoException("x", 1L);
        ResponseEntity<Map<String, Object>> response = handler.handleRecursoNoEncontrado(ex);

        assertThat(response.getBody()).containsKey("timestamp");
        assertThat(response.getBody()).containsKey("error");
        assertThat(response.getBody()).containsKey("mensaje");
    }
}
