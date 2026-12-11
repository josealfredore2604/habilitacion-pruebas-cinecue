package co.edu.cue.cinecue.web;

import co.edu.cue.cinecue.servicio.DetalleVenta;
import co.edu.cue.cinecue.servicio.ServicioVentas;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    private final ServicioVentas servicio;

    public VentaController(ServicioVentas servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    public ResponseEntity<DetalleVenta> vender(@Valid @RequestBody SolicitudVenta solicitud) {
        DetalleVenta venta = servicio.vender(solicitud.codigoFuncion(), solicitud.cantidad(), solicitud.edad(),
                Boolean.TRUE.equals(solicitud.preferencial()), solicitud.correo());
        return ResponseEntity.created(URI.create("/api/ventas/" + venta.id())).body(venta);
    }

    @GetMapping("/{id}")
    public DetalleVenta buscar(@PathVariable Long id) {
        return servicio.buscar(id);
    }

    @PostMapping("/{id}/anulacion")
    public DetalleVenta anular(@PathVariable Long id) {
        return servicio.anular(id);
    }
}
