// Habilitación individual: el uso de IA está prohibido por las reglas del curso.
package co.edu.cue.cinecue.servicio;

import static org.assertj.core.api.Assertions.assertThat;

import co.edu.cue.cinecue.modelo.Funcion;
import co.edu.cue.cinecue.modelo.TipoSala;
import co.edu.cue.cinecue.repositorio.FuncionRepositorio;
import co.edu.cue.cinecue.repositorio.VentaRepositorio;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(ServicioVentas.class)
class VentaIntegracionTest {

    @Autowired
    private ServicioVentas servicio;

    @Autowired
    private FuncionRepositorio funciones;

    @Autowired
    private VentaRepositorio ventas;

    @Test
    void anularUnaVentaDevuelveLasSillasALaFuncion() {
        crearFuncion("F-900", TipoSala.VIP, LocalDate.of(2026, 12, 19), 10);
        DetalleVenta venta = servicio.vender("F-900", 2, 30, false, "luis@correo.com");

        DetalleVenta anulada = servicio.anular(venta.id());

        assertThat(anulada.estado()).isEqualTo("ANULADA");
        assertThat(ventas.findById(venta.id()).orElseThrow().estaAnulada()).isTrue();
        assertThat(funciones.findById("F-900").orElseThrow().getSillasDisponibles()).isEqualTo(10);
    }

    private Funcion crearFuncion(String codigo, TipoSala sala, LocalDate fecha, int sillas) {
        return funciones.save(new Funcion(codigo, "Película de prueba", sala, fecha, sillas));
    }
}
