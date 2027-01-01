# Evidencia de Ejecución e Integración de Servicios

**Entorno de ejecución:**
* **JDK:** Eclipse Temurin OpenJDK `21.0.13.1` (target Java `17`)
* **Gestor de construcción:** Apache Maven `3.9.9`
* **Framework:** Spring Boot `3.3.5` (Apache Tomcat `10.1.31`)

---

## 1. Pruebas Automatizadas

### `Proyecto-1` (`servicio-prospeccion-pymes`)
Clase ejecutada: `cl.iplacex.logistica.prospeccion.ProspectoLogisticoControllerTest`
* Verifica `POST /api/v1/prospectos/evaluar-elegibilidad` comprobando validación de RUT, detección de zona Talca, clasificación en `GESTION_INVENTARIO` y prioridad `ALTA` (`100` puntos).
* Verifica `GET /api/v1/prospectos` comprobando retorno de registros iniciales.
* **Resultado:** `BUILD SUCCESS` (`Tests run: 2, Failures: 0, Errors: 0`).

### `Proyecto-2` (`worker-validacion-prospectos`)
Clase ejecutada: `cl.iplacex.logistica.worker.ValidacionProspectoLogisticoWorkerTest`
* Verifica el flujo completo `POST /external-job-api/acquire/jobs` -> `POST /api/v1/prospectos/evaluar-elegibilidad` -> `POST /external-job-api/acquire/jobs/{jobId}/complete`.
* **Resultado:** `BUILD SUCCESS` (`Tests run: 1, Failures: 0, Errors: 0`).

```text
INFO cl.iplacex.logistica.worker.service.ValidacionProspectoLogisticoWorker -- [Worker worker-prospeccion-talca-01] Job adquirido desde Flowable: jobId=job-talca-9001, topico=validar-prospecto-logistico, empresa=Agroinsumos Maule Ltda.
INFO cl.iplacex.logistica.worker.service.ValidacionProspectoLogisticoWorker -- [Worker worker-prospeccion-talca-01] Respuesta recibida de Proyecto-1: codigo=PROSP-2026-0005, categoria=GESTION_INVENTARIO, prioridad=ALTA (95)
INFO cl.iplacex.logistica.worker.service.ValidacionProspectoLogisticoWorker -- [Worker worker-prospeccion-talca-01] Job job-talca-9001 completado exitosamente en Flowable. El proceso BPMN continua.
```

---

## 2. Prueba Independiente del Web Service REST (`Proyecto-1`, `:8081`)

### Solicitud `POST http://127.0.0.1:8081/api/v1/prospectos/evaluar-elegibilidad`
```json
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
```

### Respuesta `HTTP 200 OK`
```json
{
  "codigoEvaluacion": "PROSP-2026-0003",
  "nombreEmpresa": "Ferreteria Industrial Lircay SpA",
  "rutEmpresa": "76.890.123-4",
  "ciudadComuna": "Talca",
  "rubroEmpresa": "Ferreteria y materiales de construccion",
  "nombreContacto": "Marcelo Rojas",
  "canalAcercamiento": "Visita presencial",
  "problemaDetectado": "Descontrol de stock en bodega de materiales y quiebres de inventario critico todas las semanas.",
  "datosProspectoValidos": true,
  "rutFormatoValido": true,
  "enZonaFocoTalca": true,
  "categoriaLogisticaSugerida": "GESTION_INVENTARIO",
  "puntajePrioridad": 100,
  "nivelPrioridad": "ALTA",
  "recomendacionAutomatica": "Pyme ubicada en zona inicial prioritaria (Talca/Maule) (RUT validado). Dolor clasificado en GESTION_INVENTARIO con prioridad ALTA. Candidato apto para evaluar propuesta de colaboracion y prueba piloto.",
  "fechaEvaluacion": "2026-12-31T00:49:31.2816597"
}
```

---

## 3. Ejecución Integrada con Flowable Enterprise Cloud Sandbox

Integración verificada sobre el despliegue en `https://iplacex.cloud.flowable.com/sandbox` (definición `PRC-prospeccionToBe:3:c459c678-055a-11f2-ace9-8a35c37c068d`, aplicación `prospeccionSolucionesLogisticas`) con ambos microservicios ejecutándose localmente:

### Registro de `Proyecto-1` (`:8081`)
```text
2026-12-31T17:46:32.719-03:00  INFO 15164 --- [servicio-prospeccion-pymes] [nio-8081-exec-1] c.i.l.p.s.EvaluacionProspectoService : Prospecto evaluado: codigo=PROSP-2026-0003, empresa=Agrocomercial Maule Centro SpA, categoria=GESTION_INVENTARIO, prioridad=ALTA (90)
```

### Registro de `Proyecto-2` (`:8082`)
```text
2026-12-31T17:46:32.353-03:00  INFO 19716 --- [worker-validacion-prospectos] [   scheduling-1] l.w.s.ValidacionProspectoLogisticoWorker : [Worker worker-prospeccion-talca-01] Job adquirido desde Flowable: jobId=JOB-42762b08-055b-11f2-ace9-8a35c37c068d, topico=validar-prospecto-logistico, empresa=Agrocomercial Maule Centro SpA
2026-12-31T17:46:32.810-03:00  INFO 19716 --- [worker-validacion-prospectos] [   scheduling-1] l.w.s.ValidacionProspectoLogisticoWorker : [Worker worker-prospeccion-talca-01] Respuesta recibida de Proyecto-1: codigo=PROSP-2026-0003, categoria=GESTION_INVENTARIO, prioridad=ALTA (90)
2026-12-31T17:46:33.069-03:00  INFO 19716 --- [worker-validacion-prospectos] [   scheduling-1] l.w.s.ValidacionProspectoLogisticoWorker : [Worker worker-prospeccion-talca-01] Job JOB-42762b08-055b-11f2-ace9-8a35c37c068d completado exitosamente en Flowable. El proceso BPMN continua.
```

### Payload enviado a `/external-job-api/acquire/jobs/{jobId}/complete`
```json
{
  "workerId": "worker-prospeccion-talca-01",
  "variables": [
    { "name": "codigoEvaluacion", "type": "string", "value": "PROSP-2026-0003" },
    { "name": "datosProspectoValidos", "type": "boolean", "value": true },
    { "name": "categoriaLogisticaSugerida", "type": "string", "value": "GESTION_INVENTARIO" },
    { "name": "puntajePrioridad", "type": "integer", "value": 90 },
    { "name": "nivelPrioridad", "type": "string", "value": "ALTA" },
    {
      "name": "recomendacionAutomatica",
      "type": "string",
      "value": "Pyme ubicada en zona inicial prioritaria (Talca/Maule) (RUT validado). Dolor clasificado en GESTION_INVENTARIO con prioridad ALTA. Candidato apto para evaluar propuesta de colaboracion y prueba piloto."
    }
  ]
}
```
