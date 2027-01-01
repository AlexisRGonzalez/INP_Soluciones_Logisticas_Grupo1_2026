package cl.iplacex.logistica.prospeccion;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProspectoLogisticoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void evaluarElegibilidadProspectoEnTalcaRetornaClasificacionYPrioridadAlta() throws Exception {
        String payloadJson = """
                {
                  "nombreEmpresa": "Ferreteria Industrial Lircay SpA",
                  "rutEmpresa": "76.890.123-4",
                  "ciudadComuna": "Talca",
                  "rubroEmpresa": "Ferreteria y materiales de construccion",
                  "nombreContacto": "Marcelo Rojas",
                  "cargoContacto": "Jefe de Bodega",
                  "correoContacto": "mrojas@lircayindustrial.cl",
                  "canalAcercamiento": "Visita presencial",
                  "problemaDetectado": "Descontrol de stock en bodega de materiales y quiebres de inventario critico todas las semanas."
                }
                """;

        mockMvc.perform(post("/api/v1/prospectos/evaluar-elegibilidad")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.datosProspectoValidos").value(true))
                .andExpect(jsonPath("$.enZonaFocoTalca").value(true))
                .andExpect(jsonPath("$.categoriaLogisticaSugerida").value("GESTION_INVENTARIO"))
                .andExpect(jsonPath("$.nivelPrioridad").value("ALTA"))
                .andExpect(jsonPath("$.puntajePrioridad").value(100));
    }

    @Test
    void listarProspectosRetornaRegistrosSemillaIniciales() throws Exception {
        mockMvc.perform(get("/api/v1/prospectos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigoEvaluacion").exists());
    }
}
