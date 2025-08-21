package com.pahanaedu.billing.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Application configuration class for web MVC settings
 */
@Configuration
public class ApplicationConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // Add view controllers for static pages
        registry.addViewController("/").setViewName("redirect:/login");
        registry.addViewController("/home").setViewName("home");
    }
}