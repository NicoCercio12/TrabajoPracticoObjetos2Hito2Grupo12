package com.grupo12.epicentro_gourmet.repositories;

import com.grupo12.epicentro_gourmet.entities.Plato;
import org.springframework.data.jpa.repository.JpaRepository;
import com.grupo12.epicentro_gourmet.dtos.PlatoListadoDTO;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import org.springframework.data.repository.query.Param;

public interface IPlatoRepository extends JpaRepository<Plato, Long> {
    @Query("""
        SELECT new com.grupo12.epicentro_gourmet.dtos.PlatoListadoDTO(
            p.idPlato,
            p.nombre,
            p.precioVenta,
            p.costoProduccion,
            u.id,
            u.nombreComercial
        )
        FROM UnidadDeVenta u
        JOIN u.lstPlatos p
        WHERE u.responsable.usuario.username = :username
            AND (:unidadId IS NULL OR u.id = :unidadId)
            AND (:nombre IS NULL OR LOCATE(LOWER(:nombre), LOWER(p.nombre)) > 0)
            AND (:precioMaximo IS NULL OR p.precioVenta <= :precioMaximo)
        ORDER BY u.nombreComercial, p.nombre, p.idPlato
        """)
    List<PlatoListadoDTO> buscarPorResponsable(
            @Param("username") String username,
            @Param("unidadId") Long unidadId,
            @Param("nombre") String nombre,
            @Param("precioMaximo") Double precioMaximo);

    default List<PlatoListadoDTO> listarPorResponsable(String username) {
        return buscarPorResponsable(username, null, null, null);
    }
}
