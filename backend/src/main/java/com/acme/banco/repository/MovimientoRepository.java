package com.acme.banco.repository;

import com.acme.banco.domain.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {
  List<Movimiento> findByCuentaIdOrderByFechaDesc(Long cuentaId);

  @Query(
      "select coalesce(sum(abs(m.valor)),0) from Movimiento m where m.cuenta.id=:cuentaId and m.tipoMovimiento=:tipo and m.fecha between :start and :end")
  BigDecimal sumDailyDebit(
      @Param("cuentaId") Long cuentaId,
      @Param("tipo") TipoMovimiento tipo,
      @Param("start") LocalDateTime start,
      @Param("end") LocalDateTime end);

  @Query(
      "select m from Movimiento m join fetch m.cuenta c join fetch c.cliente cl where cl.id=:clienteId and m.fecha between :start and :end order by m.fecha asc")
  List<Movimiento> findReportRows(
      @Param("clienteId") UUID clienteId,
      @Param("start") LocalDateTime start,
      @Param("end") LocalDateTime end);

  @Query(
      value =
          "select * from movimientos where cuenta_id=:cuentaId order by fecha desc, id desc limit 1",
      nativeQuery = true)
  List<Movimiento> findLatestByCuenta(@Param("cuentaId") Long cuentaId);
}
