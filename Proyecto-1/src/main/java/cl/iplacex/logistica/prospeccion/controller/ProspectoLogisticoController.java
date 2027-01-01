package cl.iplacex.logistica.prospeccion.controller;

import cl.iplacex.logistica.prospeccion.dto.RespuestaEvaluacionProspecto;
import cl.iplacex.logistica.prospeccion.dto.SolicitudEvaluacionProspecto;
import cl.iplacex.logistica.prospeccion.service.EvaluacionProspectoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/prospectos")
public class ProspectoLogisticoController {

    private final EvaluacionProspectoService evaluacionService;

    public ProspectoLogisticoController(EvaluacionProspectoService evaluacionService) {
        this.evaluacionService = evaluacionService;
    }

    @PostMapping("/evaluar-elegibilidad")
    public ResponseEntity<RespuestaEvaluacionProspecto> evaluarElegibilidad(
            @RequestBody SolicitudEvaluacionProspecto solicitud) {
        RespuestaEvaluacionProspecto resultado = evaluacionService.evaluarYRegistrar(solicitud);
        return ResponseEntity.ok(resultado);
    }

    @GetMapping
    public ResponseEntity<List<RespuestaEvaluacionProspecto>> listarProspectos(
            @RequestParam(required = false) String ciudad,
            @RequestParam(required = false) String nivelPrioridad) {
        return ResponseEntity.ok(evaluacionService.listarProspectos(ciudad, nivelPrioridad));
    }

    @GetMapping("/{codigoEvaluacion}")
    public ResponseEntity<RespuestaEvaluacionProspecto> obtenerPorCodigo(
            @PathVariable String codigoEvaluacion) {
        return evaluacionService.buscarPorCodigo(codigoEvaluacion)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> estadoServicio() {
        return ResponseEntity.ok(Map.of(
                "servicio", "servicio-prospeccion-pymes",
                "estado", "UP",
                "dominio", "Prospeccion y Validacion de Soluciones Logisticas (Talca)"
        ));
    }
}
