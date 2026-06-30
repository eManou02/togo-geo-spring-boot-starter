# Attributions des données

Le dataset embarqué (`src/main/resources/data/togo-admin.json`) est dérivé des
sources ouvertes ci-dessous. Toute redistribution doit conserver ces mentions.

## Hiérarchie administrative (régions, préfectures, communes, cantons)

- Source : **Géoportail institutionnel de la République Togolaise**
  (https://geoportail.gouv.tg/) — données publiques officielles.
- © République Togolaise.

## Coordonnées (centroïdes régions / préfectures)

- Source : **geoBoundaries** gbOpen, Togo (TGO), ADM1/ADM2
  (https://www.geoboundaries.org/) — Licence **CC BY 4.0**.
- Citation : Runfola, D. et al. (2020) *geoBoundaries: A global database of
  political administrative boundaries.* PLoS ONE 15(4): e0231866.

## Couverture

Régions (5) et préfectures (39) sont géolocalisées (centroïdes geoBoundaries,
34/39 préfectures rapprochées par nom). Communes (117) et cantons (393) sont
fournis avec leur nom et leur rattachement hiérarchique, sans coordonnées pour
l'instant. Les localités ne sont pas encore incluses.

Le code de ce starter est sous licence Apache-2.0 (voir `LICENSE`). Les
**données** restent soumises aux licences de leurs sources ci-dessus.
