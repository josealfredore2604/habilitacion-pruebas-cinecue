package co.edu.cue.cinecue.servicio;

import co.edu.cue.cinecue.modelo.Venta;
import java.time.LocalDate;

public record DetalleVenta(Long id, String codigoFuncion, String pelicula, String sala, LocalDate fecha,
                           int cantidad, int edad, boolean preferencial, long total, String correo,
                           String estado) {

    public static DetalleVenta de(Venta venta) {
        return new DetalleVenta(venta.getId(), venta.getFuncion().getCodigo(), venta.getFuncion().getPelicula(),
                venta.getFuncion().getSala().etiqueta(), venta.getFuncion().getFecha(), venta.getCantidad(),
                venta.getEdad(), venta.isPreferencial(), venta.getTotal(), venta.getCorreo(),
                venta.getEstado().name());
    }
}
