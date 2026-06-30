package io.github.togogeo;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Unité administrative immuable (région, préfecture, commune, canton, localité).
 * Chaque unité connaît son parent, ses enfants, son fil d'Ariane ({@link #path()})
 * et, lorsqu'elles sont connues, ses coordonnées géographiques.
 */
public final class AdminUnit {

    private final AdminLevel level;
    private final String nom;
    private final String slug;
    private final Double latitude;
    private final Double longitude;
    private final String path;
    private final AdminUnit parent;
    private List<AdminUnit> children = Collections.emptyList();

    AdminUnit(AdminLevel level, String nom, String slug,
              Double latitude, Double longitude, String path, AdminUnit parent) {
        this.level = level;
        this.nom = nom;
        this.slug = slug;
        this.latitude = latitude;
        this.longitude = longitude;
        this.path = path;
        this.parent = parent;
    }

    /** Fige la liste des enfants (appelé une seule fois à la construction de l'arbre). */
    void setChildren(List<AdminUnit> children) {
        this.children = Collections.unmodifiableList(children);
    }

    public AdminLevel level() {
        return level;
    }

    public String nom() {
        return nom;
    }

    public String slug() {
        return slug;
    }

    /** Latitude du point central, ou {@code null} si inconnue. */
    public Double latitude() {
        return latitude;
    }

    /** Longitude du point central, ou {@code null} si inconnue. */
    public Double longitude() {
        return longitude;
    }

    public boolean hasCoordinates() {
        return latitude != null && longitude != null;
    }

    /** Fil d'Ariane, ex. « Maritime › Golfe › Lomé › Bè ». */
    public String path() {
        return path;
    }

    /** Parent direct, vide pour une région. */
    public Optional<AdminUnit> parent() {
        return Optional.ofNullable(parent);
    }

    /** Enfants directs (liste non modifiable, éventuellement vide). */
    public List<AdminUnit> children() {
        return children;
    }

    @Override
    public String toString() {
        return level + "(" + path + ")";
    }
}
