# Proyecto-2 — External Worker Flowable (`validar-prospecto-logistico`)

Servicio Java en Spring Boot 3.3.5 que implementa un External Worker para integrar el proceso [`BPMN/TO-BE.bpmn`](../BPMN/TO-BE.bpmn) con el servicio REST de [`Proyecto-1`](../Proyecto-1/README.md).

* **Identificador del worker:** `worker-prospeccion-talca-01`
* **Tópico suscrito:** `validar-prospecto-logistico`
* **Secuencia de ejecución:**
  1. Consulta trabajos disponibles en Flowable mediante `POST /external-job-api/acquire/jobs`.
  2. Extrae las variables registradas en `formularioRegistroPyme`.
  3. Invoca `POST http://localhost:8081/api/v1/prospectos/evaluar-elegibilidad` en `Proyecto-1`.
  4. Completa el trabajo mediante `POST /external-job-api/acquire/jobs/{jobId}/complete`, retornando al proceso `codigoEvaluacion`, `datosProspectoValidos`, `categoriaLogisticaSugerida`, `puntajePrioridad`, `nivelPrioridad` y `recomendacionAutomatica`.

---

## 1. Configuración y Ejecución

### Conexión a Flowable Enterprise Cloud Sandbox
```powershell
$env:FLOWABLE_EXTERNAL_JOB_API_URL = "https://iplacex.cloud.flowable.com/sandbox/external-job-api"
$env:FLOWABLE_AUTH_MODE            = "bearer"
$env:FLOWABLE_BEARER_TOKEN         = "TOKEN_DE_ACCESO_FLOWABLE_SANDBOX"
$env:PROSPECCION_SERVICE_URL       = "http://localhost:8081"

Set-Location Proyecto-2
.\mvnw.cmd package -DskipTests
java -jar target\worker-validacion-prospectos-1.0.0.jar
```

### Conexión a Flowable local con autenticación básica
```powershell
$env:FLOWABLE_EXTERNAL_JOB_API_URL = "http://localhost:8080/flowable-rest/external-job-api"
$env:FLOWABLE_AUTH_MODE            = "basic"
$env:FLOWABLE_USERNAME             = "rest-admin"
$env:FLOWABLE_PASSWORD             = "test"
$env:PROSPECCION_SERVICE_URL       = "http://localhost:8081"

Set-Location Proyecto-2
.\mvnw.cmd package -DskipTests
java -jar target\worker-validacion-prospectos-1.0.0.jar
```

---

## 2. Verificación

### Ejecución de pruebas automatizadas
```powershell
Set-Location Proyecto-2
.\mvnw.cmd test
```

### Consulta de estado del worker (`http://localhost:8082`)
```powershell
Invoke-RestMethod -Method Get -Uri "http://localhost:8082/api/v1/worker/estado" | ConvertTo-Json
```
