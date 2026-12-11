package co.edu.cue.cinecue.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Funcion funcion;

    private int cantidad;

    private int edad;

    private boolean preferencial;

    private long total;

    @Column(nullable = false)
    private String correo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoVenta estado;

    protected Venta() {
    }

    public Venta(Funcion funcion, int cantidad, int edad, boolean preferencial, long total, String correo) {
        this.funcion = funcion;
        this.cantidad = cantidad;
        this.edad = edad;
        this.preferencial = preferencial;
        this.total = total;
        this.correo = correo;
        this.estado = EstadoVenta.ACTIVA;
    }

    public boolean estaAnulada() {
        return estado == EstadoVenta.ANULADA;
    }

    public void anular() {
        estado = EstadoVenta.ANULADA;
        funcion.devolverSillas(cantidad);
    }

    public Long getId() {
        return id;
    }

    public Funcion getFuncion() {
        return funcion;
    }

    public int getCantidad() {
        return cantidad;
    }

    public int getEdad() {
        return edad;
    }

    public boolean isPreferencial() {
        return preferencial;
    }

    public long getTotal() {
        return total;
    }

    public String getCorreo() {
        return correo;
    }

    public EstadoVenta getEstado() {
        return estado;
    }
}
