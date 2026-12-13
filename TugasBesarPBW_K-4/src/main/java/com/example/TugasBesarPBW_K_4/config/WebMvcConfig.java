package com.example.TugasBesarPBW_K_4.config;

import java.nio.file.Paths;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String uploadsRoot = Paths.get("uploads").toAbsolutePath().toUri().toString();
        String recipeDir = Paths.get("uploads/recipe").toAbsolutePath().toUri().toString();
        String recipesDir = Paths.get("uploads/recipes").toAbsolutePath().toUri().toString();

        registry.addResourceHandler("/uploads/recipes/**")
                .addResourceLocations(recipesDir, recipeDir);

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadsRoot);
    }
}