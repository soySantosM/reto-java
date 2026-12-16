package com.banco.service;

import com.banco.dto.ClienteRequest;
import com.banco.dto.ClienteResponse;
import com.banco.exception.ConflictException;
import com.banco.exception.ResourceNotFoundException;
import com.banco.model.Cliente;
import com.banco.repository.ClienteRepository;
import com.banco.repository.CuentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final CuentaRepository cuentaRepository;

    public ClienteService(ClienteRepository clienteRepository, CuentaRepository cuentaRepository) {
        this.clienteRepository = clienteRepository;
        this.cuentaRepository = cuentaRepository;
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clienteRepository.findAll().stream().map(ClienteService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional
    public ClienteResponse crear(ClienteRequest request) {
        if (clienteRepository.existsByClienteId(request.clienteId())) {
            throw new ConflictException("Ya existe un cliente con clienteId " + request.clienteId());
        }
        if (clienteRepository.existsByIdentificacion(request.identificacion())) {
            throw new ConflictException("Ya existe una persona con identificación " + request.identificacion());
        }
        Cliente cliente = new Cliente();
        aplicar(cliente, request);
        return toResponse(clienteRepository.save(cliente));
    }

    @Transactional
    public ClienteResponse actualizar(Long id, ClienteRequest request) {
        Cliente cliente = buscar(id);
        if (!cliente.getClienteId().equals(request.clienteId())
                && clienteRepository.existsByClienteId(request.clienteId())) {
            throw new ConflictException("Ya existe un cliente con clienteId " + request.clienteId());
        }
        if (!cliente.getIdentificacion().equals(request.identificacion())
                && clienteRepository.existsByIdentificacion(request.identificacion())) {
            throw new ConflictException("Ya existe una persona con identificación " + request.identificacion());
        }
        aplicar(cliente, request);
        return toResponse(clienteRepository.save(cliente));
    }

    @Transactional
    public void eliminar(Long id) {
        Cliente cliente = buscar(id);
        if (cuentaRepository.existenCuentasDelCliente(id)) {
            throw new ConflictException("No se puede eliminar el cliente: tiene cuentas asociadas");
        }
        clienteRepository.delete(cliente);
    }

    private Cliente buscar(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id " + id));
    }

    private void aplicar(Cliente cliente, ClienteRequest r) {
        cliente.setNombre(r.nombre());
        cliente.setGenero(r.genero());
        cliente.setEdad(r.edad());
        cliente.setIdentificacion(r.identificacion());
        cliente.setDireccion(r.direccion());
        cliente.setTelefono(r.telefono());
        cliente.setClienteId(r.clienteId());
        cliente.setContrasena(r.contrasena());
        cliente.setEstado(r.estado() == null ? Boolean.TRUE : r.estado());
    }

    private static ClienteResponse toResponse(Cliente c) {
        return new ClienteResponse(c.getId(), c.getNombre(), c.getGenero(), c.getEdad(),
                c.getIdentificacion(), c.getDireccion(), c.getTelefono(), c.getClienteId(), c.getEstado());
    }
}
