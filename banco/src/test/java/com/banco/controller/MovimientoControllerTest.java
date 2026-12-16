package com.banco.controller;

import com.banco.dto.MovimientoRequest;
import com.banco.dto.MovimientoResponse;
import com.banco.exception.SaldoNoDisponibleException;
import com.banco.service.MovimientoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MovimientoController.class)
class MovimientoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MovimientoService movimientoService;

    @Test
    void registrarRetiro_devuelve201ConElNuevoSaldo() throws Exception {
        MovimientoRequest request = new MovimientoRequest("478758", new BigDecimal("-575"), null, null);
        MovimientoResponse response = new MovimientoResponse(1L, LocalDateTime.now(), "Retiro",
                new BigDecimal("-575"), new BigDecimal("1425"), "478758");
        when(movimientoService.crear(any(MovimientoRequest.class))).thenReturn(response);

        mockMvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipoMovimiento").value("Retiro"))
                .andExpect(jsonPath("$.saldo").value(1425))
                .andExpect(jsonPath("$.numeroCuenta").value("478758"));
    }

    @Test
    void registrarRetiroSinSaldo_devuelve400ConMensajeSaldoNoDisponible() throws Exception {
        MovimientoRequest request = new MovimientoRequest("496825", new BigDecimal("-1000"), null, null);
        when(movimientoService.crear(any(MovimientoRequest.class))).thenThrow(new SaldoNoDisponibleException());

        mockMvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Saldo no disponible"));
    }
}
