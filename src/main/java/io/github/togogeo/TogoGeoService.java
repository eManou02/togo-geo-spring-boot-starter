package io.github.togogeo;

import java.io.IOException;
import java.io.InputStream;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Point d'accès unique à la hiérarchie administrative du Togo, chargée en
 * mémoire depuis le dataset embarqué — sans base de données.
 *
 * <pre>{@code
 * @Autowired TogoGeoService geo;
 * geo.regions();                       // les 5 régions
 * geo.children(region);                // ses préfectures
 * geo.search("kara");                  // recherche tous niveaux
 * geo.nearest(6.13, 1.22);             // unité géolocalisée la plus proche
 * }</pre>
 */
public class TogoGeoService {

    private final List<AdminUnit> roots;
    private final Map<AdminLevel, List<AdminUnit>> byLevel = new EnumMap<>(AdminLevel.class);
    private final List<AdminUnit> all = new ArrayList<>();
    private final List<AdminUnit> geolocated = new ArrayList<>();
    private final String datasetVersion;

    public TogoGeoService(InputStream datasetJson) throws IOException {
        RawDataset raw = new ObjectMapper().readValue(datasetJson, RawDataset.class);
        this.datasetVersion = raw.version();
        this.roots = new ArrayList<>();
        for (AdminLevel level : AdminLevel.values()) {
            byLevel.put(level, new ArrayList<>());
        }
        List<RawNode> regions = raw.regions() != null ? raw.regions() : List.of();
        for (RawNode node : regions) {
            roots.add(build(node, AdminLevel.REGION, null, ""));
        }
    }

    private AdminUnit build(RawNode node, AdminLevel level, AdminUnit parent, String parentPath) {
        String path = parentPath.isEmpty() ? node.nom() : parentPath + " › " + node.nom();
        AdminUnit unit = new AdminUnit(level, node.nom(), node.slug(),
                node.latitude(), node.longitude(), path, parent);

        all.add(unit);
        byLevel.get(level).add(unit);
        if (unit.hasCoordinates()) {
            geolocated.add(unit);
        }

        List<AdminUnit> children = new ArrayList<>();
        AdminLevel childLevel = childLevelOf(level);
        if (childLevel != null) {
            for (RawNode childNode : childrenNodes(node, childLevel)) {
                children.add(build(childNode, childLevel, unit, path));
            }
        }
        unit.setChildren(children);
        return unit;
    }

    private static AdminLevel childLevelOf(AdminLevel level) {
        return switch (level) {
            case REGION -> AdminLevel.PREFECTURE;
            case PREFECTURE -> AdminLevel.COMMUNE;
            case COMMUNE -> AdminLevel.CANTON;
            case CANTON -> AdminLevel.LOCALITE;
            case LOCALITE -> null;
        };
    }

    private static List<RawNode> childrenNodes(RawNode node, AdminLevel childLevel) {
        List<RawNode> list = switch (childLevel) {
            case PREFECTURE -> node.prefectures();
            case COMMUNE -> node.communes();
            case CANTON -> node.cantons();
            case LOCALITE -> node.localites();
            case REGION -> null;
        };
        return list != null ? list : List.of();
    }

    // --------------------------------------------------------------------- //
    // API publique
    // --------------------------------------------------------------------- //

    /** Version du dataset embarqué. */
    public String datasetVersion() {
        return datasetVersion;
    }

    /** Les régions (niveau racine). */
    public List<AdminUnit> regions() {
        return List.copyOf(roots);
    }

    /** Toutes les unités d'un niveau donné. */
    public List<AdminUnit> all(AdminLevel level) {
        return List.copyOf(byLevel.get(level));
    }

    /** Enfants directs d'une unité. */
    public List<AdminUnit> children(AdminUnit unit) {
        return unit.children();
    }

    /** Nombre d'unités d'un niveau. */
    public int count(AdminLevel level) {
        return byLevel.get(level).size();
    }

    /** Recherche par nom (sous-chaîne, insensible à la casse et aux accents), tous niveaux. */
    public List<AdminUnit> search(String query) {
        return search(query, null);
    }

    /** Recherche par nom, éventuellement restreinte à un niveau. */
    public List<AdminUnit> search(String query, AdminLevel level) {
        String needle = normalize(query);
        List<AdminUnit> source = level != null ? byLevel.get(level) : all;
        List<AdminUnit> results = new ArrayList<>();
        for (AdminUnit u : source) {
            if (normalize(u.nom()).contains(needle)) {
                results.add(u);
            }
        }
        results.sort(Comparator
                .comparingInt((AdminUnit u) -> u.level().ordinal())
                .thenComparing(AdminUnit::nom, String.CASE_INSENSITIVE_ORDER));
        return results;
    }

    /** Unité géolocalisée la plus proche d'un point. */
    public Optional<AdminUnit> nearest(double lat, double lng) {
        return geolocated.stream()
                .min(Comparator.comparingDouble(u -> haversineKm(lat, lng, u.latitude(), u.longitude())));
    }

    /** Unités géolocalisées dans un rayon (km) autour d'un point, triées par distance. */
    public List<AdminUnit> within(double lat, double lng, double radiusKm) {
        List<AdminUnit> results = new ArrayList<>();
        for (AdminUnit u : geolocated) {
            if (haversineKm(lat, lng, u.latitude(), u.longitude()) <= radiusKm) {
                results.add(u);
            }
        }
        results.sort(Comparator.comparingDouble(u -> haversineKm(lat, lng, u.latitude(), u.longitude())));
        return results;
    }

    // --------------------------------------------------------------------- //
    // Utilitaires
    // --------------------------------------------------------------------- //

    static String normalize(String s) {
        if (s == null) {
            return "";
        }
        String stripped = Normalizer.normalize(s, Normalizer.Form.NFKD)
                .replaceAll("\\p{M}+", "");
        return stripped.toLowerCase(Locale.ROOT).trim();
    }

    static double haversineKm(double lat1, double lng1, double lat2, double lng2) {
        double r = 6371.0;
        double p1 = Math.toRadians(lat1);
        double p2 = Math.toRadians(lat2);
        double dp = Math.toRadians(lat2 - lat1);
        double dl = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dp / 2) * Math.sin(dp / 2)
                + Math.cos(p1) * Math.cos(p2) * Math.sin(dl / 2) * Math.sin(dl / 2);
        return 2 * r * Math.asin(Math.min(1.0, Math.sqrt(a)));
    }

    // --------------------------------------------------------------------- //
    // Modèle de désérialisation du dataset
    // --------------------------------------------------------------------- //
    @JsonIgnoreProperties(ignoreUnknown = true)
    record RawDataset(String version, List<RawNode> regions) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record RawNode(
            String nom,
            String slug,
            Double latitude,
            Double longitude,
            String type,
            List<RawNode> prefectures,
            List<RawNode> communes,
            List<RawNode> cantons,
            List<RawNode> localites) {
    }
}
