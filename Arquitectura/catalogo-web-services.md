# Catálogo de Web Services del Proyecto

**Proyecto:** Plataforma de Prospección y Validación de Soluciones Logísticas  
**Arquitectura de Servicios:** API REST sobre HTTP/JSON implementada en Java 17 con Spring Boot 3.

El motor BPMN Flowable orquesta el flujo principal de prospección, evaluación de oportunidades y validación mediante pruebas piloto, mientras que las operaciones de consulta, listado o registro rápido de seguimiento se exponen como endpoints REST directos para evitar sobre-modelar tareas administrativas simples en BPMN.

---

## Resumen de Servicios y Operaciones

| Dominio | Operación | Método y Ruta | Relación con el Proceso | Estado |
| :--- | :--- | :--- | :--- | :---: |
| **1. Prospección de Pymes** (`Proyecto-1`) | `evaluarElegibilidadProspecto` | `POST /api/v1/prospectos/evaluar-elegibilidad` | `ServiceTask_3`: `Validar y clasificar prospecto logistico` | Implementado |
| **1. Prospección de Pymes** (`Proyecto-1`) | `listarProspectos` | `GET /api/v1/prospectos` | Consulta directa de apoyo | Implementado |
| **1. Prospección de Pymes** (`Proyecto-1`) | `obtenerProspectoPorCodigo` | `GET /api/v1/prospectos/{codigoEvaluacion}` | Consulta directa de apoyo | Implementado |
| **1. Prospección de Pymes** | `registrarInteraccionSeguimiento` | `POST /api/v1/prospectos/{codigoEvaluacion}/interacciones` | Bitácora directa de contactos | Planificado |
| **2. Oportunidades y Propuestas** | `actualizarDecisionProspeccion` | `PUT /api/v1/prospectos/{codigoEvaluacion}/decision` | Cierre de `Evaluar oportunidad y viabilidad` y `Registrar motivo de descarte` | Planificado |
| **2. Oportunidades y Propuestas** | `registrarPropuestaColaboracion` | `POST /api/v1/oportunidades` | Respaldo de `Preparar y presentar propuesta de colaboracion` | Planificado |
| **2. Oportunidades y Propuestas** | `registrarRespuestaYAcuerdo` | `PUT /api/v1/oportunidades/{idOportunidad}/acuerdo` | Respaldo de `Registrar respuesta de pyme y acuerdo de piloto` | Planificado |
| **3. Pruebas Piloto y Validación** | `iniciarExpedientePiloto` | `POST /api/v1/pilotos` | Apertura de piloto tras acuerdo positivo en `¿Acepta prueba piloto?` | Planificado |
| **3. Pruebas Piloto y Validación** | `registrarResultadosPiloto` | `POST /api/v1/pilotos/{idPiloto}/resultados` | Respaldo de `Coordinar piloto y evaluar resultados` | Planificado |
| **3. Pruebas Piloto y Validación** | `obtenerResumenValidaciones` | `GET /api/v1/pilotos/resumen` | Consulta directa de indicadores | Planificado |

---

## Especificación de Operaciones

### 1. Servicio de Prospección y Descubrimiento (`Proyecto-1` — Puerto `8081`)

#### 1.1 `evaluarElegibilidadProspecto`
* **Propósito:** Validar completitud de antecedentes y formato de RUT de una pyme prospecto, clasificar el problema descrito en un ámbito logístico (`GESTION_INVENTARIO`, `ALMACENAMIENTO_BODEGA`, `TRANSPORTE_DISTRIBUCION`, `PEDIDOS_PROVEEDORES` u `OPERACIONES_LOGISTICAS_GENERALES`), calcular un puntaje de prioridad de 0 a 100 y registrar la evaluación inicial.
* **Método y ruta:** `POST /api/v1/prospectos/evaluar-elegibilidad`
* **Actividad del proceso asociada:** `Validar y clasificar prospecto logistico` (`ServiceTask_3`, tópico `validar-prospecto-logistico`).
* **Entrada (`application/json`):**
  ```json
  {
    "nombreEmpresa": "Comercial y Distribuidora Maule Sur SpA",
    "rutEmpresa": "76.543.210-K",
    "ciudadComuna": "Talca",
    "rubroEmpresa": "Distribucion de insumos agricolas",
    "nombreContacto": "Carolina Fuentes",
    "cargoContacto": "Jefa de Operaciones",
    "correoContacto": "cfuentes@maulesur.cl",
    "canalAcercamiento": "Visita presencial",
    "problemaDetectado": "Quiebres frecuentes de stock en bodega y diferencias de inventario al preparar pedidos de reparto semanal."
  }
  ```
* **Salida (`200 OK` — `application/json`):**
  ```json
  {
    "codigoEvaluacion": "PROSP-2026-0001",
    "datosProspectoValidos": true,
    "rutFormatoValido": true,
    "enZonaFocoTalca": true,
    "categoriaLogisticaSugerida": "GESTION_INVENTARIO",
    "puntajePrioridad": 90,
    "nivelPrioridad": "ALTA",
    "recomendacionAutomatica": "Prospecto en zona foco con dolor claro en GESTION_INVENTARIO. Alta prioridad para evaluar propuesta de prueba piloto.",
    "fechaEvaluacion": "2026-12-31T00:30:00"
  }
  ```

#### 1.2 `listarProspectos`
* **Propósito:** Retornar las empresas prospecto registradas, con filtro opcional por comuna o nivel de prioridad.
* **Método y ruta:** `GET /api/v1/prospectos?ciudad={ciudad}&nivelPrioridad={nivel}`
* **Entrada:** Parámetros opcionales `ciudad` y `nivelPrioridad`.
* **Salida:** Arreglo JSON (`200 OK`) con las evaluaciones registradas.
* **Actividad asociada:** Operación directa de consulta sin flujo BPMN.

#### 1.3 `obtenerProspectoPorCodigo`
* **Propósito:** Obtener el detalle completo y el pre-diagnóstico de un prospecto mediante su código identificador.
* **Método y ruta:** `GET /api/v1/prospectos/{codigoEvaluacion}`
* **Entrada:** Parámetro de ruta `codigoEvaluacion`.
* **Salida:** Objeto JSON del prospecto (`200 OK`) o `404 Not Found`.
* **Actividad asociada:** Operación directa de consulta individual.

#### 1.4 `registrarInteraccionSeguimiento`
* **Propósito:** Agregar registros breves al historial de contacto de un prospecto como llamadas, correos o visitas de seguimiento.
* **Método y ruta:** `POST /api/v1/prospectos/{codigoEvaluacion}/interacciones`
* **Entrada:** `fechaInteraccion`, `canal`, `interlocutor`, `resumenConversacion`.
* **Salida:** `idInteraccion`, `codigoEvaluacion`, `totalInteraccionesRegistradas`.
* **Actividad asociada:** Operación directa desde interfaz web sin proceso BPMN.

---

### 2. Servicio de Oportunidades y Propuestas

#### 2.1 `actualizarDecisionProspeccion`
* **Propósito:** Persistir el estado resultante de la evaluación humana del prospecto (`Viable`, `Pendiente` o `Descartado`) y su causal de rechazo cuando corresponda.
* **Método y ruta:** `PUT /api/v1/prospectos/{codigoEvaluacion}/decision`
* **Entrada:** `decisionEvaluacion`, `analisisConsultor`, `motivoDescarte`, `detalleDescarte`.
* **Salida:** `codigoEvaluacion`, `estadoActualizado`, `fechaActualizacion`.
* **Actividad del proceso asociada:** `Evaluar oportunidad y viabilidad` (`FormTask_5`) y `Registrar motivo de descarte` (`FormTask_11`).

#### 2.2 `registrarPropuestaColaboracion`
* **Propósito:** Crear una oportunidad formal vinculada al prospecto almacenando el problema objetivo, las características de la solución planteada y el alcance propuesto del piloto.
* **Método y ruta:** `POST /api/v1/oportunidades`
* **Entrada:** `codigoEvaluacion`, `tituloPropuesta`, `problemaObjetivo`, `caracteristicasSolucion`, `alcancePilotoPropuesto`, `canalPresentacionPropuesta`.
* **Salida:** `idOportunidad`, `estadoOportunidad`, `fechaCreacion`.
* **Actividad del proceso asociada:** `Preparar y presentar propuesta de colaboracion` (`FormTask_9`).

#### 2.3 `registrarRespuestaYAcuerdo`
* **Propósito:** Registrar la respuesta de la pyme frente a la propuesta y las condiciones acordadas previas a la prueba piloto.
* **Método y ruta:** `PUT /api/v1/oportunidades/{idOportunidad}/acuerdo`
* **Entrada:** `aceptaPiloto`, `comentariosEmpresaPropuesta`, `condicionesAcordadas`.
* **Salida:** `idOportunidad`, `estadoOportunidad`.
* **Actividad del proceso asociada:** `Registrar respuesta de pyme y acuerdo de piloto` (`FormTask_Respuesta`).

---

### 3. Servicio de Pruebas Piloto y Validación

#### 3.1 `iniciarExpedientePiloto`
* **Propósito:** Habilitar el expediente de seguimiento de una prueba piloto una vez confirmado el acuerdo con la empresa.
* **Método y ruta:** `POST /api/v1/pilotos`
* **Entrada:** `idOportunidad`, `nombreEmpresa`, `alcanceAcordado`, `responsableContraparte`.
* **Salida:** `idPiloto`, `estadoPiloto`, `fechaApertura`.
* **Actividad del proceso asociada:** Salida afirmativa de `¿Acepta prueba piloto?` (`Gateway_AceptaPiloto`).

#### 3.2 `registrarResultadosPiloto`
* **Propósito:** Guardar las observaciones levantadas durante el piloto, la retroalimentación de la pyme, el grado de ajuste al problema y la decisión final sobre la oportunidad.
* **Método y ruta:** `POST /api/v1/pilotos/{idPiloto}/resultados`
* **Entrada:** `fechasEjecucionPiloto`, `observacionesPiloto`, `retroalimentacionEmpresa`, `respondeNecesidad`, `decisionPostPiloto`.
* **Salida:** `idPiloto`, `estadoFinalOportunidad`, `numeroIteracion`.
* **Actividad del proceso asociada:** `Coordinar piloto y evaluar resultados` (`FormTask_Piloto`).

#### 3.3 `obtenerResumenValidaciones`
* **Propósito:** Consolidar métricas de pymes prospectadas, rubros y problemas logísticos más frecuentes en Talca, pilotos ejecutados y soluciones validadas.
* **Método y ruta:** `GET /api/v1/pilotos/resumen`
* **Entrada:** Parámetro opcional `periodo`.
* **Salida:** Resumen estadístico por estado y categoría logística.
* **Actividad asociada:** Operación directa de consulta para panel de seguimiento.
