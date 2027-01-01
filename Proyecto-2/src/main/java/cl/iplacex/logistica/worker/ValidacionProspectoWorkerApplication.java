package cl.iplacex.logistica.worker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ValidacionProspectoWorkerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ValidacionProspectoWorkerApplication.class, args);
    }
}
