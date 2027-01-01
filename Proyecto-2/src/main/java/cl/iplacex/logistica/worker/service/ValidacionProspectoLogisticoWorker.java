package cl.iplacex.logistica.worker.service;

import cl.iplacex.logistica.worker.dto.ModelosIntegracion.RespuestaWebServiceProspecto;
import cl.iplacex.logistica.worker.dto.ModelosIntegracion.SolicitudAdquirirJobs;
import cl.iplacex.logistica.worker.dto.ModelosIntegracion.SolicitudCompletarJob;
import cl.iplacex.logistica.worker.dto.ModelosIntegracion.SolicitudWebServiceProspecto;
import cl.iplacex.logistica.worker.dto.ModelosIntegracion.VariableFlowable;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ValidacionProspectoLogisticoWorker {

    private static final Logger log = LoggerFactory.getLogger(ValidacionProspectoLogisticoWorker.class);

    private final RestClient flowableRestClient;
    private final RestClient prospeccionRestClient;
    private final String workerId;
    private final String topic;
    private final String lockDuration;
    private final int maxTasks;
    private final boolean pollingEnabled;

    private final AtomicInteger jobsCompletados = new AtomicInteger(0);

    public ValidacionProspectoLogisticoWorker(
            @Qualifier("flowableRestClient") RestClient flowableRestClient,
            @Qualifier("prospeccionRestClient") RestClient prospeccionRestClient,
            @Value("${logistica.worker.id}") String workerId,
            @Value("${logistica.worker.topic}") String topic,
            @Value("${logistica.worker.lock-duration:PT5M}") String lockDuration,
            @Value("${logistica.worker.max-tasks:5}") int maxTasks,
            @Value("${logistica.worker.polling-enabled:true}") boolean pollingEnabled) {
        this.flowableRestClient = flowableRestClient;
        this.prospeccionRestClient = prospeccionRestClient;
        this.workerId = workerId;
        this.topic = topic;
        this.lockDuration = lockDuration;
        this.maxTasks = maxTasks;
        this.pollingEnabled = pollingEnabled;
    }

    @Scheduled(fixedDelayString = "${logistica.worker.polling-interval-ms:5000}")
    public void cicloProgramadoDeEscucha() {
        if (!pollingEnabled) {
            return;
        }
        try {
            ejecutarCicloAdquisicionYProcesamiento();
        } catch (Exception ex) {
            log.warn("Esperando disponibilidad de Flowable o Web Service (topico={}): {}",
                    topic, ex.getMessage());
        }
    }

    public int ejecutarCicloAdquisicionYProcesamiento() {
        SolicitudAdquirirJobs solicitudAcquire = new SolicitudAdquirirJobs(
                topic, lockDuration, maxTasks, workerId);

        JsonNode respuestaJobs = flowableRestClient.post()
                .uri("/acquire/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .body(solicitudAcquire)
                .retrieve()
                .body(JsonNode.class);

        if (respuestaJobs == null || !respuestaJobs.isArray() || respuestaJobs.isEmpty()) {
            return 0;
        }

        int procesados = 0;
        for (JsonNode jobNode : respuestaJobs) {
            String jobId = jobNode.path("id").asText();
            Map<String, Object> variablesEntrada = extraerVariablesProceso(jobNode.path("variables"));

            log.info("[Worker {}] Job adquirido desde Flowable: jobId={}, topico={}, empresa={}",
                    workerId, jobId, topic, variablesEntrada.getOrDefault("nombreEmpresa", "N/A"));

            RespuestaWebServiceProspecto evaluacion = invocarServicioProspeccion(variablesEntrada);
            completarJobEnFlowable(jobId, evaluacion);

            procesados++;
            jobsCompletados.incrementAndGet();
        }
        return procesados;
    }

    public RespuestaWebServiceProspecto invocarServicioProspeccion(Map<String, Object> variablesProceso) {
        SolicitudWebServiceProspecto request = SolicitudWebServiceProspecto.desdeVariablesProceso(variablesProceso);

        RespuestaWebServiceProspecto respuesta = prospeccionRestClient.post()
                .uri("/api/v1/prospectos/evaluar-elegibilidad")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(RespuestaWebServiceProspecto.class);

        if (respuesta == null) {
            throw new IllegalStateException("El Web Service de prospeccion retorno respuesta vacia.");
        }

        log.info("[Worker {}] Respuesta recibida de Proyecto-1: codigo={}, categoria={}, prioridad={} ({})",
                workerId, respuesta.getCodigoEvaluacion(), respuesta.getCategoriaLogisticaSugerida(),
                respuesta.getNivelPrioridad(), respuesta.getPuntajePrioridad());

        return respuesta;
    }

    private void completarJobEnFlowable(String jobId, RespuestaWebServiceProspecto evaluacion) {
        List<VariableFlowable> variablesSalida = new ArrayList<>();
        variablesSalida.add(new VariableFlowable("codigoEvaluacion", "string", evaluacion.getCodigoEvaluacion()));
        variablesSalida.add(new VariableFlowable("datosProspectoValidos", "boolean", evaluacion.isDatosProspectoValidos()));
        variablesSalida.add(new VariableFlowable("categoriaLogisticaSugerida", "string", evaluacion.getCategoriaLogisticaSugerida()));
        variablesSalida.add(new VariableFlowable("puntajePrioridad", "integer", evaluacion.getPuntajePrioridad()));
        variablesSalida.add(new VariableFlowable("nivelPrioridad", "string", evaluacion.getNivelPrioridad()));
        variablesSalida.add(new VariableFlowable("recomendacionAutomatica", "string", evaluacion.getRecomendacionAutomatica()));

        SolicitudCompletarJob payloadComplete = new SolicitudCompletarJob(workerId, variablesSalida);

        flowableRestClient.post()
                .uri("/acquire/jobs/{jobId}/complete", jobId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(payloadComplete)
                .retrieve()
                .toBodilessEntity();

        log.info("[Worker {}] Job {} completado exitosamente en Flowable. El proceso BPMN continua.",
                workerId, jobId);
    }

    private Map<String, Object> extraerVariablesProceso(JsonNode nodoVariables) {
        Map<String, Object> mapa = new HashMap<>();
        if (nodoVariables == null || nodoVariables.isMissingNode() || nodoVariables.isNull()) {
            return mapa;
        }
        if (nodoVariables.isArray()) {
            for (JsonNode varItem : nodoVariables) {
                String nombre = varItem.path("name").asText(null);
                if (nombre != null && !varItem.path("value").isNull()) {
                    mapa.put(nombre, convertirValorJson(varItem.path("value")));
                }
            }
        } else if (nodoVariables.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fields = nodoVariables.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                JsonNode valNode = entry.getValue();
                if (valNode.isObject() && valNode.has("value")) {
                    mapa.put(entry.getKey(), convertirValorJson(valNode.get("value")));
                } else {
                    mapa.put(entry.getKey(), convertirValorJson(valNode));
                }
            }
        }
        return mapa;
    }

    private Object convertirValorJson(JsonNode node) {
        if (node == null || node.isNull()) {
            return null;
        }
        if (node.isBoolean()) {
            return node.asBoolean();
        }
        if (node.isInt() || node.isLong()) {
            return node.asLong();
        }
        if (node.isFloatingPointNumber()) {
            return node.asDouble();
        }
        return node.asText();
    }

    public Map<String, Object> obtenerEstadoWorker() {
        Map<String, Object> estado = new HashMap<>();
        estado.put("workerId", workerId);
        estado.put("topic", topic);
        estado.put("pollingEnabled", pollingEnabled);
        estado.put("jobsCompletados", jobsCompletados.get());
        return estado;
    }
}
