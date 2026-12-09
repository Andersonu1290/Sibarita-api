package pe.sibarita.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SibaritaApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(SibaritaApiApplication.class, args);
    }
}
