package org.fr.pinyin.config;

import java.util.List;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

/** Stops the startup when a required variable is missing, since there are no default values. */
public class RequiredVariables implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final List<String> NAMES = List.of("PINYIN_DATABASE", "SERVER_PORT");

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        verify(context.getEnvironment());
    }

    void verify(Environment environment) {
        List<String> missing = NAMES.stream()
                .filter(name -> !StringUtils.hasText(environment.getProperty(name)))
                .toList();

        if (!missing.isEmpty()) {
            throw new IllegalStateException(
                    "Variáveis de ambiente não definidas (veja o .env.example): " + String.join(", ", missing));
        }
    }
}
