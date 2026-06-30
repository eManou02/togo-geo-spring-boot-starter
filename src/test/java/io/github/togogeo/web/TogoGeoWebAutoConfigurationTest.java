package io.github.togogeo.web;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.togogeo.TogoGeoAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

/** Vérifie que l'API REST est exposée automatiquement dans une appli web, et désactivable. */
class TogoGeoWebAutoConfigurationTest {

    private final WebApplicationContextRunner runner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    TogoGeoAutoConfiguration.class,
                    TogoGeoWebAutoConfiguration.class));

    @Test
    void controllerRegisteredByDefault() {
        runner.run(ctx -> assertThat(ctx).hasSingleBean(TogoGeoController.class));
    }

    @Test
    void controllerDisabledByProperty() {
        runner.withPropertyValues("togo.geo.web.enabled=false")
                .run(ctx -> assertThat(ctx).doesNotHaveBean(TogoGeoController.class));
    }
}
