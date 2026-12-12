# Rapport général — Miyabi Companion Next Generation

**Objet :** journal chronologique du projet
**Règle :** ce journal s'ajoute, il ne se réécrit pas. Une correction apparaît comme une nouvelle entrée ou comme une précision datée dans l'entrée concernée.

---

## Entrée 1 — 11 décembre 2026 — Cahier des charges v0.1

### Objectif

Produire un cahier des charges unique pour Miyabi Companion Next Generation, en français, à partir du brief de première mission.

### Travail effectué

1. Lecture intégrale du brief.
2. Vérification des conclusions d'un audit antérieur, à la source : dépôt, fichiers de build, licences, arborescence, publications, écosystème 26.1.
3. Rédaction des parties 0, 1, A à H et des annexes A à H.
4. Contrôle de cohérence interne : identifiants, renvois, compteurs, blocs de code.

### Fichiers créés

| Fichier | État |
|---|---|
| `CAHIER_DES_CHARGES_MIYABI_NEXT_GEN.md` | Créé, version 0.1 |

Aucun fichier existant n'a été modifié. Aucun code n'a été écrit.

### Décisions techniques

Aucune décision de code. Le document propose une architecture (arbitre unique, HTN, persistance en `SavedData`) et laisse 14 décisions ouvertes.

### Problèmes rencontrés et solutions

| Problème | Solution |
|---|---|
| Conclusions d'audit non sourcées | Vérification directe des dépôts et des fichiers de build |
| Risque d'identifiants incohérents entre parties | Convention `PR`, `S`, `F`, `D`, `R`, `P`, `Q` |
| Document trop long pour une rédaction d'un seul bloc | Rédaction en fichiers temporaires puis assemblage, dossier supprimé ensuite |

### Tests exécutés

Aucun test de code. Contrôles documentaires par script : nombre de titres, équilibre des blocs de code, comptage des identifiants, recherche de références orphelines.

### Résultats

Document de 2 831 lignes, environ 205 Ko, 18 titres de niveau 2, 125 de niveau 3, 15 diagrammes Mermaid, 17 blocs de code équilibrés. Les incohérences détectées ont été corrigées : renommage des principes, des questions, des fiches, correction d'un renvoi, ajout d'une décision manquante, correction de deux fautes.

### Éléments non vérifiés

- Rendu réel des diagrammes Mermaid.
- Volumétrie exacte des mods satellites (MaidMoreWork, FennecLib).
- Comportement réel des systèmes hérités au-delà de l'arborescence.

### Tâches restantes

Arbitrage des décisions ouvertes par le porteur du projet.

### Prochaine étape recommandée

Consolidation technique : architecture, roadmap, validation de la fondation.

---

## Entrée 2 — 12 décembre 2026 — Consolidation technique et préparation du développement

### Objectif

Prolonger le cahier sans le refaire : produire la version 0.2, une architecture technique, une roadmap, un rapport de synthèse et cinq registres de suivi.

### Travail effectué

#### 1. Deuxième passe de vérification de la fondation

Vérifications faites par l'API GitHub et par lecture des fichiers au commit de référence :

| Élément | Résultat |
|---|---|
| Dépôt | `TouhouLittleMaid/TouhouLittleMaid-26.1` |
| Chaîne de forks | fork de `Crystal1921/TouhouLittleMaid`, source `TartaricAcid/TouhouLittleMaid` |
| Branche par défaut | `master` |
| Tête de branche | `73673c66db4f43bb8f1e750611e3af3696d20bb5`, 24 août 2026, commit signé |
| Activité | 211 commits, 74 étoiles, 10 forks, 7 tickets, dernier envoi le 24 août 2026 |
| Publications | pré-versions uniquement, `snapshot-2026-08-24-14-04-03` |
| Branches | `1.21`, `gizmo_fix_26.1`, `gizmo_fix_26.2`, `master` |
| Outillage | Java 25, ModDevGradle 2.0.141, Shadow 9.4.1 |
| Dépendances | JEI, Cloth Config, Jade, Curios, Patchouli, Sophisticated, Aquaculture ; Sodium, Iris, IPN en `compileOnly` |

**Trois corrections par rapport à la version 0.1.**

1. Le dépôt n'est pas un fork direct de l'amont, mais d'un fork intermédiaire : l'attribution doit couvrir trois dépôts.
2. La base n'est pas « en mouvement rapide » : elle est inactive depuis le 24 août 2026. Le risque passe du merge à la reprise de maintenance.
3. Aucune version stable 26.1 n'existe : la fondation ne peut pas être présentée comme éprouvée.

#### 2. Cahier des charges v0.2

Modifications principales :

| Section | Modification |
|---|---|
| En-tête | Version 0.2, documents liés |
| 0.2, 0.3 | Deuxième passe de vérification, marqueur « à étudier », règles d'écriture |
| 0.4, 0.5 | Limites explicites, résumé corrigé (3 décisions bloquantes, P-00 non exécutée) |
| 1.1 | Faits corrigés : fork, commit, activité, publications |
| 1.2.1 | Dépendances de compilation documentées |
| 1.7 | Étape P-00 obligatoire, protocole en 11 étapes |
| 1.8 | Conséquences de la vérification |
| 1.9 | Classification des décisions en B / I / P / R |
| A.6 | Contradiction « pas de serveur dédié » levée |
| A.10 | Multijoueur, propriété, permissions, serveur dédié |
| A.11 | Classification des exigences, 24 ENF, 6 OLT |
| C.3 | Modules `M-01` à `M-14` |
| C.5 | Budgets d'étapes alignés sur le modèle |
| F.2, F.3, F.5 | Modèle paramétrique, calcul par scénario, correction du budget par compagnon |
| H | Résumé aligné sur la roadmap (R0–R13) |
| Annexes B, D, F, G, H | Reclassement, renumérotation, hypothèses, sources, journal |
| Annexe I | Matrice de traçabilité |

#### 3. Architecture technique

Document de 1 494 lignes : invariants, 14 modules, profil et cycle de vie, intelligence individuelle, intelligence collective, ordonnanceur, navigation, métiers, inventaire, interactions, réseau, interface, persistance, Touhou Little Maid, testabilité, multijoueur, performance, décisions, points à étudier.

#### 4. Roadmap

Document de 870 lignes : 14 phases `R0`–`R13`, 14 portes `G0`–`G13`, 6 jalons `M1`–`M6`, une fiche complète par phase, une matrice de couverture des exigences non fonctionnelles, des règles de replanification.

#### 5. Registres de suivi

`RAPPORT.md`, `TODO.md`, `DECISIONS.md`, `VALIDATION.md`, `HANDOFF.md` créés et initialisés.

#### 6. Rapport de synthèse

`RAPPORT_DE_SYNTHESE_MISSION_2.md` : changements, décisions, contradictions, questions, validations restantes, prochaines actions.

### Fichiers créés ou modifiés

| Fichier | État | Taille |
|---|---|---|
| `CAHIER_DES_CHARGES_MIYABI_NEXT_GEN.md` | Modifié (0.1 → 0.2) | 3 026 lignes, 234 Ko |
| `ARCHITECTURE_TECHNIQUE_MIYABI_NEXT_GEN.md` | Créé | 1 495 lignes, 89 Ko |
| `ROADMAP_MIYABI_NEXT_GEN.md` | Créé | 871 lignes, 41 Ko |
| `RAPPORT.md` | Créé | Ce fichier |
| `TODO.md` | Créé | 306 lignes |
| `DECISIONS.md` | Créé | 301 lignes |
| `VALIDATION.md` | Créé | 128 lignes |
| `HANDOFF.md` | Créé | 188 lignes |
| `RAPPORT_DE_SYNTHESE_MISSION_2.md` | Créé | Rapport de mission |

Aucun fichier de code n'a été créé ou modifié. Aucun fichier du projet hors de ces documents n'a été touché. Les fichiers temporaires de rédaction ont été supprimés.

### Décisions techniques

Aucune décision acceptée. 16 propositions consignées (`DEC-01` à `DEC-16`), toutes au statut « proposé ». Les décisions du cahier restent ouvertes, avec un défaut sûr documenté.

### Problèmes rencontrés et solutions

| Problème | Solution |
|---|---|
| Numérotation des prototypes imposée par le brief (P-00 à P-04) incompatible avec la 0.1 | Renumérotation par script avec table de correspondance, puis réécriture de l'annexe D |
| Budgets de la 0.1 incohérents (60 µs par compagnon contre 400 µs de perception) | Modèle paramétrique, dérivation par scénario, correction à 100 µs |
| Deux roadmaps détaillées auraient divergé | Partie H du cahier remplacée par un résumé renvoyant à la roadmap |
| Contradiction sur le serveur dédié | A.6 corrigé, A.10 ajouté |
| Sept décisions présentées comme bloquantes | Reclassement motivé, trois bloquantes |
| Risque de références orphelines après renumérotation | Recherche par expression régulière et comptage avant/après |

### Tests exécutés

Aucun test de jeu, aucune compilation, aucun benchmark.

Contrôles réellement effectués :

1. Vérification des faits du dépôt par l'API GitHub (commit, branches, publications, dépendances).
2. Contrôle de cohérence des identifiants après renumérotation.
3. Contrôle de présence des 14 décisions, 15 prototypes, 30 fonctionnalités, 15 fiches système, 14 phases.
4. Contrôle des références croisées entre les trois documents.
5. Contrôle des totaux de budget : `160 + 10 × 98 + 15 × 8 + 400 + 120 + 100 + 240 = 2 120 µs`.

Résultats détaillés dans `VALIDATION.md`.

### Résultats

Trois documents cohérents, cinq registres initialisés, une fondation toujours non prouvée mais désormais mesurable par un protocole explicite.

### Éléments non vérifiés

- Compilation et lancement de Touhou Little Maid (P-00).
- Coût réel de l'ordonnanceur et de l'arbitre.
- Taille réelle d'un profil.
- Rendu des 21 diagrammes Mermaid.
- Compatibilité des addons existants.
- Comportement réel du pipeline de modèles avec des assets propres.

### Tâches restantes

Voir `TODO.md`. Les trois priorités : P-00, D-01/D-04/D-13, politique de NOTICE.

### Prochaine étape recommandée

Mission 3 : exécuter P-00, consigner les preuves, trancher les trois décisions bloquantes. Ne pas écrire de code Miyabi avant G0.

---

## Entrée 3 — 12 décembre 2026 — Auto-audit documentaire

### Objectif

Vérifier, avant de conclure, qu'aucune contradiction majeure ne subsiste entre exigences, architecture et roadmap.

### Travail effectué

1. Contrôle des identifiants : modules, phases, portes, prototypes, décisions.
2. Contrôle des renvois : chaque exigence a un module et une phase ; chaque prototype existe.
3. Contrôle des chiffres : cohérence entre `F.3`, `C.5`, `F.5` et l'architecture.
4. Contrôle des affirmations : aucune mesure présentée comme faite, aucun test inventé.

### Résultats

Les écarts trouvés ont été corrigés avant conclusion. Le détail est dans `RAPPORT_DE_SYNTHESE_MISSION_2.md` §3 et dans `VALIDATION.md`.

### Éléments non vérifiés

Le rendu visuel des diagrammes et la véracité de leur sémantique par un lecteur humain.
