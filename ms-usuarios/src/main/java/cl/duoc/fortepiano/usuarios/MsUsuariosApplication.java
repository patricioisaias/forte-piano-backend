package cl.duoc.fortepiano.usuarios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "cl.duoc.fortepiano")
@EntityScan(basePackages = "cl.duoc.fortepiano.entity")
@EnableJpaRepositories(basePackages = "cl.duoc.fortepiano.repository")
public class MsUsuariosApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsUsuariosApplication.class, args);
    }
}
