package com.banco.repository;

import com.banco.model.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    Optional<Movimiento> findFirstByCuentaIdOrderByIdDesc(Long cuentaId);

    @Query("select count(m) > 0 from Movimiento m where m.cuenta.id = :cuentaId")
    boolean existenMovimientosDeLaCuenta(@Param("cuentaId") Long cuentaId);
}
