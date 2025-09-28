package com.banckendIonic.ionicBack.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class StaticConfig implements WebMvcConfigurer {

    @Value("${app.uploads.dir}")
    private String dir;

    private Path basePath;

    @PostConstruct
    void init() throws IOException {
        basePath = Paths.get(dir).toAbsolutePath().normalize();
        Files.createDirectories(basePath); // crea la carpeta si no existe
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry){
        // toUri() -> "file:///C:/ruta/..." en Windows. Añadimos "/" final para que sea carpeta.
        String location = basePath.toUri().toString();
        if (!location.endsWith("/")) location += "/";

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(location)
                .setCachePeriod(0); // dev: sin cache (puedes quitarlo en prod)
    }

}
