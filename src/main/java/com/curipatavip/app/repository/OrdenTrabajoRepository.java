package com.curipatavip.app.repository;

import com.curipatavip.app.dto.OrdenDTO;
import com.curipatavip.app.model.OrdenTrabajo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface OrdenTrabajoRepository extends JpaRepository<OrdenTrabajo, Integer> {

    @Query("""
        SELECT new com.curipatavip.app.dto.OrdenDTO(
            o.idOrden, o.codigoOrden, o.servicio, o.categoria, o.precio, o.estado,
            o.fechaIngreso, o.observaciones,
            v.placa, v.marca, v.modelo, v.anio, v.color,
            c.dni, c.nombreCompleto, c.telefono, c.email
        )
        FROM OrdenTrabajo o
        INNER JOIN o.vehiculo v
        INNER JOIN v.cliente c
        WHERE (:estado IS NULL OR :estado = '' OR o.estado = :estado)
          AND (:placa IS NULL OR :placa = '' OR v.placa LIKE CONCAT(UPPER(:placa), '%'))
        ORDER BY o.fechaIngreso DESC, o.idOrden DESC
    """)
    Page<OrdenDTO> buscarOrdenesOptimizadas(
        @Param("estado") String estado,
        @Param("placa") String placa,
        Pageable pageable
    );

    @Query("""
        SELECT new com.curipatavip.app.dto.OrdenDTO(
            o.idOrden, o.codigoOrden, o.servicio, o.categoria, o.precio, o.estado,
            o.fechaIngreso, o.observaciones,
            v.placa, v.marca, v.modelo, v.anio, v.color,
            c.dni, c.nombreCompleto, c.telefono, c.email
        )
        FROM OrdenTrabajo o
        INNER JOIN o.vehiculo v
        INNER JOIN v.cliente c
        WHERE o.idOrden = :id
    """)
    Optional<OrdenDTO> obtenerDetallePorId(@Param("id") Integer id);
}