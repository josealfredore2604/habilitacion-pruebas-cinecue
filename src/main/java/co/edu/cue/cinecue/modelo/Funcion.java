package co.edu.cue.cinecue.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import java.time.LocalDate;

@Entity
public class Funcion {

    @Id
    private String codigo;

    @Column(nullable = false)
    private String pelicula;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoSala sala;

    @Column(nullable = false)
    private LocalDate fecha;

    private int sillasDisponibles;

    protected Funcion() {
    }

    public Funcion(String codigo, String pelicula, TipoSala sala, LocalDate fecha, int sillasDisponibles) {
        this.codigo = codigo;
        this.pelicula = pelicula;
        this.sala = sala;
        this.fecha = fecha;
        this.sillasDisponibles = sillasDisponibles;
    }

    public void descontarSillas(int cantidad) {
        sillasDisponibles -= cantidad;
    }

    public void devolverSillas(int cantidad) {
        sillasDisponibles += cantidad;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getPelicula() {
        return pelicula;
    }

    public TipoSala getSala() {
        return sala;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public int getSillasDisponibles() {
        return sillasDisponibles;
    }
}
