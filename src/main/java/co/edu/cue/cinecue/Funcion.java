package co.edu.cue.cinecue;

import java.time.LocalDate;

public record Funcion(String codigo, String pelicula, TipoSala sala, LocalDate fecha, int sillasDisponibles) {
}
