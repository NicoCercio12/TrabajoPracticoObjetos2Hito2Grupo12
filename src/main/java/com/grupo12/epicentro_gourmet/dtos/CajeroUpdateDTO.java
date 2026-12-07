package com.grupo12.epicentro_gourmet.dtos;

import com.grupo12.epicentro_gourmet.enums.Turno;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CajeroUpdateDTO {

    @Email
    private String email;

    @NotNull
    private Turno turno;

    private Long unidadAsignadaId;
}