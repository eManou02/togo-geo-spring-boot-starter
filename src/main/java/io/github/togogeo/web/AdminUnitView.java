package io.github.togogeo.web;

import io.github.togogeo.AdminUnit;

/**
 * Vue « plate » d'une unité administrative, sûre à sérialiser en JSON
 * (pas de référence parent/enfants, donc aucune récursion).
 */
public record AdminUnitView(
        String level,
        String nom,
        String slug,
        Double latitude,
        Double longitude,
        String path) {

    public static AdminUnitView of(AdminUnit unit) {
        return new AdminUnitView(
                unit.level().name(),
                unit.nom(),
                unit.slug(),
                unit.latitude(),
                unit.longitude(),
                unit.path());
    }
}
