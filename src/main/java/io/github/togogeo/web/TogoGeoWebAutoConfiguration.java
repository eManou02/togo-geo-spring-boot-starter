package io.github.togogeo.web;

import io.github.togogeo.TogoGeoAutoConfiguration;
import io.github.togogeo.TogoGeoService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication.Type;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expose automatiquement {@link TogoGeoController} (API REST {@code /api/togo/**})
 * dès lors que :
 * <ul>
 *   <li>l'application est une appli web servlet,</li>
 *   <li>Spring Web est sur le classpath,</li>
 *   <li>{@code togo.geo.web.enabled} n'est pas désactivé (vrai par défaut),</li>
 *   <li>le bean {@link TogoGeoService} existe.</li>
 * </ul>
 * Aucun code n'est nécessaire côté application.
 */
@AutoConfiguration(after = TogoGeoAutoConfiguration.class)
@ConditionalOnWebApplication(type = Type.SERVLET)
@ConditionalOnClass(RestController.class)
@ConditionalOnProperty(prefix = "togo.geo.web", name = "enabled", havingValue = "true", matchIfMissing = true)
public class TogoGeoWebAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnBean(TogoGeoService.class)
    public TogoGeoController togoGeoController(TogoGeoService geo) {
        return new TogoGeoController(geo);
    }
}
