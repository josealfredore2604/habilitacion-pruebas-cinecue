// Habilitación individual: el uso de IA está prohibido por las reglas del curso.
package co.edu.cue.cinecue;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ServicioVentasTest {

    @Mock
    private RepositorioFunciones funciones;
    @Mock
    private CalculadoraBoletas calculadora;
    @Mock
    private PasarelaPago pasarela;
    @Mock
    private Notificador notificador;

    private ServicioVentas servicio;

    @BeforeEach
    void crearServicio() {
        servicio = new ServicioVentas(funciones, calculadora, pasarela, notificador);
    }

    @Test
    void rechazaLaVentaCuandoNoAlcanzanLasSillas() {
        Funcion funcion = new Funcion("F-310", "La casa del páramo", TipoSala.DOS_D, LocalDate.of(2026, 12, 19), 2);
        when(funciones.buscarPorCodigo("F-310")).thenReturn(Optional.of(funcion));
        when(calculadora.calcularTotal(TipoSala.DOS_D, 3, 30, DayOfWeek.SATURDAY, false)).thenReturn(36_000L);

        assertThatThrownBy(() -> servicio.vender("F-310", 3, 30, false, "ana@correo.com"))
                .isInstanceOf(VentaRechazadaException.class)
                .hasMessage("Solo quedan 2 sillas para la función F-310");

        verify(pasarela, never()).cobrar(anyString(), anyLong());
        verify(funciones, never()).descontarSillas(anyString(), anyInt());
        verifyNoInteractions(notificador);
    }
}
