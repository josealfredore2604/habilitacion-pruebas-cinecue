package co.edu.cue.cinecue.servicio;

import co.edu.cue.cinecue.repositorio.FuncionRepositorio;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ServicioFunciones {

    private final FuncionRepositorio funciones;

    public ServicioFunciones(FuncionRepositorio funciones) {
        this.funciones = funciones;
    }

    public List<DetalleFuncion> listar() {
        return funciones.findAll().stream().map(DetalleFuncion::de).toList();
    }

    public DetalleFuncion buscar(String codigo) {
        return funciones.findById(codigo)
                .map(DetalleFuncion::de)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la función " + codigo));
    }
}
