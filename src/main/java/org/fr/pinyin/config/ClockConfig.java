package org.fr.pinyin.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {

    @Bean
    Clock clock() {
        // The zone tells which day is today for the person using the application
        return Clock.systemDefaultZone();
    }
}
