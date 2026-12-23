package com.tripsync.config;

import com.tripsync.user.repository.UserRepository;
import com.tripsync.user.service.AdminBootstrapService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Slf4j
@Configuration
public class AdminBootstrapConfiguration {

    @Bean
    @ConditionalOnProperty(prefix = "app.admin-bootstrap",name = "enabled",havingValue = "true")
    CommandLineRunner createInitialAdmin(
            AdminBootstrapService adminBootstrapService,
            @Value("${app.admin-bootstrap.email:}")String email,
            @Value("${app.admin-bootstrap.password}") String password,
            @Value("${app.admin-bootstrap.full-name:TripSync Admin}") String fullName
            ){
        return args -> adminBootstrapService.createInitialAdmin(email,password,fullName);

    }

}
