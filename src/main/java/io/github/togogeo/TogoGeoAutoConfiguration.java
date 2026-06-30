package io.github.togogeo;

import java.io.IOException;
import java.io.InputStream;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

/**
 * Auto-configuration : expose un bean {@link TogoGeoService} dès que le starter
 * est sur le classpath. Désactivable via {@code togo.geo.enabled=false}.
 */
@AutoConfiguration
@EnableConfigurationProperties(TogoGeoProperties.class)
@ConditionalOnProperty(prefix = "togo.geo", name = "enabled", havingValue = "true", matchIfMissing = true)
public class TogoGeoAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public TogoGeoService togoGeoService(TogoGeoProperties properties, ResourceLoader resourceLoader)
            throws IOException {
        Resource resource = resourceLoader.getResource(properties.getDatasetLocation());
        if (!resource.exists()) {
            throw new IllegalStateException(
                    "Dataset Togo introuvable : " + properties.getDatasetLocation());
        }
        try (InputStream in = resource.getInputStream()) {
            return new TogoGeoService(in);
        }
    }
}
