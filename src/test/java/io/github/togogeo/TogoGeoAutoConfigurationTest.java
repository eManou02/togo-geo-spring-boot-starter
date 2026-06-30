package io.github.togogeo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

/** Vérifie que le starter expose automatiquement le bean, et qu'il est désactivable. */
class TogoGeoAutoConfigurationTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(TogoGeoAutoConfiguration.class));

    @Test
    void registersServiceByDefault() {
        runner.run(ctx -> {
            assertThat(ctx).hasSingleBean(TogoGeoService.class);
            assertThat(ctx.getBean(TogoGeoService.class).count(AdminLevel.REGION)).isEqualTo(5);
        });
    }

    @Test
    void disabledWhenPropertyFalse() {
        runner.withPropertyValues("togo.geo.enabled=false")
                .run(ctx -> assertThat(ctx).doesNotHaveBean(TogoGeoService.class));
    }
}
