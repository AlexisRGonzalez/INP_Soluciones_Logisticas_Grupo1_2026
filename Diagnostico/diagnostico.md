# Diagnóstico Inicial — Plataforma de Prospección y Validación de Soluciones Logísticas

## 1. Contexto del caso
El proyecto corresponde a un emprendimiento en etapa inicial ubicado en *Talca, Chile*, orientado a la prospección y validación de soluciones logísticas para pymes. Actualmente no cuenta con un producto comercial cerrado; su foco inmediato es identificar empresas potenciales, levantar dolores o necesidades operacionales reales y validar oportunidades que puedan derivar en una prueba piloto, manteniendo un registro formal de interacciones y resultados.

## 2. Hechos confirmados
* El emprendimiento opera en Talca y se encuentra en fase de validación temprana (sin producto comercial definitivo).
* El objetivo principal del proceso es prospectar pymes, descubrir necesidades logísticas u operacionales y evaluar la viabilidad de propuestas o pruebas piloto.
* Se requiere un registro formal y trazable de cada interacción con el prospecto y de los resultados obtenidos.
* La Entrega 1 contempla el modelamiento de procesos BPMN (AS-IS y TO-BE), el prototipo en Flowable Enterprise con Flowable Forms y la integración inicial con servicios externos (Web Service Java y External Worker).
* La arquitectura proyecta una migración posterior hacia Flowable OSS con interfaz propia desde la Entrega 2.

## 3. Preguntas pendientes (por definir con el cliente / docente)
* ¿Cuál es el rubro o giro prioritario de las pymes objetivo en Talca (distribución, bodegaje, comercio local, agroindustria, etc.)?
* ¿Cuáles son los criterios formales de descarte de un prospecto (presupuesto, tamaño de flota, volumen de despachos, falta de interés)?
* ¿Cuál será el canal oficial de envío de propuestas y confirmación de respuesta (correo electrónico, formulario web, WhatsApp)?
* ¿Cuál es la disponibilidad y configuración exacta del entorno de Flowable Enterprise asignado al curso?
* ¿Qué nivel de detalle técnico o comercial debe incluir la propuesta preliminar antes de aprobar una prueba piloto?

## 4. Supuestos justificados

| Supuesto | Fundamento | Decisión que permite tomar | Impacto en el diseño (BPMN / Datos) |
| :--- | :--- | :--- | :--- |
| *Un fundador / consultor lidera inicialmente la prospección y el seguimiento.* | El emprendimiento está en etapa inicial y no hay evidencia de un equipo comercial amplio. | Acotar la cantidad de roles/carriles en la operación inicial. | En el BPMN se utiliza un pool principal con carriles acotados (ej. Consultor / Prospección y Gestión / Validación), evitando sobre-ingeniería. |
| *El paso a prueba piloto exige al menos una necesidad logística documentada y la validación del interlocutor.* | Evita invertir tiempo y recursos en pilotos sin alcance claro ni compromiso real de la pyme. | Definir una regla de negocio objetiva antes de avanzar de etapa. | Condiciona el gateway exclusivo de evaluación en el modelo TO-BE (¿Califica para piloto? Sí / No) y exige campos obligatorios en el formulario. |
| *Las interacciones iniciales se registran manualmente mediante formularios estructurados en Flowable Forms.* | En Entrega 1 aún no se implementa una aplicación web propia ni integración directa con un CRM externo. | Centralizar la captura de datos en la herramienta disponible para esta etapa. | Estandariza las variables del proceso (empresa, contacto, dolor detectado, fecha, estado, decisión) y facilita la futura migración a OSS. |
| *El descarte o aplazamiento de un prospecto no borra su historial.* | Conviene conservar trazabilidad para análisis posteriores o futuros recontactos. | Cerrar la instancia con estado registrado en vez de eliminarla. | El flujo TO-BE considera eventos de fin diferenciados o un registro final de estado (Descartado / En seguimiento / Piloto aprobado). |

## 5. Próximos pasos
1. Modelar el proceso actual en BPMN/AS-IS.bpmn reflejando la prospección y seguimiento sin automatización.
2. Diseñar el proceso propuesto en BPMN/TO-BE.bpmn incorporando formularios, gateways de decisión e invocación al Web Service Java / External Worker.
3. Definir los campos de los formularios en Flowable Forms para cada tarea de usuario.
1. Modelar el proceso actual en BPMN/AS-IS.bpmn reflejando la prospección y seguimiento sin automatización.
2. Diseñar el proceso propuesto en BPMN/TO-BE.bpmn incorporando formularios, gateways de decisión e invocación al Web Service Java / External Worker.
3. Definir los campos de los formularios en Flowable Forms para cada tarea de usuario.
