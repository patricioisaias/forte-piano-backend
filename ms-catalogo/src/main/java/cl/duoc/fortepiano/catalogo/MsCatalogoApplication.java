package cl.duoc.fortepiano.catalogo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "cl.duoc.fortepiano")
@EntityScan(basePackages = "cl.duoc.fortepiano.entity")
@EnableJpaRepositories(basePackages = "cl.duoc.fortepiano.repository")
public class MsCatalogoApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsCatalogoApplication.class, args);
    }
}
