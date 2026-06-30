package io.github.togogeo;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Propriétés de configuration du starter (préfixe {@code togo.geo}). */
@ConfigurationProperties(prefix = "togo.geo")
public class TogoGeoProperties {

    /** Active le chargement des données du Togo. */
    private boolean enabled = true;

    /** Emplacement du dataset (ressource Spring). Par défaut, le dataset embarqué. */
    private String datasetLocation = "classpath:data/togo-admin.json";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getDatasetLocation() {
        return datasetLocation;
    }

    public void setDatasetLocation(String datasetLocation) {
        this.datasetLocation = datasetLocation;
    }
}
