package io.github.togogeo;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Propriétés de configuration du starter (préfixe {@code togo.geo}). */
@ConfigurationProperties(prefix = "togo.geo")
public class TogoGeoProperties {

    /** Active le chargement des données du Togo. */
    private boolean enabled = true;

    /** Emplacement du dataset (ressource Spring). Par défaut, le dataset embarqué. */
    private String datasetLocation = "classpath:data/togo-admin.json";

    /** Exposition automatique d'endpoints REST (dans une appli web). */
    private final Web web = new Web();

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

    public Web getWeb() {
        return web;
    }

    /** Options de l'API REST prête à l'emploi (préfixe {@code togo.geo.web}). */
    public static class Web {

        /**
         * Expose automatiquement des endpoints REST sous {@code /api/togo/**}
         * lorsque l'application est une appli web. {@code true} par défaut :
         * il suffit d'ajouter la dépendance pour obtenir une API fonctionnelle.
         */
        private boolean enabled = true;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }
}
