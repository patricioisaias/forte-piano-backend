package cl.duoc.fortepiano.client;

import cl.duoc.fortepiano.dto.ProductoResumenDto;
import cl.duoc.fortepiano.dto.StockAjusteRequest;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Cliente HTTP balanceado via Eureka para comunicarse con ms-catalogo.
 * Propaga el token JWT de la solicitud entrante en las mutaciones de inventario.
 */
@Component
public class CatalogoClient {

    private final RestClient restClient;

    public CatalogoClient(
            @Qualifier("loadBalancedRestClientBuilder") RestClient.Builder loadBalancedRestClientBuilder,
            @Value("${services.catalogo.base-url:http://ms-catalogo}") String catalogoBaseUrl) {
        this.restClient = loadBalancedRestClientBuilder.baseUrl(catalogoBaseUrl).build();
    }

    public List<ProductoResumenDto> listarProductos() {
        try {
            List<ProductoResumenDto> lista = restClient.get()
                    .uri("/api/v1/productos")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            return lista != null ? lista : Collections.emptyList();
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No fue posible consultar el catalogo en ms-catalogo");
        }
    }

    public ProductoResumenDto obtenerProducto(String codigo) {
        try {
            ProductoResumenDto producto = restClient.get()
                    .uri("/api/v1/productos/{codigo}", codigo)
                    .retrieve()
                    .body(ProductoResumenDto.class);
            if (producto == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado: " + codigo);
            }
            return producto;
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado: " + codigo);
        } catch (HttpClientErrorException e) {
            throw new ResponseStatusException(e.getStatusCode(), e.getResponseBodyAsString());
        }
    }

    public void descontarStock(Map<String, Integer> cantidades) {
        ejecutarAjusteStock("/api/v1/productos/stock/descontar", cantidades);
    }

    public void reponerStock(Map<String, Integer> cantidades) {
        ejecutarAjusteStock("/api/v1/productos/stock/reponer", cantidades);
    }

    private void ejecutarAjusteStock(String uri, Map<String, Integer> cantidades) {
        try {
            RestClient.RequestBodySpec requestSpec = restClient.post()
                    .uri(uri)
                    .contentType(MediaType.APPLICATION_JSON);

            String authHeader = obtenerAuthorizationActual();
            if (authHeader != null && !authHeader.isBlank()) {
                requestSpec.header(HttpHeaders.AUTHORIZATION, authHeader);
            }

            requestSpec.body(new StockAjusteRequest(cantidades))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.Conflict e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    extraerMensaje(e, "Stock insuficiente para completar la transaccion"));
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    extraerMensaje(e, "Producto no encontrado en catalogo"));
        } catch (HttpClientErrorException e) {
            throw new ResponseStatusException(e.getStatusCode(),
                    extraerMensaje(e, "Error al actualizar stock en ms-catalogo"));
        }
    }

    private String obtenerAuthorizationActual() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            HttpServletRequest request = attrs.getRequest();
            return request.getHeader(HttpHeaders.AUTHORIZATION);
        }
        return null;
    }

    private String extraerMensaje(HttpClientErrorException e, String fallback) {
        String body = e.getResponseBodyAsString();
        return (body != null && !body.isBlank()) ? body : fallback;
    }
}
