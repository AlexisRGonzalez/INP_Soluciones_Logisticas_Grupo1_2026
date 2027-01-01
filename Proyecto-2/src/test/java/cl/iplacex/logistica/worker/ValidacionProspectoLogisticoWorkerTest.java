package cl.iplacex.logistica.worker;

import cl.iplacex.logistica.worker.service.ValidacionProspectoLogisticoWorker;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ValidacionProspectoLogisticoWorkerTest {

    @Test
    void cicloCompletoAdquiereJobDeFlowableInvocaWebServiceYCompletaTareaBpmn() {
        RestClient.Builder flowableBuilder = RestClient.builder()
                .baseUrl("http://flowable-test.local/external-job-api");
        MockRestServiceServer mockFlowableServer = MockRestServiceServer.bindTo(flowableBuilder).build();
        RestClient flowableClient = flowableBuilder.build();

        RestClient.Builder prospeccionBuilder = RestClient.builder()
                .baseUrl("http://servicio-prospeccion.local");
        MockRestServiceServer mockProspeccionServer = MockRestServiceServer.bindTo(prospeccionBuilder).build();
        RestClient prospeccionClient = prospeccionBuilder.build();

        ValidacionProspectoLogisticoWorker worker = new ValidacionProspectoLogisticoWorker(
                flowableClient,
                prospeccionClient,
                "worker-prospeccion-talca-01",
                "validar-prospecto-logistico",
                "PT5M",
                5,
                false
        );

        String respuestaAcquireFlowable = """
                [
                  {
                    "id": "job-talca-9001",
                    "topic": "validar-prospecto-logistico",
                    "variables": [
                      { "name": "nombreEmpresa", "type": "string", "value": "Agroinsumos Maule Ltda." },
                      { "name": "rutEmpresa", "type": "string", "value": "76.111.222-3" },
                      { "name": "ciudadComuna", "type": "string", "value": "Talca" },
                      { "name": "nombreContacto", "type": "string", "value": "Pedro Soto" },
                      { "name": "correoContacto", "type": "string", "value": "psoto@agromaule.cl" },
                      { "name": "problemaDetectado", "type": "string", "value": "Problemas graves de inventario y quiebres de stock en bodega." }
                    ]
                  }
                ]
                """;

        String respuestaWebServiceJava = """
                {
                  "codigoEvaluacion": "PROSP-2026-0005",
                  "datosProspectoValidos": true,
                  "categoriaLogisticaSugerida": "GESTION_INVENTARIO",
                  "puntajePrioridad": 95,
                  "nivelPrioridad": "ALTA",
                  "recomendacionAutomatica": "Pyme en Talca con dolor en GESTION_INVENTARIO y prioridad ALTA."
                }
                """;

        // 1. Flowable entrega el job pendiente del topico validar-prospecto-logistico
        mockFlowableServer.expect(requestTo("http://flowable-test.local/external-job-api/acquire/jobs"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.topic").value("validar-prospecto-logistico"))
                .andRespond(withSuccess(respuestaAcquireFlowable, MediaType.APPLICATION_JSON));

        // 2. El worker invoca al Web Service Java (Proyecto-1)
        mockProspeccionServer.expect(requestTo("http://servicio-prospeccion.local/api/v1/prospectos/evaluar-elegibilidad"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.nombreEmpresa").value("Agroinsumos Maule Ltda."))
                .andRespond(withSuccess(respuestaWebServiceJava, MediaType.APPLICATION_JSON));

        // 3. El worker completa el job en Flowable inyectando las variables calculadas
        mockFlowableServer.expect(requestTo("http://flowable-test.local/external-job-api/acquire/jobs/job-talca-9001/complete"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.workerId").value("worker-prospeccion-talca-01"))
                .andExpect(jsonPath("$.variables[0].name").value("codigoEvaluacion"))
                .andExpect(jsonPath("$.variables[0].value").value("PROSP-2026-0005"))
                .andExpect(jsonPath("$.variables[2].value").value("GESTION_INVENTARIO"))
                .andRespond(withNoContent());

        int jobsProcesados = worker.ejecutarCicloAdquisicionYProcesamiento();

        assertThat(jobsProcesados).isEqualTo(1);
        mockFlowableServer.verify();
        mockProspeccionServer.verify();
    }
}
