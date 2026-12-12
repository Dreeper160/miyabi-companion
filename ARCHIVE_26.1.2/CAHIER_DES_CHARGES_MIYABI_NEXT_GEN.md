# Cahier des charges — Miyabi Companion Next Generation

**Version du document :** 0.2 (document de référence, non approuvé)
**Version précédente :** 0.1 du 11 décembre 2026
**Date :** 12 décembre 2026
**Périmètre :** conception et architecture, aucun code de production, aucun portage
**Cible technique :** Minecraft 26.1.2, NeoForge 26.1.2.87, Java 25
**Statut :** à arbitrer par le porteur du projet — voir annexes B et E
**Documents liés :** `ARCHITECTURE_TECHNIQUE_MIYABI_NEXT_GEN.md` (normatif pour le détail des modules), `ROADMAP_MIYABI_NEXT_GEN.md` (normatif pour l'ordonnancement des phases), `RAPPORT.md`, `TODO.md`, `DECISIONS.md`, `VALIDATION.md`, `HANDOFF.md`

---

## 0. Préambule

### 0.1 Objet du document

Ce document définit ce que doit être **Miyabi Companion Next Generation** : vision produit, catalogue fonctionnel, architecture technique, intelligence des compagnons, système de projets collectifs, performance, interface et trajectoire de développement. Il sert de référence unique pour les phases de développement à venir. Une équipe d'agents doit pouvoir développer à partir de lui sans réinventer la vision.

Le document **ne contient aucun code de production**, ne décrit **aucun portage en cours**, et **ne tranche pas** les décisions qui appartiennent au porteur du projet. Là où un arbitrage est nécessaire, les options et leurs conséquences sont exposées, avec une recommandation argumentée quand elle existe.

### 0.2 Méthode, sources et vérification

Le brief de la première mission annonçait un audit stratégique antérieur et demandait explicitement de **revérifier** les conclusions qui portent les décisions d'architecture. Ce travail a été fait le 11 décembre 2026, par consultation directe des dépôts, des fichiers de build et de la documentation officielle NeoForge. Chaque affirmation de la partie 1 est donc soit un **fait vérifié à la source**, soit une **hypothèse explicitement étiquetée**.

La version 0.2 a été préparée le 12 décembre 2026 avec une seconde passe de vérification ciblée sur la fondation technique : chaîne de forks, branche et commit de référence, activité réelle, nature des publications, dépendances déclarées, version d'outillage. Ces vérifications ont **corrigé trois affirmations de la version 0.1** (§1.1) et n'ont **pas** inclus la compilation ni le lancement du mod : c'est l'objet de l'étape P-00, qui reste **non exécutée** (§1.7). Le document ne prétend donc pas que la fondation fonctionne ; il définit comment le prouver.

Les sources sont listées en annexe G avec leur date de consultation. Les éléments de l'audit qui n'ont pas pu être confirmés sont conservés en annexe F (hypothèses à vérifier), et non utilisés comme fondation.

### 0.3 Légende des marqueurs

Tous les énoncés du document qui engagent une décision portent l'un des marqueurs suivants.

Le vocabulaire de qualité du brief de la deuxième mission est repris tel quel. Il se superpose aux marqueurs de la version 0.1 : la correspondance est donnée dans la seconde colonne.

| Marqueur | Terme du brief | Signification | Usage |
|---|---|---|---|
| **[FAIT]** | Vérifié | Contrôlé à la source, par inspection, compilation, test ou mesure, à la date indiquée. Peut être cité comme base solide. | Partie 1 surtout |
| **[HYPOTHÈSE]** | Hypothèse | Plausible, non démontré, ou vrai seulement sous condition. Doit être testé (annexe F). | Toutes parties |
| **[PROPOSITION]** | Proposition | Choix de conception recommandé par ce document. N'engage pas le porteur du projet. | Toutes parties |
| **[À ÉTUDIER]** | À étudier | Investigation nécessaire avant de pouvoir seulement recommander. Renvoie à une question technique ouverte. | Partie C, D, F, et architecture |
| **[QUESTION]** | Question ouverte | Arbitrage réservé au porteur du projet. Renvoie à l'annexe E. | Toutes parties |
| **[OPTION]** | — | Variante possible, avec ses conséquences. Aucune préférence tranchée. | Toutes parties |

Une phrase sans marqueur est une description, une définition ou une exigence déjà actée par le brief.

**Deux règles d'écriture qui découlent du brief.** Aucun résultat de compilation, de test ou de mesure n'est affirmé s'il n'a pas été obtenu : le document dit « non exécuté » quand c'est le cas. Aucun chiffre de performance n'est présenté comme une mesure : les budgets de la partie F sont des **hypothèses de conception**, explicitement paramétrées et révisables.

### 0.4 Ce que ce document n'est pas

- Ce n'est pas un plan de développement daté. Les phases de la partie H sont ordonnées par dépendance, pas par calendrier. Le détail opérationnel est dans `ROADMAP_MIYABI_NEXT_GEN.md`.
- Ce n'est pas une spécification d'implémentation classe par classe. Le détail des modules, des états et des contrats d'interface est dans `ARCHITECTURE_TECHNIQUE_MIYABI_NEXT_GEN.md`. Les interfaces citées ici sont des frontières conceptuelles, pas des signatures.
- Ce n'est pas un engagement de compatibilité avec Touhou Little Maid. La stratégie de coexistence est une décision ouverte (D-01), avec un défaut réversible proposé.
- Ce n'est pas une promesse de faisabilité. Chaque mécanisme ambitieux renvoie à un prototype de validation (annexe D) ou à un risque (annexe C).
- Ce n'est pas une preuve que la fondation compile ou se lance. L'étape P-00 le vérifie, et elle n'a pas été exécutée à la date de cette version.

### 0.5 Résumé exécutif

1. **La stratégie C est confirmée comme direction viable, et la version 0.2 renforce ce constat.** [FAIT] La base 26.1 existe (NeoForge 26.1.2.87, Minecraft 26.1.2), elle est sous MIT pour le code, elle compte 1 523 fichiers Java, et sa tête de branche `master` n'a pas bougé depuis le 24 août 2026. La version 0.1 la décrivait comme un flux à suivre ; la vérification du 12 décembre montre un **dépôt stable mais inactif**, ce qui abaisse le coût de merge et **augmente** le risque de reprise en main (personne ne corrigera les défauts à notre place).
2. **Ce qui a de la valeur dans cette base n'est pas son intelligence, c'est son enveloppe technique.** [FAIT] Le rendu de modèles Bedrock, le pipeline d'assets, l'infrastructure réseau, l'enregistrement, le datagen et la compatibilité représentent l'essentiel du volume et de la difficulté. L'intelligence, elle, est répartie en tâches Brain par entité et en une vingtaine de classes de tâches : il n'y a **aucun système de coordination collective**, aucun plan partagé, aucune mémoire de projet.
3. **Le cœur du projet Miyabi n'est donc pas à porter : il est à construire.** Profil source de vérité, ordonnanceur central, simulation à niveaux de détail, projets collectifs, mémoire, relations. Ce sont des systèmes neufs, avec leurs propres choix d'architecture.
4. **Une seule conclusion d'architecture structure tout le reste : un seul planificateur, à deux échelles.** [PROPOSITION] Le système de projets ne commande pas les compagnons. Il publie des **contrats** ; chaque compagnon les accepte ou les refuse par un calcul d'utilité ; un **arbitre unique** décide de l'action réellement exécutée. Sans ce point unique, le projet et l'individu produisent deux planifications concurrentes et des comportements contradictoires.
5. **La persistance détermine la faisabilité du reste.** [PROPOSITION] Un profil qui survit à l'entité, un plan qui survit au redémarrage et une reprise sans double travail exigent un modèle de données versionné, journalisé et testable hors de Minecraft.
6. **La performance n'est pas une phase, c'est une contrainte de conception.** [PROPOSITION] Chaque système reçoit un budget explicite, mesuré, et l'architecture prévoit une échelle de dégradation visible plutôt qu'un plafond de compagnons.
7. **Le document laisse ouvertes 14 décisions, mais seulement 3 bloquent réellement l'architecture** (annexe B, §A.4). Les autres reçoivent un défaut sûr, réversible ou isolé derrière un port. C'est une correction de la version 0.1, qui en déclarait 7 bloquantes : un système facultatif ne doit pas paralyser le reste.
8. **La fondation n'est pas encore prouvée.** [FAIT] Aucune compilation ni exécution du dépôt 26.1 n'a été réalisée dans le cadre de cette mission. L'étape **P-00** (§1.7) est désormais obligatoire et conditionne la porte G0 ; elle est livrée sous forme de protocole reproductible, pas de résultat.
9. **Trois documents, une seule chaîne de vérité.** Ce cahier fixe les exigences. `ARCHITECTURE_TECHNIQUE_MIYABI_NEXT_GEN.md` fixe les modules et les contrats. `ROADMAP_MIYABI_NEXT_GEN.md` fixe l'ordre et les portes. Les identifiants sont partagés : `EF-xx`/`F-xx` (exigences), `M-xx` (modules), `R0`–`R13` (phases), `G0`–`G13` (portes), `P-xx` (prototypes), `D-xx` (décisions ouvertes), `DEC-xx` (décisions prises). La matrice de traçabilité est en annexe I.

---

## 1. État des lieux vérifié

Cette partie remplace l'audit antérieur comme base factuelle. Elle indique aussi, quand c'est le cas, en quoi une conclusion de l'audit était juste, approximative ou insuffisante.

### 1.1 La base Touhou Little Maid 26.1

| Élément | Constat vérifié | Source |
|---|---|---|
| Dépôt | `TouhouLittleMaid/TouhouLittleMaid-26.1` — **fork d'un fork** : parent `Crystal1921/TouhouLittleMaid`, source `TartaricAcid/TouhouLittleMaid` | API GitHub, 12/12/2026 |
| Branche et commit de référence | branche par défaut `master`, tête `73673c66db4f43bb8f1e750611e3af3696d20bb5` du 24 août 2026, commit **signé** et vérifié par GitHub | API GitHub, 12/12/2026 |
| Activité | 211 commits, 74 étoiles, 10 forks, 7 tickets ouverts, dépôt non archivé ; dernier envoi le 24 août 2026 | API GitHub, 12/12/2026 |
| Publications | uniquement des **pré-versions** (`snapshot-2026-08-24-14-04-03`, jar et sources) ; aucune version stable 26.1 publiée | API GitHub Releases, 12/12/2026 |
| Version Minecraft | `minecraft_version=26.1.2`, `minecraft_version_range=[26.1.2]` | `gradle.properties` (commit 73673c6) |
| Version NeoForge | `neo_version=26.1.2.87` | `gradle.properties` (commit 73673c6) |
| Version du mod | `mod_version=2.0.0-neoforge+mc26.1.2` | `gradle.properties` (commit 73673c6) |
| Chaîne d'outils | Java 25 (`languageVersion = 25`), ModDevGradle `2.0.141`, Shadow `9.4.1`, Gradle 9.1+ | `build.gradle`, documentation NeoForge |
| Licence déclarée | `mod_license=MIT / CC BY-NC-SA 4.0` ; fichier `LICENSE` = MIT, copyright 2019-2024 tartaric_acid « for the code part » | `gradle.properties`, `LICENSE` |
| Licence des assets | CC BY-NC-SA 4.0 (confirmée par la fiche Modrinth du projet) | Modrinth API |
| Volume | 4 238 entrées ; **1 523 fichiers `.java`**, tous en `src/main` ; 1 040 `.json`, 613 `.png`, 445 `.ogg` | arborescence Git |
| Structure de build | Un seul projet ModDevGradle, plus un sous-projet `modules/maid-manager-codegen` (processeur d'annotations) | `settings.gradle`, `AGENTS.md` |
| Dépendances de compilation | JEI, Cloth Config, Jade, Curios, Patchouli, Sophisticated Core et Backpacks, Aquaculture en `implementation` ; Sodium, Iris et Inventory Profiles Next en `compileOnly` (§1.2.1) | `build.gradle` |
| Tests | **Aucun test Java versionné** ; `src/test` est ignoré et le dit dans `AGENTS.md` | `AGENTS.md` |
| Amont officiel | `TartaricAcid/TouhouLittleMaid` ; dernière publication CurseForge `1.5.4-neoforge+mc1.21.1` le 29 novembre 2026 ; Modrinth plafonne à 1.21.1 | CurseForge, Modrinth API |
| Cadence | Snapshots automatiques par GitHub Actions ; dernier snapshot listé le 24 août 2026, identique à la tête de `master` | page Releases |
| Intégration LLM | Paquet `ai/` de 138 fichiers : agent conversationnel, contexte, outils appelables (`SwitchWorkTaskTool`, `SwitchScheduleTool`…) | arborescence Git |

Cinq précisions sur les affirmations de la version 0.1 et de l'audit :

- « environ 1 500 fichiers Java » : **exact** (1 523).
- « licence MIT pour le code, CC BY-NC-SA 4.0 pour les assets » : **exact**, et c'est une **double licence**, pas une licence unique. La clause NC (non commercial) porte sur les assets et peut se propager aux œuvres dérivées. Conséquence directe en annexe C (risque R-01).
- « l'amont officiel s'arrête à 1.21 » : **exact au sens 1.21.1**, mais l'amont n'est pas abandonné : il a reçu une version le 29 novembre 2026. L'arrêt est un arrêt de **ligne de version**, pas un arrêt de maintenance.
- **Correction 0.2 — la base n'est pas un fork direct de l'amont.** Le dépôt 26.1 est un fork de `Crystal1921/TouhouLittleMaid`, lui-même fork de `TartaricAcid/TouhouLittleMaid`. La chaîne d'attribution à conserver comprend donc **les deux** auteurs intermédiaires, pas seulement l'amont. C'est une correction de la version 0.1 et une exigence pour la politique de NOTICE (R-13).
- **Correction 0.2 — la base 26.1 est inactive, pas « en mouvement rapide ».** Aucun envoi depuis le 24 août 2026, aucune version stable, uniquement des pré-versions. La version 0.1 en concluait un risque de merge élevé ; le risque réel est l'inverse : un socle stable mais **non maintenu**, dont les défauts et les montées de version NeoForge seront à notre charge. Cela renforce le choix d'un **gel daté** (C2) et déplace le risque R-02 de « merge » vers « reprise de maintenance ».

### 1.2 Anatomie réelle de la base

La répartition par paquet est l'information la plus utile pour décider quoi garder. Elle a été mesurée, pas estimée.

| Paquet | Fichiers Java | Nature | Valeur pour Miyabi |
|---|---|---|---|
| `client` | 357 | Rendus, écrans, widgets, saisie, overlays | Élevée pour le rendu, faible pour l'UI métier |
| `geckolib3` | 218 | Copie **vendorisée** d'un moteur d'animation, dont 37 fichiers Molang | Élevée, mais coût de maintenance |
| `entity` | 204 | Entité, gestionnaires, Brain, capteurs, tâches | Moyenne : structure à reprendre, logique à remplacer |
| `ai` | 138 | Agent LLM, contexte, outils, mémoire conversationnelle | À étudier, jamais en chemin de décision |
| `network` | 85 (dont 59 messages) | Payloads et messages | Élevée comme patron, faible comme contenu |
| `api` | 74 | Événements, extensions, points d'entrée addons | Élevée : c'est la surface de moddabilité |
| `compat` | 61 | Intégrations Jade, JEI, Curios, etc. | Élevée, à répliquer |
| `util`, `inventory`, `init`, `block`, `blockentity`, `item` | ~230 | Socle de contenu et d'enregistrement | Élevée |
| `mixin` | 30 | Mixins communs et client | Moyenne |
| `datagen`, `datapack`, `world`, `command`, `config` | ~50 | Données, commandes, configuration | Élevée |

#### 1.2.1 Dépendances déclarées par le build

Elles conditionnent l'étape P-00 (le projet compile-t-il hors de son environnement d'auteur ?) et la frontière de compatibilité (architecture, §14).

| Dépendance | Version déclarée | Portée | Conséquence pour Miyabi |
|---|---|---|---|
| JEI | `29.29.0.76-neoforge` | `implementation` | Compatibilité attendue par les joueurs ; à répliquer |
| Cloth Config | `26.1.154+neoforge` | `implementation` | Configuration d'écran déjà outillée |
| Jade | `26.1.10+neoforge` | `implementation` | Affichage d'infobulles ; intégration à conserver |
| Curios | `15.0.0+26.1.2-neoforge` | `implementation` | Emplacements d'équipement ; impacte l'inventaire (M-08) |
| Patchouli | `26.1-94-beta` | `implementation` | Livre de documentation ; **version bêta** |
| Sophisticated Core / Backpacks | `26.1.2-1.4.101.2279` / `26.1.2-3.25.89.2092` | `implementation` | Sacs ; dépendance lourde, non indispensable au cœur |
| Aquaculture | `2.9.2-neoforge` | `implementation` | Contenu de pêche ; dépendance de confort |
| Sodium / Iris | `mc26.1.2-0.9.2-alpha.4` / `1.11.3+26.1` | `compileOnly` | Rendu seulement ; aucune dépendance runtime |
| Inventory Profiles Next | `neoforge-26.1-2.3.6` | `compileOnly` | Tri d'inventaire ; optionnel |

**Lecture.** Sept dépendances en `implementation` signifient que le jar publié embarque ou exige ces mods. Pour Miyabi, cela se traduit par une règle : **aucune de ces dépendances ne doit entrer dans les modules de domaine**. Elles appartiennent à `miyabi-compat` et à `miyabi-world`, jamais à `miyabi-core`, `miyabi-mind` ou `miyabi-projects`. [PROPOSITION]

Constats qui découlent de cette anatomie :

- **La moitié du volume n'est pas du métier.** Rendu, assets, animation, réseau, enregistrement : c'est de l'infrastructure. C'est précisément ce que la stratégie C doit conserver. [FAIT]
- **Le métier existant est un métier d'ordres, pas de plan.** `entity/task/` contient des tâches terminales (`TaskNormalFarm`, `TaskFishing`, `TaskTorch`, `TaskIdle`…), `MaidTaskManager` et `TaskManager` gèrent la tâche active, `MaidSchedule` gère un emploi du temps par entité. Aucune structure ne relie plusieurs compagnons autour d'un objectif commun. [FAIT]
- **La notion de profil existe déjà, mais attachée à l'entité.** `entity/data/` contient `ProfileData`, `TaskData`, `StatsData`, `GameData`, `ConfigData`, `BackpackData`, `AttackListData`, `AnimationData`, et `entity/passive/` contient un `MaidProfileManager`. C'est un point de départ conceptuel, pas une source de vérité indépendante de l'entité. [FAIT]
- **L'API est déjà un vrai contrat.** 74 fichiers, dont des événements de cycle de vie (`MaidTickEvent`, `MaidTaskEnableEvent`, `MaidFavorabilityLevelChangeEvent`), des points d'extension de Brain (`IExtraMaidBrain`) et de rendu. Une rupture de cette API coûte des addons existants. [FAIT]
- **Aucun test.** La base est vérifiée par compilation et par jeu, pas par assertions. Toute architecture qui prétend être testable doit apporter son propre harnais : ce sera un livrable, pas un héritage. [FAIT]

### 1.3 MaidMoreWork et FennecLib

| Élément | Constat vérifié |
|---|---|
| MaidMoreWork | Par FennecMomo ; NeoForge 26.1.2 uniquement ; licence MIT ; version `0.1.4-alpha` du 22 septembre 2026 ; **219 téléchargements** ; description : tâches autonomes de bûcheronnage et minage par un système de tâches et de comportements |
| Dépôt MaidMoreWork | `FennecMomo/MaidMoreWork`, MIT, ~858 Ko, dernier push 25 septembre 2026 |
| FennecLib | Même auteur ; NeoForge 26.1.2 ; MIT ; `0.0.1-alpha` ; jar de **28,8 Ko** ; apporte un cadre de comportements pondérés (`WeightedPicker`, `WeightedChildBehavior`), des gabarits d'écrans de conteneur, des listes et barres réutilisables, et une API destinée à MaidMoreWork ; dépend de Touhou Little Maid |
| Dépôt FennecLib | `FennecMomo/FennecLib` (nom de projet CurseForge : FennecLib, artefact `momolib`), MIT, ~130 Ko |

Ce que cela change pour la décision :

- Les deux mods sont **récents, en alpha, à très faible adoption**. Ils ne constituent pas une dépendance de production, ni une base de code à hériter. [FAIT]
- Leur intérêt est **conceptuel** : comportements pondérés, découpage tâche/comportement, gabarits d'UI de gestion. C'est une inspiration de structure, exactement comme le brief le demande. [FAIT]
- L'affirmation de l'audit « 48 et 17 fichiers Java » reste **non vérifiée** : l'arborescence n'a pas pu être listée. Ce qui est vérifié (taille, licence, statut alpha, dépendance) suffit à la décision. L'écart éventuel ne changerait rien. [HYPOTHÈSE]

### 1.4 L'écosystème technique 26.1

Ces points conditionnent des choix d'architecture et ne sont pas des détails.

| Élément | Constat | Conséquence pour Miyabi |
|---|---|---|
| Java | **Java 25** requis ; Gradle 9.1+ ; ModDevGradle 2.x | Chaîne d'outils moderne ; pas de contrainte héritée de 1.20 |
| Obfuscation | **Supprimée** en 26.1 ; noms de paramètres officiels disponibles | Plus de Parchment ; les traces de pile et le débogage deviennent lisibles ; les mixins restent possibles mais moins nécessaires |
| Rendu d'interface | `GuiGraphics` renommé `GuiGraphicsExtractor` ; `Screen#render` → `extractRenderState`, etc. | Toute UI Miyabi suit le modèle « extraction d'état » ; ne pas concevoir d'UI sur l'ancien modèle |
| Objets | `ItemStack` et `ItemResource` exigent les registres chargés ; `ItemStackTemplate` pour les données | Toute représentation d'objet hors monde (recettes de projet, besoins, plans) doit utiliser des **templates**, pas des stacks |
| Positions de chunk | `ChunkPos.containing`, `ChunkPos.pack`, `ChunkPos.unpack` | Index spatiaux et clés de zone à écrire avec ces API |
| Stockage | Data Attachments (entité, chunk, niveau), `SavedData` (niveau), Value I/O, codecs | Trois mécanismes distincts : le choix porte la stratégie de persistance (C.7) |
| Réseau | Payloads via `PayloadRegistrar`, `StreamCodec`, limite NeoForge d'environ **32 Kio** par payload | Un projet complexe ne peut pas être envoyé d'un bloc : il faut paginer ou interroger (C.8) |
| Sécurité réseau | Allocation de collections plafonnée à 65 536 entrées ; correctif en 26.1.2.44 | Les listes envoyées par le client doivent être bornées et validées ; le client ne fournit que des **intentions** |

### 1.5 Enseignements pour la stratégie C

La stratégie C est retenue par le brief. Voici ce qu'elle signifie concrètement, système par système, une fois les faits vérifiés.

| Système de la base | Décision proposée | Justification |
|---|---|---|
| Rendu, modèles Bedrock, Molang, pipeline d'assets | **Conserver** | Le plus gros actif technique et l'accès à un écosystème de packs de modèles existants |
| Enregistrement, items, blocs, blockentities, datagen | **Conserver** | Infrastructure neutre, sans dette de vision |
| Réseau (patrons), commandes, configuration | **Conserver en adaptant** | Bonnes fondations, mais le volume et la granularité changeront |
| API publique et événements | **Conserver avec compatibilité si possible** | Rupture = perte d'addons ; à arbitrer (D-02) |
| Compatibilité (Jade, JEI, Curios…) | **Conserver et étendre** | Attendu par les joueurs, peu coûteux |
| Agent LLM (`ai/`) | **Étudier, isoler, ne pas mettre au pouvoir** | Utile pour le dialogue et la narration ; dangereux comme planificateur |
| Profil et données d'entité | **Remplacer par un modèle de domaine** | Le profil attaché à l'entité ne survit pas à l'absence d'entité |
| Tâches terminales et gestionnaires d'entité | **Remplacer progressivement** | Ordres uniques, pas de collectif, pas de plan persistant |
| Emploi du temps (`MaidSchedule`) | **Absorber dans le système de routines** | Concept proche, mais par entité et sans priorités partagées |
| Brain vanilla et navigation | **Conserver comme couche d'exécution** | Réutiliser le pathfinding et les activités de Minecraft évite de réécrire le moteur |
| Comportements pondérés (inspiration FennecLib) | **Reprendre le concept, pas le code** | Idée utile, implémentation alpha non fiable |

**Ce qui n'existe pas dans la base et qui constitue le projet :** ordonnanceur central et budgets, simulation à niveaux de détail, mémoire épisodique, relations persistantes, personnalité influente, projets collectifs, contrats, réservations de ressources, reprise après sauvegarde, planification incrémentale, outillage de diagnostic. Aucun de ces systèmes n'a de précurseur utilisable dans les 1 523 fichiers. [FAIT]

### 1.6 Conséquence stratégique : trois façons de partir de la base

Le brief retient « partir d'une base Touhou Little Maid pertinente et fonctionnelle ». La vérification montre que ce point d'appui a un coût de suivi qu'il faut nommer avant de s'engager.

| Option | Description | Avantages | Conséquences |
|---|---|---|---|
| **C1 — Fork suivi** | Fork du dépôt 26.1 ; on retire l'identité Touhou, on garde le socle, on remplace les systèmes un par un dans le même dépôt | Un seul dépôt ; assets et rendu immédiatement disponibles ; migration progressive prouvable à chaque étape | Merge avec un amont actif (snapshots) ; risque de contamination d'identité ; dette de code métier conservée jusqu'à remplacement |
| **C2 — Fork gelé + extraction** | Fork gelé à un commit précis ; nouveaux modules Miyabi à côté ; le code hérité n'est modifié qu'en dernier recours, puis supprimé | Frontière nette entre hérité et neuf ; migration mesurable ; moins de merge | Duplication temporaire ; deux styles de code coexistent ; il faut un plan de sortie explicite par module |
| **C3 — Réimplémentation sélective** | Dépôt neuf ; on ne reprend de la base que ce qui est nécessaire, module par module, en réécrivant le reste | Architecture propre dès le départ ; aucun héritage involontaire | Coût le plus élevé sur le rendu et les assets ; perte de compatibilité avec les packs de modèles existants si le format n'est pas répliqué |

**[PROPOSITION]** C2, avec un gel daté et une liste de modules à extraire. C1 fait dépendre la vitesse du projet du rythme de l'amont. C3 jette l'actif le plus coûteux à reconstruire, le pipeline Bedrock/Molang.

**[QUESTION]** D-01 : ce choix est structurant et irréversible à court terme. Il appartient au porteur du projet. Le défaut proposé est C2, gelé au commit `73673c6` (§1.9).

### 1.7 Étape P-00 — validation obligatoire de la fondation technique

**Statut : NON EXÉCUTÉE.** [FAIT] Aucune des opérations ci-dessous n'a été réalisée dans le cadre de cette mission, qui est exclusivement documentaire. Le présent document définit donc la procédure, les preuves à conserver et les critères de sortie. Il ne déclare à aucun moment que la fondation fonctionne.

**Pourquoi cette étape existe.** La version 0.1 déduisait la faisabilité de la fondation de la lecture du dépôt et de ses fichiers de build. C'est insuffisant : un dépôt peut compiler chez son auteur et échouer ailleurs (version de JDK, dépôt Maven indisponible, dépendance binaire, assets manquants, mixins cassés). Tant que P-00 n'a pas produit de journal reproductible, **toute la stratégie C repose sur une hypothèse**. C'est l'hypothèse H-12 (annexe F).

**Ce que P-00 doit produire.** Un dossier de preuves horodaté, versionné avec le projet, contenant :

1. l'identité exacte de la source : URL, branche, **commit complet**, empreinte du contenu téléchargé ;
2. l'inventaire des licences et de la chaîne d'attribution (trois dépôts, pas un) ;
3. le journal de compilation complet, avec la version de JDK, de Gradle et de ModDevGradle ;
4. le journal de lancement d'un client et d'un serveur dédié, avec la liste des mods chargés ;
5. les captures ou transcriptions des interactions testées ;
6. le journal de sauvegarde et de rechargement ;
7. les anomalies observées, classées : bloquante, gênante, cosmétique ;
8. la conclusion : **validée**, **validée avec réserves**, ou **non validée**.

**Procédure.** [PROPOSITION] Les commandes sont indicatives et doivent être adaptées à l'environnement ; elles ne sont pas exécutées par ce document.

| # | Étape | Commande ou action | Preuve à conserver | Critère de réussite |
|---|---|---|---|---|
| 1 | Identifier la source | `git clone`, puis `git rev-parse HEAD` et `git status` | Commit, branche, sortie de `status` propre | Commit identique à celui du dossier de preuves |
| 2 | Inventorier les licences | Lecture de `LICENSE`, `gradle.properties`, fiche Modrinth, `git log --format` | Tableau des licences, liste des auteurs | Code MIT, assets CC BY-NC-SA, chaîne d'attribution complète |
| 3 | Vérifier les dépendances | Lecture de `build.gradle`, `settings.gradle` ; résolution Gradle | Liste des dépôts Maven, versions résolues | Toutes les dépendances se résolvent |
| 4 | Compiler | `./gradlew build` avec JDK 25 | Journal complet, durée, avertissements | Compilation réussie ; aucun avertissement bloquant non expliqué |
| 5 | Lancer un client | `./gradlew runClient` | Journal, menu principal, liste des mods | Le mod se charge sans erreur |
| 6 | Lancer un serveur dédié | `./gradlew runServer` puis arrêt propre | Journal serveur, `eula.txt`, monde créé | Démarrage, arrêt propre, aucun `Exception` non gérée |
| 7 | Faire apparaître une maid | Commande d'invocation ou objet prévu | Capture, entrée de journal | Entité créée, rendue, animée |
| 8 | Tester les interactions essentielles | Ordre de travail, suivi, changement de tâche, inventaire, équipement | Transcription, captures | Chaque interaction produit l'effet attendu |
| 9 | Sauvegarder et recharger | Quitter, relancer, ouvrir le monde | Journal, comparaison d'état | Aucune perte, aucun doublon d'entité |
| 10 | Vérifier le serveur dédié | Connexion d'un client au serveur | Journal des deux côtés | Aucune désynchronisation visible |
| 11 | Analyser les journaux | Recherche `ERROR`, `WARN`, `Exception`, `Mixin` | Extrait classé | Toutes les erreurs sont expliquées ou déclarées hors périmètre |

**Ce qui invalide P-00.** Une compilation qui échoue sans correctif documenté. Un lancement qui échoue. Une entité qui n'apparaît pas. Une sauvegarde qui perd l'état. Un serveur dédié qui ne démarre pas. Une dépendance qui ne se résout que par un dépôt privé. Dans ces cas, la stratégie C doit être réévaluée **avant** la phase R1, et non contournée par des correctifs opportunistes.

**Ce que P-00 ne prouve pas.** Elle ne prouve ni la performance, ni la compatibilité avec les addons existants, ni la qualité du code hérité. Ces points relèvent de P-14, P-13 et de la revue ciblée de la phase R1.

**Coût.** [HYPOTHÈSE] Classe S : une journée de travail pour un développeur qui connaît NeoForge, plus le temps de téléchargement des dépendances. Ce coût est faible au regard du risque qu'il lève.

### 1.8 Ce que la vérification du 12 décembre change

| Constat | Conséquence sur la conception | Effet sur les documents |
|---|---|---|
| Le dépôt 26.1 est inactif depuis le 24 août 2026 | Le gel est peu coûteux, mais la maintenance des montées NeoForge sera à notre charge | R-02 reformulé ; C2 renforcé |
| C'est un fork d'un fork | L'attribution doit couvrir trois dépôts | R-13 précisé ; politique de NOTICE |
| Aucune version stable 26.1, seulement des pré-versions | On ne peut pas promettre un socle « éprouvé par les joueurs » | P-00 devient la seule preuve admissible |
| Sept dépendances en `implementation` | La frontière de compatibilité doit être explicite | §1.2.1 ; modules M-11 et M-12 |
| Java 25, ModDevGradle 2.0.141 | Le socle de build est moderne, sans dette de Parchment | §1.4 ; arch. §2.6 |
| Aucune compilation exécutée | La faisabilité reste une hypothèse, pas un fait | §1.7 ; H-12 ; VAL-001 |

### 1.9 Ce qui est réellement bloquant : classification des décisions (A4)

La version 0.1 déclarait 7 décisions bloquantes sur 14. Cette classification était trop prudente : elle confondait « décision importante » et « décision qui empêche d'écrire du code ». Un système facultatif, comme le dialogue génératif ou la compatibilité des modèles Bedrock, ne doit pas paralyser l'architecture. La classification est donc refaite sur un critère unique : **que se passe-t-il si l'on prend le défaut et qu'on se trompe ?**

| Classe | Définition | Si le défaut est faux | Décisions |
|---|---|---|---|
| **B — Bloquante** | Le choix contraint le modèle de données ou le dépôt ; le changer après la phase R2 coûte une migration ou une réécriture | Coût élevé, mais migration possible et planifiée | D-01, D-04, D-13 |
| **I — Importante, reportable** | Le choix doit être tranché avant sa phase, mais un défaut sûr existe et il est documenté | Coût moyen, révision locale | D-02, D-03, D-06, D-08, D-09, D-10, D-11 |
| **P — Périphérique** | Le choix est isolé derrière un port ou un module ; il n'affecte ni le profil, ni l'ordonnanceur, ni les projets | Coût faible, remplacement du module | D-07, D-12, D-14 |
| **R — Réglage** | Le choix est un paramètre de conception, révisable sans architecture | Négligeable | D-05 |

**Défauts sûrs retenus.** Ils permettent de démarrer sans attendre, et chaque défaut est soit réversible, soit isolé.

| Réf. | Défaut proposé | Pourquoi il est sûr | Quand le réexaminer |
|---|---|---|---|
| D-01 | Fork gelé au commit `73673c6` (C2) | Réversible tant qu'aucun asset hérité n'est redistribué ; frontière nette entre hérité et neuf | Après P-00, porte G0 |
| D-04 | `SavedData` par monde, attachée à la maisonnée ; attache d'entité pour la présentation seule | Le profil survit à l'entité et au chunk ; remplaçable par un stockage par fichier si la taille pose problème | Après P-01 |
| D-13 | Maisonnée par joueur, propriété par UUID, permissions explicites | Le schéma prévoit le propriétaire dès le premier jour ; aucune migration nécessaire si le modèle change | Après P-01 |
| D-02 | Compatibilité partielle, ponts explicites, dépréciation annoncée | Aucun addon n'est cassé sans préavis ; l'API neuve n'est pas contrainte | Phase R13 |
| D-03 | Mort réversible et coûteuse, copie interdite | Le schéma prévoit un état de vie, pas une suppression | Phase R2 |
| D-06 | Aucun plafond dur, dégradation visible et configurable | C'est déjà la position du document (F.8) | Phase R12 |
| D-08 | Aucune simulation hors ligne | Le plus simple, le moins surprenant, le moins coûteux | Phase R13 |
| D-09 | Besoins désactivables, signalés | Confort sans casser la simulation | Phase R5 |
| D-10 | Mono-thread, threads pour calculs purs seulement | Aucun état partagé, donc aucun risque de corruption | Phase R12 |
| D-11 | Format ouvert documenté, import validé | Permet l'export sans figer le format | Phase R13 |
| D-07 | LLM en périphérie, désactivé par défaut | Aucun chemin de décision ne dépend de lui | Phase R10 |
| D-12 | Aucun service externe par défaut | Aucune dépendance réseau obligatoire | Phase R10 |
| D-14 | Compatibilité partielle du pipeline Bedrock, assets propres | Le rendu hérité suffit à démarrer | Après P-13 |
| D-05 | Apprentissage par pratique, désactivable | Paramètre, pas structure | Phase R6 |

**Règle d'escalade.** [PROPOSITION] Une décision de classe B qui n'est pas tranchée à la porte G0 bloque la phase R1. Une décision de classe I qui n'est pas tranchée à l'entrée de sa phase reçoit son défaut, et une entrée `DEC-xx` documente le défaut et la date de réexamen. Une décision de classe P ne bloque jamais rien : elle est traitée dans son module.

**Correction assumée par rapport à la 0.1.** L'annexe B ne comporte plus de colonne « Bloque : oui/non » binaire, mais une colonne « Classe » à quatre valeurs. La liste des décisions, elle, est inchangée : aucune décision n'a été supprimée pour rendre la planification plus confortable.

---
## Partie A — Vision produit

### A.1 Objectifs

**Objectif produit.** Donner au joueur une **petite communauté vivante** dans son monde : quelques compagnons qui ont une identité, des habitudes, des besoins, des relations entre eux et avec lui, et qui **prennent en charge des objectifs complexes** sans qu'il ait à les piloter à la main.

**Objectifs fonctionnels, par ordre de priorité.**

| Rang | Objectif | Ce que cela signifie concrètement | Critère de réussite |
|---|---|---|---|
| 1 | **Collectif** | Plusieurs compagnons travaillent sur un même objectif, se répartissent les tâches, se remplacent, reprennent après une interruption | Un projet de 3 sous-tâches mené par 3 compagnons aboutit sans intervention, y compris après un redémarrage du serveur |
| 2 | **Individualité persistante** | Chaque compagnon a un profil stable, une personnalité lisible, une mémoire de certains événements | Le joueur reconnaît deux compagnons au comportement, pas seulement au modèle |
| 3 | **Initiative encadrée** | Le compagnon agit sans ordre, dans les limites de ses besoins, capacités et règles | Aucune action absurde ou destructrice observée en 8 heures de jeu |
| 4 | **Lisibilité** | Le joueur comprend toujours pourquoi un compagnon fait ce qu'il fait | Le panneau de compagnon répond à « pourquoi ? » en une phrase |
| 5 | **Performance** | Des dizaines de compagnons sans dégradation perceptible | Budgets de la partie F respectés aux paliers 25 et 50 |
| 6 | **Extensibilité** | Métiers, objets, comportements ajoutables par datapack ou par addon | Un tiers ajoute un métier complet sans toucher au cœur |

**Objectifs techniques.**

- Domaine métier séparé du moteur de jeu, exécutable et testable hors de Minecraft.
- Autorité serveur stricte : le client n'envoie que des intentions, jamais un état.
- Tout état durable sérialisable, versionné et migrable.
- Aucune boucle par tick non budgétée.
- Aucune décision métier dans le code de rendu.

**Objectif communautaire.** Une API stable et documentée, un format de contenu ouvert (métiers, personnalités, projets, apparences), et un écosystème de modèles compatible avec le format Bedrock déjà utilisé par la base.

### A.2 Identité

**Nom de travail :** Miyabi Companion Next Generation. « Miyabi » (雅) évoque l'élégance, la grâce et l'accord — une esthétique de retenue, pas de surenchère.

**Promesse.** *« Une maisonnée qui vit, pas un inventaire de serviteurs. »*

**Ce que Miyabi est :**

- Un mod de **compagnons** (pas de servantes-objets), avec une esthétique propre, cohérente et non empruntée.
- Un **simulateur léger de vie collective** : besoins, relations, routines, projets.
- Un **outil de construction et d'organisation** : les compagnons exécutent des intentions de haut niveau.
- Un **bac à sable de comportements** : le joueur peut observer, comprendre, ajuster.

**Ce que Miyabi n'est pas :**

- Un reskin de Touhou Little Maid. Aucun personnage, aucun asset, aucun nom de la franchise Touhou.
- Un mod de combat de masse.
- Un jeu de gestion autonome : le joueur reste l'auteur des intentions.
- Un assistant conversationnel : le dialogue est un moyen, pas le produit.
- Un mod qui « joue à la place du joueur » : les projets sont des délégations révocables.

**Ton et esthétique.** [PROPOSITION] Retenue, matières naturelles, palette sobre, animations lisibles à petite échelle, sons discrets. La lisibilité prime sur la richesse : un compagnon doit être identifiable à 20 blocs et son activité compréhensible à 5.

**[QUESTION]** Q-01 : positionnement sur l'échelle « simulation » ↔ « compagnon de compagnie ». Un mod très simulé séduit une niche exigeante ; un mod très affectif séduit un public large. Le document propose un équilibre, mais le curseur est un choix de positionnement, pas d'architecture.

### A.3 Expérience de jeu recherchée

Trois boucles imbriquées, de durées très différentes.

| Boucle | Durée | Ce que le joueur fait | Ce que le jeu renvoie | Risque si raté |
|---|---|---|---|---|
| **Quotidien** | minutes | Il passe, il regarde, il corrige un détail, il répond à une demande | Des scènes : un compagnon qui range, un duo qui discute, un qui dort trop | Devient du bruit ou de la décoration |
| **Projet** | heures à jours | Il définit un objectif, une zone, des contraintes ; il suit ; il arbitre les blocages | Une progression visible, des comptes rendus, des imprévus gérés | Devient une file d'attente de tâches |
| **Relation** | semaines | Il vit avec eux, il offre, il partage des moments, il constate une évolution | Des préférences qui changent, des souvenirs évoqués, des tensions | Devient des compteurs de points |

**Moments signature recherchés.** [PROPOSITION] Ce sont les scènes qui doivent exister et être testables ; chacune est un critère d'acceptation quelque part dans la partie B.

1. Le joueur rentre de nuit : un compagnon a laissé une torche allumée à l'entrée et va se coucher.
2. Un compagnon abandonne une tâche de projet parce qu'il est épuisé, un autre reprend sa part sans intervention.
3. Deux compagnons qui s'apprécient travaillent côte à côte ; deux qui se supportent mal se répartissent les zones.
4. Après une absence longue, un compagnon mentionne un événement précis du passé partagé.
5. Le joueur annule un projet en cours : le plan s'arrête proprement, sans objet perdu ni bloc à moitié cassé.
6. Le joueur voit, dans le panneau d'un compagnon, la phrase « je range le champ nord ; trop fatigué pour continuer ».
7. Un projet de construction se termine, et le compte rendu nomme qui a posé quoi.

### A.4 Différences avec Touhou Little Maid

| Axe | Touhou Little Maid (vérifié) | Miyabi Companion Next Generation |
|---|---|---|
| Nature du compagnon | Entité avec données portées par l'entité (`ProfileData`, `TaskData`…) | Profil indépendant, l'entité n'est qu'une **projection** dans le monde |
| Unité d'action | Une tâche active par compagnon, choisie dans une liste | Une intention arbitrée parmi plusieurs sources, avec engagement et préemption |
| Coordination | Aucune structure collective identifiée | Projets, plans, contrats, réservations, réattribution |
| Mémoire | Mémoire de conversation pour l'agent LLM | Mémoire épisodique et relationnelle bornée, liée aux événements du monde |
| Personnalité | Non identifiée comme paramètre de décision | Paramètre explicite, lisible, modulant l'arbitrage |
| Absence du joueur | L'entité tick si chargée | Simulation à niveaux de détail, y compris hors ligne |
| Persistance du travail | L'état de la tâche est dans l'entité | Journal du projet, reprise vérifiée, réattribution |
| Identité visuelle | Personnages et assets Touhou | Assets propres, esthétique Miyabi |
| Public visé | Compagnon décoratif et utilitaire, contenu Touhou | Communauté qui organise et délègue |
| Moddabilité | API d'événements et d'extensions (74 fichiers) | API d'événements + contenu déclaratif (métiers, projets, personnalités) |

**Point de vigilance.** [HYPOTHÈSE] Une partie du public de la base attend un mod Touhou. Miyabi ne l'intéresse pas nécessairement. La stratégie de coexistence (D-01) doit tenir compte de ce public : coexister est souvent plus sûr que remplacer.

### A.5 Classification des fonctionnalités

**Fonctionnalités fondamentales** — sans elles, le produit n'existe pas.

| Id | Fonctionnalité | Partie |
|---|---|---|
| F-01 | Profil de compagnon persistant et indépendant de l'entité | B.1, C.7 |
| F-02 | Besoins évolutifs et satiété | B.2 |
| F-03 | Personnalité influant sur les décisions | B.3 |
| F-04 | Arbitrage unique d'intention (réflexe, survie, contrat, personnel) | D.5 |
| F-05 | Projet collectif : objectif, plan, contrats, exécution, suivi | E |
| F-06 | Répartition par compétence et disponibilité | E.6 |
| F-07 | Interruption et reprise, y compris après sauvegarde | E.9, E.13 |
| F-08 | Ordonnanceur central et budgets de calcul | C.6, F.3 |
| F-09 | Interface de gestion : compagnons, projets, suivi | G |
| F-10 | Synchronisation serveur → client bornée | C.8 |

**Fonctionnalités avancées** — elles font la différence, mais le produit tient debout sans elles dans une première version.

| Id | Fonctionnalité | Partie |
|---|---|---|
| F-11 | Mémoire épisodique avec oubli et saillance | B.6, D.9 |
| F-12 | Relations inter-compagnons et avec le joueur, avec évolution | B.7, D.10 |
| F-13 | Simulation à niveaux de détail hors écran | C.6, F.7 |
| F-14 | Compétences qui progressent par la pratique | B.4 |
| F-15 | Habitudes et routines personnelles | B.8 |
| F-16 | Coopération multi-acteurs sur une même action (porter à deux, construire à deux) | E.7 |
| F-17 | Réattribution avec passation de matériel et de réservation | E.10 |
| F-18 | Vérification d'achèvement par post-conditions | E.12 |
| F-19 | Comptes rendus de projet et registre des contributions | E.12 |
| F-20 | Vie quotidienne : repas, repos, loisirs, jeux, promenades | B.9 |
| F-21 | Tenues et apparences liées au métier et au contexte | B.13 |
| F-22 | Outillage d'explication (« pourquoi ? ») | D.13, G.12 |

**Fonctionnalités facultatives** — à évaluer, à ne pas laisser bloquer le reste.

| Id | Fonctionnalité | Intérêt | Coût/risque |
|---|---|---|---|
| F-23 | Dialogue génératif (LLM) pour la conversation et les comptes rendus | Fort en affect | Coût serveur, latence, sécurité, dépendance externe (D-12) |
| F-24 | Apprentissage de préférences par observation | Fort | Complexe, risque d'effet illisible |
| F-25 | Marché interne / troc entre compagnons | Moyen | Boucle économique à équilibrer |
| F-26 | Réputation du joueur auprès du groupe | Moyen | Peut punir sans expliquer |
| F-27 | Événements de vie (anniversaires, deuils, départs) | Fort en narration | Écriture et contenu lourds |
| F-28 | Multijoueur : maisonnées par joueur, permissions fines | Fort en serveur | Modèle d'autorité et conflits (C.9) |
| F-29 | Édition et partage de projets comme modèles exportables | Fort en communauté | Format public à geler |
| F-30 | Compagnons « dormants » sans entité, rendus à la demande | Fort en performance | Complexité de possession d'entité |

### A.6 Non-objectifs assumés

- Pas de contenu Touhou, ni allusion, ni compatibilité de personnage.
- Pas de service en ligne obligatoire, pas de télémétrie par défaut. **Le serveur dédié est pris en charge** (A.10) : c'est un mode de déploiement normal, pas une exception. La version 0.1 disait l'inverse ; c'était une contradiction avec F-28 et C.9, corrigée en 0.2.
- Pas de compatibilité multi-loaders dans la première version.
- Pas d'éditeur de modèles intégré au jeu : les modèles restent des ressources produites hors jeu.
- Pas de simulation de foule : au-delà d'un seuil, les compagnons sont simulés de façon abstraite, pas rendus.
- Pas de monde sans joueur : un monde n'évolue pas quand personne n'est connecté (choix de coût et de surprise, D-08).

### A.7 Publics et cas d'usage

| Public | Attente | Ce que Miyabi doit garantir |
|---|---|---|
| Joueur solo bâtisseur | Déléguer des chantiers répétitifs | Projets de construction et d'entretien crédibles |
| Joueur solo affectif | Des personnages qui existent | Identité, mémoire, relations lisibles |
| Serveur communautaire | Plusieurs joueurs, plusieurs maisonnées | Autorité, permissions, pas de grief par projet |
| Modpack | Ne pas écraser les autres mods | Budget, configuration, compatibilité |
| Créateur de contenu | Des scènes montrables | Moments signature, poses, tenues |
| Moddeur / datappackeur | Étendre sans casser | API et contenu déclaratif documentés |

### A.8 Critères de succès mesurables

| Critère | Mesure | Cible initiale | Statut |
|---|---|---|---|
| Projet multi-acteurs abouti | Scénario automatisé, 3 compagnons, 20 tâches | 100 % sans intervention | À valider (annexe D, P-03) |
| Reprise après redémarrage | Sauvegarde au milieu d'un projet, rechargement | 0 tâche perdue, 0 double consommation de ressource | À valider (P-07) |
| Absence d'action absurde | 8 h de jeu instrumenté, journal d'actions | 0 action destructive non demandée | À valider (P-08) |
| Lisibilité | Test utilisateur : « pourquoi fait-il ça ? » | Réponse trouvée en moins de 15 s | À valider (P-12) |
| Performance | 50 compagnons, 10 actifs, monde chargé | Budget partie F respecté | À valider (P-05) |
| Taille de sauvegarde | 50 profils + 3 projets | < 2 % de la taille du monde | À mesurer |
| Extensibilité | Ajout d'un métier par datapack seul | Aucune modification du cœur | À valider (P-10) |

### A.9 Risques de vision

| Risque | Description | Mitigation |
|---|---|---|
| Complexité illisible | Le joueur ne comprend pas ce que fait le système, donc le désactive | Lisibilité comme exigence de premier rang, outil « pourquoi » |
| Simulation contre plaisir | Plus de simulation = plus de chores | Les besoins créent des scènes, pas des pénalités |
| Promesse non tenue | Un « projet » qui n'est qu'une file de tâches | Définition stricte du projet (E.1), critères d'acceptation |
| Public mal identifié | Le public Touhou n'est pas le public Miyabi | Coexistence possible (D-01), communication honnête |
| Sur-ingénierie | Une architecture magnifique, aucun contenu | Tranches verticales dès la phase 2 (H) |
| Attente de temps réel | Le joueur attend une réaction immédiate là où le système réfléchit par paliers | Latence de décision explicitement budgétée et masquée par des actions immédiates |

### A.10 Multijoueur, propriété et serveur dédié (A3)

Cette section lève une ambiguïté de la version 0.1 : le document parlait de serveur dédié à la fois comme non-objectif (A.6) et comme exigence (F-28, C.9). La position retenue est la suivante.

**Trois modes, une seule architecture.**

| Mode | Ce qui tourne | Exigence |
|---|---|---|
| Solo | Client intégré, serveur local | Aucune fonction ne doit dépendre d'un service externe |
| LAN | Serveur local partagé | Mêmes règles de propriété que le dédié, sans configuration supplémentaire |
| Serveur dédié | Serveur sans interface graphique | Aucune classe cliente chargée côté serveur ; configuration par monde ; commandes opérateur |

**Autorité et propriété.** [PROPOSITION]

- Le serveur est la seule autorité. Aucun état métier n'est calculé sur le client (PR-3).
- Un compagnon appartient à **une maisonnée**, jamais à deux. La maisonnée est identifiée par un `HouseholdId` stable ; son propriétaire est un UUID de joueur.
- Le propriétaire peut déléguer des droits sans transférer la propriété.
- Un compagnon sans entité (dormant) conserve son propriétaire et ses droits : la propriété ne dépend pas de la présence.
- Un joueur qui quitte le serveur ne perd pas sa maisonnée ; ses compagnons passent en dormance après un délai de grâce.

**Matrice de permissions.** [PROPOSITION] Cinq rôles, sept actions. Le détail d'implémentation est en `ARCHITECTURE_TECHNIQUE_MIYABI_NEXT_GEN.md` §16.

| Action | Propriétaire | Membre de confiance | Membre | Visiteur | Opérateur |
|---|---|---|---|---|---|
| Voir les compagnons et les projets | Oui | Oui | Oui | Résumé | Oui |
| Donner un ordre direct | Oui | Oui | Oui | Non | Oui |
| Créer un projet | Oui | Oui | Sur validation | Non | Oui |
| Valider un projet destructif | Oui | Non | Non | Non | Oui |
| Réattribuer un contrat | Oui | Oui | Non | Non | Oui |
| Voir la mémoire détaillée | Oui | Non | Non | Non | Sur justification |
| Libérer ou transférer un compagnon | Oui | Non | Non | Non | Oui |

**Interactions entre maisonnées.** [PROPOSITION] Aucun partage implicite. Trois mécanismes seulement : l'invitation à un projet, le prêt temporaire d'un compagnon avec date de retour, et l'aide spontanée entre compagnons de maisonnées amies. Un projet inter-maisonnées nomme un propriétaire unique ; en cas de conflit, le propriétaire tranche et l'opérateur arbitre. Les réservations de ressources sont **par monde**, pas par maisonnée : deux maisonnées ne peuvent pas réserver le même conteneur en même temps.

**Contraintes du serveur dédié.** [PROPOSITION]

1. Aucune référence à une classe cliente dans le code commun. Vérifiable par compilation et par revue des imports.
2. Configuration par monde (`serverconfig`), pas par client.
3. Aucun appel réseau sortant par défaut (D-12) : un serveur sans accès Internet doit fonctionner.
4. Budget de tick indépendant du nombre de joueurs connectés.
5. Journalisation par joueur et par maisonnée pour le support.
6. Taille de sauvegarde surveillée : un serveur communautaire peut héberger plusieurs maisonnées (scénario S5).
7. Commandes opérateur : inspection, réparation, libération forcée d'une réservation, mise en quarantaine d'un profil.

**Déconnexion, rechargement, changement de dimension.** Le profil survit dans tous les cas. L'entité peut disparaître sans perte : c'est la propriété qui rend le multijoueur et le rechargement traitables par le même mécanisme (M-02, §3 de l'architecture).

**Critères d'acceptation (CA-MP).**

| Id | Critère | Vérification |
|---|---|---|
| CA-MP-01 | Deux joueurs ne peuvent pas posséder le même compagnon | Test d'intégration, P-01 |
| CA-MP-02 | Un joueur non autorisé ne peut pas donner d'ordre | Test de permissions |
| CA-MP-03 | Un serveur dédié démarre sans client et sans accès réseau sortant | P-00, étape 6 |
| CA-MP-04 | La déconnexion d'un propriétaire ne détruit aucun profil ni projet | Scénario de reconnexion |
| CA-MP-05 | Deux maisonnées ne réservent pas le même conteneur | Test de contention, P-11 |
| CA-MP-06 | Aucune classe cliente n'est chargée côté serveur | Analyse des imports en intégration continue |

### A.11 Classification et statut des exigences (A5)

Le brief demande de ne plus mélanger exigences, propositions, hypothèses, objectifs et questions. La classification suivante est utilisée dans les trois documents.

| Classe | Définition | Où elle vit | Comment elle est vérifiée | Préfixe |
|---|---|---|---|---|
| **EF** — Exigence fonctionnelle | Ce que le produit doit faire, observable en jeu | Ce document, parties A et B | Critère d'acceptation, scénario en jeu | `F-xx`, `CA-Sxx-nn` |
| **ENF** — Exigence non fonctionnelle | Performance, fiabilité, sécurité, compatibilité, testabilité | Ce document, F et A.10 | Mesure, test automatisé, revue | `ENF-xx` |
| **PA** — Proposition d'architecture | Une façon recommandée d'organiser le logiciel | `ARCHITECTURE_TECHNIQUE` | Revue, prototype | `M-xx`, `DEC-xx` |
| **HT** — Hypothèse technique | Un fait plausible non démontré, dont dépend une décision | Annexe F | Prototype ou mesure | `H-xx` |
| **OLT** — Objectif à long terme | Une ambition qui guide sans contraindre la première version | Cette section | Revue de vision | `OLT-xx` |
| **QO** — Question ouverte | Un arbitrage réservé au porteur du projet | Annexe E | Décision écrite | `Q-xx`, `D-xx` |

**Vocabulaire normatif.** Trois niveaux seulement, pour éviter les formulations ambiguës : **DOIT** (obligatoire, critère vérifiable), **DEVRAIT** (attendu, écart à justifier), **PEUT** (facultatif, ne bloque aucune porte). Le vocabulaire est celui de la RFC 2119, sans prétendre à une normalisation supérieure.

**Exigences non fonctionnelles.** Elles sont peu nombreuses mais elles portent les décisions d'architecture.

| Id | Exigence | Niveau | Vérification |
|---|---|---|---|
| ENF-01 | Le coût du mod par tick reste sous l'enveloppe définie en F.3 dans le scénario S3 | DOIT | P-05, mesure instrumentée |
| ENF-02 | Le domaine s'exécute et se teste sans Minecraft | DOIT | P-14, intégration continue |
| ENF-03 | Toute décision est reproductible à graine et état égaux | DOIT | Test de déterminisme |
| ENF-04 | Aucune perte d'état après sauvegarde, rechargement ou plantage | DOIT | P-01, P-07 |
| ENF-05 | Aucun travail non borné dans le tick | DOIT | Revue et test de budget |
| ENF-06 | Le serveur dédié fonctionne sans client ni réseau sortant | DOIT | P-00, CA-MP-03 |
| ENF-07 | Le client ne fournit que des intentions validées | DOIT | Revue de sécurité, tests de payload |
| ENF-08 | Un payload reste sous la limite NeoForge, listes bornées | DOIT | Tests de sérialisation |
| ENF-09 | La sauvegarde reste sous 2 % de la taille du monde à 50 profils | DEVRAIT | Mesure P-01 |
| ENF-10 | Aucune régression de performance de plus de 20 % au p99 entre deux phases | DOIT | Banc d'essai F.6 |
| ENF-11 | Le produit échoue proprement : quarantaine, message, aucune corruption | DOIT | Tests de panne |
| ENF-12 | Aucun import de type Minecraft dans les modules de domaine | DOIT | Compilation, règle de dépendance |
| ENF-13 | L'interface reste utilisable sans souris, avec texte lisible et contraste suffisant | DEVRAIT | Revue d'accessibilité |
| ENF-14 | Toutes les chaînes visibles sont traduisibles | DOIT | Inventaire des clés |
| ENF-15 | L'API publique est versionnée et dépréciée explicitement | DEVRAIT | Revue R13 |
| ENF-16 | La dégradation est visible et réversible | DOIT | Scénarios de charge |
| ENF-17 | Aucun plafond de population dur | DOIT | Revue de configuration |
| ENF-18 | Les journaux suffisent à diagnostiquer un problème sans profileur | DEVRAIT | Revue de support |
| ENF-19 | Aucun appel réseau obligatoire | DOIT | Test hors ligne |
| ENF-20 | Les licences et attributions sont tracées par module | DOIT | NOTICE vérifié en R13 |
| ENF-21 | Aucun état métier partagé entre threads | DOIT | Revue de concurrence |
| ENF-22 | Les migrations de schéma sont testées de bout en bout | DOIT | Jeu de données historiques |
| ENF-23 | Le produit reste jouable sans les fonctions facultatives | DOIT | Test de configuration minimale |
| ENF-24 | Les commandes de diagnostic sont accessibles sans privilège de triche | DEVRAIT | Revue de permissions |

**Classement des fonctionnalités existantes.** Aucune fonctionnalité n'est retirée. Le classement dit seulement à quel titre elle engage le projet.

| Id | Classe | Niveau | Vérification principale |
|---|---|---|---|
| F-01 à F-10 | EF | DOIT | Portes G0 à G8 |
| F-11 à F-22 | EF | DEVRAIT | Portes G7 à G11 |
| F-23 à F-30 | EF | PEUT | Portes G10 à G13 |

**Objectifs à long terme.** Ils ne conditionnent aucune porte et ne doivent pas être utilisés pour refuser une tranche verticale.

| Id | Objectif | Pourquoi il reste un objectif et non une exigence |
|---|---|---|
| OLT-01 | Des centaines de compagnons sur un serveur | Dépend de mesures non encore réalisées et du matériel |
| OLT-02 | Un compagnon qui apprend vraiment de son histoire | Dépend de P-09 et d'un équilibre de jeu non démontré |
| OLT-03 | Une vie sociale riche entre maisonnées | Dépend du multijoueur et d'un contenu d'écriture lourd |
| OLT-04 | Un écosystème de contenu communautaire | Dépend d'un format stable, donc d'une 1.0 |
| OLT-05 | Une narration émergente de qualité littéraire | Dépend d'un choix éditorial et de moyens d'écriture |
| OLT-06 | Une compatibilité large avec les packs de modèles existants | Dépend de P-13 et du droit d'usage des assets |

**Règle de lecture pour la suite.** Une phrase de ce document qui commence par « il faut » et qui ne porte pas de préfixe d'exigence est une explication, pas une obligation. Seuls les `F-xx`, `ENF-xx` et `CA-xx` engagent une vérification.

---
## Partie B — Catalogue fonctionnel

### B.0 Format des fiches

Chaque système porte un identifiant `S-xx`, une priorité (`F` fondamental, `A` avancé, `O` optionnel) et une fiche à champs fixes.

| Champ | Contenu attendu |
|---|---|
| Description | Ce que le système fait, en une phrase et en détail |
| Objectif | Le problème de jeu résolu, et pour qui |
| Fonctionnement attendu | Les règles, les états, les transitions, les paramètres visibles |
| Interactions | Les systèmes qui lisent ou écrivent dedans |
| Cas particuliers | Ce qui casse ou dégénère, et la règle prévue |
| Critères d'acceptation | Vérifiables, numérotés `CA-Sxx-nn` |
| Dépendances fonctionnelles | Ce qui doit exister avant |

Les critères d'acceptation sont écrits de façon testable, mais restent au niveau comportemental : ils ne présument pas de l'implémentation.

### B.1 S-01 — Identité et profil du compagnon (F)

**Description.** Chaque compagnon possède une identité stable — identifiant, nom, apparence, profil — qui existe indépendamment de son entité dans le monde. L'entité est une **représentation** du profil à un endroit donné ; le profil est la vérité.

**Objectif.** Permettre à un compagnon de survivre à l'absence de chunk chargé, à la mort, au transport par objet, au changement de dimension, et à un redémarrage du serveur, sans perte de continuité.

**Fonctionnement attendu.**

- Le profil contient : identifiant immuable, nom et surnoms, apparence (modèle, tenue, couleurs), traits de personnalité, compétences, besoins, humeurs, souvenirs, relations, appartenance à une maisonnée, état courant.
- Le profil a un **cycle de vie** : créé, actif, inactif (dormant), décédé, parti. Un profil décédé reste consultable (registre) mais n'agit plus.
- L'entité porte une **référence** au profil, pas une copie de son contenu complet. Ce qui est dupliqué doit être explicitement dupliqué, avec une règle de réconciliation.
- Un profil peut exister **sans entité** : compagnon endormi hors simulation, en déplacement abstrait, ou en attente de réapparition.
- Au plus une entité active par profil. Cette unicité est vérifiée à chaque chargement.

**Interactions.** Tous les autres systèmes lisent le profil. La persistance (C.7) l'écrit. Le réseau (C.8) en diffuse une vue partielle.

**Cas particuliers.**

| Cas | Règle prévue |
|---|---|
| Entité tuée mais profil vivant | Le profil passe en état « décédé » ou « disparu » selon la règle de mort choisie (D-03) ; l'inventaire est traité selon la politique de dépôt |
| Deux entités prétendant au même profil | La première revendication gagne ; la seconde est dissoute et journalisée ; alerte de diagnostic |
| Changement de dimension | Le profil est conservé ; l'entité est recréée ; les réservations de ressources hors dimension sont libérées |
| Compagnon transporté comme objet | Le profil reste actif ; l'entité est retirée ; le profil est marqué « porté » et ne simule pas |
| Monde copié (sauvegarde manuelle) | Les identifiants restent valides dans la copie ; aucun identifiant lié à l'instance de serveur |
| Compagnon donné à un autre joueur | Changement de propriétaire explicite, journalisé ; les relations avec l'ancien propriétaire ne sont pas effacées |

**Critères d'acceptation.**

- `CA-S01-01` : un compagnon déplacé de 3 000 blocs puis ramené conserve besoins, souvenirs et relations à l'identique.
- `CA-S01-02` : après `/reload` et redémarrage, aucun profil n'a d'identifiant dupliqué.
- `CA-S01-03` : un profil sans entité est consultable dans le registre et affiche « inactif ».
- `CA-S01-04` : la suppression d'une entité ne supprime jamais le profil sans une action explicite et confirmée.

**Dépendances.** Modèle de domaine (C.3), persistance (C.7).

### B.2 S-02 — Besoins (F)

**Description.** Chaque compagnon a un petit ensemble de besoins qui évoluent dans le temps et modulent ses décisions. Les besoins ne sont pas des jauges de survie punitive : ce sont des **générateurs de scènes** et des **contraintes de disponibilité**.

**Objectif.** Donner une raison interne aux actions, créer de la variété quotidienne, et fournir un mécanisme naturel d'interruption d'un projet.

**Fonctionnement attendu.** [PROPOSITION]

| Besoin | Évolution | Sources de satisfaction | Effet sur la décision | Si négligé |
|---|---|---|---|---|
| **Repos** | Croît avec l'activité et l'heure ; décroît au lit | Dormir, s'asseoir, temps calme | Réduit l'acceptation de contrats longs ; augmente le poids du repos | Baisse de vitesse et de qualité de travail, refus de tâches |
| **Nourriture** | Croît avec le temps et l'effort | Repas, cultures, cuisine | Recherche de nourriture, préférence de repas | Travail ralenti, refus des tâches physiques |
| **Hygiène** | Croît lentement, plus vite après certains travaux | Bain, eau, pluie (avec humeur) | Retour au point d'eau, humeur | Humeur, relations, refus de certaines tâches sociales |
| **Social** | Croît avec l'isolement | Discussion, jeu, repas partagé, proximité d'un ami | Recherche de compagnie, invitation | Humeur, retrait |
| **Occupation** | Croît sans tâche | Travail utile, artisanat, loisir productif | Accepte plus facilement un contrat | Ennui, comportements de substitution |
| **Sécurité** | Croît avec la menace perçue | Abri, lumière, groupe, distance au danger | Priorité de fuite ou de regroupement | Fuite, refus de zone, stress |

- Chaque besoin a une **valeur normalisée**, une **vitesse** dépendant du profil et du contexte, un **seuil de gêne** et un **seuil de détresse**.
- La satisfaction est **contextuelle** : un lit à deux pas vaut mieux qu'un lit à 200 blocs ; un repas cuisiné vaut mieux qu'une pomme ; un bain chaud vaut mieux qu'un ruisseau.
- Les besoins **ne bloquent pas** une action en cours ; ils en modifient l'acceptation et produisent une demande d'interruption (D.5).
- Les vitesses sont **modulées par la personnalité** (un compagnon diligent tolère plus de fatigue ; un compagnon casanier cherche plus vite le repos).

**Interactions.** Personnalité (B.3), arbitrage (D.5), routines (B.8), projets (E, via l'acceptation de contrat), interface (G.7), performance (calcul paresseux, F.7).

**Cas particuliers.**

| Cas | Règle |
|---|---|
| Aucun lit disponible | Recherche d'un substitut (banc, herbe, intérieur) ; dégradation de la qualité du repos |
| Nuit sans abri | Recherche d'abri ; si aucun, repos de mauvaise qualité, humeur en baisse |
| Compagnon en mission lointaine | Les besoins évoluent quand même, mais le retour est planifié avant la détresse |
| Compagnon dormant sans entité | Les besoins évoluent en temps abstrait, avec un plafond de dérive pour éviter des situations absurdes au retour |
| Joueur qui empêche le repos | Aucune punition mécanique ; le compagnon exprime un refus |
| Mode « sans besoins » (option de confort) | Les besoins restent simulés mais ne modulent plus l'acceptation ; choix de configuration (D-09) |

**Critères d'acceptation.**

- `CA-S02-01` : un compagnon laissé sans ordre 30 minutes de jeu satisfait ses besoins seul et revient à une activité spontanée.
- `CA-S02-02` : un besoin en détresse interrompt un contrat long, et le projet enregistre l'interruption avec son motif.
- `CA-S02-03` : les besoins d'un compagnon non chargé évoluent sans provoquer de détresse immédiate à son retour.
- `CA-S02-04` : désactiver l'influence des besoins ne provoque aucune erreur et ne bloque aucun projet.

**Dépendances.** Profil, horloge de simulation, perception minimale (lit, eau, nourriture).

### B.3 S-03 — Personnalité (F)

**Description.** Un ensemble de traits stables, exprimés en valeurs continues, qui modulent les seuils, les poids et le rythme des décisions. La personnalité n'est pas un texte descriptif : elle a des effets mesurables et lisibles.

**Objectif.** Rendre deux compagnons réellement différents sans dupliquer de la logique, et donner au joueur une lecture stable pour anticiper.

**Fonctionnement attendu.** [PROPOSITION] Traits proposés, tous normalisés :

| Trait | Effet principal | Exemple d'effet concret |
|---|---|---|
| Diligence | Poids du travail, tolérance à la fatigue | Continue un chantier plus longtemps avant de se plaindre |
| Prudence | Tolérance au risque, seuil de fuite | Recule devant un creeper, refuse une zone sombre |
| Sociabilité | Poids des activités sociales | Cherche la compagnie pendant les pauses |
| Curiosité | Poids de l'exploration, de l'observation | Va voir un bruit, examine un nouvel objet |
| Ordre | Préférence pour le rangement, la propreté | Range les coffres, replace les objets tombés |
| Tempérament | Vitesse d'humeur, récupération | S'énerve vite, se calme vite (ou l'inverse) |
| Générosité | Partage, priorité aux autres | Donne sa part de nourriture |
| Autonomie | Résistance à l'ordre, initiative | Propose des actions, conteste une répartition |

- Les traits sont **tirés à la création** dans des bornes, avec un profil de distribution par « origine » (culture, maison, recrutement).
- Les traits **évoluent très lentement** (voir B.4) et seulement par événements marquants ; une dérive non contrôlée rend le personnage illisible.
- Les traits se **combinent** dans des profils nommés lisibles (« soigneuse », « casanière », « tête brûlée ») : le joueur voit des catégories, le moteur utilise des nombres.

**Interactions.** Besoins (vitesses, seuils), arbitrage (poids), relations (affinités), projets (acceptation, préférence de rôle), mémoire (saillance), interface (affichage qualitatif).

**Cas particuliers.** Contradiction entre traits (prudence haute + curiosité haute) : la résolution par utilité tranche, et l'explication doit être capable de nommer les deux traits. Personnalité extrême : des bornes dures empêchent un compagnon inutilisable (refus systématique) et un compagnon sans caractère.

**Critères d'acceptation.**

- `CA-S03-01` : deux compagnons avec des traits opposés, placés dans la même situation, produisent des décisions différentes au moins une fois sur trois.
- `CA-S03-02` : l'interface expose la personnalité sans afficher de nombres bruts par défaut.
- `CA-S03-03` : aucun profil généré ne rend un compagnon incapable d'accomplir au moins un métier de base.

**Dépendances.** Modèle de profil, arbitrage.

### B.4 S-04 — Capacités et compétences (F/A)

**Description.** Deux notions distinctes, souvent confondues, et qu'il faut séparer.

- **Capacité** : ce que le compagnon *peut* faire (déblocage binaire). Exemple : savoir nager, utiliser un arc, poser un bloc, cuisiner, lire un plan de construction.
- **Compétence** : ce qu'il fait *mieux* avec la pratique (niveau continu). Exemple : vitesse de minage, précision de construction, qualité du repas, rendement agricole.

**Objectif.** Permettre la répartition du travail (les capacités filtrent les contrats) et la progression (les compétences rendent l'investissement visible).

**Fonctionnement attendu.**

- Les capacités sont **acquises** par objets, par apprentissage, par événements, ou dès la création ; elles sont **visibles** et **opposables** au joueur.
- Les compétences progressent par **pratique réelle**, avec rendements décroissants et plafond par capacité.
- Une compétence élevée **ne doit pas** rendre un compagnon indispensable : le projet doit rester faisable par un autre, plus lentement.
- Les compétences modulent : durée d'action, taux de réussite, qualité du résultat, probabilité d'incident.

**Interactions.** Attribution de contrat (filtre + score), besoins (effort), relations (estime pour un expert), interface (progression), projets (estimation de durée).

**Cas particuliers.** Une capacité manquante n'est jamais un échec silencieux : elle produit une demande (« il me faut un outil ») ou un constat (« je ne sais pas faire »). Un compagnon peut **apprendre** une capacité si le projet le prévoit (temps d'apprentissage) — option A, D-05.

**Critères d'acceptation.**

- `CA-S04-01` : un projet nécessitant une capacité absente produit un motif de blocage explicite, pas une boucle d'échec.
- `CA-S04-02` : 10 répétitions d'une même tâche produisent une progression mesurable et plafonnée.
- `CA-S04-03` : un projet prévu pour un expert reste réalisable par un débutant, avec un temps supérieur et une qualité inférieure.

**Dépendances.** Profil, registre de métiers, projet.

### B.5 S-05 — Humeur et émotions (A)

**Description.** Un état affectif de court terme, dérivé des besoins, des événements et des relations, qui colore l'expression et module légèrement les décisions.

**Objectif.** Donner de la réactivité visible sans créer un second système de décision.

**Fonctionnement attendu.** [PROPOSITION] Modèle à deux axes (valence, activation) plus un petit nombre d'émotions nommées (joie, fatigue, inquiétude, contrariété, contentement) dérivées par règles.

- L'humeur **ne décide pas** : elle module des poids (bornés) et l'expression (animation, sons, texte).
- Elle se **décroît** vers une ligne de base propre au profil.
- Les événements marquants créent un **pic** puis une **trace** dans la mémoire (B.6).

**Interactions.** Besoins, relations, mémoire, interface, animations.

**Cas particuliers.** Éviter les boucles : une humeur négative ne doit pas dégrader les besoins, qui dégradent l'humeur. Le couplage est **unidirectionnel** : besoins → humeur, jamais l'inverse au-delà d'un facteur borné.

**Critères d'acceptation.**

- `CA-S05-01` : aucune boucle de rétroaction ne peut produire une humeur qui s'effondre indéfiniment sans événement.
- `CA-S05-02` : l'humeur est visible dans l'interface et cohérente avec les événements récents.

**Dépendances.** Besoins, relations, mémoire.

### B.6 S-06 — Mémoire (A)

**Description.** Une mémoire bornée de certains épisodes, avec encodage, saillance, consolidation et oubli. Ce n'est pas un journal exhaustif.

**Objectif.** Permettre des références au passé crédibles (« la fois où le creeper… »), des préférences apprises, des relations nourries par l'histoire commune — sans faire grossir la sauvegarde sans limite.

**Fonctionnement attendu.** [PROPOSITION]

| Type | Contenu | Durée | Exemple |
|---|---|---|---|
| **Épisodique** | Un événement daté, avec lieu, participants, valence | Jours à semaines de jeu | « Le joueur m'a soignée après la chute » |
| **Sémantique** | Un fait appris sur le monde ou une personne | Longue | « Le coffre de fer est dans la réserve » |
| **Relationnelle** | Un résumé d'histoire avec une entité | Longue, mise à jour | « Mon frère de chantier » |
| **Procédurale** | Une préférence de méthode | Longue | « Préfère récolter de nuit » |

- **Saillance** à l'encodage : nouveauté, intensité, implication du joueur, lien avec un besoin.
- **Consolidation** : les souvenirs saillants ou répétés deviennent des résumés ; les détails sont perdus.
- **Oubli** : budget par compagnon (nombre d'entrées et taille), éviction des entrées les moins saillantes et les plus anciennes.
- **Rappel** : par index (entité, lieu, type, période), jamais par balayage complet.

**Interactions.** Arbitrage (préférences), relations, dialogue, interface (journal du compagnon), persistance (budget de taille).

**Cas particuliers.**

| Cas | Règle |
|---|---|
| Souvenir d'une entité morte | Conservé comme fait historique, ne crée pas de cible |
| Souvenir faux après restauration | Interdit : un souvenir référence des identifiants, pas des instances ; un identifiant inconnu est marqué « disparu » |
| Compagnon qui change de monde | Les souvenirs de lieux d'un autre monde sont conservés mais inutilisables |
| Mémoire pleine | Éviction, jamais blocage ; les souvenirs « clés » sont protégés |

**Critères d'acceptation.**

- `CA-S06-01` : après 20 heures de jeu, la mémoire d'un compagnon reste sous le budget fixé (C.7).
- `CA-S06-02` : un compagnon fait référence à un événement saillant vieux de plusieurs jours, une fois sur N interactions sociales, avec un taux configurable.
- `CA-S06-03` : aucun souvenir ne référence une instance d'entité : seulement des identifiants.
- `CA-S06-04` : la restauration d'une sauvegarde ne crée pas de souvenir en double.

**Dépendances.** Profil, événements du monde, persistance.

### B.7 S-07 — Relations (A)

**Description.** Un graphe de relations orientées entre compagnons, et entre compagnons et joueurs. Les relations évoluent par événements, proximité, coopération et conflits.

**Objectif.** Produire de la dynamique sociale lisible : affinités, tensions, groupes, et des effets concrets sur la répartition du travail.

**Fonctionnement attendu.** [PROPOSITION]

| Dimension | Sens | Sources | Effet |
|---|---|---|---|
| **Affinité** | Plaisir à être ensemble | Proximité, repas partagés, jeux, travail commun réussi | Préférence de coéquipier, humeur en présence |
| **Confiance** | Fiabilité perçue | Promesses tenues, aide reçue, travail partagé | Délégation, acceptation d'un rôle subordonné |
| **Estime** | Compétence reconnue | Résultats, expertise | Choix de référent, fierté |
| **Tension** | Conflit latent | Concurrence de ressources, échecs attribués, contrariétés | Évitement, refus de coopérer, incidents |

- Les relations sont **asymétriques** : A peut apprécier B sans réciprocité.
- Elles se **décroissent** vers un neutre propre au profil ; aucun point de relation ne se fige.
- Elles sont **bornées** : un compagnon ne peut pas devenir hostile au point de bloquer un projet (au pire, il évite).
- Les relations **modulent** l'attribution : affinité et confiance servent de critère secondaire, jamais de critère premier devant la capacité.

**Interactions.** Attribution (E.6), vie quotidienne (B.9), mémoire, interface (G.11).

**Cas particuliers.** Relation avec un joueur absent longtemps : décroissance lente, pas d'oubli. Compagnon décédé : relation convertie en souvenir. Conflit sur un projet critique : le système doit pouvoir **imposer** la coopération (mode « ordre du joueur ») en le signalant.

**Critères d'acceptation.**

- `CA-S07-01` : deux compagnons travaillant ensemble 3 jours de jeu voient leur affinité augmenter de façon mesurable.
- `CA-S07-02` : un conflit ne bloque jamais un projet validé par le joueur ; il change l'attribution ou produit un rapport.
- `CA-S07-03` : l'interface montre les relations sans révéler de nombres bruts par défaut.

**Dépendances.** Mémoire, événements sociaux, projet.

### B.8 S-08 — Habitudes et routines (A)

**Description.** Des préférences temporelles et spatiales stables : heures de lever, ordre des activités, lieux favoris, habitudes acquises par répétition.

**Objectif.** Rendre le quotidien prévisible et économique en calcul (une routine connue coûte moins cher qu'une décision).

**Fonctionnement attendu.**

- Une **routine** est une séquence souple d'activités avec fenêtres horaires, pas un planning rigide.
- Les routines se **forment** par répétition (le compagnon fait souvent la même chose au même moment) et peuvent être **demandées** par le joueur.
- Une routine est **interruptible** : elle produit des intentions de faible priorité.
- Un compagnon sans routine en développe une ; un joueur peut en fixer une (comme l'emploi du temps existant dans la base, mais avec priorités et souplesse).

**Interactions.** Besoins, arbitrage, projets (un projet peut préempter une routine), interface.

**Critères d'acceptation.**

- `CA-S08-01` : un compagnon sans routine en acquiert une lisible en 3 jours de jeu.
- `CA-S08-02` : une routine n'empêche jamais l'exécution d'un projet prioritaire.
- `CA-S08-03` : la routine fixée par le joueur est respectée à 80 % des occasions, hors urgences.

**Dépendances.** Besoins, horloge, mémoire procédurale.

### B.9 S-09 — Vie quotidienne et interactions sociales (F/A)

**Description.** Les activités qui ne produisent rien de « utile » mais qui font exister la communauté : repas, repos, discussions, jeux, promenades, observation, petites tâches d'entretien.

**Objectif.** Le brief l'exige : ce ne sont pas des décorations, elles participent à la simulation (besoins, relations, humeur, mémoire).

**Fonctionnement attendu.**

| Activité | Déclencheur | Effet | Interaction |
|---|---|---|---|
| Repas | Faim, heure, présence d'autres | Satisfait la faim, humeur, relation si partagé | Peut être cuisiné, donc produit |
| Repos | Fatigue, nuit | Récupération | Lit, chaise, sol |
| Discussion | Besoin social, proximité | Affinité, mémoire, information | Peut transmettre un fait (rumeur) |
| Jeu | Ennui, présence d'un ami | Humeur, affinité | Plateau, balle, devinettes |
| Promenade | Curiosité, beau temps | Découverte, humeur | Perception |
| Entretien | Ordre, habitude | Propreté, rangement | Objets au sol, coffres |
| Observation | Curiosité | Information, mémoire | Fenêtre, colline |
| Sieste au soleil | Fatigue + beau temps | Repos de qualité moyenne | Élément de scène fort |

**Cas particuliers.** Un compagnon seul ne peut pas discuter : il doit exister des substituts (animal, objet, soi-même) pour éviter un blocage de besoin. Les activités sociales ne doivent pas créer de files d'attente visibles.

**Critères d'acceptation.**

- `CA-S09-01` : dans un groupe de 4 compagnons laissés 2 jours, au moins 3 types d'activités sociales spontanées sont observées.
- `CA-S09-02` : aucune activité sociale ne bloque un besoin critique plus de 5 minutes de jeu.
- `CA-S09-03` : les activités sont visibles dans le journal du compagnon et dans l'interface de suivi.

**Dépendances.** Besoins, relations, perception, animations.

### B.10 S-10 — Inventaire, équipement et logistique (F)

**Description.** Ce que le compagnon porte, ce qu'il utilise, comment il échange avec les conteneurs, comment il transporte entre deux points.

**Objectif.** Rendre les projets matériellement possibles et lisibles, sans transformer le compagnon en sac infini.

**Fonctionnement attendu.**

- Inventaire borné, avec catégories (outils, matériaux, nourriture, objets personnels).
- **Réservation** d'objets : un objet destiné à une tâche est réservé et ne peut pas être consommé par une autre.
- Équipement contextuel : outils selon le métier, tenue selon le contexte.
- Échange avec conteneurs : lecture de disponibilité, retrait, dépôt, avec des règles de priorité (ne pas vider la réserve du joueur).
- Transport : itinéraire, capacité, chargement, déchargement, gestion du surplus.

**Interactions.** Projets (besoins en ressources), combat, interface, performance (accès conteneur coûteux, à budgéter).

**Cas particuliers.** Conteneur plein, objet manquant, conteneur protégé, objet détruit pendant le transport, plusieurs compagnons sur le même conteneur (file d'accès). [PROPOSITION] Un **verrou logique** par conteneur, avec expiration, évite les conflits.

**Critères d'acceptation.**

- `CA-S10-01` : deux compagnons ne consomment jamais le même objet réservé.
- `CA-S10-02` : un projet de transport se termine avec un bilan exact des objets déplacés.
- `CA-S10-03` : un conteneur du joueur marqué comme protégé n'est jamais vidé.

**Dépendances.** Profil, projet, réservations.

### B.11 S-11 — Combat et défense (F)

**Description.** Comportements de combat individuels et collectifs, avec un capteur de danger et une politique de retrait.

**Objectif.** Protéger le joueur, la maisonnée et le chantier, sans transformer le mod en mod de combat.

**Fonctionnement attendu.**

- **Détection** : menaces proches, menaces sur un compagnon, menaces sur un projet (destruction de blocs).
- **Décision** : fuite, combat, appel à l'aide, mise à l'abri, selon prudence, équipement, nombre d'alliés.
- **Combat de groupe** : répartition des cibles, pas de superposition, retrait des blessés.
- **Retrait** : un compagnon blessé quitte le combat et se soigne, avec priorité sur tout contrat.
- **Danger de zone** : une zone jugée trop dangereuse est refusée et signalée au projet.

**Cas particuliers.** Menace pendant un projet : le projet doit pouvoir survivre à une pause de combat. Menace permanente (spawner) : escalade vers un rapport au joueur. Compagnon trop prudent : ne doit pas bloquer indéfiniment un projet de minage — la politique de risque doit être explicite.

**Critères d'acceptation.**

- `CA-S11-01` : une attaque sur un compagnon en projet interrompt le contrat, puis le reprend.
- `CA-S11-02` : un groupe de 4 compagnons ne se concentre pas tous sur la même cible.
- `CA-S11-03` : un compagnon en détresse de vie quitte le combat dans les 2 secondes.

**Dépendances.** Perception, arbitrage, navigation, équipement.

### B.12 S-12 — Métiers et contenu déclaratif (F)

**Description.** Un **métier** est un ensemble de capacités, de recettes d'action, de préférences et de tenues, déclaré comme **contenu** et non comme code.

**Objectif.** Permettre d'ajouter du contenu sans toucher au cœur, et rendre les métiers comparables et testables.

**Fonctionnement attendu.** [PROPOSITION] Catalogue initial de métiers :

| Métier | Actions de base | Capacités requises | Interactions |
|---|---|---|---|
| Agricultrice | Labourer, semer, récolter, irriguer | Agriculture | Saisons, humidité |
| Éleveuse | Nourrir, traire, tondre, abattre | Élevage | Animaux |
| Bûcheronne | Abattre, débiter, replanter | Bûcheronnage | Reforestation |
| Mineuse | Creuser, étayer, extraire, remonter | Minage | Sécurité, lumière |
| Bâtisseuse | Poser, placer selon plan, démonter | Construction | Plans, échafaudage |
| Artisane | Fabriquer selon recette | Artisanat | Établis |
| Cuisinière | Cuisiner, servir | Cuisine | Faim, social |
| Porteuse | Charger, transporter, décharger | Portage | Conteneurs |
| Soigneuse | Soigner, nourrir un blessé | Soins | Combat |
| Jardinière | Planter, décorer, entretenir | Jardinage | Esthétique |
| Éclaireuse | Explorer, cartographier, signaler | Exploration | Perception, danger |
| Intendante | Ranger, organiser, inventorier | Organisation | Conteneurs, projets |

**Cas particuliers.** Un métier sans action disponible ne doit pas exister comme contrat. Les métiers doivent être **composables** (un compagnon peut cumuler), et un métier ne doit pas créer de dépendance dure à un autre mod.

**Critères d'acceptation.**

- `CA-S12-01` : ajouter un métier par datapack suffit à le rendre disponible, sans recompilation.
- `CA-S12-02` : un métier invalide est rejeté au chargement avec un message clair, sans casser le monde.
- `CA-S12-03` : la suppression d'un datapack de métier ne corrompt aucun projet existant.

**Dépendances.** Capacités, projets, système de contenu (C.11).

### B.13 S-13 — Apparences, tenues et équipement visuel (A)

**Description.** Le compagnon change d'apparence selon métier, contexte, humeur et événements.

**Objectif.** Rendre l'état interne lisible de l'extérieur, et soutenir la personnalisation.

**Fonctionnement attendu.** Tenues par contexte (travail, repos, sortie, fête, deuil), variantes par métier, accessoires, couleurs personnalisables, compatibilité avec les modèles Bedrock existants si la stratégie de base le permet.

**Interactions.** Métier, humeur, interface, rendu.

**Critères d'acceptation.** `CA-S13-01` : la tenue change automatiquement au moins au passage travail/repos. `CA-S13-02` : un pack de tenues invalide ne casse pas le rendu (repli).

**Dépendances.** Pipeline de modèles, profils.

### B.14 S-14 — Extensibilité et API publique (F)

**Description.** Points d'extension documentés : métiers, types de projets, recettes de décomposition, traits, besoins, événements de cycle de vie, surfaces d'interface, intégrations.

**Objectif.** Faire de Miyabi une plateforme sans fragiliser le cœur.

**Fonctionnement attendu.** Trois niveaux : **données** (datapack : métiers, projets, traits, tenues), **code** (API : événements, enregistrements, extensions), **diagnostic** (points d'observation pour addons). Règle : tout ce qui est déclaratif est versionné ; tout ce qui est code passe par une interface stable et un numéro de version d'API.

**Critères d'acceptation.** `CA-S14-01` : un addon de test ajoute un métier, un type de projet et un trait sans modifier le cœur. `CA-S14-02` : une API de version incompatible est détectée au chargement et signalée.

**Dépendances.** Architecture modulaire.

### B.15 S-15 — Coexistence et compatibilité avec Touhou Little Maid (F, décision ouverte)

**Description.** Deux modes possibles : **remplacement** (Miyabi fournit les compagnons, TLM absent) ou **coexistence** (les deux mods présents, entités distinctes, contenus distincts).

**Objectif.** Ne pas détruire l'existant d'un joueur, et ne pas hériter de contraintes d'identité.

**Fonctionnement attendu.** [OPTION]

| Aspect | Remplacement | Coexistence |
|---|---|---|
| Entités | Une seule famille d'entités | Deux familles, aucun mélange |
| Assets | Aucun asset TLM | Aucun asset TLM non plus (licence NC) |
| API | Miyabi seule | Miyabi expose des ponts minimaux |
| Charge | Moins de code à charger | Deux mods à charger |
| Risque de confusion | Le joueur perd ses compagnons existants | Le joueur a deux systèmes, deux interfaces |
| Migration | Outil de conversion à écrire | Aucune migration |

**[QUESTION]** D-01 tranche entre ces deux modes. Le document ne recommande pas, car le choix dépend du public visé et du risque commercial (licence NC sur les assets).

---
## Partie C — Architecture technique

### C.1 Principes directeurs

Dix principes viennent du brief. Le document en ajoute cinq, qui découlent de la vérification de la base et des contraintes du moteur.

| Id | Principe | Conséquence pratique |
|---|---|---|
| PR-1 | Profil source de vérité | L'entité n'écrit jamais le profil sans passer par le service de profil |
| PR-2 | Entité comme projection | L'entité peut disparaître ; le profil reste |
| PR-3 | Autorité serveur stricte | Aucun état métier n'est calculé sur le client |
| PR-4 | Séparation individu / collectif | Deux modules, une seule instance de décision (arbitre) |
| PR-5 | Planification centralisée et distribuée | Un planificateur, qui distribue des contrats |
| PR-6 | Budgets explicites | Aucune boucle non bornée dans le tick |
| PR-7 | Persistance fiable | Version, journal, migration, intégrité |
| PR-8 | Réseau robuste | Intentions montantes, vues descendantes bornées |
| PR-9 | Testable hors Minecraft | Domaine en Java pur, ports substituables |
| PR-10 | Extensible sans réécriture | Contenu déclaratif, API versionnée |
| **PR-11** | **Déterminisme reproductible** | Même graine + même état ⇒ même décision ; indispensable au test et au débogage |
| **PR-12** | **Tout état durable est sérialisable** | Aucune décision stockée dans une structure non persistable |
| **PR-13** | **Aucune connaissance omnisciente** | Le compagnon ne sait que ce qu'il a perçu ou mémorisé |
| **PR-14** | **Coût proportionnel à l'activité** | Un compagnon qui dort ne coûte presque rien |
| **PR-15** | **Dégradation avant saturation** | Le système ralentit proprement avant de dégrader le jeu |

### C.2 Vue d'ensemble

```mermaid
flowchart TB
    subgraph Monde["Monde Minecraft - serveur autoritaire"]
        E["Entités compagnons - projection"]
        W["Monde : blocs, conteneurs, entités, temps"]
        EV["Événements du monde"]
    end

    subgraph Domaine["Domaine Miyabi - Java pur, sans Minecraft"]
        PROF["Service de profil"]
        PERC["Perception et croyances"]
        MIND["Esprit individuel : besoins, personnalité, humeur"]
        MEM["Mémoire et relations"]
        ARB["Arbitre unique d'intention"]
        PROJ["Moteur de projets : objectifs, plans, contrats"]
        CLAIM["Registre des réservations"]
        BUDGET["Ordonnanceur et budgets"]
    end

    subgraph Adaptateurs["Adaptateurs Minecraft"]
        EXEC["Exécution : Brain, navigation, interactions"]
        PERS["Persistance : codecs, SavedData, journal"]
        NET["Réseau : payloads, vues client"]
    end

    subgraph Client["Client"]
        UI["Interfaces de gestion"]
        RENDU["Rendu, animations, sons"]
    end

    W --> PERC
    EV --> PERC
    E --> PERC
    PROF --> MIND
    PERC --> MIND
    MEM --> MIND
    MIND --> ARB
    PROJ --> ARB
    ARB --> PROJ
    ARB --> EXEC
    CLAIM --> PROJ
    CLAIM --> EXEC
    PROJ --> MEM
    MIND --> MEM
    BUDGET --> MIND
    BUDGET --> PROJ
    BUDGET --> PERC
    PROF --> PERS
    PROJ --> PERS
    MEM --> PERS
    PERS --> PROF
    PERS --> PROJ
    NET --> UI
    EXEC --> E
    ARB --> NET
    RENDU --> E
```

**Lecture.** Le domaine ne connaît ni `Level`, ni `Entity`, ni `ItemStack`. Il connaît des **ports** (interfaces) que les adaptateurs implémentent. C'est ce qui rend PR-9 possible, et c'est la seule façon de tester un projet collectif avec 50 compagnons sans lancer le jeu.

### C.3 Modules et responsabilités

Les identifiants `M-xx` sont ceux de `ARCHITECTURE_TECHNIQUE_MIYABI_NEXT_GEN.md` §2. Ils sont stables et partagés par la roadmap et les registres de suivi.

| Module | Nom de projet Gradle | Responsabilité | Dépend de | Ne dépend jamais de | Risque principal |
|---|---|---|---|---|---|
| **M-01** | `miyabi-core` | Modèle de domaine : identifiants, valeurs, événements internes, invariants | Rien | Minecraft, client | Modèle sur-spécifié trop tôt |
| **M-02** | `miyabi-profile` | `CompanionProfile`, cycle de vie, service de profil, schéma et migrations | M-01 | Rendu, monde | Profil confondu avec l'entité |
| **M-03** | `miyabi-persist` | Codecs, `SavedData`, journal, quarantaine, intégrité, sauvegarde | M-01, M-02 | UI, client | Corruption, taille |
| **M-04** | `miyabi-sim` | Horloge, aléa déterministe, ordonnanceur, budgets, files, niveaux de détail | M-01 | Monde, UI | Complexité de l'ordonnanceur |
| **M-05** | `miyabi-mind` | Besoins, personnalité, humeur, mémoire, relations, arbitrage d'utilité | M-01, M-04 | M-06 (projets) | Règles contradictoires |
| **M-06** | `miyabi-projects` | Objectifs, plans HTN, contrats, réservations, attribution, suivi, reprise | M-01, M-04 | Rendu, client | Explosion combinatoire des plans |
| **M-07** | `miyabi-world` | Adaptateurs : perception, navigation, blocs, conteneurs, entités | M-01, M-04 | UI, M-11 | Fuites d'API Minecraft dans le domaine |
| **M-08** | `miyabi-actor` | Entité, matérialisation, exécution (BT/FSM), équipement, combat | M-02, M-07 | M-06, M-11 | Entité qui devient source de vérité |
| **M-09** | `miyabi-content` | Registres déclaratifs : métiers, compétences, recettes, tenues | M-01, M-13 | UI | Contenu invalide |
| **M-10** | `miyabi-net` | Payloads, vues, pagination, validation, limitation de débit | M-01, M-03 | Logique métier | Volume, sécurité |
| **M-11** | `miyabi-client` | Écrans, HUD, rendu, entrées | M-10, M-13 | Domaine mutable | Duplication de logique |
| **M-12** | `miyabi-compat` | Intégrations : TLM, Jade, JEI, Curios, mods de carte | M-13, M-07 | Cœur | Rupture à chaque mise à jour |
| **M-13** | `miyabi-api` | Surface publique, événements, extensions, versionnement | M-01 | Interne | Stabilité prématurée |
| **M-14** | `miyabi-tools` | Diagnostic, commandes, instrumentation `[PERF]`, banc d'essai | tous, en lecture | Rien de métier | Outil qui fuit dans le produit |

**Correspondance avec la version 0.1.** L'ancien module `miyabi-mind` est scindé en `M-05` (esprit) et `M-06` (projets) ; l'ancien `miyabi-core` est scindé en `M-01` (valeurs) et `M-02` (profil) ; `miyabi-world` est scindé en `M-07` (adaptateurs monde) et `M-08` (acteur) ; `miyabi-tools` est nouveau. Ce découpage suit une règle simple : **un module par raison de changer**, pas un module par couche technique.

**Règle de dépendance.** [PROPOSITION] Les flèches vont toujours vers `core`. Aucun module métier ne dépend de `miyabi-client`. `miyabi-world` est le seul à connaître les types de Minecraft pour l'exécution ; `miyabi-persist` est le seul à connaître les codecs de sérialisation du jeu.

**Découpage physique.** [OPTION] Un seul projet Gradle avec des paquets stricts, ou plusieurs sous-projets Gradle.

| Option | Avantages | Conséquences |
|---|---|---|
| Mono-projet, paquets | Simple, compilation rapide, pas de publication | Les frontières sont **conventionnelles** ; rien n'empêche une dépendance interdite |
| Multi-projets Gradle | Frontières **vérifiées par le compilateur** ; test du domaine sans Minecraft | Plus de configuration ; publication et versions à gérer |

**[PROPOSITION]** Multi-projets Gradle pour `core`, `mind`, `projects`, `sim` (testables sans Minecraft) et un projet `mod` qui assemble le reste. C'est la seule façon de garantir PR-9 mécaniquement. Prototype P-14 pour valider le coût de mise en place.

### C.4 Frontière avec Minecraft : ports et adaptateurs

| Port | Rôle | Adaptateur de production | Adaptateur de test |
|---|---|---|---|
| `IClock` | Temps de jeu, tick, heure, jour | Horloge du niveau | Horloge virtuelle déterministe |
| `IRandom` | Aléa reproductible par flux | Aléa dérivé de la graine du monde et du profil | Graine fixe |
| `IWorldQuery` | Lecture : bloc, conteneur, entité, lumière, biome | Requêtes sur `Level` avec cache | Monde synthétique en mémoire |
| `IPerception` | Ce qu'un compagnon peut voir et savoir | Capteurs avec portée et budget | Perception scriptée |
| `IExecutor` | Exécution d'une action atomique | Brain, navigation, interactions | Exécution instantanée simulée |
| `IInventoryPort` | Lecture et écriture de conteneurs | Capabilities / handlers | Inventaire en mémoire |
| `IEventSink` | Publication d'événements de domaine | Bus interne + intégrations | Collecte pour assertions |
| `INotifier` | Retour au joueur | Chat, HUD, journal | Journal de test |
| `IPersistence` | Sauvegarde et chargement | Codecs, `SavedData`, journal | Sérialisation en mémoire |

**Conséquence de conception.** Toute décision doit pouvoir s'exprimer avec ces ports seulement. Si une règle a besoin d'un type Minecraft, elle est mal placée : elle appartient à `miyabi-world`.

### C.5 Flux de données : pipeline de tick

Le tick n'est pas une boucle par compagnon. C'est un **pipeline par étapes**, chacune avec un budget et une file de travail reprise au tick suivant si elle n'est pas finie.

```mermaid
flowchart LR
    T["Début de tick"] --> S1["1. Ingestion des événements"]
    S1 --> S2["2. Perception à la demande"]
    S2 --> S3["3. Mise à jour des besoins"]
    S3 --> S4["4. Planification incrémentale des projets"]
    S4 --> S5["5. Attribution et contrats"]
    S5 --> S6["6. Arbitrage des intentions"]
    S6 --> S7["7. Exécution des actions"]
    S7 --> S8["8. Suivi et comptes rendus"]
    S8 --> S9["9. Diffusion réseau"]
    S9 --> S10["10. Marqueur de saleté pour sauvegarde"]
    S10 --> F["Fin de tick - reste reporté"]
```

| Étape | Fréquence | Contenu | Budget cible (µs) | Peut être reportée |
|---|---|---|---|---|
| 1. Événements | Chaque tick | Dépiler les événements du monde, invalider les caches | 50 | Non |
| 2. Perception | Par compagnon actif, échelonnée | Mise à jour des croyances, pas de balayage complet | 200 | Oui |
| 3. Besoins | Par compagnon, échelonnée | Décroissance, seuils, demandes | 150 | Oui |
| 4. Planification | Par projet, échelonnée | Extension du plan, estimation, réparation | 400 | Oui |
| 5. Attribution | Par projet modifié | Matching contrats / compagnons | 120 | Oui |
| 6. Arbitrage | Par compagnon, échelonnée | Choix de l'intention exécutée | 200 | Non (latence visible) |
| 7. Exécution | Chaque tick | Poursuite de l'action, réactions immédiates | 550 | Non |
| 8. Suivi | Par seconde | Agrégats, seuils de notification | 100 | Oui |
| 9. Réseau | Par tick, borné | Diffusions utiles seulement | 240 | Oui |
| 10. Ordonnanceur | Chaque tick | Files, comptabilité, niveaux de détail | 80 | Non |
| 11. Saleté | Chaque tick | Marquer les objets modifiés | 30 | Non |

**Somme des enveloppes d'étapes : 2 120 µs, soit 2,12 ms** en scénario S3 (50 profils, 10 actifs, 15 abstraits, 6 projets). Ce sont des **hypothèses de conception** dérivées du modèle paramétrique de F.3, pas des mesures. L'enveloppe de sécurité retenue est **2,7 ms**, soit 27 % de marge. Voir F.3 pour le calcul complet et P-05 pour la validation.

**Échelonnement.** [PROPOSITION] Chaque compagnon reçoit un **décalage de phase** dérivé de son identifiant. L'arbitrage d'un compagnon n'a pas besoin d'être recalculé chaque tick : une fois par seconde suffit pour la plupart des activités, et la réactivité immédiate est assurée par l'étape 7 et par les réflexes (D.5).

### C.6 L'ordonnanceur central

C'est la pièce que le brief demande d'étudier explicitement. Voici le problème, les options et la proposition.

**Problème.** Un mod avec N compagnons, P projets, et un monde qui change doit répartir un budget de temps fixe entre des travaux de natures différentes : réactifs (danger), périodiques (besoins), coûteux (planification), et différés (sauvegarde, statistiques). Une boucle naïve « pour chaque compagnon, chaque tick » ne passe pas l'échelle, et un simple `TickEvent` avec du code dedans ne permet ni budget ni report.

**Options.**

| Option | Description | Avantages | Inconvénients |
|---|---|---|---|
| A. Boucles par entité | Chaque entité tick son cerveau | Simple, idiomatique Minecraft | Coût linéaire mal contrôlé, aucun budget global, ordre dépendant de l'itération |
| B. Ordonnanceur central coopératif | Une seule boucle, files de travaux, budget en µs, reprise au tick suivant | Budget global, ordre déterministe, priorité, mesurable | Un point de contention ; tout travail doit être découpable |
| C. Ordonnanceur multi-thread | Planification sur des threads de travail | Latence réduite sur les gros plans | Accès au monde interdit hors thread principal ; copie d'état coûteuse ; non-déterminisme |
| D. Hybride | Boucle centrale pour le monde, threads pour les calculs **purs** sur instantané | Meilleur des deux | Complexité de synchronisation, deux modes de test |

**[PROPOSITION] D, avec une contrainte forte :** au départ, **B seul**, et les threads uniquement pour des calculs purs (évaluation d'un plan, recherche dans un graphe de recettes) sur un **instantané immuable** du monde. Aucun thread ne lit le `Level`. L'option C est écartée pour le cœur.

**Modèle de budget.**

- Budget total par tick, configurable, avec une valeur par défaut prudente.
- Budgets par **classe de travail** : réactif (jamais reporté), périodique, planification, entretien.
- Budgets par **entité** : aucun compagnon ne peut consommer plus d'une fraction du budget total (protection contre un cas pathologique).
- **Quanta** : un travail long est découpé en unités de temps borné ; l'état de reprise est conservé.
- **Priorités** : un travail réactif préempte les autres ; une file par priorité, pas de tri coûteux à chaque tick.
- **Report** : ce qui n'est pas fait est repris au tick suivant, sans perte ; un travail reporté trop longtemps déclenche un mode dégradé (F.8).

```mermaid
flowchart TB
    B["Budget du tick"] --> Q0["File réactive - danger, dégâts"]
    B --> Q1["File périodique - besoins, perception"]
    B --> Q2["File de planification - projets"]
    B --> Q3["File d'entretien - sauvegarde, agrégats"]
    Q0 --> R["Répartition par quanta"]
    Q1 --> R
    Q2 --> R
    Q3 --> R
    R --> X["Exécution bornée"]
    X -->|"Budget restant"| N["Travaux suivants"]
    X -->|"Budget épuisé"| Y["Report au tick suivant"]
    Y --> Z["Compteur de retard"]
    Z -->|"Seuil dépassé"| D["Mode dégradé progressif"]
```

**Pourquoi un ordonnanceur et pas un simple `TickEvent`.** Parce que trois exigences du brief ne sont pas satisfaisables autrement : budgets explicites (PR-6), traitement progressif (F.7), et reprise après redémarrage (E.13). Un ordonnanceur donne aussi gratuitement l'instrumentation : on mesure le temps par file, par étape, par compagnon.

**Coût de l'ordonnanceur lui-même.** [HYPOTHÈSE] Quelques dizaines de µs par tick pour 50 compagnons, à condition d'éviter les allocations par tick (files réutilisées, pas de streams, pas de `HashMap` temporaires). À mesurer en P-05.

### C.7 Persistance

**Modèle de données.** [PROPOSITION] Trois registres persistants, plus un journal.

| Registre | Portée | Contenu | Mécanisme |
|---|---|---|---|
| **Maisonnée** | Monde | Profils de compagnons, relations, mémoire, compétences, état de vie | `SavedData` au niveau du serveur, découpé par maisonnée |
| **Projets** | Monde | Objectifs, plans, contrats, réservations, historiques | `SavedData` séparé, avec journal |
| **Zones** | Monde | Régions nommées, affectations, droits | `SavedData` ou attachement de niveau |
| **Journal** | Monde | Opérations en cours, intentions de modification | Fichier append-only, tronqué après validation |

**Pourquoi `SavedData` et pas une attache d'entité.** Une attache d'entité disparaît avec l'entité et ne couvre pas les compagnons dormants, les projets sans entité, ni les réservations. Le choix d'une attache est acceptable pour des données **de présentation** (par exemple un état d'animation), jamais pour l'état métier. Voir D-04.

**Format.** Codecs DFU pour la sérialisation, avec un **numéro de schéma** en tête de chaque enregistrement. Value I/O peut remplacer les codecs pour les structures très dynamiques ; il faut choisir une convention unique par registre.

**Règles de fiabilité.**

1. **Version en tête.** `schema_version` obligatoire. Un enregistrement sans version est refusé et mis en quarantaine, jamais deviné.
2. **Migration en chaîne.** Chaque version a une fonction de migration vers la suivante ; aucune migration ne saute une étape.
3. **Écriture atomique.** Écrire un fichier temporaire, valider, remplacer.
4. **Journal avant action.** Toute action qui modifie le monde de façon irréversible (casser un bloc d'un plan, consommer une ressource) écrit d'abord une intention, puis l'effet, puis la confirmation.
5. **Idempotence.** Une opération rejouée après plantage ne doit pas produire deux fois le même effet ; les opérations portent un identifiant.
6. **Intégrité.** Compteurs et sommes de contrôle sur les registres critiques ; en cas d'incohérence, réparation partielle et rapport.
7. **Quarantaine.** Un profil ou un projet illisible est isolé, conservé tel quel, et signalé ; il ne bloque pas le chargement du monde.

```mermaid
sequenceDiagram
    participant J as Joueur
    participant S as Serveur
    participant P as Registre projets
    participant L as Journal
    participant M as Monde

    J->>S: Valide un projet de construction
    S->>P: Crée l'objectif et le plan
    S->>L: Intention : réserver la zone
    S->>M: Pose la première fondation
    S->>L: Effet : bloc posé, coordonnées
    S->>P: Avancement de la tâche
    Note over S,L: Coupure de courant
    S->>L: Au démarrage, relecture du journal
    S->>M: Vérifie l'état réel du bloc
    alt Bloc présent
        S->>P: Tâche confirmée
    else Bloc absent
        S->>P: Tâche remise en file
    end
    S->>J: Rapport de reprise
```

**Taille et croissance.** [PROPOSITION] Budget par compagnon : quelques kilo-octets (profil, mémoire bornée, relations). Budget par projet : proportionnel au nombre de tâches, plafonné, avec compaction des tâches terminées en agrégats. Objectif : la sauvegarde d'un monde avec 50 compagnons et 5 projets reste sous 2 % de la taille du monde.

**Interaction avec le déchargement de chunk.** Le profil et le projet ne sont **pas** attachés au chunk. La sauvegarde ne dépend donc pas de ce qui est chargé. C'est un avantage décisif du modèle proposé, et la raison principale de ne pas utiliser d'attache d'entité pour le métier.

### C.8 Réseau et synchronisation

**Principe.** Le client ne reçoit que ce qu'il affiche, et n'envoie que des intentions. Le serveur ne fait jamais confiance au client.

| Catégorie | Sens | Contenu | Fréquence | Bornes |
|---|---|---|---|---|
| Intention d'ordre | C→S | Identifiant de compagnon, type d'ordre, cible, paramètres | À l'action | Taille fixe, champs validés |
| Intention de projet | C→S | Objectif, zone, contraintes | À la création | Listes bornées, zone plafonnée |
| Requête de vue | C→S | Type de panneau, page, filtre | À l'ouverture, puis sur action | Pagination obligatoire |
| Instantané de compagnon | S→C | État visible : activité, humeur, besoins grossiers | Sur changement, au plus N/s | Delta seulement |
| Instantané de projet | S→C | Résumé, progression, blocages | Sur changement, au plus N/s | Pas de plan complet |
| Page de détail | S→C | Plan, tâches, contributions | À la demande | Une page à la fois |
| Notification | S→C | Événement notable | À l'événement, avec anti-spam | Agrégation |

**Gestion de l'intérêt.** [PROPOSITION] Trois cercles : **proche** (compagnon visible à l'écran, mise à jour fine), **connu** (compagnon de la maisonnée, mise à jour grossière), **hors champ** (rien, sauf ouverture d'interface). Le cercle change avec la distance et l'écran ouvert.

**Pourquoi pas d'envoi intégral.** Un plan de construction peut compter des milliers de tâches. La limite NeoForge d'environ 32 Kio par payload et la limite de collection à 65 536 entrées rendent l'envoi en bloc impossible et dangereux. Le client demande une page, le serveur répond avec un sous-ensemble borné.

**Version et compatibilité.** Chaque payload porte une version de protocole. Un client d'une autre version est refusé avec un message clair, jamais laissé dans un état incohérent.

**Ordre et cohérence.** Les instantanés portent un numéro de révision par compagnon et par projet. Un instantané plus ancien qu'un autre reçu est ignoré. Une page de détail porte la révision sur laquelle elle a été calculée.

### C.9 Sécurité

| Menace | Scénario | Défense |
|---|---|---|
| Client malveillant | Envoie un ordre absurde, une zone immense, un identifiant inconnu | Validation stricte : propriété, existence, bornes, permissions ; rejet journalisé |
| Saturation par paquets | Spam d'intentions ou de requêtes | Limitation de débit par joueur, files bornées, déconnexion en cas d'abus |
| Allocation excessive | Liste de taille énorme dans un payload | Bornes explicites sur chaque collection, comme le recommande NeoForge depuis 26.1.2.44 |
| Grief par projet | Un joueur lance un projet qui détruit la base d'un autre | Zones protégées, permissions par zone, confirmation pour les actions destructives |
| Datapack malveillant ou cassé | Métier qui donne un accès illimité, recette cyclique | Validation au chargement, refus avec message, aucune exécution partielle |
| Compagnon comme vecteur | Un compagnon ouvre un conteneur privé, casse un bloc protégé | Le compagnon hérite des droits de son propriétaire, jamais plus ; liste d'interdits par zone |
| Fuite d'information | Le client apprend la position de tous les compagnons | Intérêt borné, pas de diffusion globale des positions |
| Déni de service interne | Un projet entre en boucle de replanification | Compteur de tentatives, budget, mise en pause automatique avec rapport |
| Mod tiers | Un addon écrit directement dans le profil | API contrôlée, journal d'audit des modifications externes |

**Modèle de permissions.** [PROPOSITION] Trois rôles : propriétaire de la maisonnée, membre autorisé, visiteur. Les actions destructives exigent le rôle propriétaire ; un projet hérite du rôle de son créateur, pas de celui qui l'exécute.

**Audit.** Toute action qui modifie le monde durablement laisse une trace attribuable : compagnon, projet, tâche, acteur réel (joueur ou automatisme). C'est aussi une fonctionnalité produit (E.12), pas seulement une mesure de sécurité.

### C.10 Testabilité

**Objectif.** [PROPOSITION] Pouvoir exécuter un scénario complet — profil, besoins, projet, attribution, exécution simulée — sans client, sans rendu, et sans monde réel, en quelques secondes.

| Niveau | Ce qui est testé | Outil | Ce que cela coûte |
|---|---|---|---|
| Unitaire | Règles de domaine, calculs d'utilité, décomposition | Tests JUnit sur `core`, `mind`, `projects` | Faible |
| Propriétés | Invariants : un contrat par compagnon, pas de double réservation, pas de cycle | Tests de propriétés avec génération | Moyen |
| Scénarios | Un projet complet avec monde synthétique | Harnais de simulation, horloge virtuelle | Moyen |
| Rejeu | Même graine, même état, même résultat | Journal d'entrées + comparaison d'états | Faible une fois en place |
| Intégration | Chargement, sauvegarde, migration | Serveur de test sans client (`runGameTestServer` ou équivalent) | Moyen |
| Performance | Budgets, paliers de charge | Banc d'essai instrumenté (F.6) | Élevé |

**Harnais de simulation.** Un `SimulatedWorld` minimal : grille de blocs, conteneurs, entités simplifiées, horloge, aléa à graine. Il permet de faire tourner 200 compagnons en quelques secondes de temps réel. C'est le livrable le plus rentable de la phase 1.

**Traces de décision.** Chaque décision d'arbitrage produit un enregistrement court : entrées (besoins, humeur, contrats disponibles), scores, gagnant, raison. En production, la trace est désactivable ; en test, elle est comparée.

### C.11 Extensibilité

| Niveau | Mécanisme | Exemple | Garantie |
|---|---|---|---|
| Contenu | Datapack JSON validé par codec | Métier, trait, type de projet, tenue | Versionné, testé au chargement |
| Code | API Java : registres, événements, extensions | Nouveau type d'action, nouveau capteur | Version d'API, dépréciation |
| Diagnostic | Points d'observation, commande de traçage | Visualiser une décision | Stable, non bloquant |

**Règle.** Le cœur ne doit contenir **aucun** identifiant de contenu en dur. Si `agricultrice` apparaît dans le code du domaine, c'est une erreur d'architecture.

**Versionnement d'API.** [PROPOSITION] Version majeure annoncée, dépréciations sur une version majeure, refus au chargement si incompatible, avec message explicite.

### C.12 Risques architecturaux majeurs

| Risque | Description | Signal d'alerte | Réponse |
|---|---|---|---|
| Fuite de Minecraft dans le domaine | Une règle a besoin d'un `Level` | Un test de domaine qui doit lancer Minecraft | Refactor immédiat, port manquant |
| Ordonnanceur trop intelligent | Le scheduler devient un second planificateur | Deux endroits décident quel travail faire | Réduire à des files et des budgets |
| Plan non sérialisable | Le plan contient des références d'entités | Impossible de recharger un projet | Identifiants uniquement (PR-12) |
| Sur-modélisation du profil | 80 champs dont 12 utilisés | Le schéma change à chaque phase | Commencer petit, migrer |
| Dépendance à la base héritée | Le code neuf importe des classes héritées | `import ...touhoulittlemaid` dans `mind` | Séparation par module, vérifiée par le compilateur |
| Synchronisation totale | Le client reçoit tout l'état | Pics réseau à l'ouverture d'un panneau | Pagination, intérêt |

### C.13 Décisions structurantes renvoyées au porteur du projet

| Réf. | Sujet | Partie |
|---|---|---|
| D-01 | Remplacement, coexistence ou fork gelé par rapport à la base 26.1 | 1.6, B.15 |
| D-02 | Stabilité de l'API héritée et compatibilité des addons | C.11, 1.5 |
| D-03 | Mort, résurrection, copie d'un compagnon | B.1 |
| D-04 | Mécanisme de persistance principal et granularité | C.7 |
| D-05 | Apprentissage de capacités par les compagnons | B.4 |
| D-06 | Plafonds de population et dégradation visible | F.8 |
| D-07 | Rôle de l'agent LLM | D.7 |
| D-08 | Simulation d'un monde sans joueur connecté | A.6 |
| D-09 | Mode « sans besoins » et confort | B.2 |
| D-10 | Multi-thread de planification | C.6 |
| D-11 | Format de contenu et export de projets | E.16 |
| D-12 | Dépendance externe à un service de génération de texte | F-23, D.7 |
| D-13 | Multijoueur : maisonnées, permissions, partage | C.9 |
| D-14 | Politique de compatibilité avec les packs de modèles Bedrock | C.3, B.13 |

---
## Partie D — Intelligence des compagnons

### D.1 Le problème, formulé précisément

« Un compagnon intelligent » ne veut rien dire tant qu'on n'a pas nommé les échecs à éviter. Ce sont eux qui guident l'architecture.

| Mode d'échec | Manifestation observable | Cause fréquente |
|---|---|---|
| **Thrash** | Le compagnon change d'activité toutes les 2 secondes | Deux sources de décision concurrentes, absence d'engagement |
| **Contradiction** | Il porte un bloc vers le chantier puis le rapporte au coffre, en boucle | Deux objectifs incompatibles sans hiérarchie |
| **Omniscience** | Il va droit vers un coffre caché qu'il n'a jamais vu | La planification lit le monde réel au lieu de ses croyances |
| **Robotisation** | Tous les compagnons font la même chose au même moment | Pas de personnalité effective, pas de variation |
| **Inertie** | Il reste bloqué sur une tâche impossible | Pas de politique d'échec ni de réattribution |
| **Absurdité destructive** | Il casse la maison du joueur pour atteindre un arbre | Zone non protégée, plan sans contrainte |
| **Invisibilité** | Le joueur ne comprend pas ce qu'il fait | Pas d'explication, activité non lisible |
| **Explosion combinatoire** | Le serveur se fige quand un projet démarre | Planification exhaustive sans budget |

Chaque échec de cette table a un mécanisme de réponse désigné dans la suite. C'est la garantie que l'architecture n'est pas décorative.

### D.2 Le monde perçu : croyances, pas vérité

**Principe PR-13.** Un compagnon ne lit pas le monde : il lit **ses croyances**, alimentées par la perception, la mémoire et les informations reçues d'autres compagnons.

| Notion | Définition | Exemple |
|---|---|---|
| **Fait perçu** | Observé directement, avec horodatage | « Il y a un chêne à 14 blocs, vu il y a 3 s » |
| **Croyance** | Fait mémorisé, avec date et confiance | « Le coffre de la réserve contenait du fer, il y a 2 jours » |
| **Connaissance partagée** | Fait communiqué par un autre compagnon | « Le chantier nord manque de pierre » |
| **Vérité** | L'état réel du monde | Inaccessible directement au domaine |

**Conséquences.**

- Une croyance peut être **fausse** : le coffre est vide, le bloc a été cassé. Le système doit gérer l'échec, pas l'éviter par omniscience.
- Une croyance a une **fraîcheur**. Au-delà d'un seuil, elle est « à vérifier » : le compagnon doit aller voir.
- La perception est **budgétée** : on ne scanne pas 32 blocs de rayon chaque tick. On perçoit à la demande, par intérêt (ce que je cherche, ce qui m'entoure, ce qui a changé).
- Les **événements du monde invalident** les croyances : un bloc cassé près d'un compagnon invalide les croyances de tous ceux qui le connaissaient, dans la limite de leur intérêt.

**[PROPOSITION]** Une **mémoire de travail** par compagnon, de taille fixe, avec des entrées typées et un index spatial grossier. Coût constant, vidage par ancienneté. C'est ce qui permet à 50 compagnons de coexister sans 50 copies du monde.

**[QUESTION]** Q-02 : faut-il une connaissance **partagée** de la maisonnée (un tableau noir commun) ? C'est puissant (un compagnon profite de ce qu'un autre a vu) mais cela réduit la diversité et peut créer une omniscience de groupe.

### D.3 Besoins comme moteur

Les besoins (B.2) produisent des **demandes** : « je veux dormir », « je veux manger », « je veux de la compagnie ». Une demande n'est pas un ordre : c'est une entrée de l'arbitrage, avec une urgence.

**Modèle d'urgence.** [PROPOSITION]

```
urgence = f(valeur normalisée, seuil de gêne, seuil de détresse, traits, contexte)
```

- En dessous du seuil de gêne : urgence nulle, aucune demande.
- Entre gêne et détresse : urgence croissante, demande de priorité moyenne.
- Au-dessus de la détresse : demande de priorité haute, qui peut interrompre un contrat.
- La courbe est **non linéaire** (exponentielle douce) pour éviter un basculement brutal.
- Un **temps de latence** évite les oscillations : une demande ne peut pas s'inverser avant un délai minimal.

**Ce que les besoins ne font pas.** Ils ne bloquent pas une action en cours sans passer par l'arbitre. Ils ne créent pas de pénalité de vie. Ils ne dépendent pas du rendu.

### D.4 Personnalité comme modulation

La personnalité n'a pas de comportement propre. Elle **modifie des nombres** : poids, seuils, vitesses, tolérances, préférences.

| Levier | Modulation par les traits | Exemple |
|---|---|---|
| Poids des demandes | Diligence baisse le poids du repos, sociabilité monte celui du social | Un diligent travaille 20 % plus longtemps |
| Seuil d'interruption | Prudence abaisse le seuil de fuite | Un prudent fuit à 3 cœurs de moins |
| Préférence d'activité | Curiosité monte l'exploration, ordre monte le rangement | Choix d'activité spontanée différent |
| Tempo | Tempérament module la vitesse de décision et d'humeur | Décision plus lente mais plus stable |
| Sociabilité de coopération | Générosité, sociabilité modulent l'acceptation d'un contrat à plusieurs | Préférence pour le travail solo ou en binôme |
| Tolérance au risque | Prudence, expérience, blessures passées | Refus d'une zone dangereuse |

**Bornes.** Chaque modulation est bornée (par exemple ±30 %) pour qu'aucun trait ne rende un compagnon inutilisable. C'est une règle de sûreté de conception, pas un détail d'équilibrage.

### D.5 L'arbitre : une seule décision par compagnon

C'est le cœur de la cohérence. À chaque cycle de décision, un compagnon exécute **exactement une** intention, choisie par un point unique.

**Hiérarchie d'autorité.** Les classes sont ordonnées et **non négociables** entre elles : une classe supérieure préempte une classe inférieure.

```mermaid
flowchart TB
    R0["Classe 0 - Réflexe : dégâts, noyade, lave, chute"]
    R1["Classe 1 - Survie : fuite, soin, repos de détresse"]
    R2["Classe 2 - Ordre direct du joueur"]
    R3["Classe 3 - Contrat de projet accepté"]
    R4["Classe 4 - Demande personnelle : besoins, humeur"]
    R5["Classe 5 - Routine et habitude"]
    R6["Classe 6 - Activité spontanée"]
    R0 --> R1 --> R2 --> R3 --> R4 --> R5 --> R6
```

| Règle | Énoncé | Raison |
|---|---|---|
| R-ARB-1 | Une seule intention exécutée par compagnon à tout instant | Évite la contradiction |
| R-ARB-2 | Une classe supérieure préempte, sans négociation | La survie prime sur le travail |
| R-ARB-3 | Dans une classe, l'utilité départage | Variété et personnalité |
| R-ARB-4 | L'engagement est un contrat de durée minimale | Évite le thrash |
| R-ARB-5 | Une préemption coûteuse exige un gain significatif | Évite les allers-retours |
| R-ARB-6 | Toute décision est explicable en une phrase | Lisibilité et débogage |
| R-ARB-7 | Le hasard est un flux déterministe par compagnon | Reproductibilité |

**Calcul d'utilité (proposition, à calibrer).**

```
U(intention) = base_intention
             × poids_personnalite
             × (0,5 + 0,5 × satisfaction_attendue_besoins)
             × (0,7 + 0,3 × affinité_contexte)
             × facteur_distance
             × facteur_risque
             − coût_estimé
             + bruit_déterministe
```

- Chaque facteur est borné et documenté.
- `bruit_déterministe` évite que deux compagnons identiques choisissent toujours pareil, sans casser la reproductibilité.
- `coût_estimé` inclut le déplacement, l'attente et la consommation de ressources.
- Les facteurs sont **visibles dans la trace de décision** : c'est ce qui rend le réglage possible.

**Engagement et préemption.**

- Une intention acceptée a une **fenêtre d'engagement** : durée minimale avant réexamen, sauf préemption de classe supérieure.
- Une préemption de même classe exige un gain d'utilité supérieur à un seuil (hystérésis).
- Un **détecteur d'oscillation** compte les changements d'intention sur une fenêtre ; au-delà d'un seuil, l'intention courante est verrouillée pour une durée croissante et un signalement est émis.
- Une **file d'attente d'intentions** permet de reprendre une intention suspendue plutôt que de la recalculer.

**Cycle de décision.** [PROPOSITION] Une décision complète par compagnon toutes les 10 à 40 ticks selon l'activité, plus des décisions immédiates pour les réflexes. La latence perçue est compensée par le fait que l'action en cours continue pendant la réflexion.

### D.6 Comparaison des architectures de décision

Le brief demande de ne pas se limiter à un arbre de comportements et de comparer. Voici la comparaison, avec des critères qui comptent pour **ce** projet.

| Architecture | Principe | Testabilité | Déterminisme | Persistance | Coût CPU | Auteur de contenu | Explicabilité | Verdict |
|---|---|---|---|---|---|---|---|---|
| **Machine à états** | États et transitions explicites | Très bonne | Total | Très bonne | Très faible | Facile mais rigide | Bonne | Insuffisant seul pour la variété ; bon pour l'exécution locale |
| **Arbre de comportements** | Arbre de nœuds, succès/échec | Bonne | Total | Moyenne (état des nœuds) | Faible | Facile | Moyenne | Bon pour l'exécution, mauvais pour l'arbitrage global |
| **Subsumption** | Couches prioritées, chacune peut prendre la main | Moyenne | Total | Faible | Faible | Difficile | Faible | Proche de l'arbitre proposé, mais sans utilité |
| **Utility AI** | Chaque option notée, la meilleure gagne | Bonne | Total avec aléa à graine | Faible (recalculable) | Moyen | Facile, très moddable | Très bonne (scores) | **Retenu pour l'arbitrage individuel** |
| **GOAP** | But + actions avec préconditions/effets, recherche A* | Moyenne | Total | Moyenne (plan) | Élevé | Moyen | Bonne | **Retenu localement**, en secours d'une recette échouée |
| **HTN** | Décomposition hiérarchique de tâches composées | Très bonne | Total | **Excellente** (plan explicite) | Moyen | Moyen, très structuré | Très bonne | **Retenu pour les projets** |
| **Planification centralisée (style STRIPS global)** | Un planificateur unique pour tout le monde | Moyenne | Total | Bonne | Très élevé | Difficile | Moyenne | Écarté : explosion combinatoire, couplage total |
| **Essaim / stigmergie** | Indirect, par traces dans le monde | Difficile | Partiel | Naturelle | Faible | Difficile | Faible | **Retenu comme complément** : réservations, marquage de zone |
| **Apprentissage par renforcement** | Politique apprise par récompense | Très difficile | Faible | Lourde | Variable | Très difficile | Faible | Écarté pour le cœur |
| **LLM en décision** | Le modèle choisit l'action | Difficile | Non | Non | Élevé + réseau | Facile en apparence | Fausse | **Écarté du chemin de décision** |

**Lecture.** Aucune architecture unique ne couvre les trois échelles : projet (heures), décision individuelle (secondes), action (ticks). Le choix n'est donc pas « quelle IA », mais **quelle répartition entre trois mécanismes**.

### D.7 Architecture proposée : la triade

**[PROPOSITION]** Trois mécanismes, trois échelles, un seul point de décision.

| Couche | Rôle | Mécanisme | Échelle de temps | Persisté |
|---|---|---|---|---|
| **Projets** | Décomposer un objectif en tâches et les distribuer | HTN : méthodes de décomposition déclaratives | Minutes à jours | Oui, plan explicite |
| **Arbitrage** | Choisir ce que le compagnon fait maintenant | Utility AI sur intentions | Secondes | Non, recalculable |
| **Exécution** | Faire l'action | Arbre de comportements / machine à états sur Brain | Ticks | Partiellement |
| **Secours** | Résoudre un sous-but quand la recette échoue | GOAP borné sur un petit espace | À l'échec | Non, jetable |

**Pourquoi HTN et pas GOAP pour les projets.** Une recette HTN est **déclarative, inspectable, testable et sérialisable** : « construire un mur » se décompose en étapes connues. Un plan GOAP est calculé, donc plus souple mais plus cher et plus difficile à expliquer au joueur. Pour des projets confiés par un humain, la prévisibilité vaut mieux que l'élégance.

**Pourquoi Utility et pas HTN pour la décision individuelle.** Le compagnon doit choisir entre des options **hétérogènes** (dormir, accepter un contrat, discuter, se promener) dont les coûts et bénéfices ne se comparent pas structurellement. L'utilité donne une échelle commune et une explication chiffrée.

**Pourquoi GOAP en secours.** Une recette HTN peut échouer (le four n'existe pas, la pierre manque). Un petit planificateur local peut trouver un chemin de substitution (« fabriquer la pierre ») sans contaminer le plan global. Il est **borné** : profondeur maximale, temps maximal, échec explicite.

**Où va le LLM.** [PROPOSITION] En **périphérie**, sur trois usages : dialogue, reformulation des comptes rendus, et génération de « saveur » (noms, petites phrases). Jamais : choix d'action, allocation de ressources, décision de combat. Le LLM reçoit un état résumé et rend du **texte**, pas des ordres. Voir D-07 et D-12.

```mermaid
flowchart LR
    subgraph P["Projets - HTN"]
        G["Objectif"] --> M["Méthodes de décomposition"]
        M --> T["Graphe de tâches"]
        T --> C["Contrats publiés"]
    end
    subgraph I["Individu - Utility"]
        B["Besoins"] --> A["Arbitre"]
        TR["Traits"] --> A
        H["Humeur"] --> A
        R["Relations"] --> A
        C --> A
        O["Ordre du joueur"] --> A
        RO["Routine"] --> A
    end
    subgraph X["Exécution"]
        A --> BT["Comportement choisi"]
        BT --> NAV["Navigation et actions"]
        BT -->|"échec"| GO["GOAP local borné"]
        GO --> BT
    end
    NAV --> W["Monde"]
    W --> PER["Perception"]
    PER --> B
    NAV -->|"avancement"| T
```

### D.8 Éviter les comportements incohérents

Les règles ci-dessous ne sont pas des bonnes pratiques générales : ce sont les réponses directes aux modes d'échec de D.1.

| Mécanisme | Réponse à | Description | Vérification |
|---|---|---|---|
| **Point de décision unique** | Contradiction | Aucune autre couche n'écrit l'action exécutée | Invariant testé : une intention active par compagnon |
| **Classes de priorité** | Contradiction, absurdité | Hiérarchie non négociable | Test : un réflexe préempte toujours |
| **Fenêtre d'engagement** | Thrash | Durée minimale avant réexamen | Test : nombre de changements borné par minute |
| **Hystérésis** | Thrash | Gain minimal pour changer | Test : pas d'oscillation sur 100 cycles |
| **Détecteur d'oscillation** | Thrash | Verrouillage progressif et signalement | Test de scénario adversarial |
| **Croyances datées** | Omniscience | Le plan lit les croyances, jamais le monde | Revue de code : aucune requête monde dans `mind` |
| **Contraintes de zone** | Absurdité destructive | Zones protégées, blocs interdits, inventaires privés | Test : aucun bloc protégé cassé |
| **Politique d'échec** | Inertie | Taxonomie d'échec, réessai, abandon, réattribution | Test : tâche impossible libérée en moins de N s |
| **Trace de décision** | Invisibilité | Facteurs et gagnant enregistrés | Test : toute décision a une explication |
| **Budget de planification** | Explosion combinatoire | Profondeur et temps bornés, repli | Test de charge : plan surdimensionné |
| **Variation par traits et bruit** | Robotisation | Utilités différenciées | Test : deux profils opposés divergent |

**Invariants du domaine.** Ces propriétés doivent être vraies après chaque tick et vérifiées par des tests de propriétés.

1. Un compagnon a au plus une intention active.
2. Une tâche de plan est attribuée à au plus un contrat actif.
3. Une ressource réservée l'est par au plus un détenteur.
4. Aucune tâche ne référence une entité par instance : seulement par identifiant.
5. Un compagnon décédé n'a aucune intention.
6. Tout projet actif a un plan non vide ou un motif de blocage.
7. Aucun cycle dans le graphe de tâches.

### D.9 Mémoire : ce qu'on garde, comment on le retrouve

| Étape | Règle | Paramètre |
|---|---|---|
| **Encodage** | Un événement devient un souvenir si saillance > seuil | Seuil par type |
| **Saillance** | Nouveauté, intensité, implication du joueur, lien avec un besoin, répétition | Poids par facteur |
| **Consolidation** | Un événement répété devient un résumé ; les détails s'effacent | Fréquence, âge |
| **Indexation** | Par entité, lieu, type, période | Index borné |
| **Rappel** | Requête par index, jamais par balayage | Budget de rappel |
| **Oubli** | Éviction des entrées les moins saillantes et les plus anciennes | Budget par compagnon |
| **Protection** | Les souvenirs « clés » (événements marquants avec le joueur) ne sont jamais évincés | Liste bornée |

**Ce que la mémoire change dans le comportement.** [PROPOSITION]

- Préférence de lieu (« cet endroit est sûr »), de méthode (« ça a marché comme ça »).
- Réaction à une entité (« je me méfie de ce loup »).
- Référence sociale (« la fois où tu m'as soignée »).
- Évitement appris (« ne pas miner sous l'eau »).

**Ce qu'elle ne doit pas faire.** Créer une rancune infinie, bloquer un projet, ou produire des références à des choses que le joueur n'a pas vécues.

**Budget.** Voir C.7. Un compagnon avec 200 souvenirs coûte plus qu'un compagnon avec 20 : le budget doit être **par compagnon**, réglable, et non global, sinon un compagnon bavard affame les autres.

### D.10 Coordination de plusieurs compagnons

Deux familles, à combiner.

| Famille | Mécanisme | Avantages | Limites |
|---|---|---|---|
| **Implicite** | Réservations, marquage de zone, traces dans le monde | Pas de communication, robuste, déterministe | Ne transmet pas d'information riche |
| **Explicite** | Contrats, rôles, appels à l'aide, partage d'information | Coordination fine, coopération réelle | Coût de communication, risque de boucle |

**Mécanismes proposés.**

1. **Réservations** (`Claims`) : blocs, conteneurs, créatures, zones, objets. Un détenteur, une expiration, une justification. C'est le mécanisme anti-double-travail, et il fonctionne même sans communication.
2. **Contrats** : une tâche offerte à un compagnon, avec conditions (capacité, durée, risque). Acceptation ou refus **motivé**.
3. **Rôles** : dans un projet, des rôles (bâtisseur, porteur, guetteur) réduisent la négociation. Un rôle est un contrat pré-attribué avec préférences.
4. **Partage d'information** : un compagnon peut transmettre un fait perçu (« pierre en pénurie »). Coût borné, propagation limitée, pour éviter l'omniscience de groupe.
5. **Appel à l'aide** : un compagnon en difficulté (danger, charge trop lourde, blocage) émet une demande de priorité haute, visible dans le projet.

**Anti-blocage.** Un ordre de réservation **global** (par exemple trier les ressources par identifiant de zone) évite les interblocages : deux compagnons ne peuvent pas attendre chacun une ressource tenue par l'autre. C'est une règle simple qui évite une classe entière de bugs.

**Coopération physique.** [PROPOSITION] Une action peut demander **plusieurs acteurs** (porter un objet lourd, poser une poutre). Le contrat est alors un contrat de groupe, avec un chef et des participants, et une **synchronisation** : les participants doivent être présents, puis l'action se joue comme une seule unité. Si un participant disparaît, l'action est annulée proprement (pas de bloc à moitié posé).

### D.11 Apprentissage et évolution

| Ce qui évolue | Comment | Vitesse | Risque |
|---|---|---|---|
| Compétences | Pratique, rendements décroissants | Jours de jeu | Devenir indispensable |
| Traits | Événements marquants uniquement, bornés | Semaines | Dérive illisible |
| Préférences | Répétition, mémoire | Jours | Boucle de renforcement |
| Relations | Interactions, coopération, conflits | Jours | Polarisation |
| Routines | Répétition, demande du joueur | Jours | Rigidité |

**Règle de prudence.** Aucun apprentissage ne peut **réduire** la capacité d'un compagnon à faire son métier. L'évolution change les préférences et l'efficacité relative, pas l'éligibilité aux tâches de base.

### D.12 Place de l'agent conversationnel

Le brief ne demande pas de LLM ; il n'en interdit pas. La base en contient un. La position proposée est stricte.

| Usage | Autorisé | Condition |
|---|---|---|
| Dialogue de compagnon | Oui, optionnel | Hors chemin de décision, latence tolérée, texte seulement |
| Reformulation d'un compte rendu | Oui, optionnel | Données factuelles fournies, jamais inventées |
| Génération de noms, de petites phrases | Oui, optionnel | Une fois, à la création |
| Choix d'action, de cible, de ressource | **Non** | Interdit par conception |
| Exécution d'outil avec effet sur le monde | **Non** par défaut | Si activé un jour, passage obligatoire par l'arbitre et les permissions |

**Raisons.** Coût par appel, latence incompatible avec un tick, non-déterminisme (viole PR-11), surface d'attaque (injection de consigne), dépendance à un service externe (D-12), et surtout : un joueur ne peut pas comprendre une décision qu'il ne peut pas expliquer.

### D.13 Explicabilité et diagnostic

**Exigence.** Toute décision doit pouvoir être expliquée au joueur **et** au développeur.

| Support | Contenu | Public |
|---|---|---|
| Phrase de statut | « Je range le champ nord ; je suis fatiguée » | Joueur |
| Panneau « pourquoi ? » | Intention, classe, score, alternatives écartées | Joueur curieux |
| Trace de décision | Facteurs, scores, graine, horodatage | Développeur |
| Commande de diagnostic | État complet d'un compagnon, projet, réservation | Développeur, support |
| Rejeu | Séquence d'états à partir d'une graine | Développeur |

**Format de trace.** Un enregistrement court par décision, avec un identifiant de corrélation vers le projet et la tâche. Stocké en mémoire dans un anneau borné, écrit sur disque seulement à la demande.

### D.14 Questions ouvertes de la partie D

| Réf. | Question | Enjeu |
|---|---|---|
| Q-02 | Les croyances doivent-elles être partagées au niveau de la maisonnée ? | Diversité contre efficacité |
| Q-03 | Une intention peut-elle être « négociée » entre deux compagnons ? | Réalisme contre coût |
| Q-04 | La personnalité doit-elle être visible en nombres ? | Lisibilité contre transparence |
| Q-05 | Faut-il un mode « sans humeur » complet ? | Confort contre cohérence |
| Q-06 | Une mémoire peut-elle être perdue (amnésie, événement) ? | Narration contre attrition |
| Q-07 | Le LLM est-il une dépendance assumée ou une option expérimentale ? | Coût, sécurité, déterminisme |

---
## Partie E — Système de projets collectifs

### E.1 Vocabulaire et concepts

Le système échoue s'il confond ces sept objets. Ils sont donc définis avant tout le reste.

| Concept | Définition | Porté par | Persisté |
|---|---|---|---|
| **Objectif** | Ce que le joueur veut obtenir, en langage de jeu : « un mur de pierre autour du potager » | Joueur | Oui |
| **Projet** | L'instance qui poursuit un objectif, avec son périmètre, ses contraintes, ses priorités | Registre | Oui |
| **Plan** | Le graphe de tâches qui réalise l'objectif | Projet | Oui |
| **Tâche** | Une unité de travail décomposable ou terminale | Plan | Oui |
| **Contrat** | L'attribution d'une tâche à un compagnon, avec conditions et durée | Registre | Oui |
| **Action** | L'exécution concrète d'une étape (aller, casser, poser, prendre) | Exécution | Non |
| **Réservation** | Le droit exclusif temporaire sur une ressource (bloc, conteneur, zone, créature, objet) | Registre | Oui |

**Distinction critique : tâche et contrat.** Une tâche est un besoin de travail. Un contrat est une promesse d'exécution. Une tâche peut avoir zéro, un ou plusieurs contrats au cours de sa vie ; un contrat ne concerne qu'une tâche. Cette séparation est ce qui permet la réattribution sans casser le plan.

**Distinction critique : plan et exécution.** Le plan ne contient **aucune** référence à une entité, un bloc ou un objet réel. Il contient des **descripteurs** : coordonnées, identifiants, types, quantités. C'est ce qui rend un plan rechargeable et vérifiable.

### E.2 Cycle de vie d'un projet

```mermaid
stateDiagram-v2
    [*] --> Brouillon
    Brouillon --> Valide: joueur valide
    Brouillon --> [*]: abandon
    Valide --> Planifie: décomposition
    Planifie --> Actif: premier contrat accepté
    Planifie --> Bloque: aucun plan possible
    Actif --> EnPause: ordre du joueur
    EnPause --> Actif: reprise
    Actif --> Bloque: dépendance indisponible
    Bloque --> Actif: dépendance restaurée
    Actif --> Actif: réattribution
    Actif --> Acheve: postconditions vérifiées
    Actif --> Echoue: échec définitif
    Actif --> Abandonne: joueur annule
    Bloque --> Echoue: délai dépassé
    Acheve --> Archive
    Echoue --> Archive
    Abandonne --> Archive
    Archive --> [*]
```

| État | Sens | Sorties possibles | Ce qui est persisté |
|---|---|---|---|
| Brouillon | En cours de paramétrage, rien n'est engagé | Validation, abandon | Paramètres, aperçu |
| Validé | Prêt à planifier | Planification | Paramètres, contraintes |
| Planifié | Plan construit, aucune exécution | Actif, Bloqué | Plan complet |
| Actif | Au moins un contrat en cours | Pause, Bloqué, Achevé, Échoué, Abandonné | Plan, contrats, réservations |
| En pause | Suspendu par le joueur ou par une règle | Actif, Abandonné | Tout, plus le motif |
| Bloqué | Une dépendance manque ou un plan est impossible | Actif, Échoué | Motif structuré |
| Achevé | Postconditions vérifiées | Archive | Bilan, contributions |
| Échoué | Échec définitif | Archive | Motif, bilan partiel |
| Abandonné | Annulation volontaire | Archive | Bilan partiel, nettoyage |
| Archivé | Conservé pour l'historique | — | Résumé agrégé seulement |

**Règle de transition.** Toute transition est **journalisée** avec son motif. Un projet ne peut pas changer d'état sans une entrée de journal. C'est ce qui rend la reprise fiable.

### E.3 Création d'un projet

| Source | Déclencheur | Ce qui est pré-rempli | Validation |
|---|---|---|---|
| Joueur, manuel | Panneau de projet | Rien | Toujours requise |
| Joueur, modèle | Choix d'un modèle (« ferme », « mur », « mine ») | Type, contraintes, priorité | Requise |
| Routine | Heure, événement périodique | Type, zone, période | Une fois, à la création de la routine |
| Événement du monde | Récolte mûre, stock bas, dégât | Type, cible | Selon la politique de confiance |
| Autre projet | Dépendance (« il manque de la pierre ») | Type, quantité | Si autorisé par le projet parent |

**Paramètres d'un projet.** [PROPOSITION]

| Paramètre | Nature | Défaut | Effet |
|---|---|---|---|
| Périmètre | Zone, liste de blocs, entités, conteneurs | Zone sélectionnée | Ce que le projet peut toucher |
| Objectif | Type + paramètres | Type choisi | Détermine la décomposition |
| Priorité | Basse, normale, haute, critique | Normale | Arbitrage entre projets |
| Exclusivité | Aucun, partiel, total | Partiel | Concurrence sur les compagnons |
| Contraintes horaires | Fenêtre, jours | Aucune | Quand travailler |
| Contraintes de risque | Niveau accepté | Moyen | Refus de zones dangereuses |
| Budget de ressources | Quantités maximales | Illimité dans le périmètre | Évite de vider les réserves |
| Autorisations | Casser, poser, ouvrir, prendre | Selon zone | Barrière de sécurité |
| Compagnons assignés | Liste ou laisser faire | Tous disponibles | Contrôle direct |

**Aperçu avant validation.** [PROPOSITION] Le système propose un **aperçu** : nombre de tâches estimé, ressources estimées, durée relative (courte, moyenne, longue, très longue — jamais en minutes), risques détectés. C'est ce qui rend la création utilisable sans transformer le joueur en chef de chantier.

### E.4 Décomposition : la bibliothèque de méthodes

La décomposition est **déclarative** : chaque type d'objectif possède une ou plusieurs méthodes, avec des préconditions et un résultat.

| Méthode | Objectif | Décomposition | Préconditions | Difficulté |
|---|---|---|---|---|
| `construire_structure` | Bâtir selon un plan de blocs | Lire le plan → grouper par couche → trier par accessibilité → approvisionner → poser → vérifier | Plan valide, zone libre, matériaux identifiés | Élevée |
| `recolter_zone` | Récolter une culture, un arbre, un minerai | Scanner la zone → filtrer par maturité/type → ordonner par distance → récolter → replanter → déposer | Zone connue, outils | Moyenne |
| `entretenir_ferme` | Maintenir une parcelle | Cycle périodique : inspecter → semer/replanter → irriguer → récolter → stocker | Parcelle définie | Moyenne |
| `exploiter_mine` | Extraire dans une zone | Définir galerie → étayer → creuser → trier → remonter → stocker | Zone, matériaux d'étaiement | Élevée |
| `transporter` | Déplacer des ressources | Inventorier source → inventorier destination → lots → itinéraire → charger → déplacer → décharger → vérifier | Deux points, capacité | Moyenne |
| `amenager_base` | Organiser un espace | Ranger → étiqueter → placer mobilier → éclairer → vérifier | Zone, objets | Moyenne |
| `produire` | Fabriquer un lot d'objets | Recette → dépendances → approvisionner → fabriquer → livrer | Recette, établi | Moyenne |
| `patrouiller` | Surveiller | Points de passage → tournées → réactions → rapport | Zone, menace | Faible |
| `explorer` | Cartographier | Frontière → points d'intérêt → parcours → rapport | Zone inconnue | Moyenne |
| `preparer_evenement` | Organiser une activité collective | Lieu → objets → invitations → déroulement | Zone, participants | Faible |

**Composition.** Une méthode peut produire des sous-objectifs qui utilisent d'autres méthodes. C'est ainsi qu'un projet « construire une ferme » contient « aménager », « construire » et « entretenir ». La profondeur est bornée (proposition : 4 niveaux) pour éviter une explosion.

**Espace de recherche.** [PROPOSITION] Les paramètres de décomposition (taille des lots, ordre, parallélisme) sont choisis par une **recherche bornée** sur un petit nombre de variantes, évaluées par un coût estimé : déplacement total, attente, risque. Pas de planification optimale : une bonne solution en temps borné.

### E.5 Planification

**Étapes.**

1. **Résolution de l'objectif** en méthode (ou choix parmi plusieurs).
2. **Expansion** en graphe de tâches, avec dépendances (ordre partiel, pas séquence rigide).
3. **Estimation** : ressources nécessaires, déplacements, durée relative, risques.
4. **Vérification de faisabilité** : capacités disponibles, ressources accessibles, zone autorisée. Un échec ici produit un **motif de blocage structuré**, pas une tâche qui boucle.
5. **Publication** des tâches prêtes (dont les dépendances sont satisfaites) comme offres de contrat.

**Représentation du graphe.** Nœuds = tâches ; arêtes = dépendances (finit-avant, a-besoin-de, même-zone, même-outil). Les tâches sans dépendance non satisfaite sont **prêtes**. Un compteur de dépendances par tâche évite de reparcourir le graphe à chaque tick.

**Réparation plutôt que replanification.** Quand une tâche échoue, la réponse par défaut est **locale** : réessayer, substituer, insérer une sous-tâche. La replanification complète est un dernier recours, car elle coûte cher et perturbe les contrats en cours.

**Déclencheurs de replanification.** Zone modifiée de façon significative, ressource devenue inaccessible, capacité perdue, nouvelle contrainte du joueur, échec répété d'une même tâche. Chaque replanification est comptée et bornée.

**Coût.** [HYPOTHÈSE] Un plan de 200 tâches doit se construire en moins de 50 ms de temps CPU, étalé sur plusieurs ticks. Au-delà, la méthode de décomposition est trop fine et doit être revue. À mesurer en P-06.

### E.6 Attribution des contrats

**Principe.** Le projet publie des offres. Le compagnon accepte ou refuse. L'attribution n'est **pas** un ordre : c'est une rencontre entre une offre et une utilité.

| Critère | Rôle | Poids indicatif |
|---|---|---|
| Capacité requise | Filtre éliminatoire | — |
| Disponibilité | Filtre (déjà engagé, en pause, blessé) | — |
| Compétence | Score principal | Fort |
| Distance au lieu | Score | Moyen |
| Charge de travail récente | Équité | Moyen |
| Affinité avec les autres participants | Score | Faible à moyen |
| Préférence personnelle (trait, mémoire) | Score | Faible |
| Risque perçu | Pénalité | Moyen |
| Rotation | Équité sur les tâches répétitives | Faible |

**Règles.**

- Un contrat accepté est **exclusif** : le compagnon ne prend pas d'autre contrat de même classe.
- Un contrat refusé renvoie un **motif** au projet (fatigue, capacité, risque, distance, antipathie), qui alimente le diagnostic et l'interface.
- Un contrat non pourvu après un délai déclenche : élargissement du périmètre de recherche, puis réduction des exigences (compétence), puis blocage signalé.
- L'attribution est **déterministe** à charge égale : départage par identifiant, pas par ordre d'itération.

**Anti-famine.** Un compagnon qui n'a rien fait depuis longtemps voit sa priorité d'attribution monter légèrement. Un compagnon surchargé la voit baisser. C'est une correction douce, bornée, jamais un renversement.

### E.7 Exécution et coopération

| Mode | Description | Exemple | Complexité |
|---|---|---|---|
| **Solo** | Un contrat, un acteur | Poser un bloc | Faible |
| **Séquentiel** | Deux tâches liées par une dépendance | Creuser puis étayer | Faible |
| **Parallèle partitionné** | La même tâche divisée en zones | Trois compagnons, trois rangées de blé | Moyenne |
| **Coopératif synchrone** | Plusieurs acteurs pour une action | Porter une poutre à deux | Élevée |
| **Coopératif asynchrone** | Rôles complémentaires | Un qui casse, un qui transporte | Moyenne |
| **Avec assistance** | Un expert guide, d'autres exécutent | Bâtisseuse + aide | Moyenne |

**Unités de travail.** Une tâche se découpe en actions atomiques avec précondition, effet et durée. Une action interrompue doit laisser le monde dans un état **cohérent** : soit faite, soit pas faite. Pour les actions non atomiques (poser plusieurs blocs), la granularité est le bloc.

**Passation.** Quand un compagnon quitte un contrat, il :
1. termine ou annule l'action en cours proprement ;
2. libère ou transfère ses réservations ;
3. dépose le matériel au point convenu si demandé ;
4. écrit un **état de reprise** (position, progression, matériel) ;
5. le projet réattribue avec cet état.

**Point de rendez-vous.** Les actions coopératives exigent un point de rendez-vous et une fenêtre d'attente bornée. Un participant en retard ne bloque pas indéfiniment : au-delà du délai, l'action est annulée et le contrat redevient disponible.

### E.8 Suivi et comptes rendus

| Niveau | Information | Fréquence | Support |
|---|---|---|---|
| Projet | État, progression, blocages, temps relatif | Sur changement, agrégé par seconde | Interface de projet |
| Tâche | Prête, en cours, bloquée, terminée, échouée | Sur changement | Interface, journal |
| Compagnon | Contrat courant, intention, motif | Sur changement significatif | Panneau compagnon |
| Contribution | Qui a fait quoi, combien | En continu, agrégé | Registre, bilan de fin |
| Monde | Zones actives, chantiers visibles | En continu | Carte, marqueurs |

**Progression.** [PROPOSITION] Deux mesures distinctes, toujours affichées ensemble : **avancement planifié** (tâches terminées / tâches du plan, pondérées par le coût estimé) et **avancement réel** (effet constaté sur le monde). L'écart entre les deux est le meilleur indicateur de plan faux, et c'est un signal de diagnostic.

**Anti-spam.** Une notification de projet n'est envoyée qu'à des seuils (démarrage, 25 %, 50 %, 75 %, blocage, fin) et à la demande. Les événements mineurs vont au journal.

### E.9 Interruptions

| Cause | Détection | Effet immédiat | Reprise |
|---|---|---|---|
| Ordre du joueur | Intention C→S | Préemption classe 2 | Le contrat retourne au projet |
| Danger | Capteur | Préemption classe 0/1 | Reprise après retour au calme |
| Besoin critique | Arbitre | Suspension du contrat | Reprise après satisfaction |
| Nuit, météo | Horloge | Pause selon la politique du projet | Reprise programmée |
| Mort du compagnon | Événement | Contrat annulé, réservations libérées | Réattribution |
| Déchargement de chunk | Monde | Passage en simulation abstraite | Reprise au rechargement |
| Redémarrage serveur | Chargement | Relecture du journal, vérification | Reprise vérifiée |
| Perte de capacité | Inventaire, outil cassé | Suspension, demande de matériel | Reprise ou blocage |
| Conflit de réservation | Registre | Attente bornée | Reprise ou réattribution |
| Modification du monde par le joueur | Événement | Revalidation des tâches concernées | Réparation du plan |

**Règle.** Une interruption n'est jamais une perte. Toute interruption produit un **état de reprise** persisté, sauf si la tâche est atomique et non commencée.

### E.10 Réattribution et remplacement

**Quand.** Compagnon indisponible, mort, occupé trop longtemps, incompétent pour la tâche, en conflit avec un participant, ou retiré par le joueur.

**Comment.**

1. Le contrat est marqué « à réattribuer » avec un motif.
2. L'état de reprise est figé (progression, matériel, réservations).
3. Les offres sont republiées avec l'état de reprise joint.
4. Le nouvel acceptant reçoit l'état et reprend au point exact, ou reprend la tâche depuis le début si l'état est inutilisable.
5. Les réservations sont transférées ou libérées, jamais dupliquées.

**Règle de sûreté.** Le transfert de réservation est **atomique** : soit l'ancien détenteur perd la réservation et le nouveau l'obtient, soit rien ne change. Aucun état intermédiaire où deux détenteurs coexistent.

**Coût du remplacement.** [HYPOTHÈSE] Une réattribution coûte moins qu'une reprise depuis zéro dès que la tâche dépasse quelques dizaines d'actions. En dessous, reprendre depuis le début est plus simple et plus sûr. Un seuil par type de tâche est nécessaire.

### E.11 Échec et récupération

| Classe d'échec | Exemple | Politique |
|---|---|---|
| **Transitoire** | Chemin temporairement bloqué, cible en mouvement | Réessai avec délai croissant, borne |
| **Ressource** | Matériau manquant, conteneur plein | Sous-objectif d'approvisionnement, puis blocage si impossible |
| **Capacité** | Outil cassé, capacité absente | Demande, apprentissage, ou réattribution |
| **Sécurité** | Zone dangereuse, bloc protégé | Refus explicite, rapport, jamais de contournement |
| **Conflit** | Réservation contestée | Attente bornée, arbitrage par priorité, puis renoncement |
| **Impossible** | Bloc impossible à atteindre, structure invalide | Abandon de la tâche, réparation du plan ou échec du projet |
| **Boucle** | Tentative répétée sans progrès | Détection par absence de progrès, escalade |

**Détection de boucle.** Un compteur de tentatives et un indicateur de progrès (le monde change-t-il ?) ; au-delà d'un seuil, la tâche est marquée impossible avec les traces, et le projet décide.

**Compensation.** Une action qui a consommé une ressource sans produire d'effet utile doit être **compensée** si possible (reposer le bloc, remettre l'objet). Quand ce n'est pas possible, l'écart est enregistré dans le bilan, pas caché.

### E.12 Achèvement et vérification

**Deux conditions, toutes deux nécessaires :**

1. **Plan achevé** : toutes les tâches terminales sont terminées.
2. **Postconditions vérifiées** : l'état du monde correspond à l'objectif.

| Postcondition | Vérification | Exemple |
|---|---|---|
| Structure | Comparaison bloc par bloc avec le plan | Mur complet |
| Quantité | Comptage dans les conteneurs de destination | 64 pierres livrées |
| État de parcelle | Types de cultures et maturité | Blé semé sur toute la parcelle |
| Absence | Aucun bloc interdit dans la zone | Aucun objet au sol |
| Inventaire | Contenu attendu | Outils rendus |

**Écart.** Un écart entre plan achevé et postcondition déclenche une **passe d'audit** : le projet cherche les tâches manquantes et les rejoue. Deux passes d'audit infructueuses = projet en échec partiel, avec rapport honnête.

**Bilan.** À l'achèvement : tâches, durées relatives, contributions par compagnon, ressources consommées, incidents, écarts. Ce bilan alimente le registre, l'interface, et éventuellement une reformulation par LLM (option).

### E.13 Persistance et reprise après sauvegarde

C'est l'exigence la plus dure du brief, et celle qui contraint le plus l'architecture.

**Ce qui doit survivre :**

- l'objectif et ses paramètres ;
- le plan et l'état de chaque tâche ;
- les contrats et leur état de reprise ;
- les réservations et leur expiration ;
- le journal des actions en cours ;
- l'historique des contributions ;
- les compteurs de tentatives et de replanification.

**Ce qui ne doit pas être persisté :** les intentions, les croyances volatiles, les chemins calculés, les scores d'utilité. Tout cela est recalculable ; le persister crée des incohérences.

```mermaid
sequenceDiagram
    participant Srv as Serveur
    participant Reg as Registre
    participant Jrn as Journal
    participant Sim as Simulation

    Note over Srv: Sauvegarde demandée
    Srv->>Reg: Fige les registres
    Srv->>Jrn: Force l'écriture des intentions en cours
    Srv->>Reg: Écrit profils, projets, réservations
    Srv->>Reg: Marque la sauvegarde complète
    Note over Srv: Redémarrage
    Srv->>Reg: Charge et valide
    Srv->>Jrn: Rejoue les intentions non confirmées
    Srv->>Sim: Vérifie l'état réel des actions en cours
    Sim->>Reg: Confirme ou annule chaque action
    Sim->>Srv: Rapport de reprise
```

**Reprise vérifiée.** Au chargement, pour chaque action en cours : on compare l'intention, l'effet attendu et l'état du monde. Trois issues : confirmée, à refaire, à annuler. Aucune quatrième.

**Cas difficiles.**

| Cas | Réponse |
|---|---|
| Sauvegarde pendant une pose de bloc | Le journal dit « poser (x,y,z) pierre » ; au chargement, le bloc est là ou pas ; pas de doublon |
| Compagnon mort pendant la sauvegarde | Contrat annulé, tâche republiée |
| Chunk déchargé au moment de la sauvegarde | La tâche attend ; aucune supposition sur le contenu |
| Projet modifié par une mise à jour de mod | Version de schéma par projet ; migration ; si impossible, projet archivé avec rapport |
| Sauvegarde pendant une replanification | La replanification est atomique : soit l'ancien plan, soit le nouveau |
| Deux compagnons ont réservé le même conteneur (bug ou corruption) | Détection au chargement, arbitrage par date de réservation, rapport |

**Test obligatoire.** P-07 : scénario automatisé de 20 sauvegardes à des instants aléatoires pendant un projet, avec vérification qu'aucune ressource n'est dupliquée et qu'aucune tâche n'est perdue.

### E.14 Articulation avec l'intelligence individuelle

C'est ici que se joue le risque de « deux systèmes de planification concurrents ». La réponse est une **chaîne d'autorité unique**, pas une négociation.

| Couche | Ce qu'elle décide | Ce qu'elle ne décide pas |
|---|---|---|
| Projet | Quelles tâches existent, dans quel ordre, avec quelles contraintes | Qui les fait, ni quand exactement |
| Offre | Quelles tâches sont proposées, à quelles conditions | Qui accepte |
| Utilité individuelle | Quelle intention a le plus de valeur pour ce compagnon | Ce que le projet doit faire |
| Arbitre | L'intention exécutée **maintenant** | Le plan |
| Exécution | Comment faire l'action | Quoi faire |

**Trois règles qui empêchent la concurrence.**

1. **Le projet n'écrit jamais une intention.** Il écrit une offre. Une offre non acceptée n'a aucun effet.
2. **L'individu ne modifie jamais le plan.** Il peut refuser, suspendre, échouer : il renvoie un **état**, pas une instruction.
3. **L'arbitre est unique et sans exception.** Aucun système ne peut contourner l'arbitre, y compris les réflexes : ils sont une classe de l'arbitre, pas un chemin parallèle.

```mermaid
sequenceDiagram
    participant Proj as Projet
    participant Arb as Arbitre
    participant Cie as Compagnon
    participant Exe as Exécution
    participant Mon as Monde

    Proj->>Cie: Offre de contrat T42, conditions
    Cie->>Arb: Intention candidate, utilité calculée
    Arb->>Arb: Compare avec repos, routine, ordre du joueur
    Arb-->>Cie: Retient le contrat T42
    Cie->>Proj: Acceptation avec conditions
    Arb->>Exe: Action : aller à la parcelle
    Exe->>Mon: Déplacement
    Mon-->>Exe: Position
    Exe-->>Proj: Avancement 30 pour cent
    Note over Arb: Fatigue au-dessus du seuil
    Arb->>Exe: Préemption, aller dormir
    Arb->>Proj: Suspension motivée du contrat T42
    Note over Proj: La tâche redevient disponible avec état de reprise
```

**Conséquence sur la conception.** Un projet n'a **pas** besoin de savoir ce que fait un compagnon : il observe des états de tâche. Un compagnon n'a **pas** besoin de comprendre le projet : il voit une offre et ses conditions. Les deux systèmes sont faiblement couplés, et c'est ce qui permet de les tester séparément.

### E.15 Plusieurs projets en parallèle

| Situation | Règle |
|---|---|
| Deux projets veulent le même compagnon | Priorité du projet, puis utilité, puis équité |
| Deux projets veulent la même zone | Blocage, arbitrage par priorité, ou partition si possible |
| Deux projets veulent la même ressource | Réservation par ordre de priorité, puis de création |
| Un projet critique affame les autres | Signalement au joueur, jamais silencieux |
| Un projet bloqué depuis longtemps | Escalade, proposition d'abandon ou de replanification |
| Un joueur crée 20 projets | Avertissement, limite souple, dégradation contrôlée |

**Capacité de travail.** [PROPOSITION] Un projet consomme une part de la « capacité » de la maisonnée, exprimée en compagnons-heures estimés. Un projet prioritaire peut réquisitionner, avec un signalement clair. C'est plus lisible qu'une file globale invisible.

### E.16 Modèles de projets et récurrence

- Un projet peut être **enregistré comme modèle** : paramètres, contraintes, méthode de décomposition, sans les références au monde.
- Un modèle peut être **partagé** (fichier, datapack).
- Une **routine de projet** crée un projet à intervalle, avec possibilité de « ne rien faire si le précédent n'est pas fini ».
- Un modèle peut être **paramétré** : la zone reste à définir à l'instanciation.

**[QUESTION]** D-11 : format d'export, et faut-il accepter des modèles d'origine externe (surface d'attaque, voir C.9).

### E.17 Cas d'étude

**Cas 1 — Le mur de pierre (construction, 3 compagnons).**

1. Le joueur sélectionne une zone, choisit « construire un mur », fournit un modèle de blocs.
2. Le système estime : 320 blocs, environ 200 pierres, 3 compagnons, difficulté moyenne. Il détecte que la zone contient un coffre : il le signale et propose de l'exclure.
3. Validation. Décomposition : approvisionnement (mine la plus proche ou coffre de réserve), pose par couches, vérification.
4. Attribution : la bâtisseuse accepte la pose ; deux porteuses acceptent l'approvisionnement, l'une refuse à cause de la distance et est remplacée.
5. Un creeper explose au milieu du mur. Le réflexe préempte, la fuite réussit, deux blocs manquent. La vérification finale détecte l'écart, une passe d'audit rejoue la pose.
6. Bilan : 320 blocs, 3 contributions, 1 incident, 0 ressource perdue.

**Cas 2 — La ferme entretenue (récurrence, 2 compagnons).**

1. Projet récurrent quotidien, fenêtre de jour, priorité basse.
2. Le premier jour, la parcelle est ensemencée. Le deuxième jour, rien à faire : le projet se termine en « rien à faire » et se replanifie.
3. À la récolte, l'entrepôt est plein : blocage « ressource », sous-objectif de rangement, puis reprise.
4. Un compagnon tombe malade (humeur basse, fatigue) : il suspend, l'autre reprend sa moitié.
5. Le joueur annule : le projet s'arrête proprement, la parcelle reste dans un état cohérent.

**Cas 3 — La mine supervisée (risque, 4 compagnons).**

1. Zone de mine, contrainte « ne pas creuser sous l'eau », risque moyen, éclairage obligatoire.
2. Décomposition : galerie principale, étais, extraction, remontée, tri.
3. La prudence d'une compagnonne lui fait refuser une poche sombre : elle signale, le projet envoie une éclaireuse, la poche est éclairée, le travail reprend.
4. Un éboulement (bloc de sable) bloque un chemin : tâche de dégagement insérée, coût revu.
5. Le serveur redémarre au milieu. Au chargement : 3 actions confirmées, 1 à refaire, 0 doublon.
6. Bilan : rendement, incidents, temps relatif par étape.

### E.18 Questions ouvertes de la partie E

| Réf. | Question | Enjeu |
|---|---|---|
| Q-09 | Un projet peut-il modifier le monde de façon destructive avec autorisation implicite ? | Confiance contre sécurité |
| Q-10 | Faut-il un plafond au nombre de projets actifs ? | Lisibilité contre liberté |
| Q-11 | Les projets doivent-ils être partagés entre joueurs d'un serveur ? | Multijoueur, permissions |
| Q-12 | Un compagnon peut-il **proposer** un projet ? | Initiative forte, bruit possible |
| Q-13 | Faut-il une notion de coût (ressources, temps) pour lancer un projet ? | Économie contre accessibilité |

---
## Partie F — Performance

### F.1 Exigence et philosophie

L'exigence du brief : gérer beaucoup de compagnons sans dégrader le jeu, mesurer, traiter progressivement, ne pas fixer de plafond arbitraire, et repousser les limites par paliers.

Quatre règles de méthode en découlent.

1. **Aucun chiffre sans mesure.** Toute affirmation de coût dans ce document est une proposition ou une hypothèse, jamais un résultat.
2. **Budget avant optimisation.** Un système sans budget ne peut pas être optimisé : on ne sait pas ce qui coûte trop.
3. **Dégradation avant saturation.** Le système doit ralentir proprement, avec un comportement visible, avant de faire baisser les images par seconde du joueur.
4. **Le coût suit l'activité.** Un compagnon qui dort, hors écran, ou sans projet doit coûter presque rien. C'est la propriété la plus rentable de toute l'architecture.

**Ce que l'on ne peut pas promettre.** Un nombre de compagnons garanti. Le coût dépend du monde (densité, pathfinding), du matériel, des autres mods et du type de projets. La seule promesse tenable est une **courbe** : voici ce que coûte N compagnons dans tel scénario, et voici comment on repousse la limite.

### F.2 Métriques

| Métrique | Définition | Où | Cible initiale (proposition) | Seuil d'alerte |
|---|---|---|---|---|
| **Coût mod par tick** | Temps CPU du mod par tick serveur | Instrumentation `[PERF]` | ≤ 2,7 ms à 50 compagnons | > 4 ms |
| **Percentiles** | p50, p95, p99, max sur fenêtre de 5 min | Instrumentation | p99 ≤ 2 × p50 | p99 > 3 × p50 |
| **Pics** | Ticks au-delà de 3 × la médiane | Instrumentation | < 0,1 % des ticks | > 1 % |
| **Allocations** | Octets alloués par tick par le mod | Profileur mémoire | < 64 Kio/tick à 50 compagnons | > 256 Kio/tick |
| **Pauses GC** | Nombre et durée des pauses attribuables | Profileur | Aucune pause > 20 ms | Pause > 50 ms |
| **Réseau** | Octets par seconde et par joueur | Compteurs de payloads | < 8 Kio/s en jeu normal | > 32 Kio/s |
| **Sauvegarde** | Durée d'écriture et taille | Instrumentation | < 200 ms, < 2 % du monde | > 1 s |
| **Latence de décision** | Délai entre événement et réaction | Traces | < 250 ms pour un réflexe | > 1 s |
| **Travail reporté** | Nombre de travaux en attente | Ordonnanceur | 0 en régime stable | Croissance continue |
| **Coût par compagnon actif** | Coût marginal d'un compagnon actif | Banc d'essai | ≈ 100 µs/tick (modèle F.3), décroissant avec le LOD | > 2 × le modèle |

**Instrumentation.** [PROPOSITION] Des compteurs par étape du pipeline (C.5), par classe de travail, par module, plus un marqueur de mesure `[PERF]` dans les journaux, dans l'esprit de ce que le porteur du projet a déjà utilisé. Les valeurs doivent être récupérables dans les logs sans profileur externe, pour que les rapports de joueurs soient exploitables.

### F.3 Budgets : un modèle paramétrique, pas une somme de chiffres inventés

La version 0.1 additionnait dix budgets pour obtenir « ~2,7 ms » sans montrer d'où venaient les termes, ni comment le total variait avec le nombre de compagnons. C'était une fausse précision. La version 0.2 remplace cette table par un **modèle de coût explicite** : chaque terme a une signification, une valeur retenue et une plage, et le total se recalcule pour chaque scénario de charge.

**Formule.**

```
T_tick  =  F_fixe
         + n_actifs   × c_actif
         + n_abstraits × c_abstrait
         + n_dormants × c_dormant
         + b_planification + b_attribution + b_suivi
         + b_reseau
```

**Paramètres retenus.** [HYPOTHÈSE] Toutes les valeurs sont des ordres de grandeur de conception, à remplacer par les mesures de P-05. La colonne « plage » indique l'incertitude assumée ; elle n'est pas décorative : c'est elle qui justifie la marge.

| Paramètre | Valeur retenue | Plage plausible | D'où vient la valeur |
|---|---|---|---|
| `F_fixe` — événements, invalidation, ordonnanceur, saleté | 160 µs | 100–250 µs | Structure du pipeline (11 étapes), pas de mesure |
| `c_actif` — coût par compagnon actif | 98 µs | 60–160 µs | Perception 20, besoins 3, arbitrage amorti 20, exécution 55 |
| `c_abstrait` — coût par compagnon hors champ | 8 µs | 2–15 µs | Besoins et progression grossière, sans entité ni chemin |
| `c_dormant` — coût par profil sans entité | ~0 µs | 0–0,5 µs | Aucun travail par tick ; coût seulement à la sauvegarde |
| `b_planification` — quanta de plan | 400 µs | 0–800 µs | 2 quanta de 200 µs, seulement si un projet évolue |
| `b_attribution` — contrats et réservations | 120 µs | 0–400 µs | Seulement quand un projet change d'état |
| `b_suivi` — agrégats, notifications | 100 µs | 40–200 µs | Agrégation par seconde |
| `b_reseau` — sérialisation | 240 µs | 80–400 µs | Dépend du nombre de joueurs, pas des compagnons |

**Dérivation du scénario S3** (50 profils : 10 actifs, 15 abstraits, 25 dormants ; 6 projets ; 1 joueur) :

| Poste | Calcul | µs/tick |
|---|---|---|
| Fixe | `F_fixe` | 160 |
| Compagnons actifs | 10 × 98 | 980 |
| Compagnons abstraits | 15 × 8 | 120 |
| Compagnons dormants | 25 × 0 | 0 |
| Planification | 2 × 200 | 400 |
| Attribution | forfait | 120 |
| Suivi | forfait | 100 |
| Réseau | 1 joueur | 240 |
| **Total modélisé** | | **2 120** |
| **Enveloppe retenue** | 2 120 × 1,27 | **2 700** |

**Budget par compagnon.** [PROPOSITION] L'enveloppe d'un compagnon **actif** est de **100 µs par tick** (98 arrondis), dont 20 de perception, 3 de besoins, 20 d'arbitrage amorti et 55 d'exécution. Un compagnon **abstrait** dispose de 8 µs. Un compagnon **dormant** ne coûte rien tant qu'il n'est pas matérialisé. Le plafond est souple : un compagnon qui dépasse son enveloppe voit sa fréquence de décision baisser, il ne ralentit pas les autres. La version 0.1 annonçait 60 µs : ce chiffre était incompatible avec son propre budget de perception et d'exécution, et il est corrigé.

**Fréquences de décision qui produisent ce coût.** Un compagnon actif prend une décision d'arbitrage **toutes les 10 ticks** (0,5 s), avec des réflexes à chaque tick. Dix compagnons actifs produisent donc **une décision par tick en moyenne**, à 200 µs par décision. C'est ce couplage — fréquence × coût unitaire — qui rend le budget vérifiable, et non le nombre de compagnons seul.

| Niveau de détail | Décision | Perception | Pathfinding | Coût retenu |
|---|---|---|---|---|
| Actif, proche du joueur | Toutes les 10 ticks | Chaque tick, cache 1 s | Complet, budgété | 98 µs |
| Actif, hors champ | Toutes les 20 ticks | Toutes les 10 ticks | Approximatif | ~40 µs |
| Abstrait | Toutes les 100 ticks | Événementielle | Aucun | 8 µs |
| Dormant | Aucune | Aucune | Aucun | ~0 |

**Budget par travail.** Chaque travail long a une durée maximale (quantum) : 100 µs par défaut, 200 µs pour la planification. Au-delà, il est découpé. Un chemin est une exception encadrée : **au plus une requête de pathfinding coûteuse par tick**, et un chemin de plus de 64 nœuds est traité en plusieurs étapes.

**Comparaison avec la mesure rapportée par le porteur du projet.** Une mesure de ~10,8 ms par tick est rapportée pour un mod existant sur GTNH 1.7.10, avec ordonnanceur coopératif et budgets explicites. [HYPOTHÈSE] Ces chiffres ne sont **pas** transposables : version du jeu, matériel, nombre d'entités, contenu et périmètre diffèrent. Ils indiquent un ordre de grandeur crédible pour un mod lourd, pas une cible. L'enveloppe de 2,7 ms est une **hypothèse de conception** pour un périmètre donné.

**Ce qui invaliderait ce modèle.** Une mesure de `c_actif` au-dessus de 160 µs ; un coût fixe au-dessus de 250 µs ; une planification qui ne tient pas dans deux quanta ; un coût réseau proportionnel au nombre de compagnons plutôt qu'au nombre de joueurs. Dans ces cas, c'est l'architecture du poste concerné qu'il faut revoir (F.9), pas le chiffre.

**Ce que ce modèle ne prétend pas.** Il ne prédit pas les pics : une explosion, un chunk nouvellement chargé ou une sauvegarde produisent des pointes que seule la mesure capture. Les scénarios adverses A1 à A6 (F.5) et la dégradation (F.8) existent pour cela. Il ne prédit pas non plus le coût des autres mods : l'enveloppe est celle de Miyabi, le jeu doit rester sous 50 ms au total.

### F.4 Modèle de coût

Les ordres de grandeur ci-dessous servent à concevoir, pas à promettre. Ils doivent être remplacés par des mesures.

| Opération | Coût relatif | Fréquence naturelle | Levier |
|---|---|---|---|
| Lire un bloc adjacent | Très faible | Très élevée | Cache de perception |
| Chercher un bloc dans un rayon de 16 | Moyen | Élevée | Index spatial, filtrage par type |
| Chercher une entité proche | Moyen | Élevée | Cache par tick, requête bornée |
| Calculer un chemin | **Élevé** | Moyenne | Regroupement, chemins partagés, cache |
| Ouvrir et parcourir un conteneur | Moyen | Moyenne | Réservation, lecture unique |
| Décomposer un objectif | Élevé | Faible | Méthodes déclaratives, cache de modèle |
| Évaluer les utilités | Faible | Élevée | Calcul vectorisé, pas d'allocation |
| Sérialiser un profil | Moyen | Faible (sauvegarde) | Écriture différée, agrégation |
| Envoyer un instantané | Faible | Élevée | Delta, intérêt, regroupement |

**Règle de lecture.** Le chemin et la décomposition sont les deux postes qui peuvent faire exploser un tick. Toute conception qui les appelle sans budget est un défaut.

### F.5 Scénarios de charge

Chaque scénario se traduit en valeurs du modèle F.3. Les totaux ci-dessous sont **calculés**, pas mesurés : ils servent à vérifier que le budget est cohérent avec le nombre de compagnons annoncé, et à préparer les mesures.

| Scénario | Configuration | Actifs / abstraits / dormants | Coût modélisé (µs/tick) | Enveloppe | Ce qui est testé | Palier |
|---|---|---|---|---|---|---|
| **S0** | 4 compagnons, 1 projet simple, 1 joueur | 4 / 0 / 0 | 832 | 1,0 ms | Correction fonctionnelle, coût de base | R1–R2 |
| **S1** | 10 compagnons, 2 projets, 1 joueur | 4 / 3 / 3 | 1 036 | 1,3 ms | Premier régime réaliste | R4–R5 |
| **S2** | 25 compagnons, 4 projets, deux zones | 8 / 6 / 11 | 1 632 | 2,0 ms | Montée en charge modérée | R8 |
| **S3** | 50 compagnons, 6 projets, zones dispersées | 10 / 15 / 25 | 2 120 | **2,7 ms** | Cible de performance | R8, R12 |
| **S4** | 100 compagnons dont 20 actifs | 20 / 20 / 60 | 3 190 | 4,0 ms, dégradation niveau ≥ 2 | Coût des dormants, réveil | R12 |
| **S5** | 200 profils, 30 entités, 1 joueur | 10 / 20 / 170 | 2 210 | 2,8 ms | Limite de la persistance et du registre | R12 |
| **S6** | 50 compagnons, 4 joueurs, zones différentes | 10 / 15 / 25 | 2 390 | 3,0 ms | Multiplexage, intérêt réseau | R9, R12 |

**Lecture.** S4 dépasse l'enveloppe de S3 : c'est normal et documenté. Ce n'est pas un échec, c'est le déclencheur de la dégradation (F.8) : au niveau 2, la planification est étalée et la perception groupée ; au niveau 3, vingt compagnons passent en abstrait. Le budget ne définit donc pas un plafond de population, il définit **quand le système ralentit**.

**Scénarios adverses.** Ils ne se budgètent pas : ils vérifient que la réponse est bornée.

| Scénario | Événement | Ce qui est vérifié | Palier |
|---|---|---|---|
| **A1** | Explosion au milieu d'un chantier, 30 entités hostiles | Pic de perception et de pathfinding borné par les quanta | R8 |
| **A2** | Le joueur casse 500 blocs d'un projet | Invalidation massive sans balayage complet | R8 |
| **A3** | 10 projets annulés puis relancés en 1 minute | Absence de thrash d'attribution et de fuite de réservations | R8 |
| **A4** | Sauvegarde pendant une replanification | Atomicité, reprise, aucune double consommation | R8 |
| **A5** | Chunk déchargé puis rechargé 20 fois | Aucune fuite de réservation, aucun doublon d'entité | R3 |
| **A6** | Compagnon coincé dans un bloc, en boucle | Détection, abandon, coût du chemin | R3 |

**Règle de test.** Chaque scénario est exécuté avec une graine fixe, dans le harnais de simulation d'abord, dans le jeu ensuite. Un scénario qui ne passe pas dans le harnais ne passe pas en jeu. Chaque exécution produit une entrée dans `VALIDATION.md`.

### F.6 Banc d'essai et protocole de mesure

1. **Monde de référence** : un monde plat avec une base, une ferme, une carrière, un entrepôt, créé par script. Identique pour toutes les mesures.
2. **Durée** : 10 minutes minimum par scénario après 2 minutes de stabilisation.
3. **Répétitions** : 3 exécutions, médiane retenue, écart indiqué.
4. **Mesures** : instrumentation du mod, profileur de la JVM, compteurs réseau, taille et durée de sauvegarde.
5. **Rapport** : un tableau par scénario, avec p50, p95, p99, max, allocations, et le détail par étape.
6. **Seuil de régression** : une phase ne se termine pas si le p99 dépasse de plus de 20 % celui de la phase précédente à périmètre égal.
7. **Conditions** : matériel documenté, version de NeoForge, liste des mods, graine, paramètres.

**Ce que le banc d'essai doit permettre de dire.** « À 50 compagnons, l'étape de planification coûte X µs au p99 dans le scénario S3, et le coût marginal d'un compagnon supplémentaire est Y µs. » Sans cela, aucune optimisation n'est pilotable.

### F.7 Stratégies d'optimisation

Classées par rapport efficacité/complexité.

| Stratégie | Effet | Coût de mise en œuvre | Risque |
|---|---|---|---|
| **Échelonnement des phases** | Divise le coût par tick par le nombre de phases | Faible | Latence de décision |
| **Calcul paresseux** | Ne calcule que ce qui est lu | Faible | Complexité de invalidation |
| **Invalidation par événement** | Supprime les balayages périodiques | Moyen | Événements manqués |
| **Niveaux de détail** | Coût quasi nul hors champ | Moyen | Incohérences au retour |
| **Cache de perception** | Réutilise les lectures proches | Faible | Péremption |
| **Index spatial des cibles** | Remplace les balayages par des requêtes | Moyen | Mise à jour |
| **Réservations** | Évite le travail en double | Faible | Contention |
| **Planification incrémentale** | Étale un plan sur plusieurs ticks | Moyen | État partiel à persister |
| **Planification sur instantané** | Déporte les calculs purs | Élevé | Copie coûteuse |
| **Regroupement de chemins** | Un calcul pour plusieurs compagnons | Élevé | Qualité du chemin |
| **Chemins approximatifs** | Réduit le coût hors écran | Moyen | Comportement visible |
| **Agrégation de sauvegarde** | Écrit moins souvent, plus groupé | Faible | Perte en cas de plantage |
| **Delta réseau** | Réduit la bande passante | Moyen | Complexité de réconciliation |
| **Objets réutilisés** | Réduit les allocations | Faible | Bugs de partage |
| **Collections primitives** | Réduit mémoire et GC | Moyen | Lisibilité |
| **Suppression des streams dans le tick** | Réduit allocations et latence | Très faible | Aucun |
| **Arrêt des entités invisibles inactives** | Coût nul pour les dormants | Moyen | Réveil brutal |

**Anti-patterns à interdire explicitement.** Parcourir toutes les entités du niveau à chaque tick ; parcourir tous les blocs d'une zone à chaque tick ; créer des objets par tick et par compagnon ; sérialiser à chaque modification ; envoyer un paquet par changement d'état ; trier une liste à chaque tick ; utiliser un `HashMap` temporaire dans une boucle chaude.

### F.8 Dégradation gracieuse

Le brief interdit un plafond arbitraire. La réponse est une **échelle de dégradation** : le système réduit son propre travail dans un ordre connu, et le joueur le voit.

| Niveau | Déclencheur | Ce qui change | Ce que le joueur voit |
|---|---|---|---|
| **0 — Nominal** | Budget respecté | Rien | Rien |
| **1 — Économe** | Coût > 80 % du budget 5 s | Fréquence de décision réduite, perception plus rare | Rien de visible |
| **2 — Différé** | Coût > 100 % 10 s | Planification étalée, perception groupée, notifications agrégées | Travail un peu plus lent |
| **3 — Abstrait** | Coût > 130 % 20 s | Les compagnons hors champ passent en simulation abstraite | Activité moins détaillée au retour |
| **4 — Suspendu** | Coût > 160 % 30 s | Les projets non critiques sont mis en pause | Message clair, projet en pause |
| **5 — Protégé** | Coût > 200 % 60 s | Seuls les réflexes et les projets critiques tournent | Message d'alerte, suggestion de réduire la population |

**Règles.**

- La dégradation est **réversible** et revient par paliers, avec hystérésis.
- Elle est **visible** au niveau 3 et au-delà : pas de dégradation silencieuse.
- Elle est **configurable** : un joueur qui préfère la fluidité au détail peut forcer un niveau.
- Elle ne **perd jamais** de travail : les projets suspendus conservent leur état.
- Elle n'est **pas** un plafond : ajouter des compagnons reste possible, le système s'adapte.

**[QUESTION]** D-06 : quel niveau de dégradation est acceptable par défaut, et faut-il un plafond **configurable** (pas arbitraire : choisi par le joueur) ?

### F.9 Repousser les limites progressivement

Protocole, à répéter à chaque phase.

```mermaid
flowchart LR
    A["Mesurer N compagnons"] --> B["Identifier le poste dominant"]
    B --> C["Optimiser ou dégrader ce poste"]
    C --> D["Re-mesurer au même N"]
    D --> E{"Gain obtenu"}
    E -->|"Oui"| F["Augmenter N et recommencer"]
    E -->|"Non"| G["Changer d'architecture sur ce poste"]
    G --> B
    F --> H["Documenter le nouveau palier"]
```

| Palier | Population | Question à laquelle répondre avant de passer au suivant |
|---|---|---|
| 1 | 10 | Les budgets sont-ils respectés en jeu réel ? |
| 2 | 25 | Le coût marginal par compagnon est-il stable ? |
| 3 | 50 | Le p99 reste-t-il sous 2 × p50 ? |
| 4 | 100 dont 70 dormants | Le réveil est-il borné et sans pic ? |
| 5 | 200 profils | La persistance tient-elle (taille, durée) ? |
| 6 | 4 joueurs, 50 compagnons | Le réseau tient-il sans saturation ? |

**Condition d'arrêt d'un palier.** Un palier est franchi quand trois exécutions consécutives respectent les cibles et que les scénarios adverses A1 à A6 ne produisent ni pic ni fuite. Il n'est pas franchi par une moyenne favorable.

### F.10 Risques de performance

| Risque | Description | Signal | Mitigation |
|---|---|---|---|
| Pathfinding en masse | 30 compagnons calculent un chemin au même tick | Pic de 50 ms | Regroupement, étalement, chemins partagés |
| Perception en éventail | Chaque compagnon scanne une zone | Coût linéaire en surface | Cache, index, portée adaptative |
| Invalidation en tempête | Une explosion invalide des milliers de croyances | Pic après un événement | Invalidation paresseuse par région |
| Replanification en boucle | Un projet instable replanifie sans cesse | CPU continu | Compteur, bornes, mise en pause |
| Fuite de réservations | Réservations jamais libérées | Blocages progressifs | Expiration, audit périodique |
| Sauvegarde qui bloque | Écriture trop grosse d'un coup | Pause de 2 s | Écriture différée, fragmentation |
| Mémoire qui gonfle | Mémoire des compagnons non bornée | Croissance lente | Budget par compagnon |
| Synchronisation en rafale | Ouverture d'un panneau de projet | Pic réseau | Pagination, limitation |
| Entités fantômes | Profils sans entité mais simulés | Coût invisible | Audit, comptage |
| Mods tiers | Un autre mod allonge le tick | p99 global | Budget réservé, diagnostic `[PERF]` |

### F.11 Ce qui n'est pas optimisable sans changer le design

Il faut le dire clairement, car cela conditionne des promesses produit.

- **Le pathfinding de Minecraft** coûte ce qu'il coûte. On peut le réduire (moins de déplacements, chemins partagés, téléportations pour les longs trajets hors vue), pas le rendre gratuit.
- **Les mises à jour de blocs** déclenchent des recalculs de lumière et de voisinage. Construire vite coûte cher, même sans compagnons.
- **La taille de sauvegarde** croît avec l'histoire des compagnons. On peut la borner, pas l'annuler.
- **La latence de décision** ne peut pas être nulle : un système qui réfléchit par paliers réagit en dizaines ou centaines de millisecondes. La réactivité perçue doit venir des réflexes et des animations, pas de la planification.

---
## Partie G — Interface et expérience utilisateur

### G.1 Principes

Le brief demande de ne pas supposer une interface unique. Miyabi en a **sept surfaces** différentes, parce qu'un joueur ne crée pas un projet, ne consulte pas une relation et ne donne pas un ordre au même moment, ni avec le même outil.

| Principe | Énoncé | Conséquence |
|---|---|---|
| G-1 | L'interface est une **projection** de l'état serveur | Aucune logique métier côté client |
| G-2 | Jamais de liste complète | Pagination, filtres, résumés |
| G-3 | Divulgation progressive | Résumé, puis détail, puis trace |
| G-4 | Une action, un retour | Toute action a un effet visible immédiat |
| G-5 | Pas de modal bloquante en jeu | Les panneaux sont fermables, l'action en cours continue |
| G-6 | Cohérence des vocabularies | Mêmes mots dans le jeu, les panneaux et les journaux |
| G-7 | Pas de nombres bruts pour l'affect | La personnalité et l'humeur se lisent en mots |
| G-8 | Accessibilité dès la conception | Contraste, clavier, taille, daltonisme |
| G-9 | Tout est traduisible | Aucun texte en dur |
| G-10 | Le silence est une option | Notifications réglables, jamais imposées |

### G.2 Surfaces

| Surface | Moment d'usage | Contenu | Contrainte |
|---|---|---|---|
| **Infobulle** (au survol) | En passant | Nom, activité, humeur, alerte | Une ligne, pas de pavé |
| **Menu contextuel** (clic droit) | Action immédiate | Ordres rapides, suivi, soin, tenue | 6 à 9 entrées maximum |
| **Panneau compagnon** | Inspection | Profil, besoins, relations, mémoire, contrat, « pourquoi ? » | Onglets, chargement à la demande |
| **Registre** (objet tablette) | Gestion de groupe | Liste, tri, filtres, sélection multiple, ordres de groupe | Vue paginée |
| **Tableau de projets** (bloc ou objet) | Création et suivi | Projets, progression, blocages, contributions | Vue carte et vue liste |
| **Sélection de zone** (objet ou mode) | Définition | Boîte, polygone simple, liste de blocs, exclusion | Aperçu avant validation |
| **Journal et notifications** | En continu | Événements notables, rapports | Agrégé, réglable |
| **Livre de guide** | Apprentissage | Concepts, tutoriels, exemples | Hors ligne |
| **Commandes** | Script, serveur, débogage | Ordres directs, diagnostic | Complétion, permissions |

**Pourquoi plusieurs surfaces.** Un ordre se donne en un clic dans le monde ; un projet se construit dans un panneau ; un suivi se lit sur une carte ; une relation se consulte dans un journal. Forcer tout cela dans un seul écran produit une interface illisible, ce que la base montre déjà avec un écran de compagnon très chargé.

### G.3 Parcours utilisateur

**Parcours 1 — Premier contact.**

```mermaid
flowchart LR
    A["Le joueur obtient un compagnon"] --> B["Invitation à ouvrir le panneau"]
    B --> C["Profil lisible, une phrase de présentation"]
    C --> D["Tutoriel : donner un ordre simple"]
    D --> E["Premier succès, retour immédiat"]
    E --> F["Déblocage du registre et des projets"]
```

**Parcours 2 — Créer un projet.**

```mermaid
flowchart LR
    A["Ouverture du tableau"] --> B["Choix d'un type"]
    B --> C["Sélection de zone"]
    C --> D["Paramètres et contraintes"]
    D --> E["Aperçu : tâches, ressources, risques"]
    E --> F{"Le joueur valide"}
    F -->|"Oui"| G["Projet planifié et offert"]
    F -->|"Non"| D
    G --> H["Suivi et notifications"]
```

**Parcours 3 — Comprendre un blocage.**

```mermaid
flowchart LR
    A["Notification : projet bloqué"] --> B["Ouverture du projet"]
    B --> C["Motif structuré : ressource, capacité, risque"]
    C --> D["Action proposée : fournir, apprendre, autoriser"]
    D --> E["Reprise automatique"]
    E --> F["Journal mis à jour"]
```

**Parcours 4 — Arbitrer un conflit.**

```mermaid
flowchart LR
    A["Deux compagnons refusent de coopérer"] --> B["Le projet signale le conflit"]
    B --> C["Le joueur voit la relation et le motif"]
    C --> D{"Le joueur tranche"}
    D -->|"Imposer"| E["Coopération forcée, signalée"]
    D -->|"Séparer"| F["Réattribution par zone"]
    D -->|"Ignorer"| G["Le projet s'adapte, moins efficace"]
```

### G.4 Écrans et états

Chaque écran doit définir quatre états, pas seulement l'état nominal. C'est une exigence, pas une bonne pratique.

| Écran | État vide | État nominal | État de chargement | État d'erreur |
|---|---|---|---|---|
| Registre | « Aucun compagnon ; obtenez-en un » | Liste paginée | Squelette, pas d'écran blanc | « Données indisponibles ; réessayer » |
| Panneau compagnon | — | Profil, besoins, contrat | Onglet grisé pendant le chargement | « Compagnon introuvable » |
| Tableau de projets | « Aucun projet ; créez-en un » | Liste et carte | Progression de chargement | « Projet en quarantaine » |
| Suivi de projet | — | Tâches, progression, blocages | Pagination | « Plan incomplet » |
| Relations | « Pas encore de relations » | Graphe et journal | Squelette | « Données partielles » |
| Aperçu de projet | — | Estimation | Calcul en cours, annulable | « Zone invalide » |

### G.5 Gestion des compagnons

- **Liste** avec nom, apparence, métier, activité, humeur, alerte. Tri par nom, activité, besoin, relation, ancienneté.
- **Filtres** : disponibles, occupés, en pause, blessés, inactifs, sans projet.
- **Sélection multiple** et **ordres de groupe** : suivre, revenir à la base, se reposer, travailler sur une zone.
- **Affectation** à un projet ou à une zone, avec retour immédiat.
- **Détail** accessible en un clic, sans perdre la liste.

**Règle.** Une action de groupe doit être **réversible** et **confirmée** si elle est destructive (rappeler tout le monde peut interrompre un chantier critique).

### G.6 Consultation des profils

**Ce que l'on montre.** Nom, apparence, rôle actuel, humeur en mots, besoins en mots, compétences en niveaux lisibles, relations principales, souvenirs récents, contrat en cours, historique.

**Ce que l'on ne montre pas par défaut.** Les valeurs numériques internes, les scores d'utilité, les poids des traits. Elles existent dans une vue « technique » activable.

**La tension à résoudre.** [PROPOSITION] Le joueur veut comprendre sans réduire le personnage à des jauges. Solution : une **phrase de synthèse** en tête (« Fatiguée, contrariée par le chantier, contente de te voir »), puis des détails qualitatifs, puis les chiffres en option. C'est aussi ce qui rend le personnage crédible.

**Mémoire.** Journal lisible, paginé, filtrable par type et période. Les souvenirs sont reformulés en phrases courtes, pas en données brutes.

### G.7 Besoins et humeur

- Pas de barres permanentes au-dessus des têtes : elles transforment le monde en tableau de bord.
- Indicateurs **contextuels** : une icône discrète quand un besoin devient gênant, une posture, une animation, une phrase.
- Dans le panneau : niveau qualitatif, cause, action proposée.
- Le joueur peut **agir** : proposer un repas, un lit, une pause, une compagnie.

**Règle.** Un besoin ne doit jamais être une obligation de micro-gestion. Si le joueur doit cliquer toutes les cinq minutes pour nourrir ses compagnons, le système est raté.

### G.8 Ordres

| Type | Durée | Exemple | Retour |
|---|---|---|---|
| **Ponctuel** | Une action | « Va me chercher du bois » | Accusé, puis fin |
| **Persistant** | Jusqu'à contre-ordre | « Reste ici », « Suis-moi » | État visible en permanence |
| **De zone** | Tant qu'il y a du travail | « Travaille ce champ » | Progression, fin |
| **De projet** | Cycle de vie du projet | « Participe au chantier » | Contrat, suivi |
| **De groupe** | Jusqu'à contre-ordre | « Tout le monde à la maison » | Liste des acceptations et refus |

**Feedback obligatoire.** Tout ordre produit : un accusé visuel, l'intention du compagnon, et un motif en cas de refus. Un ordre ignoré silencieusement est un défaut.

**Hiérarchie visible.** Le joueur doit voir qu'un ordre direct l'emporte sur un projet, et qu'un danger l'emporte sur tout. C'est expliqué une fois, dans le livre, et rappelé dans le panneau.

### G.9 Projets

**Création guidée.** Type → zone → paramètres → aperçu → validation. Chaque étape est réversible. L'aperçu donne trois informations : charge de travail relative, ressources estimées, risques détectés.

**Ce que l'aperçu ne doit pas faire.** Promettre une durée en minutes. Il donne une échelle (« court », « moyen », « long ») et une explication (« 3 compagnons, 2 jours de jeu estimés »), avec la mention que l'estimation peut changer.

**Gestion.** Pause, reprise, annulation, modification des paramètres, changement de priorité, ajout ou retrait de participants. Une modification en cours de route déclenche une réévaluation et, si nécessaire, une replanification, toujours signalée.

**Suivi.** Deux vues : **liste** (projets, état, progression, blocages) et **carte** (zones, chantiers, compagnons). La carte est une surface de lecture, pas de commande complexe.

### G.10 Suivi des tâches

| Vue | Question à laquelle elle répond | Contenu |
|---|---|---|
| Par projet | Où en est l'objectif ? | Tâches prêtes, en cours, terminées, bloquées ; écart plan/réel |
| Par compagnon | Que fait-il, et pourquoi ? | Contrat, intention, motif, alternatives |
| Par monde | Que se passe-t-il maintenant ? | Zones actives, incidents, alertes |
| Par historique | Qu'est-ce qui s'est passé ? | Journal, bilans, contributions |

**Écart plan/réel.** Affiché côte à côte, c'est le meilleur signal de diagnostic pour le joueur comme pour le développeur.

### G.11 Relations

- **Graphe** lisible : nœuds (compagnons, joueur), arêtes (affinité, tension), épaisseur et couleur limitées à trois niveaux pour rester lisibles.
- **Journal relationnel** : les événements qui ont compté, pas les points gagnés.
- **Effets** : ce que la relation change concrètement (préférence de coéquipier, refus).

**Règle.** Pas de note chiffrée publique. Un joueur qui voit « 47/100 » cherche à optimiser un chiffre, pas à vivre une relation.

### G.12 Notifications et journal

| Niveau | Exemple | Canal | Réglable |
|---|---|---|---|
| Critique | Compagnon en danger, projet détruit | HUD + son | Non (mais volume) |
| Important | Projet bloqué, tâche impossible | HUD discret | Oui |
| Informatif | Projet démarré, terminé | Journal | Oui |
| Détaillé | Chaque tâche | Journal, filtre | Oui |

**Anti-spam.** Agrégation par fenêtre, déduplication, priorité. Un projet de 200 tâches ne produit pas 200 messages.

### G.13 Erreurs et états dégradés

- **Serveur lent** : bandeau « simulation ralentie », cause, action proposée.
- **Données indisponibles** : écran partiel, pas d'écran vide.
- **Objet en quarantaine** : signalé, consultable, jamais silencieux.
- **Version incompatible** : message clair, refus propre.
- **Compagnon introuvable** : entrée grisée, avec explication.

### G.14 Accessibilité et confort

| Exigence | Mise en œuvre |
|---|---|
| Clavier | Toute action disponible sans souris |
| Contraste | Textes et icônes lisibles sur tous les fonds |
| Daltonisme | La couleur n'est jamais le seul signal |
| Taille de texte | Réglage indépendant de l'échelle de l'interface |
| Animations | Possibilité de réduire les mouvements |
| Sons | Volume séparé, sous-titres d'événements |
| Lecture | Phrases courtes, pas de jargon |
| Vitesse | Aucune action chronométrée dans les panneaux |

### G.15 Compatibilité d'interface

- **Jade / TOP** : afficher activité, humeur, contrat, sans surcharger.
- **JEI / EMI** : recettes liées aux métiers, si l'intégration existe déjà dans la base.
- **Curios ou équivalent** : équipement visible.
- **Mods de carte** : marqueurs de zones et de chantiers, en lecture.
- **Packs de ressources** : aucune texture en dur, tout remplaçable.

### G.16 Ce que l'interface ne doit pas faire

- Exposer l'état interne brut comme interface principale.
- Proposer des réglages qui cassent la simulation sans le dire.
- Créer des écrans qui ne fonctionnent que si le serveur répond instantanément.
- Utiliser des listes non paginées.
- Imposer des notifications non désactivables.
- Utiliser un vocabulaire différent de celui du jeu.

### G.17 Questions ouvertes de la partie G

| Réf. | Question | Enjeu |
|---|---|---|
| Q-14 | Panneau de gestion : objet dédié, bloc, ou interface contextuelle ? | Habitudes, encombrement |
| Q-15 | Faut-il un mode « observation » sans interaction ? | Créateurs de contenu, joueurs passifs |
| Q-16 | Jusqu'où exposer les nombres internes ? | Transparence contre optimisation |
| Q-17 | Faut-il une carte intégrée ou une dépendance à un mod de carte ? | Poids, compatibilité |

---
## Partie H — Roadmap

### H.0 Nature de cette partie

Cette partie est un **résumé de pilotage**. Le document normatif est `ROADMAP_MIYABI_NEXT_GEN.md` : il contient, pour chaque phase, l'objectif, les fonctionnalités, les modules, les dépendances, les travaux, les tests automatisés, les tests en jeu, les critères d'acceptation, les risques et le résultat attendu. En cas d'écart entre les deux documents, la roadmap détaillée fait foi pour l'ordonnancement, et ce cahier fait foi pour les exigences.

Les phases sont nommées `R0` à `R13`, les portes `G0` à `G13`, les jalons de test en jeu `M1` à `M6`. Ces identifiants sont partagés par les trois documents.

### H.1 Principes de la roadmap

1. **Tranches verticales.** Chaque phase produit quelque chose de jouable et de vérifiable, pas une couche technique invisible. Une phase qui ne se voit pas en jeu doit au moins être mesurable.
2. **Dépendances, pas calendrier.** L'ordre est imposé par les dépendances techniques et les décisions. Aucune durée n'est promise : les classes d'effort sont **relatives et incertaines**.
3. **Portes de décision.** Chaque phase se termine par une porte : si les critères ne sont pas atteints, on ne passe pas à la suivante sans décision écrite.
4. **Performance continue.** Les budgets sont posés en R1 et vérifiés à chaque phase. R12 est un durcissement, pas le premier moment où l'on mesure.
5. **Contenu en parallèle.** Art, modèles, sons et écriture avancent dès R1 : ce sont les postes les plus longs et les moins dépendants du code.
6. **Aucune fonctionnalité supprimée pour simplifier.** Une fonctionnalité peut être **décalée** ou **découpée**, jamais retirée du catalogue sans décision écrite.

### H.2 Classes d'effort

| Classe | Signification | Incertitude |
|---|---|---|
| **S** | Quelques jours de travail concentré pour une personne expérimentée | Faible |
| **M** | Quelques semaines | Moyenne |
| **L** | Quelques mois | Élevée |
| **XL** | Plusieurs mois, avec sous-phases et risques majeurs | Très élevée |

**Avertissement explicite.** Ces classes ne sont pas des durées. Elles servent à comparer et à ordonner. Toute conversion en calendrier serait une erreur d'interprétation : le projet dépend de prototypes dont l'issue est inconnue et de contenus dont le temps dépend de disponibilités humaines.

### H.3 Graphe de dépendances des phases

```mermaid
flowchart TD
    R0["R0 - Validation de la fondation et cadrage"] --> R1["R1 - Socle d'architecture et harnais"]
    R1 --> R2["R2 - Profil, identité, persistance"]
    R2 --> R3["R3 - Entités, matérialisation, interactions"]
    R3 --> R4["R4 - Ordonnanceur, arbitrage, budgets"]
    R4 --> R5["R5 - Besoins, personnalité, humeur"]
    R5 --> R6["R6 - Compétences, métiers, inventaire, combat"]
    R5 --> R7["R7 - Mémoire, relations, habitudes"]
    R6 --> R8["R8 - Projets collectifs v1"]
    R7 --> R8
    R8 --> R9["R9 - Coopération, réattribution, reprise"]
    R9 --> R10["R10 - Autonomie et initiatives"]
    R8 --> R11["R11 - Interface complète"]
    R9 --> R12["R12 - Optimisation et montée en charge"]
    R11 --> R12
    R12 --> R13["R13 - Finition, contenu, API, 1.0"]
    R10 --> R13
    CONT["Piste contenu - art, modèles, sons, écriture"] --> R13
    COMPAT["Piste compatibilité - TLM, Jade, JEI, Curios"] --> R13
```

### H.4 Tableau des phases

| Phase | Objectif | Modules principaux | Dépend de | Porte | Effort |
|---|---|---|---|---|---|
| **R0** | Prouver la fondation et fermer les décisions bloquantes | build, `M-14` | — | G0 | M |
| **R1** | Poser les modules, le harnais et les budgets | `M-01`, `M-03`, `M-04`, `M-14` | R0 | G1 | L |
| **R2** | Rendre le profil indépendant de l'entité | `M-02`, `M-03` | R1 | G2 | L |
| **R3** | Faire apparaître, interagir, sauvegarder | `M-07`, `M-08`, `M-11`, `M-12` | R2 | G3 | L |
| **R4** | Décider sans coût non borné | `M-04`, `M-05`, `M-14` | R3 | G4 | L |
| **R5** | Donner des besoins et un caractère | `M-05` | R4 | G5 | L |
| **R6** | Donner des savoir-faire et du matériel | `M-08`, `M-09`, `M-07` | R5 | G6 | XL |
| **R7** | Donner un passé et des liens | `M-05`, `M-03` | R5 | G7 | L |
| **R8** | Faire travailler plusieurs compagnons ensemble | `M-06`, `M-05`, `M-08`, `M-11` | R6, R7 | G8 | XL |
| **R9** | Rendre la coopération robuste | `M-06`, `M-03` | R8 | G9 | L |
| **R10** | Donner l'initiative | `M-06`, `M-05`, `M-11` | R9 | G10 | L |
| **R11** | Rendre tout cela pilotable | `M-11`, `M-10` | R8 | G11 | L |
| **R12** | Tenir la charge | tous, `M-04`, `M-14` | R9, R11 | G12 | L |
| **R13** | Finir, documenter, stabiliser | `M-09`, `M-12`, `M-13`, `M-11` | R10, R12 | G13 | XL |

**Pourquoi cet ordre.** Le profil précède l'entité, car l'entité est une projection. L'ordonnanceur précède les besoins, car un besoin sans budget est une boucle par tick. Les projets suivent les compétences, car un contrat sans savoir-faire n'est qu'une file de tâches. L'interface complète suit les projets, car on ne peut pas concevoir un panneau de suivi avant de savoir ce qu'on suit. La version 0.1 plaçait la performance en phase 5 : c'était trop tard pour corriger l'ordonnanceur, et trop tôt pour mesurer un projet réel.

### H.5 Jalons de test en jeu

| Jalon | Après | Ce que l'on doit pouvoir faire devant le joueur | Preuve attendue |
|---|---|---|---|
| **M1** | R3 | Invoquer un compagnon, lui parler, lui donner un ordre simple, quitter, revenir, le retrouver identique | Capture et journal, entrée `VALIDATION.md` |
| **M2** | R5 | Quatre compagnons se comportent différemment dans la même situation, et chacun explique pourquoi | Comparaison de traces de décision |
| **M3** | R8 | Trois compagnons mènent un chantier de 200 blocs avec un contremaître élu | Chronologie de projet, 0 conflit de réservation |
| **M4** | R9 | Le même chantier survit à un redémarrage, à la mort d'un participant et à un bloc manquant | Rapport de reprise, 0 double consommation |
| **M5** | R11 | Un joueur crée, suit, interrompt et reprend un projet depuis l'interface seule | Parcours complet sans commande |
| **M6** | R13 | Une session de jeu de deux heures sans erreur bloquante, avec sauvegarde et reprise | Journal propre, mesures consignées |

### H.6 Pistes parallèles permanentes

| Piste | Contenu | Pourquoi en parallèle | Point d'arrivée |
|---|---|---|---|
| **Contenu** | Direction artistique, modèles, animations, sons, écriture des tempéraments | Postes les plus longs, indépendants du code | R13 |
| **Compatibilité** | Pont TLM, Jade, JEI, Curios, mods de carte | Détecte tôt les ruptures d'API | R13 |
| **Outils** | Commandes de diagnostic, trace de décision, banc d'essai | Rend les phases suivantes mesurables | R1 puis continu |
| **Qualité de texte** | Traductions, clés, relecture | Une clé oubliée bloque une porte d'interface | R11 |
| **Documentation** | Guide de moddeur, référence de contenu, notes de version | Condition de l'écosystème (OLT-04) | R13 |

### H.7 Scénarios de repli

Le brief interdit de réduire la vision. Un repli n'est donc pas un abandon : c'est un **décalage documenté** avec une porte franchie plus tard.

| Situation | Repli autorisé | Ce qui n'est jamais coupé |
|---|---|---|
| P-00 échoue | Revenir à C3 sur le rendu, garder C2 pour le reste ; réévaluer D-01 | Le profil, l'ordonnanceur, les projets |
| Le budget de R4 n'est pas tenu | Réduire la fréquence de décision, pas le nombre de fonctions | L'arbitre unique, la reproductibilité |
| R8 déborde | Livrer un projet à 3 compagnons, reporter la coopération multi-acteurs en R9 | La réattribution et la reprise |
| L'interface prend du retard | Garder les commandes comme surface de secours | La lisibilité des décisions |
| Le contenu artistique manque | Sortir avec un jeu de modèles réduit et assumé | L'identité visuelle propre |
| Le multijoueur inter-maisonnées dérape | Restreindre à une maisonnée par serveur, en le disant | L'autorité serveur et les permissions |

**Ce qui ne peut pas être simulé par un document.** Une porte ne se franchit pas sur une promesse : elle se franchit sur une preuve consignée dans `VALIDATION.md`. Si la preuve manque, la porte reste fermée, même si le document affirme que le travail est fait.

### H.8 Ce que cette partie ne planifie pas

- Aucune date, aucune durée, aucun effectif.
- Aucun ordre d'implémentation classe par classe : c'est le rôle de l'architecture.
- Aucun engagement de compatibilité avec un mod tiers.
- Aucune promesse de nombre de compagnons : seulement des paliers à mesurer (F.9).

## Annexe A — Glossaire

| Terme | Définition | Partie |
|---|---|---|
| **Action** | Exécution concrète et atomique d'une étape : aller, casser, poser, prendre. Non persistée. | E.1 |
| **Affinité** | Dimension relationnelle : plaisir à être avec quelqu'un. | B.7 |
| **Arbitre** | Point de décision unique qui choisit l'intention exécutée par un compagnon. | D.5 |
| **Besoin** | Tension interne qui évolue et produit des demandes (repos, faim, social…). | B.2 |
| **Budget** | Temps de calcul alloué par tick à une étape ou à un module. | C.6, F.3 |
| **Capacité** | Savoir-faire débloqué, binaire : peut ou ne peut pas. | B.4 |
| **Classe de priorité** | Niveau d'autorité d'une intention (réflexe, survie, ordre, contrat, besoin, routine, spontané). | D.5 |
| **Compagnon** | Individu simulé, défini par un profil et représenté par une entité. | B.1 |
| **Compétence** | Niveau de maîtrise continu, qui progresse par la pratique. | B.4 |
| **Connaissance partagée** | Fait transmis par un autre compagnon, distinct d'une perception directe. | D.2 |
| **Contrat** | Attribution d'une tâche à un compagnon, avec conditions et état de reprise. | E.1 |
| **Croyance** | Fait mémorisé, daté, avec un niveau de confiance ; peut être faux. | D.2 |
| **Dégradation** | Réduction contrôlée et réversible du travail du système sous contrainte de budget. | F.8 |
| **Dormant** | Compagnon sans entité et sans simulation active, dont l'état est conservé. | F.8 |
| **Engagement** | Durée minimale pendant laquelle une intention ne peut pas être changée sans préemption. | D.5 |
| **Entité** | Représentation d'un compagnon dans le monde ; peut disparaître sans perdre le profil. | B.1 |
| **Événement** | Fait du monde ou du domaine qui invalide une croyance ou alimente la mémoire. | C.5 |
| **Humeur** | État affectif de court terme, dérivé ; colore l'expression et module légèrement les poids. | B.5 |
| **Intention** | Action envisagée par un compagnon, candidate à l'arbitrage. | D.5 |
| **Journal (du monde)** | Trace append-only des intentions et effets, utilisée pour la reprise. | C.7 |
| **LOD** | Niveau de détail : actif, abstrait, dormant. Plus le compagnon est loin, moins il coûte. | F.7 |
| **Maisonnée** | Groupe de compagnons partageant un propriétaire et des règles. | C.7 |
| **Mémoire épisodique** | Souvenir d'un événement daté, avec lieu et participants. | B.6 |
| **Méthode de décomposition** | Recette déclarative qui transforme un objectif en graphe de tâches. | E.4 |
| **Objectif** | Ce que le joueur veut obtenir, exprimé en langage de jeu. | E.1 |
| **Ordonnanceur** | Composant central qui répartit le budget entre files de travail et gère le report. | C.6 |
| **Passation** | Transfert d'un contrat avec état de reprise et réservations. | E.10 |
| **Perception** | Acquisition bornée d'information sur le monde environnant. | D.2 |
| **Plan** | Graphe de tâches qui réalise un objectif. Persisté, sans référence à des instances. | E.1 |
| **Postcondition** | Condition vérifiable sur le monde qui définit l'achèvement réel. | E.12 |
| **Préemption** | Remplacement d'une intention par une autre de classe supérieure, ou par gain suffisant. | D.5 |
| **Profil** | Source de vérité d'un compagnon : identité, traits, besoins, mémoire, relations, état. | B.1 |
| **Projet** | Instance qui poursuit un objectif avec périmètre, contraintes et priorité. | E.1 |
| **Quarantaine** | Isolement d'une donnée illisible, conservée mais inactive, avec signalement. | C.7 |
| **Quantum** | Durée maximale d'un travail avant report au tick suivant. | C.6 |
| **Réservation** | Droit exclusif temporaire sur une ressource, avec détenteur et expiration. | E.1 |
| **Routine** | Séquence souple d'activités avec fenêtres horaires, acquise ou demandée. | B.8 |
| **Saillance** | Importance d'un événement au moment de l'encoder en mémoire. | B.6 |
| **Tâche** | Unité de travail d'un plan, décomposable ou terminale. | E.1 |
| **Thrash** | Changement d'activité incessant, symptôme d'une absence d'engagement. | D.1 |
| **Utilité** | Score comparable entre intentions hétérogènes, base de l'arbitrage. | D.5 |

---

## Annexe B — Registre des décisions à prendre

Chaque décision indique les options, les conséquences, une recommandation **non contraignante**, et si elle bloque le développement.

| Id | Sujet | Options | Conséquences | Recommandation | Classe |
|---|---|---|---|---|---|
| **D-01** | Rapport à la base 26.1 | Fork suivi / fork gelé + extraction / réimplémentation sélective | Vitesse, dette, compatibilité des assets, coût de merge | Fork gelé + extraction (1.6), commit `73673c6` | **B** |
| **D-02** | API héritée et addons existants | Compatibilité totale / compatibilité partielle / rupture assumée | Charge de maintenance, perte d'addons, liberté de conception | Compatibilité partielle, ponts explicites | I |
| **D-03** | Mort, résurrection, copie d'un compagnon | Mort définitive / mort réversible / copie autorisée | Valeur affective, exploitation, cohérence des identifiants | Mort réversible coûteuse, copie interdite | I |
| **D-04** | Persistance principale | Attache d'entité / `SavedData` par monde / hybride | Survie hors chunk, taille, complexité, reprise | `SavedData` par monde, attache pour la présentation | **B** |
| **D-05** | Apprentissage de capacités | Immédiat / par temps d'apprentissage / jamais | Souplesse, coût, risque de blocage | Par temps d'apprentissage, optionnel | R |
| **D-06** | Plafond de population et dégradation | Aucun plafond / plafond configurable / plafond fixe | Prévisibilité, confort, promesse | Aucun plafond dur, plafond souple configurable | I |
| **D-07** | Rôle de l'agent LLM | Interdit / périphérie (texte) / décision assistée | Déterminisme, coût, sécurité, lisibilité | Périphérie uniquement, désactivé par défaut | P |
| **D-08** | Monde sans joueur connecté | Aucune simulation / simulation abstraite / simulation complète | Coût serveur, surprise, exploitation | Aucune simulation hors ligne | I |
| **D-09** | Mode « sans besoins » | Absent / besoins décoratifs / besoins désactivables | Confort, cohérence de la promesse | Besoins désactivables, signalés | I |
| **D-10** | Multi-thread de planification | Mono-thread / threads pour calculs purs / threads généraux | Latence, déterminisme, complexité | Threads pour calculs purs seulement | I |
| **D-11** | Format de contenu et export de projets | Format interne / format ouvert documenté / import externe | Communauté, sécurité, maintenance | Format ouvert, import externe validé | I |
| **D-12** | Dépendance à un service de génération | Aucune / optionnelle auto-hébergée / optionnelle distante | Coût, confidentialité, latence, disponibilité | Optionnelle, désactivée par défaut | P |
| **D-13** | Multijoueur et permissions | Solo de fait / maisonnées par joueur / partage communautaire | Modèle d'autorité, grief, complexité | Maisonnées par joueur, permissions explicites | **B** |
| **D-14** | Compatibilité des modèles Bedrock | Compatibilité complète / partielle / format propre | Écosystème d'assets, coût de maintenance | Compatibilité partielle d'abord, complète si P-13 passe | P |

**Classes :** B bloquante, I importante et reportable, P périphérique, R réglage. La justification de chaque classe et le défaut sûr associé sont au §1.9. Trois décisions seulement bloquent l'architecture (D-01, D-04, D-13) ; la version 0.2 corrige la 0.1, qui en déclarait sept.

**Note sur D-01.** C'est la décision la plus lourde : elle conditionne le dépôt, les licences et la compatibilité des assets. Le défaut proposé (fork gelé au commit `73673c6`) est réversible tant qu'aucun asset hérité n'est redistribué et qu'aucune publication n'a eu lieu. C'est ce qui permet de démarrer sans attendre un arbitrage définitif.

---

## Annexe C — Registre des risques techniques

| Id | Risque | Probabilité | Impact | Signal d'alerte | Mitigation | Plan B |
|---|---|---|---|---|---|---|
| **R-01** | Licence des assets : CC BY-NC-SA 4.0 interdit la réutilisation commerciale et propage le partage à l'identique | Certaine | Élevé | Un asset hérité se retrouve dans une capture ou un pack | Aucun asset hérité ; assets propres ; NOTICE et attribution du code MIT | Refaire les assets concernés |
| **R-02** | La base 26.1 est inactive : les montées de version NeoForge et les correctifs seront à notre charge | Élevée (révisé en 0.2) | Moyen | Une mise à jour NeoForge casse la compilation | Gel daté, veille technique, P-00 rejoué à chaque montée | Repartir d'une version amont plus récente ou de C3 sur le rendu |
| **R-03** | Planification trop coûteuse sur les gros projets | Élevée | Élevé | p99 de planification > 2 ms | Méthodes grossières, planification incrémentale, bornes | Plans partiels comblés à l'exécution |
| **R-04** | Types Minecraft dans le domaine | Moyenne | Élevé | Un test de domaine exige un serveur | Modules séparés, revue, ports | Refactor coûteux en cours de route |
| **R-05** | Corruption de sauvegarde | Moyenne | Très élevé | Quarantaine qui augmente | Version, migration, écriture atomique, journal | Réparation partielle, sauvegarde antérieure |
| **R-06** | Réservations qui fuitent ou interblocage | Moyenne | Élevé | Projets bloqués sans motif | Expiration, ordre global, audit périodique | Libération forcée avec rapport |
| **R-07** | Réseau saturé à l'ouverture des panneaux | Moyenne | Moyen | Pics de bande passante | Pagination, intérêt, limitation | Réduire la richesse des vues |
| **R-08** | Pathfinding en masse | Élevée | Élevé | Pics après un événement | Étagement, chemins partagés, LOD | Chemins approximatifs hors champ |
| **R-09** | Taille de sauvegarde et mémoire | Moyenne | Moyen | Croissance continue | Budget par compagnon, compaction | Plafonds de mémoire et oubli forcé |
| **R-10** | Sur-ingénierie, portée qui dérive | Élevée | Élevé | Aucune tranche jouable | Portes par phase, MVP vertical | Réduire le périmètre 1.0 |
| **R-11** | Comportements illisibles | Moyenne | Élevé | Joueurs qui désactivent | Explicabilité, tests utilisateurs | Mode simplifié |
| **R-12** | Maintenance du moteur d'animation vendorisé | Moyenne | Moyen | Correctifs à reporter à chaque version | Séparation du rendu, dette identifiée | Dépendance externe ou format propre |
| **R-13** | Attribution du code MIT hérité mal tenue | Faible | Élevé (juridique) | NOTICE incomplet | Inventaire des fichiers, NOTICE par module | Retrait du code concerné |
| **R-14** | API instable, addons cassés | Moyenne | Moyen | Ruptures à chaque phase | Versionnement, dépréciation | Gel de l'API en 1.0 |
| **R-15** | Contenu artistique insuffisant | Moyenne | Élevé | Modèles de remplissage en démo | Piste contenu dès la phase 0 | Report de la 1.0 |
| **R-16** | Coût, latence ou dérive d'un service de génération de texte | Moyenne | Moyen | Latence visible, coût par joueur | Option désactivée par défaut, hors décision | Retrait pur et simple |
| **R-17** | Grief par projet en multijoueur | Moyenne | Élevé | Destruction non attribuée | Permissions, zones protégées, audit | Désactivation des projets inter-joueurs |
| **R-18** | Confusion avec la franchise Touhou | Moyenne | Moyen | Comparaisons publiques | Identité propre, aucun nom ni motif emprunté | Communication explicite |

---

## Annexe D — Prototypes de validation

Un prototype est un **jetable**, conçu pour répondre à une question. Il ne devient jamais du code de production. Les cinq premiers sont imposés par le brief de la deuxième mission ; les suivants couvrent les risques restants.

**Statut de tous les prototypes à la date de cette version : NON EXÉCUTÉ.** [FAIT] Aucun prototype n'a été réalisé : la mission est documentaire. Les colonnes « succès » et « mesures » décrivent donc ce qu'il faudra démontrer, pas ce qui a été observé.

### D.1 Prototypes obligatoires

| Id | Question | Méthode | Succès | Mesures à collecter | Échec | Effort | Débloque |
|---|---|---|---|---|---|---|---|
| **P-00** | La fondation Touhou Little Maid fonctionne-t-elle sur notre cible ? | Procédure du §1.7 : clone, licences, dépendances, compilation, client, serveur dédié, maid, interactions, sauvegarde, logs | Les 11 étapes passent ; journal reproductible ; aucune erreur non expliquée | Commit, versions JDK/Gradle/NeoForge, durée de compilation, liste des erreurs, résultat de chaque interaction | Toute étape bloquante échoue | S | D-01, R1 |
| **P-01** | Un profil indépendant de l'entité est-il viable et abordable ? | Profil en `SavedData`, entité liée par identifiant ; déplacement, mort, redémarrage, changement de dimension | Aucune perte, aucun doublon, coût de sauvegarde négligeable | Taille par profil, durée d'écriture, temps de chargement à 50 profils, cas de récupération | Duplication d'état, coût excessif, profil orphelin | M | D-04, M-02 |
| **P-02** | Un ordonnanceur à budget tient-il ses promesses ? | 50 objets factices, 4 files, quanta, report, dégradation simulée | p99 sous le budget, aucune dérive, aucun travail perdu | p50/p95/p99 par file, retard maximal, nombre de reports, coût de l'ordonnanceur | Report qui explose, famine, ordre non déterministe | S | M-04, F.3 |
| **P-03** | Plusieurs compagnons peuvent-ils mener un projet collectif ? | 3 compagnons, un chantier ; interruption, disparition d'un participant, réattribution, reprise | Le projet aboutit ; aucun double travail ; la reprise ne perd aucune tâche | Tâches abouties, conflits de réservation, temps de réattribution, état après reprise | Blocage, double consommation, plan perdu | M | M-06, E |
| **P-04** | Les compagnons peuvent-ils prendre l'initiative ? | Groupe laissé sans ordre pendant 30 minutes simulées ; propositions de projets | Propositions pertinentes, refusables, sans boucle d'insistance | Nombre de propositions, taux d'acceptation, coût, cas absurdes | Aucune initiative, ou harcèlement de propositions | M | R10, D.11 |

### D.2 Prototypes de soutien

| Id | Question | Méthode | Succès | Mesures à collecter | Échec | Effort | Débloque |
|---|---|---|---|---|---|---|---|
| **P-05** | 50 compagnons tiennent-ils le budget ? | Banc de charge S3 et S4, instrumentation `[PERF]` | Enveloppe F.3 respectée au p99, coût marginal stable | Coût par étape, par compagnon, p99, allocations, pics | Dépassement de plus de 50 % | M | D-06, F |
| **P-06** | Une décomposition HTN de chantier reste-t-elle abordable ? | Un plan de 200 tâches, estimation, réparation locale | Plan étalé sous 50 ms, réparation locale | Durée, nombre de nœuds, taille sérialisée, taux de réparation | Explosion combinatoire, plans faux | M | E.4, M-06 |
| **P-07** | La reprise après sauvegarde est-elle sûre ? | 20 sauvegardes aléatoires pendant un projet, dont une pendant une replanification | 0 perte, 0 doublon, journal cohérent | Tâches perdues, doublons, taille du journal, temps de reprise | Doublon ou tâche perdue | M | E.13, M-03 |
| **P-08** | Les comportements restent-ils non absurdes ? | 8 h de jeu instrumenté, journal d'actions, revue par un tiers | Aucune action destructive non demandée | Actions par catégorie, incidents, décisions inexplicables | Actions absurdes répétées | M | D.8 |
| **P-09** | La mémoire bornée reste-t-elle utile et petite ? | 20 h simulées, budget, rappel | Sous le budget, rappels pertinents | Octets par profil, taux de rappel utile, oublis | Mémoire vide ou énorme | M | B.6, M-05 |
| **P-10** | Un métier complet peut-il être un datapack ? | Métier « cuisinière » entièrement déclaratif | Aucune modification du cœur | Champs nécessaires, erreurs de validation, temps de chargement | Code requis | S | M-09, ENF-12 |
| **P-11** | Les réservations empêchent-elles le double travail ? | 10 compagnons, 1 conteneur, contention forcée | 0 double consommation, aucune fuite après 1 h | Conflits, attentes, réservations orphelines | Doublons ou fuite | S | E.1, M-06 |
| **P-12** | Un joueur comprend-il une décision ? | Test utilisateur, panneau « pourquoi ? », 10 décisions | Réponse trouvée en moins de 15 s | Temps de réponse, taux de réussite, incompréhensions | Aucune réponse | S | G, M-11 |
| **P-13** | Le pipeline de modèles reste-t-il utilisable avec des assets propres ? | Un modèle Miyabi, animations, rendu, pack | Rendu correct, aucune dépendance aux assets hérités | Erreurs de rendu, compatibilité pack, coût | Pipeline inutilisable | M | D-14, M-08 |
| **P-14** | Peut-on isoler le domaine de Minecraft dans Gradle ? | Modules séparés, tests sans serveur | Tests du domaine en quelques secondes | Temps de test, imports interdits détectés | Dépendances cachées | S | M-01, ENF-02 |

### D.3 Ordre conseillé

1. **P-00 d'abord, seule.** Rien d'autre ne doit démarrer avant que la fondation soit prouvée ou que la stratégie soit révisée.
2. **P-14 et P-02 ensuite** : peu coûteux, ils valident les deux fondations du code neuf (domaine isolé, budget).
3. **P-01 et P-11** dès que le profil existe : ils valident la persistance et les réservations, deux sources de corruption.
4. **P-03 et P-06** quand un projet complet est possible.
5. **P-04** quand l'arbitre et les projets fonctionnent.
6. **P-05 et P-07** en continu dès qu'il y a une charge réelle.
7. **P-13** en parallèle dès R0, avec la piste contenu.

**Règle.** Un prototype qui échoue n'est pas un échec du projet : c'est une information qui doit apparaître dans `DECISIONS.md` et `RAPPORT.md` le jour même. Un prototype réussi ne vaut pas validation d'une fonctionnalité : il valide une **hypothèse**, pas un produit.

## Annexe E — Questions à trancher avant tout développement

Ces questions ne sont pas toutes bloquantes, mais elles doivent être posées avant que les choix techniques ne les rendent implicites.

| Id | Question | Pourquoi elle compte | Options | Défaut proposé |
|---|---|---|---|---|
| **Q-01** | Où placer le curseur entre simulation et compagnon affectif ? | Détermine le public, le contenu et la complexité | Simulation riche / équilibre / compagnon avant tout | Équilibre (A.2) |
| **Q-02** | Les croyances sont-elles partagées dans la maisonnée ? | Diversité contre efficacité | Aucun partage / partage partiel / tableau noir commun | Partage partiel, par le dialogue |
| **Q-03** | Les intentions peuvent-elles être négociées entre compagnons ? | Réalisme contre coût et complexité | Non / oui sur les contrats coopératifs / oui partout | Oui, uniquement pour les contrats coopératifs |
| **Q-04** | La personnalité est-elle visible en nombres ? | Lisibilité contre transparence | Toujours / jamais / en option | En option |
| **Q-05** | Faut-il un mode sans humeur ? | Confort contre cohérence | Non / humeur décorative / désactivable | Désactivable |
| **Q-06** | La mémoire peut-elle être perdue ? | Narration contre attrition | Jamais / oubli naturel seulement / événements d'amnésie | Oubli naturel seulement |
| **Q-07** | Le LLM est-il assumé ou expérimental ? | Coût, sécurité, déterminisme | Hors périmètre / expérimental / assumé | Expérimental, hors décision |
| **Q-08** | Les souvenirs et l'état interne sont-ils visibles par les autres joueurs ou par l'administrateur ? | Vie privée, support, narration | Non / résumé public / tout visible | Résumé public, détail réservé |
| **Q-09** | Un projet peut-il être destructif avec autorisation implicite ? | Confiance contre sécurité | Jamais / avec confirmation / selon zone | Selon zone, confirmation hors zone |
| **Q-10** | Faut-il un plafond au nombre de projets actifs ? | Lisibilité contre liberté | Aucun / souple / dur | Souple avec avertissement |
| **Q-11** | Les projets sont-ils partagés entre joueurs ? | Multijoueur | Non / sur invitation / communautaire | Sur invitation |
| **Q-12** | Un compagnon peut-il proposer un projet ? | Initiative forte | Non / oui avec validation / oui librement | Oui avec validation |
| **Q-13** | Faut-il un coût pour lancer un projet ? | Économie contre accessibilité | Aucun / ressources / temps | Aucun coût au lancement |
| **Q-14** | Quelle surface pour la gestion de groupe ? | Habitudes, encombrement | Objet / bloc / les deux | Objet, avec accès depuis le bloc de base |
| **Q-15** | Faut-il un mode observation ? | Créateurs de contenu | Non / oui | Oui, en option |
| **Q-16** | Jusqu'où exposer les nombres internes ? | Transparence contre optimisation | Rien / vue technique / tout | Vue technique |
| **Q-17** | Carte intégrée ou dépendance ? | Poids et compatibilité | Intégrée / dépendance / aucune | Intégrée minimale |

---

## Annexe F — Hypothèses à vérifier

| Id | Hypothèse | Comment vérifier | Conséquence si fausse |
|---|---|---|---|
| **H-01** | Le profil indépendant de l'entité est abordable en mémoire et en sauvegarde | P-01 | Repli sur profil attaché (H.15) |
| **H-02** | Un ordonnanceur central coûte quelques dizaines de µs | P-02 | Repli sur boucles par entité budgétées |
| **H-03** | Un plan de 200 tâches se construit en moins de 50 ms | P-06 | Méthodes plus grossières |
| **H-04** | 50 compagnons tiennent en ~2,7 ms | P-05 | Révision des cibles, LOD plus agressif |
| **H-05** | La reprise après sauvegarde peut être sûre avec un journal d'intentions | P-07 | Journal plus strict, coût supérieur |
| **H-06** | La mémoire bornée reste utile | P-09 | Mémoire réduite à des résumés |
| **H-07** | Le pipeline de modèles hérité accepte des assets propres | P-13 | Format propre, perte d'écosystème |
| **H-08** | Les 1 523 fichiers de la base contiennent peu de logique métier réutilisable | Revue de code ciblée en phase 0 | Révision de la stratégie C |
| **H-09** | La mesure rapportée (~10,8 ms/tick sur un autre mod) n'est pas transposable | Mesures P-05 | Révision des budgets |
| **H-10** | Le coût marginal d'un compagnon décroît avec le LOD | P-05, palier 4 | Plafond souple nécessaire |
| **H-11** | MaidMoreWork et FennecLib n'ont pas de concept à reprendre au-delà des comportements pondérés | Lecture du code en phase R0 | Inspiration supplémentaire, jamais dépendance |
| **H-12** | La base 26.1 compile et se lance hors de l'environnement de son auteur | **P-00** (non exécuté) | Révision de D-01 et de la stratégie C |
| **H-13** | Les paramètres de coût de F.3 sont dans les plages annoncées | P-05 (non exécuté) | Révision des budgets et de l'architecture du poste dominant |
| **H-14** | Une décomposition HTN suffit à couvrir les projets du catalogue sans recourir à un planificateur général | P-06 (non exécuté) | Ajout d'un planificateur de secours borné, coût supérieur |

---

## Annexe G — Sources et vérifications

Consultées le 11 et le 12 décembre 2026. La seconde passe porte sur l'identité exacte de la fondation (P-00, §1.7).

| Source | Usage | Ce qui en a été tiré |
|---|---|---|
| `github.com/TouhouLittleMaid/TouhouLittleMaid-26.1` (dépôt, `LICENSE`, `gradle.properties`, `settings.gradle`, `AGENTS.md`, arborescence Git) | Faits de la partie 1 | Version, licence, 1 523 fichiers Java, structure, absence de tests |
| API GitHub du dépôt : champs `default_branch`, `created_at`, `pushed_at`, `parent`, `source`, `license`, `size`, `stargazers_count`, `forks_count`, `open_issues_count` | Identité de la fondation (12/12/2026) | Branche `master`, tête `73673c66db4f43bb8f1e750611e3af3696d20bb5`, 211 commits, 74 étoiles, 10 forks, 7 tickets, fork de `Crystal1921/TouhouLittleMaid` |
| API GitHub : `/branches`, `/commits`, `/releases` | Activité et publications (12/12/2026) | Quatre branches (`1.21`, `gizmo_fix_26.1`, `gizmo_fix_26.2`, `master`) ; commit du 24 août 2026 signé ; uniquement des pré-versions |
| `build.gradle` au commit `73673c6` | Dépendances et outillage | Java 25, ModDevGradle `2.0.141`, Shadow `9.4.1`, sept dépendances `implementation`, trois `compileOnly` |
| `github.com/TartaricAcid/TouhouLittleMaid` | Amont officiel | Licence double, portée des versions |
| `curseforge.com/minecraft/mc-mods/touhou-little-maid` | Publications | Dernière version 1.21.1, date |
| `modrinth.com/mod/touhou-little-maid` et API Modrinth | Licence des assets | CC BY-NC-SA 4.0 confirmée |
| `curseforge.com/minecraft/mc-mods/maidmorework` et `fenneclib` | État des mods satellites | Versions alpha, licences MIT, tailles, dépendances |
| `github.com/FennecMomo/MaidMoreWork`, `github.com/FennecMomo/FennecLib` | Dépôts | Licences, tailles |
| `neoforged.net/news/26.1release` | Écosystème 26.1 | Java 25, suppression de l'obfuscation, `GuiGraphicsExtractor`, `ItemStackTemplate`, `ChunkPos` |
| `neoforged.net/news/mitigating-vulnerabilities-network` | Sécurité réseau | Limites de payload (~32 Kio), plafond de collections, validation |
| `docs.neoforged.net/docs/datastorage/attachments`, `/saveddata`, `/codecs`, `/valueio` | Persistance | Choix entre attache, `SavedData` et codecs |
| `docs.neoforged.net/docs/networking/payload`, `/streamcodecs` | Réseau | `PayloadRegistrar`, `StreamCodec` |
| `docs.neoforged.net/docs/gettingstarted/versioning` | Versionnement | Schéma calendaire 26.x |
| Brief de mission `miyabi-next-gen-brief.md` | Cadre | Rôle, vision, parties A à H, annexes |

**Ce qui n'a pas été exécuté.** Aucune compilation, aucun lancement de client ou de serveur, aucun test, aucune mesure de performance. La fondation est donc **décrite**, pas **prouvée** : c'est l'objet de P-00 (§1.7) et l'hypothèse H-12. Aucun chiffre de la partie F n'est une mesure.

**Ce qui n'a pas pu être vérifié.** Le nombre exact de fichiers Java de MaidMoreWork et FennecLib (arborescence non listable) ; le contenu réel des comportements de MaidMoreWork au-delà de sa description ; le détail des systèmes de la base au-delà de l'arborescence et de la documentation interne du dépôt. Ces points sont marqués comme hypothèses (annexe F) quand ils portent une décision.

---

## Annexe H — Journal des versions

### H.1 Journal

| Version | Date | Changement |
|---|---|---|
| 0.1 | 11/12/2026 | Version initiale. Faits de la base vérifiés ; architecture proposée ; 14 décisions, 18 risques, 12 prototypes, 17 questions ouvertes |
| 0.2 | 12/12/2026 | Consolidation technique. Ajout de P-00, refonte des budgets, clarification multijoueur, reclassification des décisions et des exigences, alignement des modules et des phases sur les deux autres documents. Aucune fonctionnalité retirée |

### H.2 Changements de la 0.2 et justification

Chaque modification importante est justifiée, comme le demande le brief. Aucune ne supprime une fonctionnalité ni ne réduit l'ambition.

| # | Changement | Justification | Sections |
|---|---|---|---|
| 1 | Chaîne de forks corrigée : le dépôt 26.1 est un fork de `Crystal1921/TouhouLittleMaid`, lui-même fork de l'amont | Fait vérifié par l'API GitHub le 12/12/2026 ; sans cela, l'attribution est incomplète | 1.1, R-13 |
| 2 | Activité corrigée : aucun envoi depuis le 24 août 2026, uniquement des pré-versions | La 0.1 décrivait un flux actif ; le risque réel est la reprise de maintenance, pas le merge | 1.1, 0.5, R-02 |
| 3 | Étape **P-00** obligatoire et protocole de preuve | Un dépôt qui compile chez son auteur n'est pas une fondation validée ; le brief l'exige | 1.7, annexe D, R0 |
| 4 | Budgets remplacés par un modèle paramétrique, avec calcul par scénario | La table de la 0.1 ne se recalculait pas et son budget par compagnon (60 µs) contredisait ses propres postes | F.2, F.3, F.5, C.5 |
| 5 | Multijoueur et serveur dédié traités comme un mode normal | La 0.1 disait « pas de serveur dédié » en A.6 et l'exigeait en F-28 : contradiction levée | A.6, A.10 |
| 6 | Décisions classées B / I / P / R ; trois bloquantes seulement | Un système facultatif ne doit pas paralyser l'architecture ; le brief demande de réévaluer ce qui bloque | 1.9, annexe B |
| 7 | Exigences classées EF / ENF / PA / HT / OLT / QO, avec niveaux DOIT / DEVRAIT / PEUT | Le brief demande de ne plus mélanger exigences, propositions, hypothèses, objectifs et questions | A.11 |
| 8 | Prototypes renumérotés selon le brief et complétés par P-04 (autonomie) | Les identifiants P-00 à P-04 sont imposés ; les autres sont conservés et décalés | Annexe D |
| 9 | Partie H remplacée par un résumé aligné sur `ROADMAP_MIYABI_NEXT_GEN.md` (R0–R13, G0–G13) | Deux roadmaps détaillées divergentes auraient produit des contradictions | Partie H |
| 10 | Modules renommés `M-01` à `M-14` et découpage affiné | Le découpage suit désormais une raison de changer par module, et non une couche technique | C.3 |
| 11 | Dépendances de compilation documentées | Nécessaire à P-00 et à la frontière de compatibilité | 1.2.1 |
| 12 | Matrice de traçabilité ajoutée | Permet de vérifier qu'aucune exigence ne se perd entre cahier, architecture et roadmap | Annexe I |

**Ce qui n'a pas changé.** Les 14 décisions, les 18 risques, les 17 questions ouvertes, les 15 fiches système et les 30 fonctionnalités sont conservés. Aucune fonctionnalité n'a été retirée pour rendre la planification plus confortable.

---

## Annexe I — Matrice de traçabilité

Chaque exigence fonctionnelle doit avoir un module, une phase et un moyen de vérification. Une ligne sans phase est une exigence non planifiée ; une ligne sans vérification est une promesse.

| Exigence | Module principal | Phase | Vérification |
|---|---|---|---|
| F-01 Profil persistant | M-02, M-03 | R2 | P-01 |
| F-02 Besoins | M-05 | R5 | Scénario S1, revue |
| F-03 Personnalité | M-05 | R5 | Jalons M2 |
| F-04 Arbitrage unique | M-04, M-05 | R4 | P-02, traces |
| F-05 Projet collectif | M-06 | R8 | P-03 |
| F-06 Répartition | M-06 | R8 | P-03 |
| F-07 Interruption et reprise | M-06, M-03 | R9 | P-03, P-07 |
| F-08 Ordonnanceur | M-04 | R1, R4 | P-02 |
| F-09 Interface de gestion | M-10, M-11 | R11 | P-12 |
| F-10 Synchronisation bornée | M-10 | R11 | Scénario S6 |
| F-11 Mémoire | M-05 | R7 | P-09 |
| F-12 Relations | M-05 | R7 | P-09 |
| F-13 Niveaux de détail | M-04 | R4, R12 | P-05 |
| F-14 Compétences | M-09 | R6 | P-10 |
| F-15 Habitudes | M-05 | R7 | Revue, jalon M2 |
| F-16 Coopération | M-06, M-08 | R9 | P-03 |
| F-17 Réattribution | M-06 | R9 | P-03 |
| F-18 Vérification d'achèvement | M-06, M-07 | R8 | Scénario de chantier |
| F-19 Comptes rendus | M-06, M-11 | R9 | Revue |
| F-20 Vie quotidienne | M-05, M-08 | R13 | Jalon M6 |
| F-21 Tenues et apparences | M-08, M-09 | R13 | P-13 |
| F-22 Explication des décisions | M-11, M-14 | R5, R11 | P-12 |
| F-23 Dialogue génératif | M-12 | R10 | Revue, désactivé |
| F-24 Préférences apprises | M-05 | R10 | P-09 |
| F-25 Marché interne | M-06, M-09 | R13 | Revue |
| F-26 Réputation | M-05 | R10 | Revue |
| F-27 Événements de vie | M-05, M-11 | R13 | Revue |
| F-28 Multijoueur et permissions | M-02, M-10 | R13 | CA-MP-01 à 06 |
| F-29 Modèles de projets | M-06, M-09 | R13 | Revue |
| F-30 Compagnons dormants | M-02, M-08 | R12 | P-05, scénario S4 |

**Exigences non fonctionnelles.** Elles sont vérifiées en continu, pas en fin de projet : ENF-01 par P-05, ENF-02 par P-14 et l'intégration continue, ENF-04 par P-01 et P-07, ENF-06 par P-00, ENF-12 par la règle de dépendance, ENF-22 par le jeu de données de migration. Les autres sont rattachées à la porte de leur phase dans `ROADMAP_MIYABI_NEXT_GEN.md`.

**Ce que la matrice révèle.** Trois exigences n'ont pas de prototype dédié (F-18, F-19, F-25) : elles reposent sur des scénarios de phase. Deux exigences facultatives (F-23, F-25) n'ont pas de phase ferme : c'est assumé, elles ne bloquent aucune porte. Aucune exigence fondamentale n'est sans phase ni sans vérification.
