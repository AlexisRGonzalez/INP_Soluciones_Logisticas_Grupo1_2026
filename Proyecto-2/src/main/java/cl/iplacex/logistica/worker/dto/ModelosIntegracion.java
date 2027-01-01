package cl.iplacex.logistica.worker.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
import java.util.Map;

public final class ModelosIntegracion {

    private ModelosIntegracion() {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class SolicitudAdquirirJobs {
        private String topic;
        private String lockDuration;
        private int numberOfTasks;
        private String workerId;
        private String scopeType;

        public SolicitudAdquirirJobs() {
        }

        public SolicitudAdquirirJobs(String topic, String lockDuration, int numberOfTasks, String workerId) {
            this.topic = topic;
            this.lockDuration = lockDuration;
            this.numberOfTasks = numberOfTasks;
            this.workerId = workerId;
        }

        public String getTopic() {
            return topic;
        }

        public void setTopic(String topic) {
            this.topic = topic;
        }

        public String getLockDuration() {
            return lockDuration;
        }

        public void setLockDuration(String lockDuration) {
            this.lockDuration = lockDuration;
        }

        public int getNumberOfTasks() {
            return numberOfTasks;
        }

        public void setNumberOfTasks(int numberOfTasks) {
            this.numberOfTasks = numberOfTasks;
        }

        public String getWorkerId() {
            return workerId;
        }

        public void setWorkerId(String workerId) {
            this.workerId = workerId;
        }

        public String getScopeType() {
            return scopeType;
        }

        public void setScopeType(String scopeType) {
            this.scopeType = scopeType;
        }
    }

    public static class VariableFlowable {
        private String name;
        private String type;
        private Object value;

        public VariableFlowable() {
        }

        public VariableFlowable(String name, String type, Object value) {
            this.name = name;
            this.type = type;
            this.value = value;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public Object getValue() {
            return value;
        }

        public void setValue(Object value) {
            this.value = value;
        }
    }

    public static class SolicitudCompletarJob {
        private String workerId;
        private List<VariableFlowable> variables;

        public SolicitudCompletarJob() {
        }

        public SolicitudCompletarJob(String workerId, List<VariableFlowable> variables) {
            this.workerId = workerId;
            this.variables = variables;
        }

        public String getWorkerId() {
            return workerId;
        }

        public void setWorkerId(String workerId) {
            this.workerId = workerId;
        }

        public List<VariableFlowable> getVariables() {
            return variables;
        }

        public void setVariables(List<VariableFlowable> variables) {
            this.variables = variables;
        }
    }

    public static class SolicitudWebServiceProspecto {
        private String nombreEmpresa;
        private String rutEmpresa;
        private String ciudadComuna;
        private String rubroEmpresa;
        private String nombreContacto;
        private String cargoContacto;
        private String correoContacto;
        private String canalAcercamiento;
        private String problemaDetectado;

        public SolicitudWebServiceProspecto() {
        }

        public static SolicitudWebServiceProspecto desdeVariablesProceso(Map<String, Object> vars) {
            SolicitudWebServiceProspecto req = new SolicitudWebServiceProspecto();
            req.setNombreEmpresa(primeroNoVacio(vars, "nombreEmpresa", "nombreDeLaPyme"));
            req.setRutEmpresa(primeroNoVacio(vars, "rutEmpresa", "rutDeLaPyme"));
            req.setCiudadComuna(primeroNoVacio(vars, "ciudadComuna", "comuna"));
            req.setRubroEmpresa(primeroNoVacio(vars, "rubroEmpresa", "rubro"));
            req.setNombreContacto(primeroNoVacio(vars, "nombreContacto", "contacto"));
            req.setCargoContacto(primeroNoVacio(vars, "cargoContacto", "cargo"));
            req.setCorreoContacto(primeroNoVacio(vars, "correoContacto", "correo"));
            req.setCanalAcercamiento(primeroNoVacio(vars, "canalAcercamiento", "canal"));
            req.setProblemaDetectado(primeroNoVacio(vars, "problemaDetectado", "necesidadLogistica"));
            return req;
        }

        private static String primeroNoVacio(Map<String, Object> vars, String clavePrincipal, String claveAlternativa) {
            String v1 = comoTexto(vars.get(clavePrincipal));
            if (!v1.isBlank()) {
                return v1;
            }
            return comoTexto(vars.get(claveAlternativa));
        }

        private static String comoTexto(Object val) {
            return val != null ? String.valueOf(val) : "";
        }

        public String getNombreEmpresa() {
            return nombreEmpresa;
        }

        public void setNombreEmpresa(String nombreEmpresa) {
            this.nombreEmpresa = nombreEmpresa;
        }

        public String getRutEmpresa() {
            return rutEmpresa;
        }

        public void setRutEmpresa(String rutEmpresa) {
            this.rutEmpresa = rutEmpresa;
        }

        public String getCiudadComuna() {
            return ciudadComuna;
        }

        public void setCiudadComuna(String ciudadComuna) {
            this.ciudadComuna = ciudadComuna;
        }

        public String getRubroEmpresa() {
            return rubroEmpresa;
        }

        public void setRubroEmpresa(String rubroEmpresa) {
            this.rubroEmpresa = rubroEmpresa;
        }

        public String getNombreContacto() {
            return nombreContacto;
        }

        public void setNombreContacto(String nombreContacto) {
            this.nombreContacto = nombreContacto;
        }

        public String getCargoContacto() {
            return cargoContacto;
        }

        public void setCargoContacto(String cargoContacto) {
            this.cargoContacto = cargoContacto;
        }

        public String getCorreoContacto() {
            return correoContacto;
        }

        public void setCorreoContacto(String correoContacto) {
            this.correoContacto = correoContacto;
        }

        public String getCanalAcercamiento() {
            return canalAcercamiento;
        }

        public void setCanalAcercamiento(String canalAcercamiento) {
            this.canalAcercamiento = canalAcercamiento;
        }

        public String getProblemaDetectado() {
            return problemaDetectado;
        }

        public void setProblemaDetectado(String problemaDetectado) {
            this.problemaDetectado = problemaDetectado;
        }
    }

    public static class RespuestaWebServiceProspecto {
        private String codigoEvaluacion;
        private boolean datosProspectoValidos;
        private String categoriaLogisticaSugerida;
        private int puntajePrioridad;
        private String nivelPrioridad;
        private String recomendacionAutomatica;

        public RespuestaWebServiceProspecto() {
        }

        public String getCodigoEvaluacion() {
            return codigoEvaluacion;
        }

        public void setCodigoEvaluacion(String codigoEvaluacion) {
            this.codigoEvaluacion = codigoEvaluacion;
        }

        public boolean isDatosProspectoValidos() {
            return datosProspectoValidos;
        }

        public void setDatosProspectoValidos(boolean datosProspectoValidos) {
            this.datosProspectoValidos = datosProspectoValidos;
        }

        public String getCategoriaLogisticaSugerida() {
            return categoriaLogisticaSugerida;
        }

        public void setCategoriaLogisticaSugerida(String categoriaLogisticaSugerida) {
            this.categoriaLogisticaSugerida = categoriaLogisticaSugerida;
        }

        public int getPuntajePrioridad() {
            return puntajePrioridad;
        }

        public void setPuntajePrioridad(int puntajePrioridad) {
            this.puntajePrioridad = puntajePrioridad;
        }

        public String getNivelPrioridad() {
            return nivelPrioridad;
        }

        public void setNivelPrioridad(String nivelPrioridad) {
            this.nivelPrioridad = nivelPrioridad;
        }

        public String getRecomendacionAutomatica() {
            return recomendacionAutomatica;
        }

        public void setRecomendacionAutomatica(String recomendacionAutomatica) {
            this.recomendacionAutomatica = recomendacionAutomatica;
        }
    }
}
