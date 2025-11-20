package com.gym.gymapp.config;

import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class ActuatorConfig {

    @Bean
    public InfoContributor appInfoContributor() {
        return (Info.Builder builder) -> builder.withDetail("app",
                Map.of(
                        "name", "GymApp",
                        "version", "4.0",
                        "description", "Gym Application with Security & JWT"
                )
        );
    }
}
