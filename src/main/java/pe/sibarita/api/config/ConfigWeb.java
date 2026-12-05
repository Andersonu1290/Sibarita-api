package pe.sibarita.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Permite que el front (navegador) llame a la API. Los orígenes se configuran por propiedad. */
@Configuration
public class ConfigWeb implements WebMvcConfigurer {

    /** En desarrollo: http://localhost:4200. En producción: CORS_ORIGINS (separados por coma). */
    @Value("${sibarita.cors-origins:http://localhost:4200}")
    private String[] origenes;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(origenes)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}
