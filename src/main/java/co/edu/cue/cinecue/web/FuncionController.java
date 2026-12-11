package co.edu.cue.cinecue.web;

import co.edu.cue.cinecue.servicio.DetalleFuncion;
import co.edu.cue.cinecue.servicio.ServicioFunciones;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/funciones")
public class FuncionController {

    private final ServicioFunciones servicio;

    public FuncionController(ServicioFunciones servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<DetalleFuncion> listar() {
        return servicio.listar();
    }

    @GetMapping("/{codigo}")
    public DetalleFuncion buscar(@PathVariable String codigo) {
        return servicio.buscar(codigo);
    }
}
