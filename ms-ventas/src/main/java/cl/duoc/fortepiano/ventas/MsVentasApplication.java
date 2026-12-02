package cl.duoc.fortepiano.ventas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.web.client.RestClient;

@SpringBootApplication(scanBasePackages = "cl.duoc.fortepiano")
@EntityScan(basePackages = "cl.duoc.fortepiano.entity")
@EnableJpaRepositories(basePackages = "cl.duoc.fortepiano.repository")
public class MsVentasApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsVentasApplication.class, args);
    }

    /** Builder por defecto (no balanceado) para Eureka Client y otros usos internos de Spring Boot. */
    @Bean
    @Primary
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    /** Builder balanceado via Eureka exclusivo para llamadas entre microservicios (ej. ms-catalogo). */
    @Bean("loadBalancedRestClientBuilder")
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }
}
