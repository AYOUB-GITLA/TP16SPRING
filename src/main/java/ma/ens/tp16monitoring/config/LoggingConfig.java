package ma.ens.tp16monitoring.config;

import org.springframework.context.annotation.Configuration;

/**
 * Configuration du logging.
 * Les paramètres de journalisation sont définis dans application.properties :
 *
 *   logging.level.root=INFO
 *   logging.level.ma.ens.tp16monitoring=DEBUG
 *   logging.file.name=logs/application.log
 *   logging.pattern.console=%d{HH:mm:ss} [%t] %-5level %logger{36} - %msg%n
 *
 * Cette classe peut être étendue pour ajouter une configuration
 * programmatique avancée (ex. Logback, appenders personnalisés).
 */
@Configuration
public class LoggingConfig {
    // Configuration déclarative dans application.properties
}
