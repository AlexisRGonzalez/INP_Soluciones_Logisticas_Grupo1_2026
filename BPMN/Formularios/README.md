# Formularios Flowable Forms

Definiciones editables `.form` asociadas a las tareas de usuario del proceso [`BPMN/TO-BE.bpmn`](../TO-BE.bpmn) y descriptor de aplicación [`BPMN/prospeccionSolucionesLogisticas.app`](../prospeccionSolucionesLogisticas.app).

## Relación entre Tareas, Formularios y Variables del Proceso

| Tarea en `TO-BE.bpmn` | Archivo de Formulario | Variables Principales | Compuerta Asociada |
| :--- | :--- | :--- | :--- |
| `Registrar pyme, contacto y necesidad detectada` (`FormTask_1`) | [`formularioRegistroPyme.form`](./formularioRegistroPyme.form) | `nombreEmpresa`, `rutEmpresa`, `ciudadComuna`, `rubroEmpresa`, `nombreContacto`, `cargoContacto`, `correoContacto`, `canalAcercamiento`, `problemaDetectado` | Entrada para tarea `validar-prospecto-logistico` |
| `Evaluar oportunidad y viabilidad` (`FormTask_5`) | [`formularioRevisionViabilidad.form`](./formularioRevisionViabilidad.form) | Lectura: `codigoEvaluacion`, `categoriaLogisticaSugerida`, `nivelPrioridad`, `puntajePrioridad`, `recomendacionAutomatica`. Salida: `analisisConsultor`, `decisionEvaluacion` | `¿Resultado evaluacion?` |
| `Registrar motivo de descarte` (`FormTask_11`) | [`formularioRegistroRechazo.form`](./formularioRegistroRechazo.form) | `motivoDescarte`, `detalleDescarte`, `fechaCierreDescarte` | Cierre hacia `Prospecto descartado` |
| `Preparar y presentar propuesta de colaboracion` (`FormTask_9`) | [`formularioEnvioPropuesta.form`](./formularioEnvioPropuesta.form) | `tituloPropuesta`, `problemaObjetivo`, `caracteristicasSolucion`, `alcancePilotoPropuesto`, `canalPresentacionPropuesta`, `fechaEnvioPropuesta` | Avance hacia respuesta de la empresa |
| `Registrar respuesta de pyme y acuerdo de piloto` (`FormTask_Respuesta`) | [`formularioRespuestaPropuesta.form`](./formularioRespuestaPropuesta.form) | `comentariosEmpresaPropuesta`, `condicionesAcordadas`, `aceptaPiloto` | `¿Acepta prueba piloto?` |
| `Coordinar piloto y evaluar resultados` (`FormTask_Piloto`) | [`formularioResultadosPiloto.form`](./formularioResultadosPiloto.form) | `fechasEjecucionPiloto`, `observacionesPiloto`, `retroalimentacionEmpresa`, `respondeNecesidad`, `decisionPostPiloto` | `¿Decision post-piloto?` |
