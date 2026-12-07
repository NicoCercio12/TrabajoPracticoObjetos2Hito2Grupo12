package com.grupo12.epicentro_gourmet.repositories;

import com.grupo12.epicentro_gourmet.entities.Cajero;
import com.grupo12.epicentro_gourmet.enums.Turno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ICajeroRepository extends JpaRepository<Cajero, Long> {

    @Query("""
        select c from Cajero c
        where (:unidadId is null or c.unidadAsignada.id = :unidadId)
          and (:turno is null or c.turno = :turno)
          and (:activo is null or c.activo = :activo)
        order by c.apellido, c.nombre
        """)
    List<Cajero> buscarConFiltros(@Param("unidadId") Long unidadId,
                                  @Param("turno") Turno turno,
                                  @Param("activo") Boolean activo);
}
