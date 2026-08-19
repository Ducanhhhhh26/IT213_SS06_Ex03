package springboot.ex03.config;

import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for banking tools.
 * Individual tools are registered as standalone @Component beans.
 */
@Configuration
public class BankingToolsConfig {
    // Left intentionally empty. Standalone tool components are autowired.
}
