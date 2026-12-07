package com.grupo12.epicentro_gourmet.services;

import com.grupo12.epicentro_gourmet.dtos.CajeroRequestDTO;
import com.grupo12.epicentro_gourmet.dtos.CajeroResumenDTO;
import com.grupo12.epicentro_gourmet.dtos.CajeroUpdateDTO;
import com.grupo12.epicentro_gourmet.dtos.CierreCajaDTO;
import com.grupo12.epicentro_gourmet.entities.Cajero;
import com.grupo12.epicentro_gourmet.enums.Turno;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ICajeroService {

    CajeroResumenDTO crearCajero(CajeroRequestDTO requestDTO);

    List<CajeroResumenDTO> buscarCajeros(Long unidadId, Turno turno, Boolean activo, Long festivalId);

    CajeroResumenDTO obtenerCajero(Long id, Long festivalId);

    CajeroResumenDTO modificarCajero(Long id, CajeroUpdateDTO dto);

    void darDeBaja(Long id);

    void reactivar(Long id);

    List<CierreCajaDTO> historialCierres(Long id);

}
