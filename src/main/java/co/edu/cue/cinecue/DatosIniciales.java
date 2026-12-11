package co.edu.cue.cinecue;

import co.edu.cue.cinecue.modelo.Funcion;
import co.edu.cue.cinecue.modelo.TipoSala;
import co.edu.cue.cinecue.repositorio.FuncionRepositorio;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DatosIniciales implements ApplicationRunner {

    private final FuncionRepositorio funciones;

    public DatosIniciales(FuncionRepositorio funciones) {
        this.funciones = funciones;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (funciones.count() == 0) {
            funciones.saveAll(List.of(
                    new Funcion("F-101", "El último faro", TipoSala.TRES_D, LocalDate.of(2026, 12, 16), 40),
                    new Funcion("F-102", "La casa del páramo", TipoSala.DOS_D, LocalDate.of(2026, 12, 18), 60),
                    new Funcion("F-103", "Río de estrellas", TipoSala.VIP, LocalDate.of(2026, 12, 19), 20),
                    new Funcion("F-104", "Noche en Salento", TipoSala.DOS_D, LocalDate.of(2026, 12, 20), 3)));
        }
    }
}
