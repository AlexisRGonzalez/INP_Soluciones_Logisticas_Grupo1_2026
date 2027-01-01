# Documentación de Modelos BPMN (AS-IS y TO-BE)

Este documento describe el alcance, los supuestos considerados y la justificación de las mejoras incorporadas en los modelos editables [`AS-IS.bpmn`](./AS-IS.bpmn) y [`TO-BE.bpmn`](./TO-BE.bpmn).

---

## 1. Situación Actual — Modelo `AS-IS.bpmn`

### 1.1 Alcance
El modelo `AS-IS.bpmn` representa la forma de trabajo inicial del emprendimiento antes de contar con soporte tecnológico estructurado. Conforme a los antecedentes del caso, actualmente no existe un proceso formal para registrar empresas prospecto, documentar entrevistas de descubrimiento, transformar necesidades en oportunidades ni evaluar pruebas piloto.

El diagrama abarca desde que el profesional detecta de manera informal una pequeña empresa en Talca hasta el desenlace del contacto o de una prueba exploratoria sin cierre documentado.

### 1.2 Hechos respaldados y supuestos operativos
En la construcción del modelo actual no se atribuyen herramientas de software ni bases de datos inexistentes:

* **Hechos respaldados en los antecedentes:** identificación abierta de pequeñas empresas en Talca sin nicho cerrado, acercamiento a representantes para conocer dolores operacionales, ausencia de clasificación estructurada y falta de seguimiento formal sobre propuestas y pilotos.
* **Supuestos operativos aplicados (`S3`):** uso de medios cotidianos de comunicación como correo, mensajería o llamadas para contactar representantes, toma de apuntes dispersos sin estados definidos y pérdida de trazabilidad cuando no hay respuesta o cuando se realiza una prueba informal sin criterios de evaluación.

---

## 2. Proceso Propuesto — Modelo `TO-BE.bpmn`

### 2.1 Estructura del flujo
El proceso ejecutable `TO-BE.bpmn` (`prospeccionToBe`) integra las etapas de prospección y validación con empresas piloto sobre Flowable:

1. **Registro inicial de prospección:**
   * `Registrar pyme, contacto y necesidad detectada` (`formularioRegistroPyme`): captura estandarizada de identificación de la empresa, contacto, canal utilizado, rubro y problema logístico observado.
2. **Validación y clasificación automatizada:**
   * `Validar y clasificar prospecto logistico` (`ExternalWorkerTask`, tópico `validar-prospecto-logistico`): un External Worker en Java consume el trabajo pendiente desde Flowable, invoca al servicio REST `POST /api/v1/prospectos/evaluar-elegibilidad` para verificar consistencia de datos, clasificar el ámbito logístico del problema y calcular el puntaje de prioridad, e inyecta los resultados nuevamente en el proceso.
3. **Evaluación de oportunidad:**
   * `Evaluar oportunidad y viabilidad` (`formularioRevisionViabilidad`): el profesional revisa el pre-diagnóstico automático junto con los antecedentes levantados y registra su determinación (`decisionEvaluacion`).
   * Compuerta `¿Resultado evaluacion?`:
     * `Descartado`: dirige a `Registrar motivo de descarte` (`formularioRegistroRechazo`) y cierra en `Prospecto descartado`.
     * `Pendiente`: cierra en `Prospecto pendiente de seguimiento`.
     * `Viable`: convierte la necesidad en una oportunidad activa y avanza a la formulación de propuesta.
4. **Propuesta de colaboración y acuerdo de piloto:**
   * `Preparar y presentar propuesta de colaboracion` (`formularioEnvioPropuesta`): documenta la solución potencial, el problema objetivo y el alcance planteado para el piloto.
   * `Registrar respuesta de pyme y acuerdo de piloto` (`formularioRespuestaPropuesta`): registra los comentarios del representante, las condiciones acordadas y la decisión de participación (`aceptaPiloto`).
   * Compuerta `¿Acepta prueba piloto?`:
     * `No`: finaliza en `Oportunidad cerrada sin acuerdo de piloto`.
     * `Si`: habilita la ejecución de la prueba piloto.
5. **Ejecución y evaluación de la prueba piloto:**
   * `Coordinar piloto y evaluar resultados` (`formularioResultadosPiloto`): registra el periodo ejecutado, las observaciones levantadas, la retroalimentación de la pyme, el grado de respuesta a la necesidad y el dictamen final (`decisionPostPiloto`).
   * Compuerta `¿Decision post-piloto?`:
     * `Ajustar`: retorna a `Preparar y presentar propuesta de colaboracion` para iterar sobre la propuesta y acordar nuevas pruebas.
     * `Validada`: finaliza en `Solucion validada / Relacion comercial potencial`.
     * `Descartada`: finaliza en `Oportunidad descartada tras piloto`.

---

### 2.2 Justificación de Mejoras

| ID | Problema identificado en los antecedentes | Mejora incorporada en el proceso `TO-BE` | Componente en `TO-BE.bpmn` |
| :-: | :--- | :--- | :--- |
| **M1** | Ausencia de registro formal de pymes prospecto, contactos, canales de acercamiento y problemas conversados. | Captura estructurada desde el inicio del flujo con datos obligatorios de empresa, interlocutor, canal y necesidad detectada. | `FormTask_1` + `formularioRegistroPyme.form` |
| **M2** | Falta de clasificación consistente de empresas y de criterios objetivos para priorizar los antecedentes recopilados. | Validación de datos, categorización logística automática y cálculo de prioridad mediante integración desacoplada con servicio REST en Java. | `ServiceTask_3` (`validar-prospecto-logistico`) + External Worker + Web Service REST |
| **M3** | Imposibilidad de conocer el estado de cada prospecto y diferenciar descartes, seguimientos pendientes y oportunidades reales. | Revisión asistida por pre-diagnóstico y compuerta exclusiva de tres vías con eventos de término diferenciados y registro formal de causales de rechazo. | `FormTask_5`, `Exclusive_Databased_Gateway_7` y `FormTask_11` |
| **M4** | Desconexión entre las necesidades detectadas y la formulación de propuestas concretas de solución y colaboración. | Incorporación de actividad formal para especificar la propuesta de solución potencial y el alcance del piloto ofrecido. | `FormTask_9` + `formularioEnvioPropuesta.form` |
| **M5** | Falta de respaldo sobre la respuesta de las empresas interesadas y las condiciones acordadas antes de probar una solución. | Registro explícito de respuesta y condiciones de colaboración controlado por compuerta previa a la ejecución del piloto. | `FormTask_Respuesta` + `Gateway_AceptaPiloto` |
| **M6** | Carencia de registro de resultados de pruebas piloto y de mecanismos para iterar propuestas o validar soluciones. | Actividad de evaluación post-piloto con soporte de iteración hacia el ajuste de propuesta y cierres trazables de validación o descarte. | `FormTask_Piloto` + `Gateway_PostPiloto` |
