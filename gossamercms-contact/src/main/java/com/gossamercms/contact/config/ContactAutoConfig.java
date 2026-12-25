package com.gossamercms.contact.config;

import com.gossamercms.mvc.autoconfig.*;
import com.gossamercms.security.csrf.CsrfProtectionRule;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@EnableModuleModels(basePackage = "com.gossamercms.contact.models")
@EnableModuleConverters(basePackage = "com.gossamercms.contact.converters")
@EnableModuleDbServices(basePackage = "com.gossamercms.contact.data")
@EnableModuleHandlers(basePackage = "com.gossamercms.contact.handlers")
@EnableModuleServices(basePackage = "com.gossamercms.contact.services")
@EnableModuleProviders(basePackage = "com.gossamercms.contact.providers")
@EnableModuleEventListeners(basePackage = "com.gossamercms.contact.listeners")
public class ContactAutoConfig {

    @Bean
    public CsrfProtectionRule contactSubmissionCsrfProtectionRule(
            @Value("${security.csrf.engagement:false}") boolean enabled) {
        return (method, servletPath) -> enabled
                && "POST".equals(method)
                && servletPath.matches("/contact-submissions/[^/]+/?");
    }

    @PostConstruct
    public void init() {
        System.out.println("************************************************************");
        System.out.println(">>> ContactAutoConfig LOADED");
        System.out.println("************************************************************");
    }

}
