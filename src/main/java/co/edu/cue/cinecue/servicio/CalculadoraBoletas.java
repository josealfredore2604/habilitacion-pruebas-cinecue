package co.edu.cue.cinecue.servicio;

import co.edu.cue.cinecue.modelo.TipoSala;
import java.time.DayOfWeek;

public class CalculadoraBoletas {

    private static final int CANTIDAD_MAXIMA = 10;
    private static final int EDAD_MAXIMA = 120;
    private static final int EDAD_NINO = 12;
    private static final int EDAD_ADULTO_MAYOR = 60;
    private static final int DESCUENTO_NINO = 30;
    private static final int DESCUENTO_ADULTO_MAYOR = 40;
    private static final int DESCUENTO_MIERCOLES = 20;
    private static final int BOLETAS_POR_CORTESIA = 5;
    private static final long RECARGO_PREFERENCIAL = 4_000;

    public long calcularTotal(TipoSala sala, int cantidad, int edad, DayOfWeek dia, boolean preferencial) {
        validar(sala, cantidad, edad, dia);

        long precioBoleta = aplicarDescuento(precioBase(sala), descuentoPorEdad(edad));
        if (dia == DayOfWeek.WEDNESDAY) {
            precioBoleta = aplicarDescuento(precioBoleta, DESCUENTO_MIERCOLES);
        }

        int cortesias = (cantidad - 1) / BOLETAS_POR_CORTESIA;
        long total = precioBoleta * (cantidad - cortesias);

        if (preferencial) {
            total += RECARGO_PREFERENCIAL * cantidad;
        }
        return total;
    }

    private void validar(TipoSala sala, int cantidad, int edad, DayOfWeek dia) {
        if (sala == null) {
            throw new IllegalArgumentException("La sala es obligatoria");
        }
        if (cantidad < 1 || cantidad > CANTIDAD_MAXIMA) {
            throw new IllegalArgumentException("La cantidad de boletas debe estar entre 1 y 10");
        }
        if (edad < 0 || edad > EDAD_MAXIMA) {
            throw new IllegalArgumentException("La edad debe estar entre 0 y 120");
        }
        if (dia == null) {
            throw new IllegalArgumentException("El día de la función es obligatorio");
        }
    }

    private long precioBase(TipoSala sala) {
        return switch (sala) {
            case DOS_D -> 12_000;
            case TRES_D -> 16_000;
            case VIP -> 25_000;
        };
    }

    private int descuentoPorEdad(int edad) {
        if (edad < EDAD_NINO) {
            return DESCUENTO_NINO;
        }
        if (edad > EDAD_ADULTO_MAYOR) {
            return DESCUENTO_ADULTO_MAYOR;
        }
        return 0;
    }

    private long aplicarDescuento(long valor, int porcentaje) {
        return valor * (100 - porcentaje) / 100;
    }
}
