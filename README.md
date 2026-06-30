# Togo Geo — Spring Boot Starter

[![Maven Central](https://img.shields.io/maven-central/v/io.github.emanou02/togo-geo-spring-boot-starter)](https://central.sonatype.com/artifact/io.github.emanou02/togo-geo-spring-boot-starter)
[![Javadoc](https://javadoc.io/badge2/io.github.emanou02/togo-geo-spring-boot-starter/javadoc.svg)](https://javadoc.io/doc/io.github.emanou02/togo-geo-spring-boot-starter)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-17%2B-orange.svg)](#requirements)

The official administrative hierarchy of **Togo** — regions, prefectures,
communes and cantons — bundled and loaded **in memory**. Add the dependency,
inject `TogoGeoService`, and you're done: **no database, no network calls, no
configuration**.

```java
@Autowired
TogoGeoService geo;

geo.regions();              // the 5 regions
geo.search("kara");         // search across every level (accent-insensitive)
geo.nearest(6.13, 1.22);    // nearest geolocated unit to a point
```

## Contents

| Level      | Count | Coordinates        |
|------------|-------|--------------------|
| Region     | 5     | ✅                 |
| Prefecture | 39    | ✅ (34 of 39)      |
| Commune    | 117   | ❌ (coming later)  |
| Canton     | 393   | ❌ (coming later)  |
| Localité   | —     | ⏳ (coming later)  |

Coordinates are the geographic center (centroid) of each unit. Communes and
cantons currently ship with their name and parent only.

## Requirements

- **Java 17+**
- **Spring Boot 3.2+** (the bean is registered through Spring Boot
  auto-configuration; no manual setup needed)

## Installation

### Maven

```xml
<dependency>
  <groupId>io.github.emanou02</groupId>
  <artifactId>togo-geo-spring-boot-starter</artifactId>
  <version>0.2.0</version>
</dependency>
```

### Gradle

```groovy
implementation 'io.github.emanou02:togo-geo-spring-boot-starter:0.2.0'
```

<details>
<summary>Alternative: JitPack (no Maven Central wait)</summary>

```xml
<repositories>
  <repository>
    <id>jitpack.io</id>
    <url>https://jitpack.io</url>
  </repository>
</repositories>

<dependency>
  <groupId>com.github.eManou02</groupId>
  <artifactId>togo-geo-spring-boot-starter</artifactId>
  <version>v0.2.0</version>
</dependency>
```
</details>

## Instant REST API (zero code)

In a Spring **web** application, adding the dependency is enough to get a
working REST API — **you don't write a single controller**. Start your app and
call:

| Endpoint | Description |
|----------|-------------|
| `GET /api/togo/regions` | All regions |
| `GET /api/togo/prefectures` | All prefectures |
| `GET /api/togo/communes` | All communes |
| `GET /api/togo/cantons` | All cantons |
| `GET /api/togo/search?q=kara` | Search across every level |
| `GET /api/togo/nearby?lat=6.13&lng=1.22&radiusKm=10` | Units within a radius |

Each item is returned as flat JSON, e.g.:

```json
{ "level": "REGION", "nom": "Maritime", "slug": "maritime",
  "latitude": 6.501957, "longitude": 1.280051, "path": "Maritime" }
```

Don't want the auto-exposed endpoints? Turn them off:

```properties
togo.geo.web.enabled=false
```

Prefer your own routes/shapes? Inject `TogoGeoService` and build them yourself
(see below).

## Quick start

The starter auto-configures a single bean, `TogoGeoService`. Inject it anywhere:

```java
import io.github.togogeo.*;

@Service
public class MyService {

    private final TogoGeoService geo;

    public MyService(TogoGeoService geo) {   // injected automatically
        this.geo = geo;
    }

    public void demo() {
        for (AdminUnit region : geo.regions()) {
            System.out.println(region.nom() + " — " + region.children().size() + " prefectures");
        }
    }
}
```

## API reference

### `TogoGeoService`

| Method | Returns | Description |
|--------|---------|-------------|
| `regions()` | `List<AdminUnit>` | The 5 regions (top level). |
| `all(AdminLevel level)` | `List<AdminUnit>` | Every unit of a given level (e.g. all 393 cantons). |
| `children(AdminUnit unit)` | `List<AdminUnit>` | Direct children of a unit. |
| `count(AdminLevel level)` | `int` | Number of units of a level. |
| `search(String query)` | `List<AdminUnit>` | Name search across all levels (case- and accent-insensitive), ranked by level then name. |
| `search(String query, AdminLevel level)` | `List<AdminUnit>` | Same, restricted to one level. |
| `nearest(double lat, double lng)` | `Optional<AdminUnit>` | Closest geolocated unit to a point (Haversine). |
| `within(double lat, double lng, double radiusKm)` | `List<AdminUnit>` | Geolocated units inside a radius (km), sorted by distance. |
| `datasetVersion()` | `String` | Version of the embedded dataset. |

> Note: `nearest` and `within` only consider units that have coordinates
> (today: regions and most prefectures).

### `AdminUnit`

An immutable node of the hierarchy.

| Accessor | Type | Description |
|----------|------|-------------|
| `level()` | `AdminLevel` | REGION, PREFECTURE, COMMUNE or CANTON. |
| `nom()` | `String` | Name. |
| `slug()` | `String` | URL-friendly identifier (lower-case, no accents). |
| `latitude()` / `longitude()` | `Double` | Center coordinates, or `null` if unknown. |
| `hasCoordinates()` | `boolean` | Whether coordinates are present. |
| `path()` | `String` | Breadcrumb, e.g. `"Maritime › Golfe › Lomé"`. |
| `parent()` | `Optional<AdminUnit>` | Direct parent (empty for a region). |
| `children()` | `List<AdminUnit>` | Direct children (unmodifiable, possibly empty). |

### `AdminLevel`

```java
enum AdminLevel { REGION, PREFECTURE, COMMUNE, CANTON, LOCALITE }
```

## Examples

### Navigate down the hierarchy

```java
AdminUnit maritime = geo.regions().stream()
        .filter(r -> r.nom().equals("Maritime"))
        .findFirst().orElseThrow();

List<AdminUnit> prefectures = geo.children(maritime);   // or maritime.children()
```

### Navigate up (ancestors)

```java
AdminUnit canton = geo.all(AdminLevel.CANTON).get(0);
for (AdminUnit u = canton; u != null; u = u.parent().orElse(null)) {
    System.out.println(u.level() + " : " + u.nom());
}
```

### Proximity search

```java
geo.nearest(6.13, 1.22).ifPresent(u ->
        System.out.println("Nearest: " + u.path()));

List<AdminUnit> around = geo.within(6.13, 1.22, 25);     // within 25 km
```

### Expose it as a REST endpoint

⚠️ Do **not** serialize `AdminUnit` directly to JSON: it holds `parent` ↔
`children` references, which would recurse. Map to a small DTO/record instead:

```java
@RestController
public class GeoController {

    private final TogoGeoService geo;

    public GeoController(TogoGeoService geo) {
        this.geo = geo;
    }

    public record RegionDto(String nom, Double latitude, Double longitude) {}

    @GetMapping("/api/regions")
    public List<RegionDto> regions() {
        return geo.regions().stream()
                .map(r -> new RegionDto(r.nom(), r.latitude(), r.longitude()))
                .toList();
    }
}
```

## Configuration

All optional (`application.properties` / `application.yml`):

| Property | Default | Description |
|----------|---------|-------------|
| `togo.geo.enabled` | `true` | Enable/disable loading the dataset. |
| `togo.geo.dataset-location` | `classpath:data/togo-admin.json` | Spring resource for the dataset (override to ship your own). |
| `togo.geo.web.enabled` | `true` | Auto-expose the REST API under `/api/togo/**` (web apps only). |

## Data sources & license

The bundled dataset is derived from:

- **Géoportail institutionnel de la République Togolaise**
  (https://geoportail.gouv.tg/) — official administrative hierarchy.
- **geoBoundaries** gbOpen ADM1/ADM2 (https://www.geoboundaries.org/) —
  **CC BY 4.0** — region/prefecture centroids.

See [`ATTRIBUTIONS.md`](ATTRIBUTIONS.md) for the full notice. The **code** is
licensed under [Apache-2.0](LICENSE); the **data** remains under the licenses of
its sources.

## Versioning

| Version | Notes |
|---------|-------|
| `0.2.0` | Zero-code REST API auto-exposed under `/api/togo/**` (toggle with `togo.geo.web.enabled`). |
| `0.1.0` | First release: regions, prefectures, communes, cantons; in-memory `TogoGeoService` (search, navigation, proximity). |

Published versions on Maven Central are immutable — the next change ships as
`0.1.1` / `0.2.0`.

## License

Apache License 2.0 — see [`LICENSE`](LICENSE).
