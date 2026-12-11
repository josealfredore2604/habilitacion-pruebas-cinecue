package co.edu.cue.cinecue.servicio;

import co.edu.cue.cinecue.modelo.Funcion;
import java.time.LocalDate;

public record DetalleFuncion(String codigo, String pelicula, String sala, LocalDate fecha, int sillasDisponibles) {

    public static DetalleFuncion de(Funcion funcion) {
        return new DetalleFuncion(funcion.getCodigo(), funcion.getPelicula(), funcion.getSala().etiqueta(),
                funcion.getFecha(), funcion.getSillasDisponibles());
    }
}
