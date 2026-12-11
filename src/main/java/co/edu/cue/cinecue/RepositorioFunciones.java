package co.edu.cue.cinecue;

import java.util.Optional;

public interface RepositorioFunciones {

    Optional<Funcion> buscarPorCodigo(String codigo);

    void descontarSillas(String codigo, int cantidad);
}
