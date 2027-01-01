package cl.iplacex.logistica.prospeccion.dto;

public class RespuestaEvaluacionProspecto {

    private String codigoEvaluacion;
    private String nombreEmpresa;
    private String rutEmpresa;
    private String ciudadComuna;
    private String rubroEmpresa;
    private String nombreContacto;
    private String canalAcercamiento;
    private String problemaDetectado;
    private boolean datosProspectoValidos;
    private boolean rutFormatoValido;
    private boolean enZonaFocoTalca;
    private String categoriaLogisticaSugerida;
    private int puntajePrioridad;
    private String nivelPrioridad;
    private String recomendacionAutomatica;
    private String fechaEvaluacion;

    public RespuestaEvaluacionProspecto() {
    }

    public String getCodigoEvaluacion() {
        return codigoEvaluacion;
    }

    public void setCodigoEvaluacion(String codigoEvaluacion) {
        this.codigoEvaluacion = codigoEvaluacion;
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

    public boolean isDatosProspectoValidos() {
        return datosProspectoValidos;
    }

    public void setDatosProspectoValidos(boolean datosProspectoValidos) {
        this.datosProspectoValidos = datosProspectoValidos;
    }

    public boolean isRutFormatoValido() {
        return rutFormatoValido;
    }

    public void setRutFormatoValido(boolean rutFormatoValido) {
        this.rutFormatoValido = rutFormatoValido;
    }

    public boolean isEnZonaFocoTalca() {
        return enZonaFocoTalca;
    }

    public void setEnZonaFocoTalca(boolean enZonaFocoTalca) {
        this.enZonaFocoTalca = enZonaFocoTalca;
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

    public String getFechaEvaluacion() {
        return fechaEvaluacion;
    }

    public void setFechaEvaluacion(String fechaEvaluacion) {
        this.fechaEvaluacion = fechaEvaluacion;
    }
}
