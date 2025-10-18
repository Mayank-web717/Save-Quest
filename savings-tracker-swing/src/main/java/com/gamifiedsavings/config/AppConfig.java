package com.gamifiedsavings.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@ComponentScan(basePackages = "com.gamifiedsavings")
@Import(DatabaseConfig.class)
public class AppConfig {
}