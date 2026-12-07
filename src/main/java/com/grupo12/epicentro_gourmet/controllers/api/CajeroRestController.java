package com.grupo12.epicentro_gourmet.controllers.api;

import com.grupo12.epicentro_gourmet.dtos.CajeroRequestDTO;
import com.grupo12.epicentro_gourmet.dtos.CajeroResumenDTO;
import com.grupo12.epicentro_gourmet.dtos.CajeroUpdateDTO;
import com.grupo12.epicentro_gourmet.dtos.CierreCajaDTO;
import com.grupo12.epicentro_gourmet.enums.Turno;
import com.grupo12.epicentro_gourmet.services.ICajeroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/cajeros")
@RequiredArgsConstructor
@Tag(name = "Cajeros", description = "Alta, consulta, modificación y baja de cajeros")
public class CajeroRestController {

    private final ICajeroService cajeroService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar un cajero",
            description = "Valida DNI único y mayoría de edad; opcionalmente asigna unidad y calcula el sueldo estimado para un festival")
    @ApiResponse(responseCode = "201", description = "Cajero creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos, DNI repetido o menor de edad")
    public CajeroResumenDTO crearCajero(@Valid @RequestBody CajeroRequestDTO requestDTO) {
        return cajeroService.crearCajero(requestDTO);
    }

    @GetMapping
    @Operation(summary = "Listar cajeros con filtros opcionales")
    @ApiResponse(responseCode = "200", description = "Listado de cajeros")
    public List<CajeroResumenDTO> buscarCajeros(
            @Parameter(description = "Id de la unidad asignada") @RequestParam(required = false) Long unidadId,
            @Parameter(description = "Turno del cajero") @RequestParam(required = false) Turno turno,
            @Parameter(description = "Solo activos o solo inactivos") @RequestParam(required = false) Boolean activo,
            @Parameter(description = "Festival para calcular el sueldo estimado") @RequestParam(required = false) Long festivalId) {
        return cajeroService.buscarCajeros(unidadId, turno, activo, festivalId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un cajero por id")
    @ApiResponse(responseCode = "200", description = "Cajero encontrado")
    @ApiResponse(responseCode = "404", description = "Cajero inexistente")
    public CajeroResumenDTO obtenerCajero(
            @PathVariable Long id,
            @Parameter(description = "Festival para calcular el sueldo estimado") @RequestParam(required = false) Long festivalId) {
        return cajeroService.obtenerCajero(id, festivalId);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modificar email, turno y unidad de un cajero")
    @ApiResponse(responseCode = "200", description = "Cajero modificado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o unidad inexistente")
    @ApiResponse(responseCode = "404", description = "Cajero inexistente")
    public CajeroResumenDTO modificarCajero(@PathVariable Long id,
                                            @Valid @RequestBody CajeroUpdateDTO dto) {
        return cajeroService.modificarCajero(id, dto);
    }

    @PatchMapping("/{id}/baja")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Dar de baja a un cajero (baja lógica)")
    @ApiResponse(responseCode = "204", description = "Cajero dado de baja")
    @ApiResponse(responseCode = "400", description = "El cajero ya estaba de baja")
    @ApiResponse(responseCode = "404", description = "Cajero inexistente")
    public void darDeBaja(@PathVariable Long id) {
        cajeroService.darDeBaja(id);
    }

    @PatchMapping("/{id}/reactivar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Reactivar un cajero dado de baja")
    @ApiResponse(responseCode = "204", description = "Cajero reactivado")
    @ApiResponse(responseCode = "400", description = "El cajero ya estaba activo")
    @ApiResponse(responseCode = "404", description = "Cajero inexistente")
    public void reactivar(@PathVariable Long id) {
        cajeroService.reactivar(id);
    }

    @GetMapping("/{id}/cierres")
    @Operation(summary = "Historial de cierres de caja de un cajero")
    @ApiResponse(responseCode = "200", description = "Cierres ordenados del más reciente al más antiguo")
    @ApiResponse(responseCode = "404", description = "Cajero inexistente")
    public List<CierreCajaDTO> historialCierres(@PathVariable Long id) {
        return cajeroService.historialCierres(id);
    }
}