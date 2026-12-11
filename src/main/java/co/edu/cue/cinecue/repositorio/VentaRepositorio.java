package co.edu.cue.cinecue.repositorio;

import co.edu.cue.cinecue.modelo.Venta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VentaRepositorio extends JpaRepository<Venta, Long> {

    List<Venta> findByFuncionCodigo(String codigo);
}
