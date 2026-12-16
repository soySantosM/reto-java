package com.banco.service;

import com.banco.dto.CuentaRequest;
import com.banco.dto.CuentaResponse;
import com.banco.exception.BusinessRuleException;
import com.banco.exception.ConflictException;
import com.banco.exception.ResourceNotFoundException;
import com.banco.model.Cliente;
import com.banco.model.Cuenta;
import com.banco.repository.ClienteRepository;
import com.banco.repository.CuentaRepository;
import com.banco.repository.MovimientoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CuentaService {

    private final CuentaRepository cuentaRepository;
    private final ClienteRepository clienteRepository;
    private final MovimientoRepository movimientoRepository;
    private final MovimientoService movimientoService;

    public CuentaService(CuentaRepository cuentaRepository,
                         ClienteRepository clienteRepository,
                         MovimientoRepository movimientoRepository,
                         MovimientoService movimientoService) {
        this.cuentaRepository = cuentaRepository;
        this.clienteRepository = clienteRepository;
        this.movimientoRepository = movimientoRepository;
        this.movimientoService = movimientoService;
    }

    @Transactional(readOnly = true)
    public List<CuentaResponse> listar() {
        return cuentaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CuentaResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional
    public CuentaResponse crear(CuentaRequest request) {
        if (cuentaRepository.existsByNumeroCuenta(request.numeroCuenta())) {
            throw new ConflictException("Ya existe una cuenta con número " + request.numeroCuenta());
        }
        Cuenta cuenta = new Cuenta();
        cuenta.setNumeroCuenta(request.numeroCuenta());
        cuenta.setTipoCuenta(request.tipoCuenta());
        cuenta.setSaldoInicial(request.saldoInicial());
        cuenta.setEstado(request.estado() == null ? Boolean.TRUE : request.estado());
        cuenta.setCliente(buscarCliente(request.clienteId()));
        return toResponse(cuentaRepository.save(cuenta));
    }

    @Transactional
    public CuentaResponse actualizar(Long id, CuentaRequest request) {
        Cuenta cuenta = buscar(id);
        if (!cuenta.getNumeroCuenta().equals(request.numeroCuenta())
                && cuentaRepository.existsByNumeroCuenta(request.numeroCuenta())) {
            throw new ConflictException("Ya existe una cuenta con número " + request.numeroCuenta());
        }
        boolean cambiaSaldoInicial = cuenta.getSaldoInicial().compareTo(request.saldoInicial()) != 0;
        if (cambiaSaldoInicial && movimientoRepository.existenMovimientosDeLaCuenta(id)) {
            throw new BusinessRuleException("No se puede modificar el saldo inicial de una cuenta con movimientos");
        }
        cuenta.setNumeroCuenta(request.numeroCuenta());
        cuenta.setTipoCuenta(request.tipoCuenta());
        cuenta.setSaldoInicial(request.saldoInicial());
        cuenta.setEstado(request.estado() == null ? Boolean.TRUE : request.estado());
        cuenta.setCliente(buscarCliente(request.clienteId()));
        return toResponse(cuentaRepository.save(cuenta));
    }

    @Transactional
    public void eliminar(Long id) {
        Cuenta cuenta = buscar(id);
        if (movimientoRepository.existenMovimientosDeLaCuenta(id)) {
            throw new ConflictException("No se puede eliminar la cuenta: tiene movimientos registrados");
        }
        cuentaRepository.delete(cuenta);
    }

    private Cuenta buscar(Long id) {
        return cuentaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con id " + id));
    }

    private Cliente buscarCliente(String clienteId) {
        return clienteRepository.findByClienteId(clienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con clienteId " + clienteId));
    }

    private CuentaResponse toResponse(Cuenta c) {
        return new CuentaResponse(c.getId(), c.getNumeroCuenta(), c.getTipoCuenta(), c.getSaldoInicial(),
                movimientoService.saldoDisponible(c), c.getEstado(),
                c.getCliente().getClienteId(), c.getCliente().getNombre());
    }
}
