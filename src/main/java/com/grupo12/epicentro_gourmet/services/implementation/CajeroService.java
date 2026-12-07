package com.grupo12.epicentro_gourmet.services.implementation;

import com.grupo12.epicentro_gourmet.dtos.CajeroRequestDTO;
import com.grupo12.epicentro_gourmet.dtos.CajeroResumenDTO;
import com.grupo12.epicentro_gourmet.dtos.CajeroUpdateDTO;
import com.grupo12.epicentro_gourmet.dtos.CierreCajaDTO;
import com.grupo12.epicentro_gourmet.entities.Cajero;
import com.grupo12.epicentro_gourmet.entities.Festival;
import com.grupo12.epicentro_gourmet.entities.UnidadDeVenta;
import com.grupo12.epicentro_gourmet.enums.Turno;
import com.grupo12.epicentro_gourmet.repositories.*;
import com.grupo12.epicentro_gourmet.services.ICajeroService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CajeroService implements ICajeroService {

    private final ICajeroRepository cajeroRepository;
    private final IEmpleadoRepository empleadoRepository;
    private final IUnidadDeVentaRepository unidadDeVentaRepository;
    private final IFestivalRepository festivalRepository;
    private final ICierreCajaRepository cierreCajaRepository;


    public CajeroService(ICajeroRepository cajeroRepository, IEmpleadoRepository empleadoRepository, IUnidadDeVentaRepository unidadDeVentaRepository, IFestivalRepository festivalRepository, ICierreCajaRepository cierreCajaRepository) {
        this.cajeroRepository = cajeroRepository;
        this.empleadoRepository = empleadoRepository;
        this.unidadDeVentaRepository = unidadDeVentaRepository;
        this.festivalRepository = festivalRepository;
        this.cierreCajaRepository = cierreCajaRepository;
    }

    @Override
    @Transactional
    public CajeroResumenDTO crearCajero(CajeroRequestDTO requestDTO) {
        if(empleadoRepository.existsByDni(requestDTO.getDni())){
            throw new IllegalArgumentException("ERROR: ya existe un empleado con este dni");
        }

        Cajero cajero = new Cajero(
                requestDTO.getNombre(),
                requestDTO.getApellido(),
                requestDTO.getDni(),
                requestDTO.getEmail(),
                requestDTO.getFechaNacimiento(),
                requestDTO.getFechaIngreso(),
                requestDTO.getTurno()

        );

        if(!cajero.esMayorDeEdad()){
            throw new IllegalArgumentException("ERROR: el empleado debe ser mayor de edad");
        }

        if(requestDTO.getUnidadAsignadaId() != null) {
            UnidadDeVenta unidadDeVenta = unidadDeVentaRepository.findById(requestDTO.getUnidadAsignadaId())
                    .orElseThrow(() -> new IllegalArgumentException("Unidad de venta no encontrada"));

        }

        Cajero guardado = cajeroRepository.save(cajero);

        Festival festival = null;
        if(requestDTO.getFestivalIdCalculo() != null) {
            festival = festivalRepository.findById(requestDTO.getFestivalIdCalculo())
                    .orElseThrow(() -> new IllegalArgumentException("ERROR: no se encontró el festival"));
        }

        return mapearAResumenDTO(guardado, festival);
    }


    @Override
    @Transactional(readOnly = true)
    public List<CajeroResumenDTO> buscarCajeros(
            Long unidadId,
            Turno turno,
            Boolean activo,
            Long festivalId
    ) {
        Festival festival = null;
        if (festivalId != null) {
            festival = festivalRepository.findById(festivalId)
                    .orElseThrow(() -> new IllegalArgumentException("Festival no encontrado"));
        }

        final Festival festivalFinal = festival;
        return cajeroRepository.buscarConFiltros(unidadId, turno, activo).stream()
                .map(c -> mapearAResumenDTO(c, festivalFinal))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CajeroResumenDTO obtenerCajero(Long id, Long festivalId) {
        Cajero cajero = buscarOFallar(id);
        return mapearAResumenDTO(cajero, buscarFestivalOpcional(festivalId));
    }

    @Override
    @Transactional
    public CajeroResumenDTO modificarCajero(Long id, CajeroUpdateDTO dto){
    Cajero cajero = buscarOFallar(id);

    if(dto.getEmail() != null){
        cajero.setEmail(cajero.getEmail());
    }

    cajero.setTurno(dto.getTurno());

    if(dto.getUnidadAsignadaId() != null) {
        cajero.setUnidadAsignada(buscarUnidad(dto.getUnidadAsignadaId()));
    }

    return mapearAResumenDTO(cajeroRepository.save(cajero), null);

    }

    @Override
    @Transactional
    public void darDeBaja(Long id) {
        Cajero cajero = buscarOFallar(id);

        if(!cajero.isActivo()){
            throw new IllegalArgumentException("ERROR: El cajero ya fue dado de baja");
        }

        cajero.darDeBaja();
        cajeroRepository.save(cajero);
    }

    @Override
    @Transactional
    public void reactivar(Long id) {
        Cajero cajero = buscarOFallar(id);

        if(cajero.isActivo()){
            throw new IllegalArgumentException("ERROR: El cajero ya está activo");
        }

        cajero.reactivar();
        cajeroRepository.save(cajero);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CierreCajaDTO> historialCierres(Long id) {
        Cajero cajero = buscarOFallar(id);
        return cierreCajaRepository.findByCajeroOrderByFechaDesc(cajero).stream()
                .map(c -> CierreCajaDTO.builder()
                        .id(c.getId())
                        .fecha(c.getFecha())
                        .totalRecaudado(c.getTotalRecaudado())
                        .build())
                .toList();
    }

    //Metodos complementarios para agilizar busquedas

    private Cajero buscarOFallar(Long id){
        return cajeroRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("ERROR: No se encontró al empleado"));
    }

    private UnidadDeVenta buscarUnidad(Long unidadId) {
        return unidadDeVentaRepository.findById(unidadId)
                .orElseThrow(() -> new EntityNotFoundException("ERROR: No se encontró la unidad de venta"));
    }

    private Festival buscarFestivalOpcional(Long festivalId){
        return festivalRepository.findById(festivalId)
                .orElseThrow(() -> new EntityNotFoundException("ERROR: Festival no encontrado"));
    }

    //Mapeo a DTO

    private CajeroResumenDTO mapearAResumenDTO(Cajero cajero, Festival festival) {
        Long unidadId = cajero.getUnidadAsignada() != null ? cajero.getUnidadAsignada().getId() : null;
        String nombreUnidad = cajero.getUnidadAsignada() != null ? cajero.getUnidadAsignada().getNombreComercial() : null;
        double sueldo = cajero.calcularSueldo(festival);

        return CajeroResumenDTO.builder()
                .idEmpleado(cajero.getIdEmpleado())
                .nombre(cajero.getNombre())
                .apellido(cajero.getApellido())
                .dni(cajero.getDni())
                .activo(cajero.isActivo())
                .turno(cajero.getTurno())
                .unidadAsignadaId(unidadId)
                .nombreUnidadAsignada(nombreUnidad)
                .antiguedadAnios(cajero.calcularAntiguedad())
                .fechaIngreso(cajero.getFechaIngreso())
                .sueldoEstimado(sueldo)
                .build();
    }
}
