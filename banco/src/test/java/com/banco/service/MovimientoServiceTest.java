package com.banco.service;

import com.banco.dto.MovimientoRequest;
import com.banco.dto.MovimientoResponse;
import com.banco.exception.SaldoNoDisponibleException;
import com.banco.model.Cuenta;
import com.banco.model.Movimiento;
import com.banco.repository.CuentaRepository;
import com.banco.repository.MovimientoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovimientoServiceTest {

    @Mock
    private MovimientoRepository movimientoRepository;

    @Mock
    private CuentaRepository cuentaRepository;

    @InjectMocks
    private MovimientoService movimientoService;

    private Cuenta cuenta;

    @BeforeEach
    void setUp() {
        cuenta = new Cuenta();
        cuenta.setId(1L);
        cuenta.setNumeroCuenta("478758");
        cuenta.setSaldoInicial(new BigDecimal("2000"));
        cuenta.setEstado(true);
        when(cuentaRepository.findByNumeroCuentaParaActualizar("478758")).thenReturn(Optional.of(cuenta));
        when(movimientoRepository.findFirstByCuentaIdOrderByIdDesc(1L)).thenReturn(Optional.empty());
    }

    @Test
    void retiro_descuentaDelSaldoInicial() {
        when(movimientoRepository.save(any(Movimiento.class))).thenAnswer(inv -> inv.getArgument(0));

        MovimientoResponse resp = movimientoService.crear(
                new MovimientoRequest("478758", new BigDecimal("-575"), null, null));

        assertEquals("Retiro", resp.tipoMovimiento());
        assertEquals(0, new BigDecimal("1425").compareTo(resp.saldo()));
    }

    @Test
    void retiroMayorAlSaldo_lanzaSaldoNoDisponible() {
        SaldoNoDisponibleException ex = assertThrows(SaldoNoDisponibleException.class,
                () -> movimientoService.crear(new MovimientoRequest("478758", new BigDecimal("-2500"), null, null)));

        assertEquals("Saldo no disponible", ex.getMessage());
    }
}
