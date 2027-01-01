# Proyecto-1 — Servicio REST de Prospección y Elegibilidad Logística

Microservicio REST en Java 17 y Spring Boot 3.3.5 encargado de validar los datos iniciales de prospección, clasificar el problema detectado según su ámbito logístico y calcular la prioridad preliminar de pymes candidatas en Talca.

Atiende las solicitudes provenientes de la tarea automática `Validar y clasificar prospecto logistico` (`ServiceTask_3`, tópico `validar-prospecto-logistico`) del proceso [`BPMN/TO-BE.bpmn`](../BPMN/TO-BE.bpmn), además de ofrecer endpoints de consulta directa.

---

## 1. Compilación y Ejecución

Requisitos: JDK 17+ y Apache Maven 3.8+ (o wrapper `mvnw.cmd`).

```powershell
Set-Location Proyecto-1
.\mvnw.cmd test
.\mvnw.cmd package -DskipTests
java -jar target\servicio-prospeccion-pymes-1.0.0.jar
```

El servicio queda disponible en `http://localhost:8081`.

---

## 2. Pruebas de Endpoints REST

### Evaluar elegibilidad de un prospecto (`POST /api/v1/prospectos/evaluar-elegibilidad`)

```powershell
$body = @{
    nombreEmpresa     = "Ferreteria Industrial Lircay SpA"
    rutEmpresa        = "76.890.123-4"
    ciudadComuna      = "Talca"
    rubroEmpresa      = "Comercializacion de materiales"
    nombreContacto    = "Marcelo Rojas"
    cargoContacto     = "Jefe de Bodega"
    correoContacto    = "mrojas@lircayindustrial.cl"
    canalAcercamiento = "Visita presencial"
    problemaDetectado = "Descontrol de stock en bodega y quiebres frecuentes de inventario en despachos semanales."
} | ConvertTo-Json -Depth 3

Invoke-RestMethod -Method Post -Uri "http://localhost:8081/api/v1/prospectos/evaluar-elegibilidad" -ContentType "application/json; charset=utf-8" -Body $body | ConvertTo-Json
```

Respuesta (`200 OK`):
```json
{
  "codigoEvaluacion": "PROSP-2026-0003",
  "nombreEmpresa": "Ferreteria Industrial Lircay SpA",
  "rutEmpresa": "76.890.123-4",
  "ciudadComuna": "Talca",
  "rubroEmpresa": "Comercializacion de materiales",
  "nombreContacto": "Marcelo Rojas",
  "canalAcercamiento": "Visita presencial",
  "problemaDetectado": "Descontrol de stock en bodega y quiebres frecuentes de inventario en despachos semanales.",
  "datosProspectoValidos": true,
  "rutFormatoValido": true,
  "enZonaFocoTalca": true,
  "categoriaLogisticaSugerida": "GESTION_INVENTARIO",
  "puntajePrioridad": 100,
  "nivelPrioridad": "ALTA",
  "recomendacionAutomatica": "Pyme ubicada en zona inicial prioritaria (Talca/Maule) (RUT validado). Dolor clasificado en GESTION_INVENTARIO con prioridad ALTA. Candidato apto para evaluar propuesta de colaboracion y prueba piloto.",
  "fechaEvaluacion": "2026-12-31T00:35:00"
}
```

### Listar prospectos registrados (`GET /api/v1/prospectos`)

```powershell
Invoke-RestMethod -Method Get -Uri "http://localhost:8081/api/v1/prospectos?ciudad=Talca" | ConvertTo-Json
```
