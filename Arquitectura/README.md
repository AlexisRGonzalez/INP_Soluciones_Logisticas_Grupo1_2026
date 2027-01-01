# Arquitectura de la Solución

Esta carpeta reúne la especificación arquitectónica de la Plataforma de Prospección y Validación de Soluciones Logísticas, el catálogo de servicios REST y los registros de pruebas de integración:

* **Diagrama de arquitectura:** [`modelo-arquitectura.png`](./modelo-arquitectura.png)
* **Archivo fuente editable:** [`modelo-arquitectura.drawio`](./modelo-arquitectura.drawio)
* **Catálogo de servicios REST:** [`catalogo-web-services.md`](./catalogo-web-services.md)
* **Evidencia de ejecución e integración:** [`evidencia-ejecucion-servicios-worker.md`](./evidencia-ejecucion-servicios-worker.md)

---

## Alcance por Capas: Implementado vs. Planificado

| Capa | Implementado en Etapa Actual | Planificado para Siguientes Etapas |
| :--- | :--- | :--- |
| **Presentación** | Seis formularios en Flowable Forms (`BPMN/Formularios/*.form`) asociados a las tareas humanas del proceso `TO-BE.bpmn`. | Aplicación web propia para gestión operativa y consultas directas sobre servicios REST. |
| **Motor BPMN** | Flowable Enterprise Cloud Sandbox ejecutando `BPMN/TO-BE.bpmn` y exponiendo `/external-job-api`. | Migración del proceso ejecutable `TO-BE.bpmn` hacia Flowable Engine OSS 7.2 sobre Apache Tomcat 10. |
| **Integración Asíncrona** | `Proyecto-2` (`worker-validacion-prospectos`, puerto `8082`) suscrito al tópico `validar-prospecto-logistico`. | Nuevos External Workers para sincronización de propuestas, acuerdos de colaboración y resultados de pilotos. |
| **Servicios de Dominio** | `Proyecto-1` (`servicio-prospeccion-pymes`, puerto `8081`) en Spring Boot con evaluación de elegibilidad y consulta de prospectos. | Servicios REST de oportunidades, propuestas y seguimiento de pruebas piloto (`Proyecto-3`). |
| **Persistencia** | Almacenamiento concurrente en memoria con registros iniciales de pymes de Talca. | Base de datos relacional PostgreSQL o MySQL integrada mediante Spring Data JPA. |
