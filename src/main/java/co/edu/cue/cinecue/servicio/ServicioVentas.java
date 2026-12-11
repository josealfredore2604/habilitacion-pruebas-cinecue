package co.edu.cue.cinecue.servicio;

import co.edu.cue.cinecue.modelo.Funcion;
import co.edu.cue.cinecue.modelo.Venta;
import co.edu.cue.cinecue.repositorio.FuncionRepositorio;
import co.edu.cue.cinecue.repositorio.VentaRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ServicioVentas {

    private final FuncionRepositorio funciones;
    private final VentaRepositorio ventas;
    private final CalculadoraBoletas calculadora = new CalculadoraBoletas();

    public ServicioVentas(FuncionRepositorio funciones, VentaRepositorio ventas) {
        this.funciones = funciones;
        this.ventas = ventas;
    }

    public DetalleVenta vender(String codigoFuncion, int cantidad, int edad, boolean preferencial, String correo) {
        Funcion funcion = funciones.findById(codigoFuncion)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la función " + codigoFuncion));

        long total = calculadora.calcularTotal(funcion.getSala(), cantidad, edad,
                funcion.getFecha().getDayOfWeek(), preferencial);

        if (cantidad > funcion.getSillasDisponibles()) {
            throw new OperacionNoPermitidaException("Solo quedan " + funcion.getSillasDisponibles()
                    + " sillas para la función " + codigoFuncion);
        }

        funcion.descontarSillas(cantidad);
        Venta venta = ventas.save(new Venta(funcion, cantidad, edad, preferencial, total, correo));
        return DetalleVenta.de(venta);
    }

    @Transactional(readOnly = true)
    public DetalleVenta buscar(Long id) {
        return DetalleVenta.de(buscarVenta(id));
    }

    public DetalleVenta anular(Long id) {
        Venta venta = buscarVenta(id);
        if (venta.estaAnulada()) {
            throw new OperacionNoPermitidaException("La venta ya fue anulada");
        }
        venta.anular();
        return DetalleVenta.de(venta);
    }

    private Venta buscarVenta(Long id) {
        return ventas.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la venta " + id));
    }
}
