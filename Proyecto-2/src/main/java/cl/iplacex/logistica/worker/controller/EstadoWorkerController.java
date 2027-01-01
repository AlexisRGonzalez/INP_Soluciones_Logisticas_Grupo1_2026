package cl.iplacex.logistica.worker.controller;

import cl.iplacex.logistica.worker.dto.ModelosIntegracion.RespuestaWebServiceProspecto;
import cl.iplacex.logistica.worker.service.ValidacionProspectoLogisticoWorker;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/worker")
public class EstadoWorkerController {

    private final ValidacionProspectoLogisticoWorker worker;

    public EstadoWorkerController(ValidacionProspectoLogisticoWorker worker) {
        this.worker = worker;
    }

    @GetMapping("/estado")
    public ResponseEntity<Map<String, Object>> estado() {
        return ResponseEntity.ok(worker.obtenerEstadoWorker());
    }

    @PostMapping("/probar-puente-servicio")
    public ResponseEntity<RespuestaWebServiceProspecto> probarPuenteConServicio(
            @RequestBody Map<String, Object> variablesSimuladas) {
        return ResponseEntity.ok(worker.invocarServicioProspeccion(variablesSimuladas));
    }
}
