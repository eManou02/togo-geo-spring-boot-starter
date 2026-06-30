# Togo Geo — Spring Boot Starter

[![Maven Central](https://img.shields.io/maven-central/v/io.github.emanou02/togo-geo-spring-boot-starter)](https://central.sonatype.com/artifact/io.github.emanou02/togo-geo-spring-boot-starter)
[![Javadoc](https://javadoc.io/badge2/io.github.emanou02/togo-geo-spring-boot-starter/javadoc.svg)](https://javadoc.io/doc/io.github.emanou02/togo-geo-spring-boot-starter)
[![License](https://img.shields.io/badge/licence-Apache%202.0-blue.svg)](LICENSE)

Toute la **carte administrative officielle du Togo** (régions, préfectures,
communes, cantons), prête à l'emploi dans ton projet Spring Boot.

Tu ajoutes la dépendance, et c'est tout : **pas de base de données, pas de
configuration, pas d'API externe à appeler.** Les données sont chargées en
mémoire au démarrage.

## Ce que ça contient

| Niveau | Nombre | Coordonnées GPS |
|--------|--------|-----------------|
| Région | 5 | Oui |
| Préfecture | 39 | Oui |
| Commune | 117 | Non (à venir) |
| Canton | 393 | Non (à venir) |

## Étape 1 : Ajouter la dépendance

Dans ton fichier `pom.xml`, à l'intérieur de `<dependencies>` :

```xml
<dependency>
  <groupId>io.github.emanou02</groupId>
  <artifactId>togo-geo-spring-boot-starter</artifactId>
  <version>0.2.0</version>
</dependency>
```

*(Gradle : `implementation 'io.github.emanou02:togo-geo-spring-boot-starter:0.2.0'`)*

Recharge Maven, et c'est prêt.

## Étape 2 : L'utiliser

Il y a **deux façons**. Choisis celle qui te convient.

### Façon A — L'API REST toute prête (la plus simple)

Si ton projet est une **application web** (tu as `spring-boot-starter-web`),
tu n'as **rien à coder**. Lance ton appli, puis ouvre dans ton navigateur :

| Adresse | Ce que ça renvoie |
|---------|-------------------|
| `/api/togo/regions` | Les 5 régions |
| `/api/togo/prefectures` | Les 39 préfectures |
| `/api/togo/communes` | Les 117 communes |
| `/api/togo/cantons` | Les 393 cantons |
| `/api/togo/search?q=kara` | Tout ce qui contient « kara » |
| `/api/togo/nearby?lat=6.13&lng=1.22&radiusKm=10` | Ce qui est proche d'un point |

Exemple de réponse (`/api/togo/regions`) :
```json
[
  { "level": "REGION", "nom": "Maritime", "slug": "maritime",
    "latitude": 6.501957, "longitude": 1.280051, "path": "Maritime" }
]
```

Tu ne veux pas ces routes automatiques ? Désactive-les dans
`application.properties` :
```properties
togo.geo.web.enabled=false
```

### Façon B — Dans ton propre code Java

Tu veux écrire ta propre logique ? Demande à Spring de te donner l'objet
`TogoGeoService` (on dit « l'injecter »), puis utilise-le :

```java
import io.github.togogeo.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class MonController {

    private final TogoGeoService geo;

    // Spring fournit "geo" automatiquement
    public MonController(TogoGeoService geo) {
        this.geo = geo;
    }

    @GetMapping("/mes-regions")
    public List<String> mesRegions() {
        return geo.regions().stream()
                  .map(AdminUnit::nom)   // on garde juste le nom
                  .toList();
    }
}
```

#### Ce que tu peux demander à `geo`

```java
geo.regions();                 // les 5 régions
geo.all(AdminLevel.CANTON);    // tous les cantons (ou PREFECTURE, COMMUNE...)
geo.children(uneRegion);       // les enfants directs (ses préfectures)
geo.search("kara");            // chercher partout (les accents sont ignorés)
geo.nearest(6.13, 1.22);       // l'élément le plus proche d'un point GPS
geo.within(6.13, 1.22, 25);    // tout ce qui est à moins de 25 km
```

Chaque élément est un `AdminUnit`. Tu peux lire :
- `nom()` — le nom (ex. « Maritime »)
- `slug()` — une version simple pour les URL (ex. « maritime »)
- `latitude()` / `longitude()` — la position (peut être `null`)
- `path()` — le chemin complet (ex. « Maritime › Golfe »)
- `parent()` — l'élément au-dessus
- `children()` — les éléments en dessous

## Le piège à éviter

Ne renvoie **jamais** un `AdminUnit` directement en JSON : il contient des liens
vers son parent **et** ses enfants, ce qui tourne en boucle à l'infini.

Crée toujours un petit objet (un `record`) avec juste ce dont tu as besoin :

```java
public record RegionSimple(String nom, Double latitude, Double longitude) {}

@GetMapping("/regions")
public List<RegionSimple> regions() {
    return geo.regions().stream()
              .map(r -> new RegionSimple(r.nom(), r.latitude(), r.longitude()))
              .toList();
}
```

## Réglages (optionnels)

Dans `application.properties` :

| Réglage | Par défaut | Rôle |
|---------|-----------|------|
| `togo.geo.enabled` | `true` | Charger (ou non) les données. |
| `togo.geo.web.enabled` | `true` | Exposer (ou non) l'API REST `/api/togo/**`. |

## D'où viennent les données ?

- La hiérarchie (régions → cantons) vient du **Géoportail national du Togo**
  (geoportail.gouv.tg).
- Les coordonnées GPS viennent de **geoBoundaries** (licence CC BY 4.0).

Détails dans [`ATTRIBUTIONS.md`](ATTRIBUTIONS.md). Le **code** est sous licence
[Apache-2.0](LICENSE) ; les **données** gardent la licence de leurs sources.

## Versions

| Version | Nouveautés |
|---------|-----------|
| `0.2.0` | API REST automatique sous `/api/togo/**` (zéro code). |
| `0.1.0` | Première version : régions, préfectures, communes, cantons. |

> Une version publiée ne change jamais : la prochaine amélioration sortira en
> `0.3.0`, etc.

## Licence

Apache-2.0 — voir [`LICENSE`](LICENSE).
