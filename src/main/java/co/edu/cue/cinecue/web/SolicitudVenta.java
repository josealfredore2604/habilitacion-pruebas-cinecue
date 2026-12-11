package co.edu.cue.cinecue.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SolicitudVenta(
        @NotBlank(message = "La función es obligatoria") String codigoFuncion,
        @NotNull(message = "La cantidad es obligatoria") Integer cantidad,
        @NotNull(message = "La edad es obligatoria") Integer edad,
        Boolean preferencial,
        @NotBlank(message = "El correo es obligatorio") @Email(message = "El correo no es válido") String correo) {
}
