# Togo Geo — Spring Boot Starter

La hiérarchie administrative officielle du Togo (**régions, préfectures,
communes, cantons**) embarquée et chargée **en mémoire** — aucune base de
données, aucun appel réseau. Ajoute la dépendance, injecte `TogoGeoService`,
c'est tout.

## Installation

### Via JitPack (le plus rapide)

`pom.xml` :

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
  <version>0.1.0</version>
</dependency>
```

> JitPack construit la dépendance depuis un tag/release du dépôt GitHub
> (la première résolution déclenche le build). `com.github.eManou02` correspond
> au propriétaire du dépôt.

### Via Maven Central (objectif « pro »)

Une fois publié sur Sonatype Central (groupId vérifié + signature GPG) :

```xml
<dependency>
  <groupId>io.github.togogeo</groupId>
  <artifactId>togo-geo-spring-boot-starter</artifactId>
  <version>0.1.0</version>
</dependency>
```

## Utilisation

```java
import io.github.togogeo.*;

@Service
public class MaClasse {
    private final TogoGeoService geo;

    public MaClasse(TogoGeoService geo) {   // injecté automatiquement
        this.geo = geo;
    }

    void exemples() {
        geo.regions();                       // les 5 régions
        AdminUnit maritime = geo.regions().get(0);
        geo.children(maritime);              // ses préfectures
        geo.all(AdminLevel.CANTON);          // les 393 cantons
        geo.search("kara");                  // recherche tous niveaux (accents ignorés)
        geo.search("agoe", AdminLevel.PREFECTURE);
        geo.nearest(6.13, 1.22);             // unité géolocalisée la plus proche
        geo.within(6.13, 1.22, 25);          // dans un rayon de 25 km
    }
}
```

Chaque `AdminUnit` expose : `level()`, `nom()`, `slug()`, `latitude()`,
`longitude()`, `path()` (fil d'Ariane), `parent()`, `children()`.

## Configuration

| Propriété | Défaut | Description |
|---|---|---|
| `togo.geo.enabled` | `true` | Active/désactive le chargement. |
| `togo.geo.dataset-location` | `classpath:data/togo-admin.json` | Source du dataset (ressource Spring). |

## Contenu des données

| Niveau | Quantité | Coordonnées |
|---|---|---|
| Région | 5 | ✅ |
| Préfecture | 39 | ✅ (34/39) |
| Commune | 117 | ❌ (à venir) |
| Canton | 393 | ❌ (à venir) |
| Localité | — | ⏳ (à venir) |

Sources et licences : voir [`ATTRIBUTIONS.md`](ATTRIBUTIONS.md)
(Géoportail national togolais ; centroïdes geoBoundaries CC BY 4.0).
Code sous licence Apache-2.0 (voir [`LICENSE`](LICENSE)).

## Publier une nouvelle version

1. Régénérer le dataset si besoin (outillage d'ingestion dans le dépôt
   compagnon de l'API) et le copier dans `src/main/resources/data/togo-admin.json`.
2. Incrémenter la `<version>` du `pom.xml`.
3. Commiter, taguer (`git tag v0.1.0 && git push --tags`).
4. JitPack construit automatiquement le tag à la première résolution.
