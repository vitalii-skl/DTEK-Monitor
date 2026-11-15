package dev.vitalii.dtekscraper;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@ConfigurationPropertiesScan
@SpringBootApplication
public class DtekScraperApplication {

    static void main(String[] args) {
        SpringApplication.run(DtekScraperApplication.class, args);
    }

}
