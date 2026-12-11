package com.eei6369.studentmanagement.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class ApiInfoConfig {

    @Bean
    InfoContributor applicationInfo(@Value("${spring.application.name}") String applicationName) {
        return (Info.Builder builder) -> builder.withDetails(Map.of("application", applicationName));
    }
}
