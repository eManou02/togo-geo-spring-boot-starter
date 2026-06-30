package io.github.togogeo;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Vérifie le chargement en mémoire du dataset embarqué, sans aucun contexte Spring ni BD. */
class TogoGeoServiceTest {

    private static TogoGeoService geo;

    @BeforeAll
    static void load() throws Exception {
        try (InputStream in = TogoGeoServiceTest.class.getResourceAsStream("/data/togo-admin.json")) {
            geo = new TogoGeoService(in);
        }
    }

    @Test
    void loadsFullOfficialHierarchy() {
        assertThat(geo.count(AdminLevel.REGION)).isEqualTo(5);
        assertThat(geo.count(AdminLevel.PREFECTURE)).isEqualTo(39);
        assertThat(geo.count(AdminLevel.COMMUNE)).isEqualTo(117);
        assertThat(geo.count(AdminLevel.CANTON)).isEqualTo(393);
        assertThat(geo.regions()).hasSize(5);
    }

    @Test
    void navigatesDownTheHierarchy() {
        AdminUnit maritime = geo.regions().stream()
                .filter(r -> r.nom().equals("Maritime")).findFirst().orElseThrow();
        assertThat(geo.children(maritime)).isNotEmpty();
        AdminUnit prefecture = geo.children(maritime).get(0);
        assertThat(prefecture.level()).isEqualTo(AdminLevel.PREFECTURE);
        assertThat(prefecture.parent()).contains(maritime);
        assertThat(prefecture.path()).startsWith("Maritime › ");
    }

    @Test
    void searchIsAccentInsensitiveAndTyped() {
        // "agoe" doit retrouver "Agoè-Nyivé" (accents ignorés)
        assertThat(geo.search("agoe")).isNotEmpty();
        assertThat(geo.search("kara", AdminLevel.PREFECTURE))
                .allMatch(u -> u.level() == AdminLevel.PREFECTURE);
    }

    @Test
    void nearestReturnsAGeolocatedUnit() {
        // proche de Lomé (Maritime)
        AdminUnit nearest = geo.nearest(6.13, 1.22).orElseThrow();
        assertThat(nearest.hasCoordinates()).isTrue();
        assertThat(nearest.path()).contains("Maritime");
    }
}
