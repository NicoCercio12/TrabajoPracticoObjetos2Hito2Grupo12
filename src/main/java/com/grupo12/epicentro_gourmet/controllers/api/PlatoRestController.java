package com.grupo12.epicentro_gourmet.controllers.api;

import com.grupo12.epicentro_gourmet.dtos.AltaPlatoDTO;
import com.grupo12.epicentro_gourmet.dtos.PlatoListadoDTO;
import com.grupo12.epicentro_gourmet.entities.Plato;
import com.grupo12.epicentro_gourmet.services.IPlatoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/platos")
@PreAuthorize("hasRole('RESPONSABLE')")
@Tag(name = "Platos", description = "Alta y búsqueda de platos del menú")
public class PlatoRestController {

    private final IPlatoService platoService;

    public PlatoRestController(IPlatoService platoService) {
        this.platoService = platoService;
    }

    @PostMapping
    @Operation(summary = "Registrar un plato en una unidad de venta del responsable")
    public ResponseEntity<Map<String, Object>> registrarPlato(
            @Valid @RequestBody AltaPlatoDTO dto,
            Authentication authentication) {

        Plato plato = platoService.darDeAlta(
                dto.getNombre(),
                dto.getPrecioVenta(),
                dto.getCostoProduccion(),
                dto.getIdUnidad(),
                authentication.getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "idPlato", plato.getIdPlato(),
                "nombre", plato.getNombre(),
                "precioVenta", plato.getPrecioVenta(),
                "costoProduccion", plato.getCostoProduccion(),
                "idUnidad", dto.getIdUnidad()
        ));
    }

    @GetMapping
    @Operation(summary = "Buscar platos por unidad de venta, nombre y precio máximo")
    public List<PlatoListadoDTO> buscarPlatos(
            @Parameter(description = "ID de la unidad de venta", example = "2")
            @RequestParam(name = "unidadId", required = false) Long unidadId,

            @Parameter(description = "Texto que aparece en el nombre del plato", example = "hamburguesa")
            @RequestParam(name = "nombre", required = false) String nombre,

            @Parameter(description = "Precio máximo de venta, inclusive", example = "12000")
            @RequestParam(name = "precioMaximo", required = false) Double precioMaximo,

            Authentication authentication) {

        return platoService.buscarPorResponsable(
                authentication.getName(), unidadId, nombre, precioMaximo
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> manejarErrorDeNegocio(
            IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}