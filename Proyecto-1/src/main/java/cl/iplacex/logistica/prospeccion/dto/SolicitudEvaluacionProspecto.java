package cl.iplacex.logistica.prospeccion.dto;

public class SolicitudEvaluacionProspecto {

    private String nombreEmpresa;
    private String rutEmpresa;
    private String ciudadComuna;
    private String rubroEmpresa;
    private String nombreContacto;
    private String cargoContacto;
    private String correoContacto;
    private String canalAcercamiento;
    private String problemaDetectado;

    public SolicitudEvaluacionProspecto() {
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
