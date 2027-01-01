# Diagnóstico de la Situación Actual y Registro de Supuestos

**Proyecto:** Plataforma de Prospección y Validación de Soluciones Logísticas  
**Asignatura:** Servicio Disciplinar — Integración de Plataformas

---

## 1. Contexto del Caso y Etapa del Emprendimiento

El proyecto aborda la necesidad de un profesional de Ingeniería en Logística que busca desarrollar soluciones tecnológicas para pequeñas empresas, iniciando operaciones en la ciudad de Talca.

* **Etapa actual:** Exploración temprana de clientes y validación de problemas. El emprendimiento aún no dispone de un producto comercial cerrado ni ha acotado su enfoque a un único rubro económico.
* **Objetivo operativo:** Identificar pequeñas empresas con problemáticas logísticas u operacionales en áreas como inventario, almacenamiento, transporte, distribución, gestión de pedidos o relación con proveedores, y validar propuestas de solución de bajo costo mediante acuerdos de colaboración y pruebas piloto.
* **Alcance funcional:** El sistema se centra en dar estructura y trazabilidad al flujo completo desde la prospección inicial y el levantamiento de necesidades hasta la formulación de propuestas, ejecución de pruebas piloto y decisión de validación, evitando operar como un CRM de ventas tradicional sobre productos ya cerrados.

---

## 2. Hechos Confirmados en los Antecedentes

### Prospección y levantamiento de necesidades
1. Aún no se ha definido de forma cerrada el segmento específico de pequeñas empresas ni el subproceso logístico definitivo a abordar.
2. Actualmente no existe un mecanismo formal para registrar empresas prospecto, clasificarlas según sus características, identificar interlocutores ni ordenar las gestiones de contacto.
3. No se cuenta con un soporte estructurado para documentar los problemas levantados en entrevistas ni para consultar el historial de actividades y estado actual de cada empresa contactada.
4. Al cierre de la etapa de prospección, cada empresa debe quedar clasificada en uno de tres estados: descartada, pendiente de seguimiento u oportunidad sujeta a evaluación.

### Gestión de oportunidades y validación con empresas piloto
5. No existe un procedimiento formal para convertir las necesidades detectadas durante la prospección en oportunidades concretas de desarrollo.
6. Tampoco existe registro estructurado para documentar propuestas de solución potencial, propuestas de colaboración enviadas, condiciones acordadas con las empresas, coordinación de pruebas piloto ni resultados observados en terreno.
7. El ciclo de validación con empresas piloto debe concluir trazablemente en uno de cuatro desenlaces: oportunidad descartada, propuesta que requiere ajustes o nuevas pruebas, solución validada para continuar su desarrollo o relación con proyección comercial hacia un futuro cliente.

---

## 3. Preguntas Pendientes

Del análisis de los antecedentes surgen definiciones operativas que requieren confirmación con el emprendedor:

1. **Estructura de trabajo:** ¿El profesional realiza de manera individual todas las tareas de prospección, análisis y seguimiento de pilotos, o participan colaboradores con responsabilidades diferenciadas?
2. **Atributos mínimos de registro:** ¿Qué datos básicos de identificación y tamaño de empresa son obligatorios para perfilar a una pyme candidata en Talca?
3. **Política de contacto y seguimiento:** ¿Cuáles son los canales habituales de acercamiento y qué plazo sin respuesta determina que un prospecto pase a seguimiento pendiente o descarte?
4. **Criterios de viabilidad:** ¿Qué factores técnicos u operacionales definen que un problema detectado justifique diseñar una propuesta de solución?
5. **Condiciones de las pruebas piloto:** ¿Qué duración promedio tienen los pilotos, qué compromisos mínimos se acuerdan con la empresa y qué indicadores definen que una prueba fue exitosa?

---

## 4. Supuestos de Diseño

Para estructurar los modelos de proceso y la integración técnica frente a la información pendiente, se adoptan los siguientes supuestos:

| ID | Supuesto | Fundamento | Decisión adoptada | Impacto en el diseño |
| :-: | :--- | :--- | :--- | :--- |
| **S1** | **Ejecución centralizada en el consultor fundador:** El ingeniero en logística asume las tareas humanas del flujo de negocio en interacción con los representantes de las pymes. | Los antecedentes describen la iniciativa individual de un profesional en etapa temprana sin mencionar departamentos internos. | Asignar las tareas humanas del proceso al usuario ejecutor y delegar validaciones repetitivas a servicios automatizados. | En `TO-BE.bpmn` las tareas de usuario quedan asignadas al iniciador del proceso, incorporando una tarea automática gestionada mediante External Worker. |
| **S2** | **Ficha estándar de prospección logística:** Cada pyme se registra con razón social, RUT, comuna, rubro, datos de contacto, canal de acercamiento y descripción del problema operacional. | El caso requiere capturar antecedentes básicos, clasificar empresas, identificar interlocutores y registrar canales de contacto. | Estandarizar los datos de entrada desde el inicio para automatizar la verificación y clasificación preliminar por área logística. | Define la estructura de `formularioRegistroPyme.form` y el contrato JSON de la operación `POST /api/v1/prospectos/evaluar-elegibilidad`. |
| **S3** | **Operación actual mediante canales informales y apuntes dispersos:** Hoy los acercamientos ocurren por correo, teléfono o mensajería, registrando información en notas no centralizadas. | El documento establece la ausencia total de mecanismos formales de registro, seguimiento y evaluación. | Modelar en el diagrama `AS-IS` actividades manuales sin atribuir sistemas ni bases de datos inexistentes. | `AS-IS.bpmn` refleja los puntos donde las conversaciones quedan sin seguimiento o los pilotos informales terminan sin evaluación documentada. |
| **S4** | **Compuertas de control previas a propuesta y piloto:** Solo se elabora propuesta cuando la necesidad es evaluada como viable, y solo se inicia un piloto tras contar con aceptación y condiciones acordadas. | Los antecedentes secuencian primero la evaluación de viabilidad, luego la propuesta y acuerdo de condiciones, y finalmente la prueba piloto. | Incorporar puntos explícitos de decisión que filtren el esfuerzo del emprendedor y permitan iterar propuestas tras el piloto. | `TO-BE.bpmn` incluye compuertas exclusivas para evaluación inicial, aceptación de piloto y dictamen post-piloto con flujo iterativo de ajuste. |
| **S5** | **Separación entre proceso BPMN principal y consultas de apoyo:** El motor BPMN orquesta el ciclo de descubrimiento y validación, mientras que las consultas y listados se atienden directamente por servicios REST. | Criterio de integración de plataformas orientado a modelar en BPMN únicamente procesos clave del negocio. | Evitar sobrecargar el diagrama BPMN con operaciones simples de lectura o mantención de registros. | El catálogo de servicios distingue endpoints invocados desde Flowable vía External Worker de aquellos destinados a consumo directo por aplicaciones cliente. |
