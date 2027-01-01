package cl.iplacex.logistica.prospeccion.service;

import cl.iplacex.logistica.prospeccion.dto.RespuestaEvaluacionProspecto;
import cl.iplacex.logistica.prospeccion.dto.SolicitudEvaluacionProspecto;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

@Service
public class EvaluacionProspectoService {

    private static final Logger log = LoggerFactory.getLogger(EvaluacionProspectoService.class);
    private static final Pattern PATRON_RUT = Pattern.compile("^\\d{1,2}\\.?\\d{3}\\.?\\d{3}-[\\dkK]$");
    private static final DateTimeFormatter ISO_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final Map<String, RespuestaEvaluacionProspecto> repositorioMemoria = new ConcurrentHashMap<>();
    private final AtomicInteger correlativo = new AtomicInteger(0);

    @PostConstruct
    public void cargarDatosEjemploIniciales() {
        SolicitudEvaluacionProspecto ejemplo1 = new SolicitudEvaluacionProspecto();
        ejemplo1.setNombreEmpresa("Comercial y Distribuidora Maule Sur SpA");
        ejemplo1.setRutEmpresa("76.543.210-K");
        ejemplo1.setCiudadComuna("Talca");
        ejemplo1.setRubroEmpresa("Distribucion de insumos agricolas");
        ejemplo1.setNombreContacto("Carolina Fuentes");
        ejemplo1.setCargoContacto("Jefa de Operaciones");
        ejemplo1.setCorreoContacto("cfuentes@maulesur.cl");
        ejemplo1.setCanalAcercamiento("Visita presencial");
        ejemplo1.setProblemaDetectado("Quiebres frecuentes de stock en bodega central y diferencias de inventario semanal.");
        evaluarYRegistrar(ejemplo1);

        SolicitudEvaluacionProspecto ejemplo2 = new SolicitudEvaluacionProspecto();
        ejemplo2.setNombreEmpresa("Panificadora San Agustin Ltda.");
        ejemplo2.setRutEmpresa("77.120.450-3");
        ejemplo2.setCiudadComuna("Talca");
        ejemplo2.setRubroEmpresa("Elaboracion y reparto de alimentos");
        ejemplo2.setNombreContacto("Rodrigo Morales");
        ejemplo2.setCargoContacto("Administrador");
        ejemplo2.setCorreoContacto("rmorales@sanagustintalca.cl");
        ejemplo2.setCanalAcercamiento("Correo electronico");
        ejemplo2.setProblemaDetectado("Atrasos en rutas de reparto matutino y falta de trazabilidad en despachos a minimarkets.");
        evaluarYRegistrar(ejemplo2);
    }

    public RespuestaEvaluacionProspecto evaluarYRegistrar(SolicitudEvaluacionProspecto solicitud) {
        String codigo = String.format("PROSP-2026-%04d", correlativo.incrementAndGet());

        boolean tieneEmpresa = tieneTexto(solicitud.getNombreEmpresa());
        boolean tieneContacto = tieneTexto(solicitud.getNombreContacto()) && tieneTexto(solicitud.getCorreoContacto());
        boolean tieneProblema = tieneTexto(solicitud.getProblemaDetectado())
                && solicitud.getProblemaDetectado().trim().length() >= 15;
        boolean rutValido = tieneTexto(solicitud.getRutEmpresa())
                && PATRON_RUT.matcher(solicitud.getRutEmpresa().trim()).matches();

        boolean datosValidos = tieneEmpresa && tieneContacto && tieneProblema;
        boolean enZonaFoco = esZonaTalcaOMaule(solicitud.getCiudadComuna());
        String categoria = clasificarDominioLogistico(solicitud.getProblemaDetectado());

        int puntaje = calcularPuntaje(datosValidos, rutValido, enZonaFoco, categoria, solicitud.getProblemaDetectado());
        String nivelPrioridad = puntaje >= 75 ? "ALTA" : (puntaje >= 50 ? "MEDIA" : "BAJA");
        String recomendacion = construirRecomendacion(datosValidos, rutValido, enZonaFoco, categoria, nivelPrioridad);

        RespuestaEvaluacionProspecto respuesta = new RespuestaEvaluacionProspecto();
        respuesta.setCodigoEvaluacion(codigo);
        respuesta.setNombreEmpresa(valorOSinDato(solicitud.getNombreEmpresa()));
        respuesta.setRutEmpresa(valorOSinDato(solicitud.getRutEmpresa()));
        respuesta.setCiudadComuna(valorOSinDato(solicitud.getCiudadComuna()));
        respuesta.setRubroEmpresa(valorOSinDato(solicitud.getRubroEmpresa()));
        respuesta.setNombreContacto(valorOSinDato(solicitud.getNombreContacto()));
        respuesta.setCanalAcercamiento(valorOSinDato(solicitud.getCanalAcercamiento()));
        respuesta.setProblemaDetectado(valorOSinDato(solicitud.getProblemaDetectado()));
        respuesta.setDatosProspectoValidos(datosValidos);
        respuesta.setRutFormatoValido(rutValido);
        respuesta.setEnZonaFocoTalca(enZonaFoco);
        respuesta.setCategoriaLogisticaSugerida(categoria);
        respuesta.setPuntajePrioridad(puntaje);
        respuesta.setNivelPrioridad(nivelPrioridad);
        respuesta.setRecomendacionAutomatica(recomendacion);
        respuesta.setFechaEvaluacion(LocalDateTime.now().format(ISO_FORMAT));

        repositorioMemoria.put(codigo, respuesta);
        log.info("Prospecto evaluado: codigo={}, empresa={}, categoria={}, prioridad={} ({})",
                codigo, respuesta.getNombreEmpresa(), categoria, nivelPrioridad, puntaje);

        return respuesta;
    }

    public List<RespuestaEvaluacionProspecto> listarProspectos(String ciudad, String nivelPrioridad) {
        List<RespuestaEvaluacionProspecto> resultado = new ArrayList<>();
        for (RespuestaEvaluacionProspecto item : repositorioMemoria.values()) {
            boolean coincideCiudad = !tieneTexto(ciudad)
                    || normalizar(item.getCiudadComuna()).contains(normalizar(ciudad));
            boolean coincidePrioridad = !tieneTexto(nivelPrioridad)
                    || item.getNivelPrioridad().equalsIgnoreCase(nivelPrioridad.trim());
            if (coincideCiudad && coincidePrioridad) {
                resultado.add(item);
            }
        }
        resultado.sort((a, b) -> a.getCodigoEvaluacion().compareTo(b.getCodigoEvaluacion()));
        return resultado;
    }

    public Optional<RespuestaEvaluacionProspecto> buscarPorCodigo(String codigoEvaluacion) {
        return Optional.ofNullable(repositorioMemoria.get(codigoEvaluacion));
    }

    private boolean esZonaTalcaOMaule(String ciudadComuna) {
        if (!tieneTexto(ciudadComuna)) {
            return false;
        }
        String texto = normalizar(ciudadComuna);
        return texto.contains("talca") || texto.contains("maule") || texto.contains("san clemente")
                || texto.contains("pelarco") || texto.contains("pencahue");
    }

    private String clasificarDominioLogistico(String problema) {
        if (!tieneTexto(problema)) {
            return "POR_DEFINIR";
        }
        String texto = normalizar(problema);
        if (contieneAlguna(texto, "inventario", "stock", "quiebre", "merma", "conteo", "reposicion")) {
            return "GESTION_INVENTARIO";
        }
        if (contieneAlguna(texto, "transporte", "ruta", "reparto", "despacho", "distribucion", "flota", "entrega")) {
            return "TRANSPORTE_DISTRIBUCION";
        }
        if (contieneAlguna(texto, "bodega", "almacenamiento", "picking", "ubicacion", "espacio", "recepcion")) {
            return "ALMACENAMIENTO_BODEGA";
        }
        if (contieneAlguna(texto, "pedido", "proveedor", "orden", "compra", "abastecimiento")) {
            return "PEDIDOS_PROVEEDORES";
        }
        return "OPERACIONES_LOGISTICAS_GENERALES";
    }

    private int calcularPuntaje(boolean datosValidos, boolean rutValido, boolean enZonaFoco,
                                String categoria, String problema) {
        int puntaje = 0;
        if (datosValidos) {
            puntaje += 40;
        }
        if (rutValido) {
            puntaje += 15;
        }
        if (enZonaFoco) {
            puntaje += 20;
        }
        if (!"OPERACIONES_LOGISTICAS_GENERALES".equals(categoria) && !"POR_DEFINIR".equals(categoria)) {
            puntaje += 15;
        }
        if (tieneTexto(problema) && problema.trim().length() >= 50) {
            puntaje += 10;
        }
        return Math.min(puntaje, 100);
    }

    private String construirRecomendacion(boolean datosValidos, boolean rutValido, boolean enZonaFoco,
                                          String categoria, String nivelPrioridad) {
        if (!datosValidos) {
            return "Antecedentes incompletos (verifique empresa, contacto o detalle del problema). Se sugiere mantener Pendiente o completar ficha antes de proponer piloto.";
        }
        String notaZona = enZonaFoco
                ? "Pyme ubicada en zona inicial prioritaria (Talca/Maule)"
                : "Pyme fuera del radio inicial de Talca (evaluar factibilidad de seguimiento remoto)";
        String notaRut = rutValido ? "RUT validado" : "RUT pendiente de verificar formato";
        return String.format("%s (%s). Dolor clasificado en %s con prioridad %s. Candidato apto para evaluar propuesta de colaboracion y prueba piloto.",
                notaZona, notaRut, categoria, nivelPrioridad);
    }

    private boolean contieneAlguna(String texto, String... palabras) {
        for (String palabra : palabras) {
            if (texto.contains(palabra)) {
                return true;
            }
        }
        return false;
    }

    private boolean tieneTexto(String valor) {
        return valor != null && !valor.trim().isEmpty();
    }

    private String valorOSinDato(String valor) {
        return tieneTexto(valor) ? valor.trim() : "NO_INFORMADO";
    }

    private String normalizar(String texto) {
        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return sinAcentos.toLowerCase(Locale.ROOT).trim();
    }
}
