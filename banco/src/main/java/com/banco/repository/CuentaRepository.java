package com.banco.repository;

import com.banco.model.Cuenta;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CuentaRepository extends JpaRepository<Cuenta, Long> {

    Optional<Cuenta> findByNumeroCuenta(String numeroCuenta);

    boolean existsByNumeroCuenta(String numeroCuenta);

    @Query("select count(c) > 0 from Cuenta c where c.cliente.id = :clienteId")
    boolean existenCuentasDelCliente(@Param("clienteId") Long clienteId);

    /** Bloquea la fila de la cuenta para que dos movimientos simultáneos no corrompan el saldo. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Cuenta c where c.numeroCuenta = :numero")
    Optional<Cuenta> findByNumeroCuentaParaActualizar(@Param("numero") String numero);
}
