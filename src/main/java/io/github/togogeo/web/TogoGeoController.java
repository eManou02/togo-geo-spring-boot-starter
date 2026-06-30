package io.github.togogeo.web;

import java.util.List;

import io.github.togogeo.AdminLevel;
import io.github.togogeo.AdminUnit;
import io.github.togogeo.TogoGeoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST prête à l'emploi sur la hiérarchie administrative du Togo.
 * Exposée automatiquement par le starter (voir {@link TogoGeoWebAutoConfiguration}) :
 * aucun code n'est requis côté application.
 *
 * <p>Endpoints sous {@code /api/togo} :</p>
 * <ul>
 *   <li>{@code GET /api/togo/regions}</li>
 *   <li>{@code GET /api/togo/prefectures}</li>
 *   <li>{@code GET /api/togo/communes}</li>
 *   <li>{@code GET /api/togo/cantons}</li>
 *   <li>{@code GET /api/togo/search?q=...}</li>
 *   <li>{@code GET /api/togo/nearby?lat=...&lng=...&radiusKm=...}</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/togo")
public class TogoGeoController {

    private final TogoGeoService geo;

    public TogoGeoController(TogoGeoService geo) {
        this.geo = geo;
    }

    @GetMapping("/regions")
    public List<AdminUnitView> regions() {
        return views(geo.regions());
    }

    @GetMapping("/prefectures")
    public List<AdminUnitView> prefectures() {
        return views(geo.all(AdminLevel.PREFECTURE));
    }

    @GetMapping("/communes")
    public List<AdminUnitView> communes() {
        return views(geo.all(AdminLevel.COMMUNE));
    }

    @GetMapping("/cantons")
    public List<AdminUnitView> cantons() {
        return views(geo.all(AdminLevel.CANTON));
    }

    @GetMapping("/search")
    public List<AdminUnitView> search(@RequestParam("q") String q) {
        return views(geo.search(q));
    }

    @GetMapping("/nearby")
    public List<AdminUnitView> nearby(
            @RequestParam("lat") double lat,
            @RequestParam("lng") double lng,
            @RequestParam(value = "radiusKm", defaultValue = "10") double radiusKm) {
        return views(geo.within(lat, lng, radiusKm));
    }

    private List<AdminUnitView> views(List<AdminUnit> units) {
        return units.stream().map(AdminUnitView::of).toList();
    }
}
