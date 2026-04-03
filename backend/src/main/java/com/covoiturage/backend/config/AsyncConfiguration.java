package com.covoiturage.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Active l'exécution asynchrone dans l'application.
 */
@Configuration
@EnableAsync
public class AsyncConfiguration {
}