# Plataforma de Prospección y Validación de Soluciones Logísticas

**Asignatura:** Servicio Disciplinar — Integración de Plataformas (Iplacex, 2026)  
**Integrantes — Grupo 1:**
* Marcelo Apablaza
* Luis Bazaes
* Alexis Rosales
* Camilo Quezada

---

## 1. Propósito del Proyecto

Plataforma tecnológica orientada a apoyar un emprendimiento de Ingeniería en Logística en Talca durante su etapa inicial de exploración con pequeñas empresas. Al no existir aún un producto comercial cerrado, la solución estructura y da trazabilidad a dos procesos principales:

1. **Prospección de pequeñas empresas y levantamiento de necesidades:** Registro de pymes candidatas, interlocutores, canales de contacto, problemas operacionales detectados y clasificación preliminar automatizada por ámbito logístico.
2. **Gestión de oportunidades y validación mediante pruebas piloto:** Evaluación de viabilidad, elaboración de propuestas de colaboración, registro de acuerdos, seguimiento de resultados de pruebas piloto y determinación sobre la continuidad o ajuste de cada solución.

---

## 2. Estructura del Repositorio

```text
├── Actas/
│   └── Acta-2026-12-30.md
├── Arquitectura/
│   ├── README.md
│   ├── catalogo-web-services.md
│   ├── evidencia-ejecucion-servicios-worker.md
│   ├── modelo-arquitectura.drawio
│   └── modelo-arquitectura.png
├── BPMN/
│   ├── AS-IS.bpmn
│   ├── TO-BE.bpmn
│   ├── documentacion-modelos-bpmn.md
│   ├── prospeccionSolucionesLogisticas.app
│   └── Formularios/
│       ├── README.md
│       ├── formularioRegistroPyme.form
│       ├── formularioRevisionViabilidad.form
│       ├── formularioRegistroRechazo.form
│       ├── formularioEnvioPropuesta.form
│       ├── formularioRespuestaPropuesta.form
│       └── formularioResultadosPiloto.form
├── Diagnostico/
│   └── diagnostico.md
├── Proyecto-1/
│   ├── pom.xml
│   ├── README.md
│   └── src/
├── Proyecto-2/
│   ├── pom.xml
│   ├── README.md
│   └── src/
├── Videos/
│   └── Entrega-1/
│       ├── video-emprendedor-1.md
│       └── video-tecnico-1.md
└── README.md
```

---

## 3. Componentes Técnicos

* **Diagnóstico y Supuestos:** [`Diagnostico/diagnostico.md`](./Diagnostico/diagnostico.md)
* **Modelos BPMN y Justificación de Mejoras:** [`BPMN/AS-IS.bpmn`](./BPMN/AS-IS.bpmn), [`BPMN/TO-BE.bpmn`](./BPMN/TO-BE.bpmn) y [`BPMN/documentacion-modelos-bpmn.md`](./BPMN/documentacion-modelos-bpmn.md)
* **Formularios Flowable:** [`BPMN/Formularios/`](./BPMN/Formularios/README.md)
* **Catálogo de Servicios Web:** [`Arquitectura/catalogo-web-services.md`](./Arquitectura/catalogo-web-services.md)
* **Web Service Java REST (`:8081`):** [`Proyecto-1/`](./Proyecto-1/README.md) — `servicio-prospeccion-pymes`
* **External Worker Flowable (`:8082`):** [`Proyecto-2/`](./Proyecto-2/README.md) — `worker-validacion-prospectos`, suscrito al tópico `validar-prospecto-logistico`
* **Evidencia de Pruebas e Integración:** [`Arquitectura/evidencia-ejecucion-servicios-worker.md`](./Arquitectura/evidencia-ejecucion-servicios-worker.md)
* **Arquitectura de la Solución:** [`Arquitectura/modelo-arquitectura.png`](./Arquitectura/modelo-arquitectura.png) y fuente editable [`Arquitectura/modelo-arquitectura.drawio`](./Arquitectura/modelo-arquitectura.drawio)

---

## 4. Guía de Ejecución

### Requisitos
* Java JDK 17 o superior
* Apache Maven 3.8+ (o wrapper incluido `mvnw.cmd`)
* Entorno Flowable Enterprise Cloud (`https://iplacex.cloud.flowable.com/sandbox`)

### 1. Iniciar el Web Service REST (`Proyecto-1` en puerto `8081`)
```powershell
Set-Location Proyecto-1
.\mvnw.cmd test
.\mvnw.cmd package -DskipTests
java -jar target\servicio-prospeccion-pymes-1.0.0.jar
```

Prueba directa del endpoint de evaluación:
```powershell
$body = @{
    nombreEmpresa     = "Comercial Maule Sur SpA"
    rutEmpresa        = "76.543.210-K"
    ciudadComuna      = "Talca"
    rubroEmpresa      = "Distribucion agricola"
    nombreContacto    = "Carolina Fuentes"
    cargoContacto     = "Jefa de Operaciones"
    correoContacto    = "cfuentes@maulesur.cl"
    canalAcercamiento = "Visita presencial"
    problemaDetectado = "Quiebres frecuentes de stock en bodega y diferencias de inventario semanal."
} | ConvertTo-Json

Invoke-RestMethod -Method Post -Uri "http://localhost:8081/api/v1/prospectos/evaluar-elegibilidad" -ContentType "application/json; charset=utf-8" -Body $body | ConvertTo-Json
```

### 2. Iniciar el External Worker (`Proyecto-2` en puerto `8082`)
```powershell
Set-Location Proyecto-2
.\mvnw.cmd test
.\mvnw.cmd package -DskipTests

$env:FLOWABLE_EXTERNAL_JOB_API_URL = "https://iplacex.cloud.flowable.com/sandbox/external-job-api"
$env:FLOWABLE_AUTH_MODE            = "bearer"
$env:FLOWABLE_BEARER_TOKEN         = "TOKEN_DE_ACCESO_FLOWABLE_SANDBOX"
$env:PROSPECCION_SERVICE_URL       = "http://localhost:8081"

java -jar target\worker-validacion-prospectos-1.0.0.jar
```

### 3. Ejecución del proceso en Flowable
1. Publicar la aplicación `prospeccionSolucionesLogisticas` desde Flowable Design hacia el entorno Sandbox.
2. En Flowable Work Sandbox (`https://iplacex.cloud.flowable.com/sandbox`), iniciar una instancia de `TO-BE Prospeccion y Validacion de Soluciones Logisticas` y completar el formulario de registro inicial (`formularioRegistroPyme`).
3. El External Worker adquiere el trabajo del tópico `validar-prospecto-logistico`, invoca al servicio REST en `:8081` y retorna al proceso el código de evaluación, la categoría logística clasificada y la prioridad calculada.
4. Continuar en la tarea `Evaluar oportunidad y viabilidad` con los resultados precargados y completar el flujo de propuesta, acuerdo y evaluación de prueba piloto.
