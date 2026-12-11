package co.edu.cue.cinecue;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

public class ServicioVentas {

    private final RepositorioFunciones funciones;
    private final CalculadoraBoletas calculadora;
    private final PasarelaPago pasarela;
    private final Notificador notificador;

    public ServicioVentas(RepositorioFunciones funciones, CalculadoraBoletas calculadora,
                          PasarelaPago pasarela, Notificador notificador) {
        this.funciones = funciones;
        this.calculadora = calculadora;
        this.pasarela = pasarela;
        this.notificador = notificador;
    }

    public Venta vender(String codigoFuncion, int cantidad, int edad, boolean preferencial, String correo) {
        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("El correo es obligatorio");
        }

        Funcion funcion = funciones.buscarPorCodigo(codigoFuncion)
                .orElseThrow(() -> new FuncionNoEncontradaException("No existe la función " + codigoFuncion));

        long total = calculadora.calcularTotal(funcion.sala(), cantidad, edad,
                funcion.fecha().getDayOfWeek(), preferencial);

        if (cantidad > funcion.sillasDisponibles()) {
            throw new VentaRechazadaException("Solo quedan " + funcion.sillasDisponibles()
                    + " sillas para la función " + codigoFuncion);
        }
        if (!pasarela.cobrar(correo, total)) {
            throw new VentaRechazadaException("El pago fue rechazado");
        }

        funciones.descontarSillas(codigoFuncion, cantidad);
        notificador.enviar(correo, mensajeConfirmacion(funcion, cantidad, total));
        return new Venta(codigoFuncion, cantidad, total);
    }

    private String mensajeConfirmacion(Funcion funcion, int cantidad, long total) {
        String boletas = cantidad == 1 ? "1 boleta" : cantidad + " boletas";
        return "Compra confirmada: " + boletas + " para " + funcion.pelicula()
                + " en sala " + funcion.sala().etiqueta()
                + " el " + funcion.fecha()
                + ". Total: " + formatearPesos(total);
    }

    private String formatearPesos(long valor) {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
        simbolos.setGroupingSeparator('.');
        return "$" + new DecimalFormat("#,##0", simbolos).format(valor);
    }
}
