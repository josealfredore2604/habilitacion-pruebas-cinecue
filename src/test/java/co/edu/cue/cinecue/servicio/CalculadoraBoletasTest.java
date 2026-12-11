// Habilitación individual: el uso de IA está prohibido por las reglas del curso.
package co.edu.cue.cinecue.servicio;

import static org.assertj.core.api.Assertions.assertThat;

import co.edu.cue.cinecue.modelo.TipoSala;
import java.time.DayOfWeek;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CalculadoraBoletasTest {

    private final CalculadoraBoletas calculadora = new CalculadoraBoletas();

    @ParameterizedTest(name = "{0}, {1} boletas, {2} años, {3}, preferencial {4}: {5}")
    @CsvSource({
            "DOS_D, 3, 30, FRIDAY, false, 36000"
    })
    void calculaElTotalDeLaCompra(TipoSala sala, int cantidad, int edad, DayOfWeek dia,
                                  boolean preferencial, long esperado) {
        assertThat(calculadora.calcularTotal(sala, cantidad, edad, dia, preferencial)).isEqualTo(esperado);
    }
}
