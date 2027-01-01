package cl.iplacex.logistica.worker.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Configuration
public class ClientesRestConfig {

    @Bean(name = "flowableRestClient")
    public RestClient flowableRestClient(
            RestClient.Builder builder,
            @Value("${logistica.flowable.external-job-api-url}") String flowableUrl,
            @Value("${logistica.flowable.auth-mode:basic}") String authMode,
            @Value("${logistica.flowable.username:}") String username,
            @Value("${logistica.flowable.password:}") String password,
            @Value("${logistica.flowable.bearer-token:}") String bearerToken) {

        RestClient.Builder clientBuilder = builder.baseUrl(recortarBarraFinal(flowableUrl));

        if ("bearer".equalsIgnoreCase(authMode) && bearerToken != null && !bearerToken.isBlank()) {
            clientBuilder.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken.trim());
        } else if (username != null && !username.isBlank()) {
            String credenciales = username + ":" + (password != null ? password : "");
            String codificado = Base64.getEncoder().encodeToString(credenciales.getBytes(StandardCharsets.UTF_8));
            clientBuilder.defaultHeader(HttpHeaders.AUTHORIZATION, "Basic " + codificado);
        }

        return clientBuilder.build();
    }

    @Bean(name = "prospeccionRestClient")
    public RestClient prospeccionRestClient(
            RestClient.Builder builder,
            @Value("${logistica.servicio-prospeccion.base-url}") String prospeccionBaseUrl) {
        return builder.baseUrl(recortarBarraFinal(prospeccionBaseUrl)).build();
    }

    private String recortarBarraFinal(String url) {
        if (url != null && url.endsWith("/")) {
            return url.substring(0, url.length() - 1);
        }
        return url;
    }
}
