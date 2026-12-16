package com.banco.service;

import com.banco.dto.MovimientoRequest;
import com.banco.dto.MovimientoResponse;
import com.banco.exception.BusinessRuleException;
import com.banco.exception.ResourceNotFoundException;
import com.banco.exception.SaldoNoDisponibleException;
import com.banco.model.Cuenta;
import com.banco.model.Movimiento;
import com.banco.repository.CuentaRepository;
import com.banco.repository.MovimientoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MovimientoService {

    private static final String DEPOSITO = "Deposito";
    private static final String RETIRO = "Retiro";

    private final MovimientoRepository movimientoRepository;
    private final CuentaRepository cuentaRepository;

    public MovimientoService(MovimientoRepository movimientoRepository, CuentaRepository cuentaRepository) {
        this.movimientoRepository = movimientoRepository;
        this.cuentaRepository = cuentaRepository;
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponse> listar() {
        return movimientoRepository.findAll().stream().map(MovimientoService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MovimientoResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    /** F2 + F3: registra el movimiento y actualiza el saldo; falla con "Saldo no disponible" si no alcanza. */
    @Transactional
    public MovimientoResponse crear(MovimientoRequest request) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuentaParaActualizar(request.numeroCuenta())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cuenta no encontrada con número " + request.numeroCuenta()));
        if (!Boolean.TRUE.equals(cuenta.getEstado())) {
            throw new BusinessRuleException("La cuenta " + cuenta.getNumeroCuenta() + " está inactiva");
        }

        BigDecimal valor = normalizarValor(request.valor(), request.tipoMovimiento());
        BigDecimal nuevoSaldo = saldoDisponible(cuenta).add(valor);
        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaldoNoDisponibleException();
        }

        Movimiento movimiento = new Movimiento();
        movimiento.setCuenta(cuenta);
        movimiento.setFecha(request.fecha() != null ? request.fecha() : LocalDateTime.now());
        movimiento.setValor(valor);
        movimiento.setTipoMovimiento(tipoDe(valor));
        movimiento.setSaldo(nuevoSaldo);
        return toResponse(movimientoRepository.save(movimiento));
    }

    /** Solo se puede modificar el último movimiento de una cuenta (si no, los saldos posteriores quedarían mal). */
    @Transactional
    public MovimientoResponse actualizar(Long id, MovimientoRequest request) {
        Movimiento movimiento = buscar(id);
        Cuenta cuenta = bloquearCuenta(movimiento);
        validarEsUltimo(movimiento, cuenta);
        if (!cuenta.getNumeroCuenta().equals(request.numeroCuenta())) {
            throw new BusinessRuleException("No se puede cambiar la cuenta de un movimiento");
        }

        BigDecimal valor = normalizarValor(request.valor(), request.tipoMovimiento());
        BigDecimal saldoBase = movimiento.getSaldo().subtract(movimiento.getValor());
        BigDecimal nuevoSaldo = saldoBase.add(valor);
        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaldoNoDisponibleException();
        }

        movimiento.setValor(valor);
        movimiento.setTipoMovimiento(tipoDe(valor));
        movimiento.setSaldo(nuevoSaldo);
        if (request.fecha() != null) {
            movimiento.setFecha(request.fecha());
        }
        return toResponse(movimientoRepository.save(movimiento));
    }

    /** Solo se puede eliminar el último movimiento de una cuenta. */
    @Transactional
    public void eliminar(Long id) {
        Movimiento movimiento = buscar(id);
        Cuenta cuenta = bloquearCuenta(movimiento);
        validarEsUltimo(movimiento, cuenta);
        movimientoRepository.delete(movimiento);
    }

    /** Saldo actual = saldo del último movimiento, o el saldo inicial si no hay movimientos. */
    @Transactional(readOnly = true)
    public BigDecimal saldoDisponible(Cuenta cuenta) {
        return movimientoRepository.findFirstByCuentaIdOrderByIdDesc(cuenta.getId())
                .map(Movimiento::getSaldo)
                .orElse(cuenta.getSaldoInicial());
    }

    private Movimiento buscar(Long id) {
        return movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado con id " + id));
    }

    private Cuenta bloquearCuenta(Movimiento movimiento) {
        return cuentaRepository.findByNumeroCuentaParaActualizar(movimiento.getCuenta().getNumeroCuenta())
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta del movimiento no encontrada"));
    }

    private void validarEsUltimo(Movimiento movimiento, Cuenta cuenta) {
        boolean esUltimo = movimientoRepository.findFirstByCuentaIdOrderByIdDesc(cuenta.getId())
                .map(ultimo -> ultimo.getId().equals(movimiento.getId()))
                .orElse(false);
        if (!esUltimo) {
            throw new BusinessRuleException("Solo se puede modificar o eliminar el último movimiento de la cuenta");
        }
    }

    /** Si viene tipoMovimiento, define el signo; si no, se respeta el signo de valor. */
    private BigDecimal normalizarValor(BigDecimal valor, String tipoMovimiento) {
        if (valor.signum() == 0) {
            throw new BusinessRuleException("El valor del movimiento no puede ser cero");
        }
        if (tipoMovimiento == null || tipoMovimiento.isBlank()) {
            return valor;
        }
        if (RETIRO.equalsIgnoreCase(tipoMovimiento)) {
            return valor.abs().negate();
        }
        if (DEPOSITO.equalsIgnoreCase(tipoMovimiento)) {
            return valor.abs();
        }
        throw new BusinessRuleException("tipoMovimiento inválido: use 'Deposito' o 'Retiro'");
    }

    private static String tipoDe(BigDecimal valor) {
        return valor.signum() > 0 ? DEPOSITO : RETIRO;
    }

    private static MovimientoResponse toResponse(Movimiento m) {
        return new MovimientoResponse(m.getId(), m.getFecha(), m.getTipoMovimiento(),
                m.getValor(), m.getSaldo(), m.getCuenta().getNumeroCuenta());
    }
}
