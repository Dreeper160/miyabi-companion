# Architecture technique — Miyabi Companion Next Generation

**Version :** 0.1 (document d'architecture, non approuvé)
**Date :** 12 décembre 2026
**Cible :** Minecraft 26.1.2, NeoForge 26.1.2.87, Java 25
**Document parent :** `CAHIER_DES_CHARGES_MIYABI_NEXT_GEN.md` version 0.2
**Document lié :** `ROADMAP_MIYABI_NEXT_GEN.md`
**Statut :** propositions d'architecture, aucune ligne de code de production, aucun portage

---

## 0. Objet, méthode et conventions

### 0.1 Objet

Ce document transforme les exigences du cahier des charges en **architecture logicielle** : modules, responsabilités, dépendances, structures de données, cycles de vie, contrats entre composants, stratégies de persistance, de synchronisation et de test.

Il ne remplace pas le cahier : en cas de conflit, le cahier fait foi pour **ce qui doit être fait**, ce document fait foi pour **comment le construire**, et la roadmap fait foi pour **dans quel ordre**.

### 0.2 Méthode et statut des affirmations

Le vocabulaire du brief est utilisé sans exception :

| Marqueur | Sens | Conséquence |
|---|---|---|
| **[VÉRIFIÉ]** | Contrôlé à la source, ou déduit mécaniquement d'un fait vérifié | Peut fonder une décision |
| **[HYPOTHÈSE]** | Plausible, non mesuré | Doit être testé (prototype ou mesure) |
| **[PROPOSITION]** | Choix recommandé par ce document | Doit être accepté ou refusé par le porteur du projet |
| **[À ÉTUDIER]** | Investigation nécessaire | Ne fonde aucune décision |

**Aucune compilation, aucun lancement, aucune mesure n'a été effectué pour ce document.** Les affirmations sur le comportement de Touhou Little Maid reposent sur l'inspection de son arborescence et de ses fichiers de build, pas sur son exécution. C'est une limite explicite, et l'étape P-00 du cahier existe pour la lever.

### 0.3 Conventions d'identifiants

| Préfixe | Objet | Défini dans |
|---|---|---|
| `EF-xx`, `F-xx` | Exigence fonctionnelle | Cahier, A et B |
| `ENF-xx` | Exigence non fonctionnelle | Cahier, A.11 |
| `CA-Sxx-nn`, `CA-MP-nn` | Critère d'acceptation | Cahier, B et A.10 |
| `M-xx` | Module | Ce document, §2 |
| `R0`–`R13`, `G0`–`G13` | Phase et porte | Roadmap |
| `P-xx` | Prototype | Cahier, annexe D |
| `D-xx` | Décision ouverte | Cahier, annexe B |
| `DEC-xx` | Décision prise (ou proposée) | Ce document, §19 et `DECISIONS.md` |
| `I-xx` | Invariant d'architecture | Ce document, §1 |
| `T-xx` | Investigation technique ouverte | Ce document, §20 |
| `VAL-xxx` | Validation | `VALIDATION.md` |

### 0.4 Ce que ce document ne fait pas

- Il ne contient pas de code de production. Les esquisses de types sont des **dessins de contrat**, pas des fichiers compilables.
- Il ne choisit pas à la place du porteur du projet les décisions listées `D-xx`. Il propose des défauts et explique le coût de chaque alternative.
- Il ne prétend pas que Touhou Little Maid est une base saine : il décrit ce qu'on garde, ce qu'on adapte, ce qu'on remplace, et pourquoi.
- Il ne promet aucune performance. Les budgets sont des hypothèses paramétrées, révisables après mesure.

---

## 1. Invariants d'architecture

Un invariant est une règle qu'aucune fonctionnalité ne peut violer. S'il faut en violer un pour livrer une fonctionnalité, c'est l'architecture qui est fausse, pas la règle.

| Id | Invariant | Conséquence concrète | Vérification |
|---|---|---|---|
| **I-01** | L'identité du compagnon est indépendante de son entité | Un profil existe sans entité, une entité sans profil est invalide | P-01, test de désérialisation |
| **I-02** | Le serveur est la seule autorité | Aucun état métier calculé côté client | Revue, test de payload |
| **I-03** | Une seule décision d'intention par compagnon et par cycle | Aucun second arbitre, aucun plan qui « pousse » une action | Revue, trace de décision |
| **I-04** | Tout état durable est sérialisable et versionné | Aucun identifiant d'entité, de niveau ou de pile dans le domaine | Test de sérialisation, revue |
| **I-05** | Aucun travail non borné dans le tick | Chaque boucle a un quantum, un budget ou une borne | P-02, revue |
| **I-06** | Le domaine ne connaît pas Minecraft | Aucun import de `net.minecraft` dans M-01 à M-06 | Compilation par module, ENF-12 |
| **I-07** | Un compagnon ne sait que ce qu'il a perçu ou mémorisé | Aucune requête globale au monde depuis le domaine | Revue de `IWorldQuery` |
| **I-08** | Une réservation a un propriétaire, un bail et une expiration | Aucune ressource réservée sans date limite | P-11 |
| **I-09** | Une action irréversible est journalisée avant son effet | Ordre : intention, effet, confirmation | P-07 |
| **I-10** | Deux compagnons ne peuvent pas revendiquer la même action | Un contrat a un seul titulaire à un instant donné | P-03 |
| **I-11** | Le déterminisme est reproductible à graine et état égaux | Ordre stable, aléa par flux, aucune horloge murale | Test de rejeu |
| **I-12** | Aucun module métier ne dépend du client | M-01 à M-09 ne connaissent pas M-11 | Règle Gradle |
| **I-13** | Le coût est proportionnel à l'activité | Un dormant ne coûte rien, un abstrait coûte peu | P-05 |
| **I-14** | Une dégradation est visible et réversible | Aucune perte silencieuse de fonction | Scénarios de charge |
| **I-15** | Un échec de chargement isole l'objet fautif | Quarantaine, jamais de corruption du monde | Test de profil corrompu |
| **I-16** | La compatibilité est un adaptateur, pas une contamination | Aucun type de mod tiers dans le domaine | Revue des imports |

**Pourquoi ces invariants et pas d'autres.** Ils correspondent chacun à un mode de défaillance observé dans les mods de compagnons : profil perdu avec l'entité, double planification, sauvegarde corrompue, tick qui explose, comportements impossibles à expliquer, addons cassés. Ils sont peu nombreux pour rester applicables.

---

## 2. Vue d'ensemble

### 2.1 Couches

```mermaid
flowchart TB
    subgraph Plateforme["Plateforme - dépend de Minecraft"]
        ACT["M-08 Actor - entité, exécution"]
        WORLD["M-07 World - perception, navigation, blocs"]
        PERS["M-03 Persist - codecs, SavedData, journal"]
        NET["M-10 Net - payloads, vues"]
        CLIENT["M-11 Client - écrans, rendu"]
        COMPAT["M-12 Compat - TLM, Jade, JEI, Curios"]
        TOOLS["M-14 Tools - diagnostic, mesures"]
    end

    subgraph Domaine["Domaine - Java pur, testable sans Minecraft"]
        CORE["M-01 Core - valeurs, identités, événements"]
        PROF["M-02 Profile - CompanionProfile, cycle de vie"]
        MIND["M-05 Mind - besoins, personnalité, mémoire, arbitrage"]
        PROJ["M-06 Projects - objectifs, plans, contrats, réservations"]
        SIM["M-04 Sim - horloge, aléa, ordonnanceur, budgets"]
        CONTENT["M-09 Content - métiers, compétences, recettes"]
        API["M-13 API - surface publique"]
    end

    ACT --> WORLD
    ACT --> PROF
    WORLD --> SIM
    PERS --> PROF
    PERS --> PROJ
    MIND --> SIM
    PROJ --> SIM
    PROJ --> MIND
    PROF --> CORE
    MIND --> CORE
    PROJ --> CORE
    CONTENT --> CORE
    API --> CORE
    COMPAT --> API
    NET --> API
    CLIENT --> NET
    TOOLS --> SIM
    TOOLS --> PROJ
```

**Règle de dépendance.** Les flèches pointent vers le domaine. Un module de plateforme peut dépendre du domaine ; l'inverse est interdit. `M-04` ne connaît personne : il reçoit des travaux et rend du temps. `M-03` connaît `M-02` et `M-06` par leurs interfaces de sérialisation, jamais par leurs implémentations.

### 2.2 Modules et responsabilités

| Module | Responsabilité | Ne fait pas | Dépend de | Thread |
|---|---|---|---|---|
| **M-01 Core** | Identifiants, valeurs immuables, événements internes, invariants de base | Aucune règle métier | — | Tous |
| **M-02 Profile** | `CompanionProfile`, cycle de vie, service de profil, schéma, migrations | Perception, décision | M-01 | Principal |
| **M-03 Persist** | Codecs, `SavedData`, journal, quarantaine, intégrité, sauvegarde | Décision, rendu | M-01, M-02 | Principal (écriture) |
| **M-04 Sim** | Horloge, aléa déterministe, ordonnanceur, budgets, files, LOD | Aucune connaissance du monde | M-01 | Principal |
| **M-05 Mind** | Besoins, personnalité, humeur, mémoire, relations, arbitrage utilitaire | Planification de projet | M-01, M-04 | Principal |
| **M-06 Projects** | Objectifs, plans HTN, contrats, réservations, attribution, suivi, reprise | Exécution d'action | M-01, M-04 | Principal (+ calculs purs) |
| **M-07 World** | Perception, navigation, blocs, conteneurs, entités | Décision | M-01, M-04 | Principal |
| **M-08 Actor** | Entité, matérialisation, exécution BT/FSM, équipement, combat | Choix d'intention | M-02, M-07 | Principal |
| **M-09 Content** | Métiers, compétences, recettes, tenues, validation de datapack | Logique de décision | M-01, M-13 | Chargement |
| **M-10 Net** | Payloads, vues, pagination, validation, limitation de débit | Vérité métier | M-01, M-03 | Principal |
| **M-11 Client** | Écrans, HUD, rendu, entrées | Calcul de jeu | M-10, M-13 | Client |
| **M-12 Compat** | Ponts TLM, Jade, JEI, Curios, mods de carte | Règle métier | M-13, M-07 | Les deux |
| **M-13 API** | Surface publique, événements, extensions, versionnement | Implémentation interne | M-01 | Tous |
| **M-14 Tools** | Commandes, trace de décision, instrumentation, banc d'essai | Fonction de jeu | Lecture de tous | Principal |

**Un module par raison de changer.** `M-05` change quand la psychologie du compagnon change. `M-06` change quand la façon de planifier change. `M-08` change quand Minecraft change. Cette règle explique le découpage, et elle explique aussi pourquoi `M-02` est séparé de `M-03` : le schéma du profil et le mécanisme de sauvegarde n'évoluent pas au même rythme.

### 2.3 Dépendances autorisées

| Depuis | Vers | Autorisé | Raison |
|---|---|---|---|
| M-05 Mind | M-06 Projects | **Non** | Sinon l'individu dépend du collectif et la boucle se referme |
| M-06 Projects | M-05 Mind | Oui, par une interface étroite (`ICapabilityView`) | L'attribution a besoin des compétences et de la disponibilité |
| M-08 Actor | M-06 Projects | **Non** | L'exécution ne décide pas ; elle reçoit une intention |
| M-07 World | M-05, M-06 | **Non** | Le monde ne connaît pas la psychologie |
| M-11 Client | Domaine | **Non** (sauf types de M-13) | Aucune logique métier côté client |
| M-12 Compat | Domaine | Oui, uniquement M-13 et M-07 | La compatibilité est une frontière |
| M-03 Persist | Tout module métier | Lecture des codecs seulement | Éviter les cycles |

### 2.4 Découpage physique et build

**[PROPOSITION]** Projet Gradle multi-modules, avec un projet racine `miyabi` :

```
miyabi/
  build.gradle
  settings.gradle
  modules/
    core/          M-01  (Java pur, aucun Minecraft)
    profile/       M-02  (Java pur + codecs)
    persist/       M-03  (NeoForge : SavedData, DataFixer)
    sim/           M-04  (Java pur)
    mind/          M-05  (Java pur)
    projects/      M-06  (Java pur)
    content/       M-09  (NeoForge : registres, datapack)
    api/           M-13  (Java pur + interfaces d'extension)
    world/         M-07  (NeoForge)
    actor/         M-08  (NeoForge)
    net/           M-10  (NeoForge)
    client/        M-11  (NeoForge, client seulement)
    compat/        M-12  (NeoForge, dépendances optionnelles)
    tools/         M-14  (NeoForge, dev seulement en production)
  mod/             assemblage, ressources, mixins, datagen
```

**Pourquoi ce découpage.** Trois raisons vérifiables : (1) le compilateur interdit physiquement un import de Minecraft dans `core`, `sim`, `mind` ou `projects` ; (2) les tests du domaine tournent en quelques secondes, sans serveur ni monde ; (3) un module peut être remplacé sans toucher aux autres, ce qui est exactement la propriété demandée pour Touhou Little Maid.

**Coût.** [HYPOTHÈSE] Configuration initiale plus longue, cycles de build plus nombreux, publication interne à gérer. Prototype P-14 doit vérifier que le gain de testabilité compense.

**Alternative écartée.** Mono-projet avec paquets stricts : plus simple à démarrer, mais rien n'empêche un import interdit, et la frontière devient une convention sociale. Pour un projet destiné à être repris par des agents, une convention non vérifiée est une dette.

### 2.5 Propriété de l'état

| État | Propriétaire | Durée de vie | Source de vérité |
|---|---|---|---|
| Profil, besoins, traits, mémoire, relations | M-02 `ProfileService` | Permanente | `SavedData` des profils |
| Plan, contrats, réservations | M-06 `ProjectLedger` | Projet | `SavedData` des projets + journal |
| File de travaux, budgets | M-04 `Scheduler` | Un tick, avec report | Reconstruction au chargement |
| Croyances de perception | M-05 `BeliefStore` | Quelques secondes à minutes | Recalculable, non persisté |
| Intention courante | M-05 `Arbiter` | Jusqu'à la décision suivante | Recalculable, journalisée en trace |
| État d'exécution (chemin, animation) | M-08 `ActorRuntime` | Vie de l'entité | Recalculable |
| Vue client | M-10 `ViewChannel` | Session | Toujours dérivée du serveur |
| Configuration | Fichier serveur | Permanente | Fichier + valeurs par défaut |

**Règle.** Tout ce qui est recalculable ne se persiste pas. Tout ce qui n'est pas recalculable se persiste et se versionne. Cette règle unique évite les deux erreurs symétriques : une sauvegarde énorme et un état perdu.

### 2.6 Chaîne d'outils

| Élément | Valeur | Source |
|---|---|---|
| Java | 25 | [VÉRIFIÉ] `build.gradle` de la base |
| Gradle | 9.1+ | [VÉRIFIÉ] documentation NeoForge 26.1 |
| ModDevGradle | 2.0.141 | [VÉRIFIÉ] `build.gradle` de la base |
| NeoForge | 26.1.2.87 | [VÉRIFIÉ] `gradle.properties` |
| Obfuscation | Supprimée en 26.1 | [VÉRIFIÉ] documentation NeoForge |
| Rendu d'écran | `GuiGraphicsExtractor` | [VÉRIFIÉ] documentation NeoForge |
| Réseau | `PayloadRegistrar`, `StreamCodec`, limite ~32 Kio | [VÉRIFIÉ] documentation NeoForge |

**Conséquence pour l'UI.** Toute surface d'interface est écrite sur le modèle « extraction d'état » : on prépare un état d'affichage, on l'extrait, on dessine. Aucun écran ne conserve de logique de jeu.

---

## 3. CompanionProfile

C'est la pièce centrale. Le brief demande de ne jamais confondre l'entité Minecraft et l'identité persistante. Ce chapitre définit la seconde.

### 3.1 Définition

Un `CompanionProfile` est l'**identité persistante** d'un compagnon : tout ce qui doit survivre à la mort de son entité, au déchargement de son chunk, à la déconnexion de son propriétaire, au redémarrage du serveur et à une migration de version.

Ce qu'il n'est pas :

- ce n'est pas une entité : il n'a ni position autoritaire, ni inventaire vivant, ni tick ;
- ce n'est pas une sauvegarde d'entité : il ne contient aucun identifiant d'entité comme clé ;
- ce n'est pas un sac de champs : chaque groupe a un propriétaire, une durée de vie et une politique de migration.

### 3.2 Groupes de données

| Groupe | Contenu | Persisté | Synchronisé au client | Taille estimée |
|---|---|---|---|---|
| **Identité** | `CompanionId` (UUID), `schemaVersion`, nom, apparence, date de création, origine | Oui | Oui (nom, apparence) | ~120 octets |
| **Appartenance** | `HouseholdId`, `ownerId` (UUID joueur), permissions déléguées | Oui | Partiel | ~80 octets |
| **État de vie** | `LifeState`, dernière position connue, dimension, dernier tick vu | Oui | Non | ~60 octets |
| **Besoins** | Cinq besoins (0–100), dernier tick de mise à jour | Oui | Version grossière | ~60 octets |
| **Personnalité** | Cinq traits (0–1), archétype de référence | Oui | Sur demande | ~40 octets |
| **Humeur** | Valence, activation, cause | Oui (résumé) | Oui | ~24 octets |
| **Compétences** | Niveau, expérience par compétence (≤ 16) | Oui | Sur demande | ~200 octets |
| **Mémoire** | Épisodes bornés, faits sémantiques, index par lieu et participant | Oui | Non | 4–8 Kio |
| **Relations** | Score par compagnon ou joueur connu (≤ 32), composantes | Oui | Résumé | ~500 octets |
| **Habitudes** | Routines personnelles, horaires préférés, lieux | Oui | Non | ~300 octets |
| **Métier** | Métier actif, rang, station de travail | Oui | Oui | ~80 octets |
| **Équipement** | Emplacements durables, sac borné (templates d'objets) | Oui | Oui | 0,5–2 Kio |
| **Participation** | Projets, contrats, rôle, date d'entrée | Oui | Oui (résumé) | ~200 octets |
| **Réservations** | Réservations détenues, bail, expiration | Oui (pour reprise) | Non | ~200 octets |
| **Statistiques** | Tâches abouties, distance, jours vécus, échecs | Oui | Sur demande | ~100 octets |
| **Extensions** | Données d'addons, par espace de noms | Oui, opaques | Non | Variable, borné |

**Estimation de taille.** [HYPOTHÈSE] Un profil complet, mémoire comprise, pèse **8 à 14 Kio**. Cinquante profils représentent donc **0,4 à 0,7 Mio** avant compression. À comparer à un monde de plusieurs dizaines de Mio : l'objectif de 2 % (ENF-09) est plausible mais **doit être mesuré** par P-01. La mémoire est le poste dominant : c'est elle qu'il faut borner en premier.

**Ce qui n'est pas dans le profil.** La position courante exacte (elle appartient à l'entité), le chemin, l'animation, l'état du Brain, les croyances de perception, la file de travaux. Tout cela est recalculable, donc non persisté (règle §2.5).

### 3.3 Cycle de vie

```mermaid
stateDiagram-v2
    [*] --> Dormant: création du profil
    Dormant --> Materialise: chunk chargé, propriétaire présent
    Materialise --> Actif: entité liée, intention en cours
    Actif --> Materialise: aucune intention, repos
    Materialise --> Dormant: chunk déchargé, absence prolongée
    Actif --> Dormant: déconnexion du propriétaire
    Actif --> Mort: dégâts létaux
    Mort --> Dormant: résurrection autorisée
    Mort --> Retire: résurrection refusée ou abandon
    Dormant --> Quarantaine: chargement invalide
    Actif --> Quarantaine: incohérence détectée
    Quarantaine --> Dormant: réparation validée
    Retire --> [*]
```

| État | Entité | Tick | Coût | Sens |
|---|---|---|---|---|
| **Dormant** | Aucune | Aucun tick propre | ~0 | Le profil existe, le compagnon n'est pas dans le monde |
| **Matérialisé** | Présente, inactive | Tick d'entité minimal | Faible | Présent, sans intention |
| **Actif** | Présente, avec intention | Tick complet budgété | 98 µs (modèle) | Travaille, se déplace, interagit |
| **Mort** | Aucune | Aucun | ~0 | État de vie terminal réversible |
| **Retiré** | Aucune | Aucun | ~0 | Le profil est conservé en archive, non jouable |
| **Quarantaine** | Aucune | Aucun | ~0 | Données illisibles, conservées telles quelles |

**Transitions et règles.**

1. **Dormant → Matérialisé** exige un chunk chargé, un propriétaire présent ou une autorisation explicite, et un profil valide. Sinon, rien ne se passe : un dormant n'est jamais une erreur.
2. **Matérialisé → Actif** est décidé par l'arbitre, pas par l'entité. Une entité sans intention reste matérialisée et ne coûte presque rien.
3. **Actif → Dormant** ne détruit aucune réservation : celles-ci sont conservées avec un bail, et révoquées à expiration si le compagnon ne revient pas.
4. **Mort** n'efface rien : le profil passe en `DEAD`, les projets le remplacent (E.10). La résurrection est une décision ouverte (D-03), pas un comportement implicite.
5. **Quarantaine** est accessible depuis n'importe quel état : elle protège le monde contre des données invalides, jamais l'inverse.

### 3.4 Service de profil

Le profil n'est jamais modifié directement par un adaptateur. Toutes les écritures passent par un service, qui applique les invariants et journalise.

**Contrat conceptuel.** [PROPOSITION] Esquisse de contrat, non compilée :

```
ProfileService
  create(householdId, ownerId, template) -> CompanionId
  get(companionId) -> ProfileView            // lecture seule
  update(companionId, mutation) -> Result    // transaction courte
  materialize(companionId, dimension, pos) -> EntityId
  dematerialize(companionId) -> void
  onDeath(companionId, cause) -> void
  revise(companionId, revision) -> Result    // notion de version
  migrate(record, fromVersion) -> Result
  quarantine(companionId, reason) -> void
```

**Règles du service.**

- **Une transaction par tick et par compagnon.** Les mutations d'un même tick sont groupées : besoins, humeur et compétences s'écrivent ensemble.
- **Révision monotone.** Chaque profil porte une révision ; une écriture avec une révision inférieure est refusée. Cela empêche un adaptateur retardataire d'écraser un état plus récent.
- **Aucune écriture depuis le client.** Le réseau produit des intentions, jamais des mutations.
- **Aucune écriture pendant une planification.** Le planificateur travaille sur une vue immuable.
- **Toute mutation produit un événement de domaine.** Les autres modules écoutent, ils ne sondent pas.

### 3.5 Liaison avec l'entité

**Principe.** L'entité est une **projection** : elle lit le profil au moment de sa matérialisation et reçoit les changements par des commandes. Elle ne possède jamais l'autorité sur les champs du profil.

| Donnée | Source | Sens de synchronisation | Fréquence |
|---|---|---|---|
| Apparence, nom, tenue | Profil | Profil → entité | À la matérialisation, au changement |
| Besoins, humeur | Profil | Profil → entité (résumé) | Toutes les 20 ticks |
| Compétences | Profil | Profil → entité | À l'embauche, au gain |
| Équipement | Profil | Profil ↔ entité | Au changement, à la matérialisation |
| Position | Entité | Entité → profil (dernière position connue) | Toutes les 100 ticks |
| Intention courante | Arbitre (M-05) | Arbitre → entité | À chaque décision |
| État d'animation | Entité | Entité seule | Chaque tick |

**Pourquoi l'équipement est dans le profil.** Parce qu'un compagnon qui meurt ou disparaît ne doit pas perdre son équipement durable. Les objets sont stockés en **templates** (`ItemStackTemplate` en 26.1), pas en `ItemStack` : un stack vivant exige les registres chargés et ne se sérialise pas hors monde.

**Pourquoi la position n'est pas autoritaire dans le profil.** Parce que le monde est la vérité du monde. Le profil garde une **dernière position connue** pour pouvoir rematérialiser un compagnon perdu, pas pour téléporter un compagnon vivant.

### 3.6 Récupération après déconnexion, chunk déchargé, redémarrage

| Situation | Ce qui se passe | Ce qui est garanti | Ce qui ne l'est pas |
|---|---|---|---|
| Déconnexion du propriétaire | L'entité passe en dormance après un délai de grâce ; le profil reste | Profil, projets, réservations avec bail | L'animation, le chemin |
| Chunk déchargé | L'entité est retirée ; le profil reste actif en abstrait si un contrat l'exige | Avancement abstrait des contrats compatibles | Les interactions physiques |
| Redémarrage serveur | Les profils sont relus ; les projets et réservations sont réconciliés | Aucune perte de tâche, aucun doublon | Le tick exact de reprise |
| Entité perdue (bug, téléportation, mort non traitée) | Rematérialisation à la dernière position sûre | Identité et état conservés | La position exacte |
| Profil illisible | Quarantaine, message, monde chargé | Le reste du monde fonctionne | Le compagnon concerné |

**Algorithme de reprise (conceptuel).**

1. Charger les profils, valider le schéma, mettre en quarantaine les invalides.
2. Charger les projets et vérifier l'intégrité des plans : toute tâche référence un contrat existant, tout contrat référence un compagnon existant.
3. Rejouer le journal des intentions non confirmées : pour chaque intention, lire l'état réel du monde.
4. Si l'effet est présent, confirmer la tâche ; sinon, la remettre en file.
5. Libérer les réservations dont le bail est expiré.
6. Rematérialiser les compagnons attendus, dans la limite du budget de la phase de chargement.
7. Publier un rapport de reprise au propriétaire.

### 3.7 Mort, copie, résurrection

| Sujet | Comportement par défaut | Décision |
|---|---|---|
| Mort | `LifeState = DEAD` ; le profil reste ; les contrats sont réattribués | D-03 |
| Résurrection | Possible si la règle est activée ; coût explicite ; perte partielle de mémoire possible | D-03 |
| Copie | **Interdite** : un `CompanionId` ne se duplique pas | D-03 |
| Sauvegarde de secours | Le profil est conservé dans un fichier d'archive, non chargé | R-05 |

**Pourquoi interdire la copie par défaut.** Une copie crée deux identités pour une même histoire, ce qui casse les relations, les projets et la valeur affective. Si le porteur du projet veut un « clonage », ce sera une fonctionnalité explicite avec de nouvelles identités, pas une duplication d'identifiant.

### 3.8 Stockage

**Registre principal.** [PROPOSITION] Un `SavedData` par monde, nommé `miyabi_profiles`, contenant :

| Section | Clé | Contenu |
|---|---|---|
| `meta` | — | Version de schéma, date, nombre de profils, somme de contrôle |
| `households` | `HouseholdId` | Propriétaire, membres, droits |
| `profiles` | `CompanionId` | Profil complet, encodé |
| `index` | — | Index propriétaire → compagnons, pour les requêtes |

**Pourquoi `SavedData` et pas une attache d'entité.** Une attache disparaît avec l'entité et ne couvre ni les dormants, ni les projets, ni les réservations. Elle reste utile pour la **présentation** : un état d'animation, un indicateur visuel. Jamais pour le métier.

**Écriture.** Écriture différée : les mutations marquent le profil « sale », la sauvegarde regroupe les écritures, et le journal couvre les actions irréversibles. [HYPOTHÈSE] Une sauvegarde de 50 profils prend moins de 200 ms ; à mesurer, et à découper si nécessaire.

**Compression.** [À ÉTUDIER] La mémoire épisodique est le poste dominant. Trois options : compression du bloc mémoire, stockage en tableau parallèle de chaînes, ou réduction du nombre d'épisodes avec un index plus riche. Le choix dépend de P-09.

### 3.9 Schéma et migrations

**Versionnement.** Chaque enregistrement porte un `schemaVersion` entier, en tête. Un enregistrement sans version est refusé et mis en quarantaine : on ne devine jamais.

**Chaîne de migration.** Une fonction par transition (`v1 → v2`, `v2 → v3`). Aucune migration ne saute une étape. Une migration qui échoue laisse l'enregistrement intact en quarantaine.

**Politique de compatibilité.** [PROPOSITION] Les champs inconnus sont **conservés** lors d'une réécriture, dans une section `unknown`. Cela permet à un monde d'être ouvert par une version plus ancienne sans perdre les données d'une version plus récente — au prix d'un peu d'espace.

**Tests.** Un jeu de fichiers historiques (un par version) est conservé dans le dépôt de tests. Chaque migration doit produire un profil équivalent, vérifié par comparaison de champs et par un scénario de jeu. C'est le seul moyen de garantir ENF-22.

### 3.10 Invariants du profil

| Id | Invariant | Test |
|---|---|---|
| CP-01 | Un `CompanionId` est unique et immuable | Test d'unicité |
| CP-02 | Un profil a exactement un propriétaire | Test de sérialisation |
| CP-03 | Un profil ne référence jamais une entité comme source de vérité | Revue, test de désérialisation sans monde |
| CP-04 | Les besoins restent dans leurs bornes après toute mutation | Test de propriété |
| CP-05 | La mémoire ne dépasse jamais son budget | Test de charge P-09 |
| CP-06 | Une réservation détenue par un profil a un bail | Test d'intégrité au chargement |
| CP-07 | Un profil illisible ne bloque jamais le chargement du monde | Test de corruption |
| CP-08 | Toute écriture passe par le service, jamais par un adaptateur | Revue, règle d'import |

---

## 4. Intelligence individuelle

### 4.1 Ce qu'il faut expliquer

Un compagnon crédible doit répondre à quatre questions, dans cet ordre : que veut-il (besoins, objectifs) ? que peut-il (capacités, compétences) ? que sait-il (perception, mémoire) ? qu'aime-t-il (personnalité, relations, préférences) ? L'arbitre combine ces quatre réponses. Aucune ne décide seule.

### 4.2 Besoins

| Besoin | Décroissance | Seuil d'alerte | Seuil critique | Satisfait par | Effet sur la décision |
|---|---|---|---|---|---|
| **Satiété** | Lente, accélérée par l'effort | 30 | 10 | Manger, cuisiner | Priorité forte, comportement court |
| **Repos** | Moyenne, selon l'heure | 25 | 10 | Dormir, s'asseoir | Priorité forte la nuit |
| **Sécurité** | Événementielle (dégâts, danger proche) | 60 | 20 | Fuir, se soigner, appeler | Préempte tout, réflexe |
| **Social** | Lente, accélérée par l'isolement | 30 | 10 | Parler, travailler à deux, jouer | Priorité moyenne, choix sociaux |
| **Accomplissement** | Lente, montée si inactivité | 35 | 15 | Terminer une tâche, progresser | Priorité moyenne, initiative |

**Règles.**

- Les besoins ne bloquent jamais une action en cours : ils produisent une **demande d'interruption** que l'arbitre peut refuser (D.5).
- Les besoins ne tuent pas : un besoin critique produit une action, pas une pénalité de vie.
- Un besoin désactivé (D-09) est retiré du calcul, pas mis à zéro : l'arbitre n'a pas de terme mort.
- Les vitesses de décroissance sont des **paramètres de conception**, pas des constantes physiques. [HYPOTHÈSE] Elles devront être réglées en jeu.

### 4.3 Personnalité

Cinq traits, chacun dans `[0, 1]`. Ce ne sont pas des catégories : deux compagnons peuvent partager un archétype et différer sur un trait.

| Trait | Effet principal | Exemple de modulation |
|---|---|---|
| **Curiosité** | Poids de l'exploration et de la nouveauté | + d'initiatives, - de routine |
| **Application** | Poids du travail soigné et de l'achèvement | + de vérification, - d'abandon |
| **Prudence** | Poids du risque et de la sécurité | + de fuite, - de combat |
| **Sociabilité** | Poids des interactions et du travail à deux | + de coopération, - d'isolement |
| **Ordre** | Poids de la propreté, du rangement, de la règle | + de logistique, - de tolérance au désordre |

**Modulation, pas détermination.** La personnalité modifie les **poids** de l'utilité, dans une marge bornée (par exemple ±30 %). Elle ne crée pas d'action nouvelle et ne supprime pas une action de survie. Un compagnon prudent fuit plus tôt, il ne refuse pas de fuir.

**Pourquoi cinq traits.** Assez pour produire des différences lisibles, assez peu pour rester explicable et testable. Un modèle à seize traits produit des comportements impossibles à diagnostiquer et à équilibrer.

### 4.4 Humeur

Deux axes : **valence** (plaisir/déplaisir) et **activation** (calme/énervement). L'humeur est un état à court terme, dérivé des événements récents et des besoins, avec retour lent vers un point neutre propre au compagnon.

| Événement | Valence | Activation |
|---|---|---|
| Tâche aboutie | + | + |
| Contrat retiré | − | + |
| Repas partagé | + | − |
| Danger évité | + | + puis − |
| Deuil | − | − |

**Règle de lisibilité.** L'humeur ne change pas une décision de survie. Elle change la **forme** de l'action (vitesse, dialogue, choix d'une tâche secondaire) et module légèrement l'utilité (±15 %). C'est une contrainte forte : elle évite qu'un compagnon de mauvaise humeur refuse de manger.

### 4.5 Mémoire

| Type | Contenu | Borne | Durée | Récupération |
|---|---|---|---|---|
| **Épisodique** | « J'ai posé 12 blocs avec X, il a plu, la tâche a échoué » | 64 à 256 épisodes | Jours de jeu | Par lieu, participant, étiquette, récence |
| **Sémantique** | « Le coffre de la cuisine contient du blé » | 128 à 512 faits | Jusqu'à invalidation | Par clé, avec confiance |
| **Procédurale** | Habitudes et séquences apprises | 32 routines | Longue | Par contexte |
| **Relationnelle** | Voir §4.6 | 32 entités | Longue | Par personne |

**Saillance.** Un épisode est retenu selon trois facteurs : nouveauté, intensité émotionnelle, implication du joueur ou d'un proche. La formule exacte est un paramètre ; l'important est qu'elle soit **bornée** et **explicable** (« cet épisode est retenu parce qu'il est rare et qu'il vous implique »).

**Oubli.** L'oubli n'est pas une panne : c'est un mécanisme de budget. Un épisode de faible saillance estcompressé en résumé (« plusieurs journées de travail à la ferme ») avant d'être supprimé. La compaction est vérifiée par P-09.

**Ce que la mémoire ne fait pas.** Elle ne fournit pas de connaissance omnisciente : un fait oublié n'est pas connu. Elle n'est pas un journal technique : les traces de diagnostic vivent dans `M-14`, pas dans le profil.

### 4.6 Relations

Chaque relation connue porte quatre composantes, chacune dans `[-1, 1]` ou `[0, 1]` :

| Composante | Sens | Monte quand | Descend quand |
|---|---|---|---|
| **Confiance** | Peut-on compter sur lui ? | Promesse tenue, aide reçue | Trahison, abandon |
| **Affection** | L'apprécie-t-on ? | Temps partagé, cadeau, réussite commune | Conflit, échec attribué |
| **Respect** | Le trouve-t-on compétent ? | Travail bien fait, expertise | Erreur répétée, incompétence |
| **Dette** | Que doit-on ? | Service reçu non rendu | Service rendu |

**Effets.** La confiance influence l'acceptation d'un contrat coopératif et la délégation. L'affection influence le choix des partenaires et le dialogue. Le respect influence l'élection d'un contremaître. La dette crée des occasions d'aide et de retour de service. Aucune composante ne rend un compagnon hostile au point de bloquer un projet : la pire relation produit un refus motivé, pas un sabotage.

### 4.7 Préférences, habitudes, objectifs personnels

| Élément | Origine | Effet | Persisté |
|---|---|---|---|
| **Préférence** | Déclarée (contenu) ou apprise (observation bornée) | Modifie l'utilité d'une tâche ou d'un lieu | Oui, avec poids |
| **Habitude** | Répétition d'une séquence au même moment | Réduit le coût de décision, crée une attente | Oui, sous forme de routine |
| **Objectif personnel** | Dérivé des besoins, traits et relations | Entre en concurrence dans l'arbitrage | Oui, à court terme |
| **Initiative** | Objectif personnel + inactivité + occasion perçue | Propose un projet ou une action | Non (événement) |

**Apprentissage des préférences.** [PROPOSITION] Version 1 : préférences déclaratives seulement. Version 2 : observation des tâches répétées avec un seuil de confiance, jamais une inférence opaque. Une préférence apprise doit pouvoir être affichée et effacée (D-05, F-24).

### 4.8 Le pipeline de décision individuel

```mermaid
flowchart LR
    P["Perception"] --> B["Croyances"]
    B --> A["Évaluation"]
    N["Besoins"] --> A
    T["Traits"] --> A
    R["Relations"] --> A
    M["Mémoire"] --> A
    A --> U["Utilités par intention"]
    U --> ARB["Arbitre unique"]
    ARB --> C["Intention retenue"]
    C --> X["Exécution BT/FSM"]
    X --> F["Retour d'expérience"]
    F --> M
    F --> R
    F --> N
```

**Fonction d'utilité.** [PROPOSITION] Forme conceptuelle, pas une formule définitive :

```
U(a) = w_n · besoin(a) + w_p · personnalité(a) + w_r · relation(a)
     + w_c · compétence(a) + w_e · engagement(a) + w_s · sécurité(a)
     - w_k · coût(a) - w_d · déplacement(a) + bruit(graine, séquence)
```

**Termes et garanties.**

- `engagement` récompense la poursuite d'une action commencée ; il est plafonné pour éviter l'entêtement.
- `sécurité` est un terme négatif fort, jamais neutralisé par la personnalité.
- `bruit` est déterministe (graine dérivée du compagnon, du tick et de la séquence) : il évite les choix identiques sans casser la reproductibilité.
- Un **bonus d'hystérésis** empêche de changer d'action pour un écart d'utilité négligeable.
- Le **détecteur d'oscillation** compte les changements d'intention sur une fenêtre ; au-delà d'un seuil, il impose une durée minimale d'engagement.

**Trace de décision.** Chaque arbitrage produit un enregistrement : intention retenue, trois meilleures alternatives, contribution de chaque terme, raison lisible. Cet enregistrement alimente le panneau « pourquoi ? » (F-22) et les tests. Sans lui, une décision est un résultat non reproductible.

### 4.9 Influence de chaque système

| Système | Ce qu'il change | Ce qu'il ne change pas | Vérification |
|---|---|---|---|
| Besoins | Priorités et urgence | La survie immédiate, qui reste réflexe | Test de besoin critique |
| Personnalité | Poids relatifs | Les actions disponibles | Deux profils opposés, même situation |
| Humeur | Forme et poids secondaires | Les décisions critiques | Test de borne |
| Mémoire | Croyances et préférences | La vérité du monde | Test de fait oublié |
| Relations | Coopération, délégation | L'obéissance à un ordre direct du propriétaire | Test de refus motivé |
| Compétences | Choix et qualité | L'accès aux métiers non appris | Test de compétence insuffisante |
| Objectifs personnels | Initiatives | Les contrats acceptés | P-04 |

---

## 5. Intelligence collective

### 5.1 Les cinq niveaux

```mermaid
flowchart TB
    H["Maisonnée - propriétaire, droits, ressources partagées"]
    G["Équipe - groupe de travail temporaire"]
    P["Projet - objectif, plan, contrats"]
    C["Contrat - une tâche confiée à un compagnon"]
    T["Tâche - étape exécutable"]
    A["Action - primitive du monde"]
    H --> G
    G --> P
    P --> C
    C --> T
    T --> A
```

**Différence avec une liste de tâches partagée.** Une liste de tâches dit « voici du travail ». Un projet dit « voici un objectif, un plan, des contraintes, des responsabilités, un état de reprise et une vérification d'achèvement ». C'est cette différence que le brief demande de construire, et c'est elle qui rend la coopération possible.

### 5.2 Le tableau noir du projet

Chaque projet possède un **tableau noir** : un espace de faits partagés, en lecture pour tous les participants, en écriture contrôlée.

| Type de fait | Exemple | Producteur | Consommateur |
|---|---|---|---|
| Objectif | « Récolter 64 blé avant la nuit » | Créateur | Tous |
| Contrainte | « Ne pas labourer au nord de la rivière » | Joueur | Planificateur |
| État du plan | « 12/40 tâches faites » | M-06 | Interface, arbitre |
| Réservation | « Coffre A réservé jusqu'au tick T » | M-06 | Tous |
| Observation | « Le bloc (x,y,z) n'est pas accessible » | Compagnon | Planificateur |
| Blocage | « Attend un seau » | Compagnon | Contremaître, joueur |
| Proposition | « Je peux aider après ma tâche » | Compagnon | Contremaître |

**Règle.** Le tableau noir n'est pas un canal d'ordres. Un fait se consulte, il ne commande pas. Les ordres passent par les contrats, et l'exécution par l'arbitre. Sans cette séparation, le tableau devient un second planificateur (risque C.12).

### 5.3 Identification d'un objectif commun

| Source | Déclencheur | Validation | Exemple |
|---|---|---|---|
| Joueur | Demande explicite | Immédiate | « Construisez une grange » |
| Modèle récurrent | Heure, saison, état | Automatique, avec compte rendu | « Récolte du matin » |
| Besoin agrégé | Plusieurs compagnons manquent de nourriture | Contremaître, ou joueur si coût élevé | « Cuisiner pour la maisonnée » |
| occasion perçue | Ressource abondante, chantier inachevé | Proposition au joueur | « Il reste du bois, on finit la clôture ? » |
| Initiative individuelle | Objectif personnel + inactivité | Proposition, jamais exécution directe d'un projet coûteux | « Je voudrais apprendre la couture » |

**Seuils.** Une proposition n'est pas une décision. Un projet coûteux (destructif, long, inter-maisonnées) exige une validation. Un micro-projet (ranger un coffre, réparer une clôture) peut être lancé par un compagnon, avec notification.

### 5.4 Décomposition

**Méthode.** [PROPOSITION] HTN (Hierarchical Task Network) : des méthodes déclaratives décomposent une tâche en sous-tâches, avec préconditions, ordre, ressources et post-conditions.

| Famille de méthode | Exemple | Profondeur | Coût |
|---|---|---|---|
| Construction | « Bâtir un mur » → fondation, rangées, finition | 3–5 | Élevé |
| Récolte | « Récolter un champ » → parcourir, couper, ramasser | 2–4 | Moyen |
| Artisanat | « Fabriquer 8 pains » → réunir, cuire, ranger | 2–3 | Moyen |
| Logistique | « Ravitailler le chantier » → prélever, porter, déposer | 2–3 | Faible |
| Entretien | « Réparer la clôture » → inspecter, remplacer | 2 | Faible |
| Élevage | « Nourrir les animaux » → compter, nourrir | 2 | Faible |
| Cuisine | « Préparer le repas » → recette, ingrédients, cuisson | 3 | Moyen |
| Mine | « Extraire 32 pierres » → choisir filon, creuser, étayer | 2–4 | Élevé |
| Combat | « Défendre la maison » → évaluer, engager, replier | 2 | Réactif |
| Social | « Organiser une veillée » → inviter, préparer, tenir | 2 | Faible |

**Pourquoi HTN et pas GOAP comme mécanisme principal.** [PROPOSITION] HTN est **lisible** (une méthode se relit), **bornable** (la profondeur est finie) et **explicable** (on peut montrer la décomposition). GOAP est plus flexible mais produit des plans difficiles à expliquer et coûteux à rechercher. GOAP reste utile en **secours local** : un compagnon coincé peut chercher une séquence courte pour sortir d'une situation imprévue.

### 5.5 Attribution

**Score d'attribution.** [PROPOSITION]

```
score(c, contrat) = compétence(c, contrat)
                  × disponibilité(c)
                  × proximité(c, contrat)
                  × affinité(c, projet)
                  − coût_estimé(c, contrat)
                  − risque(c, contrat)
```

**Règles.**

- Un contrat a **un seul titulaire**. Les contrats coopératifs ont plusieurs rôles, chacun avec un titulaire.
- Le contremaître n'est pas un chef permanent : il est **élu** pour un projet, sur compétence, disponibilité et respect, et révocable.
- Un compagnon peut **refuser** un contrat : le refus est motivé (peur, incompétence, relation, besoin) et enregistré. Un refus n'est pas une faute.
- L'attribution est **incrémentale** : on n'attribue que les contrats dont les dépendances sont prêtes.
- Un contrat sans candidat reste en attente et déclenche une alerte lisible, pas une boucle silencieuse.

### 5.6 Coopération

| Forme | Exemple | Mécanisme | Difficulté |
|---|---|---|---|
| **Parallèle** | Deux compagnons récoltent deux rangées | Contrats indépendants, réservations distinctes | Faible |
| **Séquentielle** | L'un coupe, l'autre ramasse | Dépendance de contrat, post-condition | Moyenne |
| **Simultanée** | Porter une table à deux | Action jointe, points de synchronisation | Élevée |
| **Assistance** | L'un tient l'échelle, l'autre pose | Rôle d'appui, durée bornée | Moyenne |
| **Relais** | L'un porte jusqu'au coffre, l'autre range | Passation de réservation et d'objet | Moyenne |

**Actions jointes.** Une action jointe a un initiateur, des participants, un point de rendez-vous, un délai d'attente et une procédure d'abandon. Si un participant disparaît, l'action est annulée proprement, les objets sont rendus, les réservations libérées. C'est le cas que P-03 doit tester.

### 5.7 Entraide et réaction aux imprévus

| Imprévu | Réaction | Qui décide | Délai |
|---|---|---|---|
| Bloc manquant | Replanification locale | Compagnon, méthode de secours | Immédiat |
| Outil cassé | Demande de remplacement, ou changement de méthode | Compagnon + contremaître | Court |
| Participant absent | Réattribution, ou mise en attente | Contremaître | Moyen |
| Danger | Réflexe, puis réévaluation du projet | Compagnon, arbitre | Immédiat |
| Ressource réservée par un autre | Attente bornée, puis replanification | Compagnon | Moyen |
| Projet devenu impossible | Suspension avec rapport | Contremaître + joueur | Moyen |

**Entraide spontanée.** Un compagnon peut aider un collègue en difficulté si son utilité d'aide dépasse son utilité de continuer, dans une limite de temps et sans abandonner un contrat critique. L'aide est un **contrat temporaire**, pas une exception au système.

### 5.8 Réattribution et reprise

**Paquet de passation.** Quand un contrat change de titulaire, quatre choses sont transmises :

1. l'état de la tâche (ce qui est fait, ce qui reste) ;
2. les réservations détenues, avec leur bail ;
3. les objets prêtés ou portés pour le contrat ;
4. les connaissances utiles (emplacement, obstacle connu, méthode qui a échoué).

**Idempotence.** Chaque passation porte un identifiant ; une passation rejouée après plantage ne produit pas de double transfert.

**Reprise après sauvegarde.** Le plan est relu, confronté au monde, puis réparé. Une tâche dont l'effet est déjà présent est marquée faite ; une tâche dont l'effet est absent est remise en file ; une tâche dont l'état est inconnu est marquée « à vérifier » et traitée en priorité. Aucune tâche n'est supposée faite sans preuve.

### 5.9 Organisation spontanée

Un groupe de compagnons inactifs peut former un **micro-projet** : ranger une zone, réparer une clôture, préparer un repas, organiser une veillée. Règles :

- un seul micro-projet par groupe à la fois ;
- budget de temps borné ;
- notification au joueur, jamais de silence ;
- interdiction des actions destructives ;
- délai de récupération après un micro-projet pour éviter l'agitation permanente.

### 5.10 Concurrence et autorité

| Risque | Mécanisme | Vérification |
|---|---|---|
| Deux compagnons prennent le même bloc | Réservation par bloc ou par zone, bail court | P-11 |
| Deux projets se disputent un coffre | Réservation par conteneur, priorité, expiration | P-11 |
| Un plan est modifié par deux threads | Un seul écrivain, calculs purs sur instantané | Revue |
| Un client propose une action interdite | Validation serveur, permissions | CA-MP-02 |
| Un contremaître abuse de son rôle | Rôle révocable, journal des décisions | Revue |

---

## 6. Ordonnanceur central

### 6.1 Le problème

Un mod à N compagnons doit répartir un temps fixe entre des travaux de natures différentes : réactifs (danger), périodiques (besoins), coûteux (planification), différés (sauvegarde, statistiques). Une boucle « pour chaque compagnon, chaque tick » ne passe pas l'échelle et ne permet ni budget ni report.

**Ce que l'ordonnanceur doit garantir.** Un budget global respecté, un ordre déterministe, aucune famine, un travail repris sans perte, une mesure par étape, et aucune connaissance du monde.

### 6.2 Modèle de travail

Un **travail** est une unité bornée, reprise au tick suivant si elle n'est pas finie.

| Champ | Rôle |
|---|---|
| `id` | Identifiant stable, pour la reprise et le diagnostic |
| `class` | Réflexe, périodique, planification, entretien |
| `priority` | Ordre dans la classe, avec vieillissement |
| `quantum` | Durée maximale d'exécution continue |
| `deadline` | Tick au-delà duquel le travail est en retard |
| `owner` | Compagnon, projet ou système |
| `state` | Prêt, en cours, reporté, terminé, échoué, empoisonné |
| `continuation` | État minimal pour reprendre |

### 6.3 Files et budget

| File | Contenu | Part du budget | Peut être reportée | Préempte |
|---|---|---|---|---|
| **Réflexe** | Dégâts, chute, noyade, lave, danger | 10 % | Non | Oui |
| **Périodique** | Besoins, perception, arbitrage | 45 % | Oui | Non |
| **Planification** | Décomposition, réparation, attribution | 30 % | Oui | Non |
| **Entretien** | Sauvegarde, agrégats, notifications | 15 % | Oui | Non |

**Parts.** [HYPOTHÈSE] Ces pourcentages sont un point de départ ; ils doivent être ajustés après P-02 et P-05. La seule règle non négociable est que la file réflexe ne peut jamais être affamée.

### 6.4 Algorithme

```
budget = budget_du_tick
tant que budget > 0 et qu'une file n'est pas vide :
    choisir la file la plus prioritaire non vide
    prendre le travail de tête (ordre stable : priorité, puis id)
    exécuter pendant min(quantum, budget)
    budget -= temps consommé
    si terminé : clôturer
    sinon : replacer avec le budget restant du travail
```

**Détails qui comptent.**

- **Ordre stable.** On ne parcourt jamais une `HashMap` dans le tick. Les files sont indexées par des tableaux ou des listes triées par clé stable.
- **Vieillissement.** Un travail reporté gagne en priorité à chaque report, dans sa classe, pour éviter la famine.
- **Comptabilité.** Le temps est mesuré par `System.nanoTime()` à la frontière de chaque quantum, pas à chaque instruction.
- **Budget par propriétaire.** Un compagnon ne peut pas consommer plus de 5 % du budget total sur une fenêtre, pour éviter qu'un cas pathologique affame les autres.
- **Travail empoisonné.** Un travail qui échoue trois fois de suite est isolé, journalisé, et son propriétaire reçoit un état dégradé.
- **Aucune allocation par tick.** Les files et les enregistrements de mesure sont réutilisés. Un `ArrayList` temporaire par tick et par compagnon est un défaut, pas un détail.

### 6.5 Fréquence de décision et niveaux de détail

| Niveau | Condition | Décision | Perception | Chemin | Coût retenu |
|---|---|---|---|---|---|
| **Actif proche** | À portée du joueur, avec intention | Toutes les 10 ticks | Chaque tick, cache 1 s | Complet | 98 µs |
| **Actif hors champ** | Intention en cours, hors écran | Toutes les 20 ticks | Toutes les 10 ticks | Approximatif | ~40 µs |
| **Abstrait** | Contrat compatible, sans entité | Toutes les 100 ticks | Événementielle | Aucun | 8 µs |
| **Dormant** | Sans entité, sans contrat | Aucune | Aucune | Aucun | ~0 |

**Pourquoi ces fréquences.** Une décision par seconde suffit pour la plupart des activités ; les réflexes couvrent l'urgence. Le joueur ne perçoit pas une latence de 0,5 s sur une tâche de construction, mais il perçoit une absence de réaction à un coup. C'est ce découplage qui rend le budget tenable.

### 6.6 HTN, Utility, Behavior Tree, State Machine, GOAP

| Approche | Force | Faiblesse | Coût de décision | Explicabilité | Usage proposé |
|---|---|---|---|---|---|
| **HTN** | Décomposition lisible, bornée | Rigide hors des méthodes prévues | Moyen, étalable | Très bonne | **Projets** (M-06) |
| **Utility AI** | Choix nuancé, personnalité intégrable | Réglage délicat, risque d'oscillation | Faible | Moyenne, avec trace | **Arbitrage individuel** (M-05) |
| **Behavior Tree** | Exécution claire, reprise facile | Ne décide pas quoi faire | Faible | Bonne | **Exécution** (M-08) |
| **State Machine** | Simple, prévisible | Explose en nombre d'états | Très faible | Très bonne | **États locaux** (animation, combat) |
| **GOAP** | Flexible, plans improvisés | Recherche coûteuse, plans illisibles | Élevé | Faible | **Secours local borné** |
| **LLM** | Langage, narration | Non déterministe, coûteux, non vérifiable | Très élevé | Variable | **Périphérie seulement** |

**La triade retenue.** [PROPOSITION] HTN décompose l'objectif en contrat ; Utility choisit ce que le compagnon fait maintenant ; Behavior Tree exécute et signale l'échec. Chacun a une responsabilité unique, et le point de contact est un contrat, pas un plan partagé.

**Pourquoi un seul arbitre.** Si le projet et l'individu planifient tous les deux, ils produisent deux intentions concurrentes. Un compagnon reçoit alors un ordre de projet et une envie personnelle, et l'un des deux doit gagner sans règle. L'arbitre unique est la règle : le projet **propose**, l'individu **décide**.

### 6.7 Ce que l'ordonnanceur ne fait pas

- Il ne connaît pas les besoins, les traits, les projets.
- Il ne décide pas quelle action est utile : il exécute ce qu'on lui donne.
- Il ne lit pas le monde : les travaux qui ont besoin du monde passent par `M-07` sur le thread principal.
- Il ne crée pas de thread pour contourner un budget : les threads ne servent qu'aux calculs purs sur instantané (D-10).

### 6.8 Défaillance et dégradation

| Symptôme | Cause probable | Réponse |
|---|---|---|
| Budget toujours épuisé | Trop de travaux ou quantum trop grand | Réduire la fréquence, découper |
| File de planification qui gonfle | Projets trop nombreux ou méthodes trop fines | Suspendre les projets non critiques (niveau 4) |
| Réflexes en retard | Budget réflexe mangé par une boucle | Préemption stricte, alerte |
| Travail empoisonné | Bug de continuation | Isole, journalise, désactive le travail |
| p99 très supérieur à p50 | Pic de perception ou de chemin | Cache, étalement, dégradation |

**Instrumentation minimale.** Par tick : temps par file, nombre de travaux, retards, budget restant. Par compagnon : nombre de décisions, temps d'arbitrage, temps d'exécution. Par projet : temps de planification, tâches prêtes, tâches bloquées. Tout doit être lisible dans les journaux avec un marqueur `[PERF]`, sans profileur externe.
## 7. Navigation et déplacement

### 7.1 Pourquoi c'est un système à part

Le pathfinding est le poste qui peut faire exploser un tick, et c'est aussi celui qui produit le plus d'échecs visibles : un compagnon qui tourne en rond, qui tombe, qui reste coincé, qui traverse une rivière pour rien. Il mérite son propre budget et sa propre stratégie, plutôt que d'être une ligne dans l'exécution.

### 7.2 Requêtes de chemin

| Élément | Règle |
|---|---|
| **File de requêtes** | Une file par priorité : survie, contrat actif, déplacement social |
| **Débit** | [PROPOSITION] Au plus une requête coûteuse par tick, et au plus deux requêtes courtes |
| **Quantum** | 200 µs par requête, découpage si le chemin est long |
| **Cache** | Chemin mémorisé par (origine, destination, version du monde), durée courte |
| **Chemins partagés** | Un groupe qui va au même endroit partage un chemin, avec des décalages |
| **Échec** | Après deux échecs, l'objectif est marqué inaccessible et remonté au contremaître |

### 7.3 Niveaux de qualité

| Niveau | Usage | Coût | Précision |
|---|---|---|---|
| **Complet** | Joueur à portée, action précise | Élevé | Exacte |
| **Approximatif** | Hors champ, déplacement long | Moyen | Tolérance de quelques blocs |
| **Abstrait** | Compagnon sans entité, contrat compatible | Nul | Progression par étapes, sans chemin |

**Règle de cohérence.** Un compagnon qui revient dans le champ après une progression abstraite doit être rematérialisé à une position **cohérente** avec son avancement, jamais téléporté au hasard. Si aucune position cohérente n'existe, il reprend au dernier point sûr et le contrat est réévalué.

### 7.4 Détection de blocage

| Symptôme | Détection | Réponse |
|---|---|---|
| Aucun progrès | Position presque identique sur 40 ticks | Recalcul, puis contournement |
| Chemin impossible | Deux échecs consécutifs | Objectif marqué inaccessible |
| Chute répétée | Dégâts de chute répétés au même endroit | Éviter la zone, signaler |
| Porte fermée | Bloc devant, interaction possible | Ouvrir, sinon contourner |
| Joueur qui bloque | Entité immobile devant | Demander le passage, puis attendre |

**Échelle de récupération.** Recalculer → contourner → changer d'objectif → demander de l'aide → abandonner avec rapport. Le téléport n'est **jamais** une récupération automatique : c'est une commande explicite, journalisée, réservée aux cas de blocage définitif.

---

## 8. Professions et compétences

### 8.1 Métier déclaratif

Un métier est une **donnée**, pas une classe. [PROPOSITION] Schéma conceptuel :

```
métier:
  id, nom, description, icône
  compétences_requises: {id, niveau}
  outils: [tag]
  stations: [tag de bloc]
  tâches: [référence de méthode HTN]
  horaires: plage préférée
  priorité: entier
  conditions: prédicats déclaratifs
```

**Validation.** Un métier invalide est refusé au chargement avec un message précis (champ, ligne, raison), jamais accepté « au mieux ». C'est une exigence de qualité de contenu, pas un détail.

**Ce qui reste dans le code.** Les **primitives** d'action (poser, casser, utiliser, cuire, traire, attaquer) et les **méthodes** de décomposition. Un métier nouveau qui n'utilise que ces primitives ne demande aucune modification du cœur (P-10).

### 8.2 Compétences

| Élément | Règle |
|---|---|
| Niveau | 0 à 20 |
| Progression | Expérience par pratique réelle, courbe décroissante |
| Effet | Vitesse d'exécution, qualité du résultat, taux d'échec évitable |
| Oubli | Désactivé par défaut (D-05) |
| Plafond | Atteignable, mais lent ; pas de mur arbitraire |

**Effets concrets.** Un paysagiste de niveau élevé pose plus vite, choisit de meilleurs matériaux et rate moins souvent une marche. Il ne débloque pas une action magique : les actions restent les mêmes, leur **qualité** change.

**Échec.** Un échec doit être **compréhensible** : outil inadapté, compétence insuffisante, ressource manquante, danger. Un échec aléatoire non expliqué est interdit : il rend le système illisible et injuste.

### 8.3 Affectation

- Un compagnon a un métier principal et peut avoir des métiers secondaires.
- Le changement de métier est une action de jeu, avec un coût de transition (temps, pas d'argent fictif).
- Un métier sans candidat compétent reste vide : le système ne force pas un compagnon incompétent à faire un travail dangereux.
- Les compétences sont visibles dans l'interface, avec leur origine (pratique, enseignement).

---

## 9. Inventaire, équipement et logistique

### 9.1 Trois inventaires distincts

| Inventaire | Propriétaire | Persisté | Rôle |
|---|---|---|---|
| **Équipement** | Profil | Oui, en templates | Outils, armes, tenue durable |
| **Sac personnel** | Profil | Oui, borné | Objets portés pour un contrat |
| **Conteneurs du monde** | Monde | Oui, par le jeu | Coffres, tonneaux, stations |

**Règle.** Un objet porté pour un contrat est **réservé** : il ne peut pas être utilisé pour un autre contrat sans libération explicite. La réservation d'objet suit les mêmes règles que la réservation de bloc (bail, expiration, journal).

### 9.2 Logistique

| Tâche | Précondition | Post-condition | Risque |
|---|---|---|---|
| Prélever | Conteneur accessible, objet présent, réservation obtenue | Objet dans le sac, conteneur décrémenté | Double prélèvement |
| Porter | Objet dans le sac, destination connue | Objet à destination | Perte au combat |
| Déposer | Conteneur accessible, place disponible | Objet rangé, réservation libérée | Dépassement de capacité |
| Ravitailler | Liste de besoins du projet | Conteneur du chantier approvisionné | Rupture de stock |
| Ranger | Zone définie, règles de tri | Objets triés | Tri incorrect |

**Capacité.** Un compagnon ne peut pas porter un nombre infini d'objets. La limite est explicite et visible. Un contrat qui demande plus que la capacité est découpé en plusieurs voyages, avec un coût annoncé.

### 9.3 Perte et récupération

- Un objet réservé mais perdu (mort, déchargement) est marqué « perdu » et le contrat est suspendu.
- Le journal permet de retrouver la dernière position connue.
- Aucun objet n'est créé pour compenser une perte silencieuse : c'est une décision de jeu, pas une rustine technique.

---

## 10. Interaction avec le monde

### 10.1 Primitives

| Primitive | Préconditions | Post-condition vérifiable | Irréversible |
|---|---|---|---|
| Poser un bloc | Emplacement libre, bloc en main, autorisation | Le bloc est présent | Oui |
| Casser un bloc | Bloc présent, outil adapté, autorisation | Le bloc est absent, l'objet est ramassé | Oui |
| Utiliser | Bloc interactif, portée | Effet observé (état du bloc) | Variable |
| Cuire | Station, ingrédients, combustible | Résultat présent | Oui |
| Traire | Animal, seau | Seau rempli | Non |
| Attaquer | Cible hostile, arme | Cible blessée ou morte | Oui |
| Manger | Nourriture, faim | Besoin réduit | Oui |
| Dormir | Lit, nuit | Repos appliqué | Non |

**Post-conditions.** Chaque action déclare ce qui doit être vrai après elle. C'est ce qui permet la vérification d'achèvement (F-18) et la reprise après plantage (E.13) : on ne croit pas une action faite parce qu'elle a été demandée, on la vérifie.

### 10.2 Autorisations et sécurité

| Contrôle | Règle |
|---|---|
| Protection de zone | Un bloc protégé n'est jamais cassé, même pour un projet validé, sans droit explicite |
| Propriété | Un conteneur d'une autre maisonnée n'est pas ouvert sans permission |
| Danger | Lave, chute, noyade : l'action est refusée si le risque dépasse le seuil de prudence |
| Grief | Toute action destructive est attribuée à un compagnon, un projet et un joueur |
| Annulation | Une action destructive validée par erreur peut être annulée dans une fenêtre courte, si le monde le permet |

### 10.3 Interactions sociales

Parler, offrir, aider, jouer, se reposer ensemble. Ces interactions ne sont pas décoratives : elles modifient les relations, l'humeur et la mémoire, et elles produisent les scènes que le joueur raconte. Elles restent **bornées** (pas de boucle de dialogue infinie, pas de spam) et **désactivables** pour un joueur qui veut la simulation sans le bavardage.

---

## 11. Réseau et synchronisation

### 11.1 Principe

Le client affiche et demande. Le serveur décide et répond. Aucun état métier ne traverse la frontière dans le sens client → serveur, sauf sous forme d'**intention** validée.

### 11.2 Catalogue de payloads

| Payload | Sens | Contenu | Taille bornée | Fréquence | Validation |
|---|---|---|---|---|---|
| `OrderIntent` | C→S | Compagnon, type d'ordre, cible, paramètres | < 512 o | À l'action | Permission, portée, existence |
| `ProjectIntent` | C→S | Objectif, zone, contraintes | < 2 Kio | À la création | Zone plafonnée, listes bornées |
| `ViewRequest` | C→S | Type de panneau, page, filtre | < 256 o | À l'ouverture | Type connu, page bornée |
| `CompanionDelta` | S→C | Activité, humeur, besoins grossiers | < 256 o | ≤ 4/s par compagnon | Delta seulement |
| `ProjectSummary` | S→C | Résumé, progression, blocages | < 1 Kio | ≤ 1/s par projet | Pas de plan complet |
| `ProjectPage` | S→C | Plan, tâches, contributions | < 24 Kio | À la demande | Pagination obligatoire |
| `Notification` | S→C | Événement notable | < 512 o | Agrégée | Anti-spam |
| `Handshake` | Les deux | Version de protocole, capacités | < 256 o | À la connexion | Refus si incompatible |

**Pourquoi 24 Kio et pas 32.** La limite NeoForge est d'environ 32 Kio par payload. Une marge est nécessaire pour l'enveloppe et pour les évolutions. Une page de projet qui approche la limite est un signe que la vue en dit trop.

### 11.3 Gestion de l'intérêt

- Un joueur ne reçoit que les compagnons **de sa maisonnée** et ceux qu'il peut voir.
- Un compagnon hors de portée ne diffuse qu'un résumé, pas un flux.
- Un panneau fermé arrête les mises à jour détaillées.
- Les notifications sont agrégées par fenêtre, jamais une par événement.

### 11.4 Sécurité

| Risque | Mesure |
|---|---|
| Payload malformé | Validation stricte, refus, journalisation |
| Liste énorme | Plafond d'entrées, refus au-delà |
| Client modifié | Aucune confiance ; le serveur revérifie tout |
| Spam de requêtes | Limitation de débit par joueur |
| Fuite d'information | Pas de mémoire détaillée ni de plan complet à un non-propriétaire |

---

## 12. Interface

### 12.1 Modèle

L'interface est un **rendu de vues serveur**. Le client ne calcule rien : il reçoit un modèle de vue, l'affiche, et renvoie des intentions. Cela supprime la duplication de logique et rend le multijoueur cohérent.

| Surface | Contenu | Source | Mise à jour |
|---|---|---|---|
| Panneau compagnon | Profil, besoins, humeur, compétence, activité | `CompanionDelta` | 4/s |
| Panneau « pourquoi ? » | Dernière décision, alternatives, contributions | `DecisionTrace` | À la demande |
| Tableau de projets | Projets, progression, blocages | `ProjectSummary` | 1/s |
| Détail de projet | Plan, contrats, contributions, historique | `ProjectPage` | À la demande |
| Ordres | Liste contextuelle, cibles | Vue serveur | À l'action |
| Journal | Événements notables | `Notification` | Agrégé |
| Relations | Graphe ou liste | Vue serveur | À l'ouverture |

### 12.2 Parcours

1. **Choisir un compagnon** : liste, recherche, tri par activité.
2. **Comprendre** : besoins, humeur, activité, dernière décision.
3. **Agir** : ordre simple, affectation, proposition de projet.
4. **Suivre** : progression, blocages, contributions.
5. **Intervenir** : pause, réattribution, annulation.

**Règle.** Toute action de l'interface a un équivalent en commande. L'interface est un confort, pas une condition d'accès aux fonctions.

### 12.3 Lisibilité

- Trois niveaux de détail : résumé, détail, trace technique.
- Aucun nombre brut sans unité ni explication.
- Les états dégradés sont visibles et expliqués.
- Accessibilité : navigation clavier, contraste, taille de texte, pas de dépendance à la couleur seule.

---

## 13. Persistance et migrations

### 13.1 Registres

| Registre | Portée | Contenu | Écriture |
|---|---|---|---|
| `miyabi_profiles` | Monde | Profils, maisonnées, index | Groupée, différée |
| `miyabi_projects` | Monde | Projets, plans, contrats, réservations | Groupée + journal |
| `miyabi_zones` | Monde | Zones nommées, droits, affectations | À la modification |
| `miyabi_journal` | Monde | Intentions non confirmées | Append-only, tronqué |

### 13.2 Journal

| Champ | Rôle |
|---|---|
| `opId` | Identifiant idempotent |
| `tick` | Ordre logique |
| `actor` | Compagnon, projet, joueur |
| `type` | Poser, casser, prélever, déposer, transférer |
| `target` | Position, conteneur, entité |
| `payload` | Paramètres bornés |
| `state` | Intention, effet, confirmation |
| `checksum` | Intégrité |

**Séquence.** Intention écrite avant l'effet, effet écrit après, confirmation après vérification. Au chargement, toute intention sans confirmation est confrontée au monde.

### 13.3 Sauvegarde

| Étape | Action |
|---|---|
| 1 | Marquer les profils sales |
| 2 | Regrouper les mutations par profil |
| 3 | Sérialiser dans un tampon |
| 4 | Écrire un fichier temporaire |
| 5 | Vérifier la taille et la somme |
| 6 | Remplacer l'ancien fichier |
| 7 | Tronquer le journal confirmé |

**Pourquoi un fichier temporaire.** Une coupure pendant l'écriture ne doit jamais laisser un fichier à moitié écrit. Le remplacement atomique est la seule protection simple et portable.

### 13.4 Quarantaine et réparation

- Un enregistrement invalide est déplacé dans une section `quarantine`, avec la raison et la date.
- Le monde continue de charger.
- Une commande opérateur permet de tenter une réparation, avec un rapport avant/après.
- Aucune réparation automatique destructive : on ne « devine » jamais un profil.

### 13.5 Migrations

| Règle | Raison |
|---|---|
| Version en tête, obligatoire | Un enregistrement sans version est refusé |
| Chaîne complète | Aucune étape sautée |
| Champs inconnus conservés | Compatibilité descendante |
| Tests avec fichiers historiques | ENF-22 |
| Migration idempotente | Une reprise ne double rien |

---

## 14. Touhou Little Maid : conserver, adapter, remplacer, développer

### 14.1 Principe

Le brief est explicite : Touhou Little Maid est une **fondation technique initiale**, pas une architecture définitive. On doit pouvoir remplacer ou réécrire ses systèmes. La question n'est donc pas « que garde-t-on ? » mais « **qu'est-ce qui est moins coûteux à garder qu'à refaire, et à quelle condition ?** ».

**Avertissement.** Les jugements ci-dessous reposent sur l'inspection de l'arborescence, des fichiers de build et de la documentation du dépôt. [VÉRIFIÉ] La répartition par paquet et l'absence de tests ; [HYPOTHÈSE] la qualité interne et le couplage réel de chaque paquet. P-00 et une revue ciblée en R0 doivent confirmer avant toute suppression.

### 14.2 Décision par sous-système

| Sous-système | Décision | Justification | Risque | Plan de sortie |
|---|---|---|---|---|
| Rendu, modèles Bedrock, Molang, pipeline d'assets | **Conserver** | Actif technique le plus coûteux à reconstruire ; écosystème de packs existant | Dépendance à un moteur vendorisé (R-12) | Interface de rendu propre, adaptateur remplaçable |
| Enregistrement, items, blocs, blockentities, datagen | **Conserver** | Infrastructure neutre, sans dette de vision | Enregistrements à renommer | Namespace Miyabi, conservation des identifiants hérités si compatibilité |
| Réseau (patrons, enregistrement de payloads) | **Adapter** | Bons patrons, mais volume et granularité différents | Messages hérités inutiles | Nouveaux payloads, anciens conservés le temps de la transition |
| API publique, événements | **Adapter** | Rupture = perte d'addons (D-02) | API neuve contrainte par l'ancienne | Couche de compatibilité, dépréciation annoncée |
| Compatibilité (Jade, JEI, Curios, carte) | **Conserver et étendre** | Attendu par les joueurs, peu coûteux | Rupture à chaque mise à jour | Adaptateurs isolés |
| Agent LLM (`ai/`) | **Isoler, optionnel** | Utile au dialogue, dangereux comme planificateur (D-07) | Coût, dépendance réseau | Désactivé par défaut, port de dialogue |
| Profil et données d'entité | **Remplacer** | Le profil attaché à l'entité ne survit pas à l'absence d'entité | Migration de données existantes | `M-02`, migration depuis les données héritées si nécessaire |
| Tâches terminales, gestionnaires de tâches | **Remplacer progressivement** | Ordres uniques, pas de collectif, pas de plan | Régression de comportements existants | Contrats + arbiter, une tâche à la fois |
| Emploi du temps (`MaidSchedule`) | **Absorber** | Concept proche des routines | Double source d'emploi du temps | Routines de `M-05`, conversion des données |
| Brain vanilla, navigation, activités | **Conserver comme exécution** | Réutiliser le pathfinding évite de réécrire le moteur | Couplage avec l'IA de Minecraft | `M-08` expose une interface d'exécution |
| Comportements pondérés (inspiration FennecLib) | **Reprendre le concept seulement** | Idée utile, implémentation alpha non fiable | Copie de code sous licence | Implémentation propre dans `M-05` |
| Mixins | **Auditer, minimiser** | Chaque mixin est une dette de version | Casse à chaque montée NeoForge | Liste, justification, retrait si possible |
| `maid-manager-codegen` | **Conserver** | Outil de génération, sans dette de vision | Dépendance de build | Isolé dans le build |

### 14.3 Frontière d'import

```mermaid
flowchart LR
    subgraph Neuf["Modules Miyabi - aucun import TLM"]
        C["M-01 Core"]
        P["M-02 Profile"]
        S["M-04 Sim"]
        MI["M-05 Mind"]
        PR["M-06 Projects"]
    end
    subgraph Pont["Pont autorisé"]
        W["M-07 World"]
        A["M-08 Actor"]
        CP["M-12 Compat"]
        R["Rendu hérité"]
    end
    subgraph Herite["Touhou Little Maid"]
        BRAIN["Brain, activités, navigation"]
        GEO["GeckoLib vendorisé, Molang"]
        REG["Registres, items, blocs"]
        NET["Payloads hérités"]
        AI["Agent LLM"]
    end
    W --> BRAIN
    A --> BRAIN
    A --> GEO
    CP --> REG
    CP --> NET
    CP --> AI
```

**Règle vérifiable.** Une règle de build interdit les imports `com.github.tartaricacid.touhoulittlemaid` dans `core`, `profile`, `sim`, `mind`, `projects`. Si un besoin réel apparaît, c'est un port manquant, pas une exception.

### 14.4 Ce qu'il ne faut pas supprimer avant vérification

Le brief l'interdit explicitement. Trois raisons techniques :

1. Un paquet apparemment métier peut contenir des **utilitaires** utilisés par le rendu ou le réseau.
2. Un événement d'API peut être écouté par des addons, même s'il semble inutilisé en interne.
3. Un mixin peut corriger un comportement du moteur dont dépend le rendu.

**Procédure.** Avant toute suppression : inventaire des références entrantes, recherche des usages par les addons connus, compilation, test de non-régression en jeu, décision écrite (`DEC-xx`). Une suppression sans cette procédure est un défaut de méthode, pas une optimisation.

### 14.5 Ce qu'il faut développer indépendamment

Ces systèmes ne sont ni à conserver, ni à adapter, ni à remplacer : ils n'existent pas dans la base et doivent être conçus indépendamment, dans les modules Miyabi.

| Système | Présent dans la base | Ce qu'il faut construire |
|---|---|---|
| Profil indépendant de l'entité | Non (données attachées à l'entité) | `M-02`, `M-03` |
| Ordonnanceur central | Non (tick par entité) | `M-04` |
| Arbitre unique | Non (tâches concurrentes) | `M-05` |
| Projets collectifs, contrats | Non | `M-06` |
| Réservations | Non | `M-06` |
| Mémoire épisodique | Non | `M-05` |
| Relations persistantes | Non | `M-05` |
| Niveaux de détail | Non | `M-04`, `M-08` |
| Reprise après sauvegarde | Non | `M-03`, `M-06` |
| Diagnostic de décision | Partiel (IA de debug) | `M-14` |

[VÉRIFIÉ] Cette absence est cohérente avec l'anatomie mesurée : 1 523 fichiers, dont la moitié d'infrastructure, et aucun module de coordination collective.
## 15. Testabilité

### 15.1 Le problème

La base héritée n'a **aucun test** [VÉRIFIÉ]. Toute architecture testable doit donc apporter son propre harnais : ce n'est pas un héritage, c'est un livrable. Et un test de compagnon en jeu est lent, non déterministe et difficile à observer. La seule façon de tester sérieusement est de séparer le domaine du monde.

### 15.2 Pyramide

| Niveau | Ce qui est testé | Outil | Durée | Fréquence |
|---|---|---|---|---|
| **Unitaire** | Valeurs, besoins, utilité, codecs, migrations | JUnit, sans Minecraft | Millisecondes | Chaque commit |
| **Propriété** | Invariants (besoins bornés, mémoire bornée, plan cohérent) | Générateurs aléatoires + graine | Secondes | Chaque commit |
| **Simulation** | Scénarios de compagnons dans un monde synthétique | Harnais `SimulatedWorld` | Secondes à minutes | Chaque nuit |
| **Intégration** | Adaptateurs, persistance, réseau, permissions | Serveur de test | Minutes | Chaque nuit |
| **Jeu** | Comportement perçu, lisibilité, performance réelle | Client et serveur instrumentés | Heures | Par jalon |

### 15.3 Harnais de simulation

**Ce qu'il fournit.** Une horloge virtuelle, un aléa à graine, un monde en mémoire (blocs, conteneurs, entités simplifiées), des ports factices, une exécution instantanée, un journal d'événements.

**Ce qu'il ne fournit pas.** Le rendu, le pathfinding réel, les autres mods, les performances. Un scénario qui passe en simulation ne prouve pas qu'il passe en jeu : il prouve que la **logique** est correcte. La performance et le rendu se mesurent en jeu.

**Langage de scénario.** [PROPOSITION] Les scénarios sont décrits en données, pas en code, pour être relus par un non-développeur :

```
scénario: chantier à trois
monde: plat, 3 compagnons, 1 coffre de 64 planches
quand: le joueur crée un projet "mur de 20 blocs"
alors: 20 blocs posés, 0 réservation orpheline, 0 double prélèvement
et: le journal contient un compte rendu
```

### 15.4 Reproductibilité

| Élément | Règle |
|---|---|
| Graine | Une graine par scénario, consignée |
| Aléa | Un flux par usage (décision, perception, contenu) |
| Horloge | Virtuelle en test, réelle en jeu |
| Ordre | Stable, jamais dépendant d'un `HashMap` |
| Trace | Toute décision produit un enregistrement comparable |
| Rejeu | Un scénario échoué doit pouvoir être rejoué à l'identique |

### 15.5 Tests de performance

| Test | Ce qu'il mesure | Protocole |
|---|---|---|
| Micro-benchmark | Coût d'une décision, d'un codec, d'un chemin | 10 000 itérations, médiane, écart |
| Banc de charge | Coût par tick à N compagnons | Scénarios S0–S6, 10 min, 3 exécutions |
| Pics | p99 et max sous événement adverse | A1–A6 |
| Sauvegarde | Durée et taille | 50 profils, 6 projets |
| Réseau | Octets par seconde et par joueur | 1 et 4 joueurs |

**Règle.** Aucun chiffre de performance n'est accepté sans protocole, graine, matériel et version. Un « c'est plus rapide » sans mesure est une opinion.

### 15.6 Intégration continue

| Étape | Bloquante | Contenu |
|---|---|---|
| Compilation | Oui | Tous les modules, Java 25 |
| Tests unitaires | Oui | Domaine, codecs, migrations |
| Tests de propriété | Oui | Invariants |
| Règle d'import | Oui | Aucun Minecraft dans le domaine, aucun client côté serveur |
| Simulation | Non au début, oui à partir de R8 | Scénarios de projet |
| Performance | Non, sauf régression > 20 % | Banc de charge nightly |
| Analyse statique | Oui | Avertissements critiques, imports interdits |

---

## 16. Multijoueur, propriété et permissions

### 16.1 Modèle d'autorité

| Principe | Conséquence |
|---|---|
| Le serveur décide | Aucune règle de jeu côté client |
| La propriété est persistante | Elle ne dépend ni de la présence ni de l'entité |
| Une maisonnée a un propriétaire unique | Pas de copropriété implicite |
| Les droits se délèguent | Ils ne se transfèrent pas par défaut |
| Toute action est attribuée | Compagnon, projet, joueur, tick |

### 16.2 Maisonnée

| Champ | Rôle |
|---|---|
| `HouseholdId` | Identifiant stable |
| `ownerId` | UUID du propriétaire |
| `members` | Joueurs avec droits délégués |
| `companions` | Liste des `CompanionId` |
| `sharedStorage` | Conteneurs et zones partagés |
| `settings` | Règles locales (accueil, aide spontanée) |

**Règle de création.** Une maisonnée est créée à la première invocation d'un compagnon, ou à la connexion d'un joueur qui en possède déjà une. Elle survit à la déconnexion.

### 16.3 Permissions

| Permission | Propriétaire | Confiance | Membre | Visiteur | Opérateur |
|---|---|---|---|---|---|
| `view` | Oui | Oui | Oui | Résumé | Oui |
| `order` | Oui | Oui | Oui | Non | Oui |
| `create_project` | Oui | Oui | Sur validation | Non | Oui |
| `approve_destructive` | Oui | Non | Non | Non | Oui |
| `reassign` | Oui | Oui | Non | Non | Oui |
| `view_memory` | Oui | Non | Non | Non | Sur justification |
| `transfer` | Oui | Non | Non | Non | Oui |

**Vérification.** Chaque payload porte l'intention et la cible ; le serveur résout le rôle et refuse sans explication détaillée (pour ne pas fuiter d'information), mais journalise le refus.

### 16.4 Interactions entre maisonnées

| Mécanisme | Règle | Révocation |
|---|---|---|
| Invitation à un projet | Le propriétaire du projet invite | À tout moment |
| Prêt d'un compagnon | Durée explicite, retour automatique | Anticipée par le propriétaire |
| Aide spontanée | Uniquement entre maisonnées amies, jamais destructive | Désactivable |
| Ressources partagées | Réservation par monde, pas par maisonnée | À l'expiration du bail |

**Conflit.** En cas de désaccord, le propriétaire du projet tranche ; l'opérateur arbitre en dernier recours. Aucune action destructive inter-maisonnées n'est automatique.

### 16.5 Serveur dédié

| Contrainte | Vérification |
|---|---|
| Aucune classe cliente chargée | Analyse des imports, test de démarrage |
| Aucun accès réseau sortant requis | Test hors ligne |
| Configuration par monde | Fichier serveur, valeurs par défaut |
| Commandes opérateur | Inspection, réparation, libération, quarantaine |
| Journal par joueur | Support |
| Budget indépendant du nombre de joueurs | Mesure S6 |

### 16.6 Déconnexion et reconnexion

1. Le propriétaire se déconnecte : ses compagnons passent en dormance après un délai de grâce.
2. Les contrats en cours sont conservés ; les réservations gardent leur bail.
3. À la reconnexion, les profils sont rechargés, les entités rematérialisées dans la limite du budget.
4. Un rapport de reprise est proposé si un incident a eu lieu.

**Ce qui n'est jamais fait.** Détruire un profil parce que son propriétaire est absent. Rendre un compagnon à un autre joueur sans décision explicite. Réinitialiser un projet parce que le serveur a redémarré.

---

## 17. Performance d'architecture

### 17.1 Où se joue le coût

| Poste | Part du budget (S3) | Levier principal | Risque |
|---|---|---|---|
| Perception | 200 µs | Cache, étalement, portée | Balayage complet |
| Exécution et navigation | 550 µs | Chemins partagés, LOD | Pathfinding en masse |
| Planification | 400 µs | Méthodes grossières, cache de modèle | Explosion combinatoire |
| Arbitrage | 200 µs | Fréquence, calcul sans allocation | Oscillation |
| Réseau | 240 µs | Delta, intérêt, pagination | Envoi total |
| Fixe | 160 µs | Code sans allocation | Boucles cachées |

### 17.2 Règles de conception

1. **Aucune allocation dans le tick chaud.** Pas de `new` par compagnon et par tick, pas de stream, pas de `HashMap` temporaire.
2. **Aucun balayage global.** On interroge un index, pas toutes les entités.
3. **Aucun travail non borné.** Toute boucle a une borne explicite.
4. **Aucune sérialisation par tick.** La sauvegarde est groupée.
5. **Aucun paquet par changement.** Les vues sont agrégées.
6. **Aucun calcul partagé implicite.** Un cache a une clé et une invalidation.

### 17.3 Niveaux de détail

| Niveau | Déclencheur | Ce qui change | Réversible |
|---|---|---|---|
| 0 | Budget respecté | Rien | — |
| 1 | > 80 % du budget 5 s | Décision moins fréquente | Oui |
| 2 | > 100 % 10 s | Planification étalée, perception groupée | Oui |
| 3 | > 130 % 20 s | Compagnons hors champ en abstrait | Oui |
| 4 | > 160 % 30 s | Projets non critiques en pause | Oui |
| 5 | > 200 % 60 s | Réflexes et projets critiques seulement | Oui |

**Hystérésis.** On ne remonte pas d'un niveau avant 30 s de respect du budget inférieur. Sans cela, le système oscille entre deux niveaux et produit des comportements instables.

### 17.4 Mesure

Toute mesure produit une entrée dans `VALIDATION.md` avec : scénario, graine, matériel, version, résultat, écart. Un chiffre sans ces champs n'est pas une mesure, c'est une anecdote.

---

## 18. Décisions d'architecture proposées

Ces décisions sont **proposées**, pas acceptées. Elles sont reprises dans `DECISIONS.md` avec leur statut. Les décisions ouvertes du cahier (`D-xx`) restent distinctes : une `DEC` est un choix technique documenté, une `D` est un arbitrage de projet.

| Id | Décision | Alternatives écartées | Conséquences | Statut |
|---|---|---|---|---|
| **DEC-01** | Fork gelé au commit `73673c6`, extraction progressive | Fork suivi, réimplémentation | Frontière nette, maintenance à notre charge | Proposé |
| **DEC-02** | Profil en `SavedData`, entité = projection | Attache d'entité, stockage par fichier | Survie à l'entité, coût de sauvegarde à mesurer | Proposé |
| **DEC-03** | Un seul arbitre, Utility AI pour l'individu | Deux planificateurs, GOAP | Comportements cohérents, réglage à faire | Proposé |
| **DEC-04** | HTN pour les projets, BT/FSM pour l'exécution | GOAP partout, scripts | Plans lisibles, rigidité assumée | Proposé |
| **DEC-05** | Ordonnanceur coopératif mono-thread | Boucle par entité, multi-thread général | Budget maîtrisé, un point de contention | Proposé |
| **DEC-06** | Modules Gradle multiples, domaine Java pur | Mono-projet, paquets | Frontières vérifiées, build plus lourd | Proposé |
| **DEC-07** | Budgets paramétriques + 6 niveaux de dégradation | Plafond fixe, pas de dégradation | Pas de plafond dur, comportement visible | Proposé |
| **DEC-08** | Intentions montantes, vues paginées | Synchronisation totale | Bande passante bornée, client plus simple | Proposé |
| **DEC-09** | Maisonnée par joueur, permissions explicites | Solo de fait, partage communautaire | Multijoueur possible, modèle d'autorité clair | Proposé |
| **DEC-10** | LLM en périphérie, désactivé par défaut | LLM planificateur, aucun LLM | Déterminisme préservé, fonction optionnelle | Proposé |
| **DEC-11** | Réservations avec bail et expiration | Verrou permanent, aucune réservation | Pas de fuite, contention à gérer | Proposé |
| **DEC-12** | Journal d'intentions pour les actions irréversibles | Sauvegarde seule | Reprise sûre, coût d'écriture | Proposé |
| **DEC-13** | API versionnée, compatibilité partielle | Rupture, compatibilité totale | Addons préservés en partie, dette d'adaptation | Proposé |
| **DEC-14** | Aucune simulation hors ligne | Simulation abstraite, complète | Coût serveur nul, surprise évitée | Proposé |
| **DEC-15** | Compatibilité Bedrock partielle d'abord | Complète, format propre | Démarrage plus rapide, écosystème à conquérir | Proposé |
| **DEC-16** | Mémoire bornée avec compaction par saillance | Mémoire illimitée, pas de mémoire | Budget tenable, oubli assumé | Proposé |

**Règle de modification.** Une décision acceptée ne se modifie pas silencieusement : toute évolution produit une nouvelle entrée dans `DECISIONS.md`, avec la raison et la conséquence sur les documents.

---

## 19. Points à étudier

| Id | Question | Pourquoi elle bloque quelque chose | Comment l'étudier | Priorité |
|---|---|---|---|---|
| **T-01** | Le profil à 50 compagnons tient-il en taille et en durée de sauvegarde ? | Conditionne D-04 et ENF-09 | P-01, mesure | Haute |
| **T-02** | Le coût réel d'une décision d'arbitrage | Conditionne le budget et la fréquence | P-02, micro-benchmark | Haute |
| **T-03** | Le coût réel d'une décomposition de 200 tâches | Conditionne la faisabilité des gros projets | P-06 | Haute |
| **T-04** | La mémoire épisodique reste-t-elle utile à 64 épisodes ? | Conditionne la qualité perçue | P-09 | Moyenne |
| **T-05** | Les chemins partagés sont-ils applicables au pathfinding de Minecraft ? | Conditionne le poste le plus coûteux | Prototype local | Moyenne |
| **T-06** | Le rendu hérité accepte-t-il des assets propres sans les assets Touhou ? | Conditionne D-14 et l'identité | P-13 | Haute |
| **T-07** | Les addons existants survivent-ils à une API partiellement compatible ? | Conditionne D-02 | Revue d'addons, test | Moyenne |
| **T-08** | Un monde de 200 profils reste-t-il chargeable en moins de N secondes ? | Conditionne le multijoueur communautaire | S5 | Moyenne |
| **T-09** | La réattribution peut-elle être idempotente sans verrou global ? | Conditionne la robustesse | P-03 | Haute |
| **T-10** | Le déterminisme tient-il avec plusieurs joueurs et plusieurs dimensions ? | Conditionne les tests et le support | Rejeu multi-joueurs | Moyenne |
| **T-11** | Les mixins hérités sont-ils indispensables ? | Conditionne la maintenance | Audit R0 | Basse |
| **T-12** | Le coût d'un serveur dédié sans client est-il acceptable en mémoire ? | Conditionne le mode serveur | Mesure R12 | Moyenne |

---

## Annexe A — Catalogue des ports

| Port | Méthodes conceptuelles | Adaptateur de production | Adaptateur de test |
|---|---|---|---|
| `IClock` | tick, heure du jour, jour, saison | Horloge du niveau | Horloge virtuelle |
| `IRandom` | prochain entier, prochain flottant, flux nommé | Aléa dérivé de la graine | Graine fixe |
| `IWorldQuery` | bloc, conteneur, entité, lumière, biome, portée | Requêtes `Level` avec cache | Monde synthétique |
| `IPerception` | entités visibles, blocs remarquables, événements | Capteurs bornés | Perception scriptée |
| `IExecutor` | exécuter une action, suivre un chemin, interagir | Brain, navigation | Exécution instantanée |
| `IInventoryPort` | lire, prélever, déposer, réserver | Capabilities | Inventaire mémoire |
| `IEventSink` | publier un événement de domaine | Bus interne | Collecte d'assertions |
| `INotifier` | notifier un joueur, un groupe | Chat, HUD, journal | Journal de test |
| `IPersistence` | charger, sauvegarder, journaliser | Codecs, `SavedData` | Sérialisation mémoire |
| `IPermissions` | rôle, droit, propriétaire | Service de maisonnée | Table de test |

**Règle.** Un port ne expose jamais un type Minecraft. Si c'est impossible, le port est mal placé : il appartient à `M-07`.

---

## Annexe B — États et énumérations

| Énumération | Valeurs | Stabilité |
|---|---|---|
| `LifeState` | `DORMANT`, `MATERIALIZED`, `ACTIVE`, `DEAD`, `RETIRED`, `QUARANTINED` | Persistée, extension possible en fin de liste |
| `WorkClass` | `REFLEX`, `PERIODIC`, `PLANNING`, `MAINTENANCE` | Interne |
| `ContractState` | `OFFERED`, `ACCEPTED`, `RUNNING`, `BLOCKED`, `DONE`, `FAILED`, `ABANDONED` | Persistée |
| `ProjectState` | `DRAFT`, `VALIDATED`, `RUNNING`, `PAUSED`, `BLOCKED`, `DONE`, `CANCELLED` | Persistée |
| `ReservationState` | `HELD`, `RELEASED`, `EXPIRED`, `REVOKED` | Persistée |
| `DegradationLevel` | `0` à `5` | Interne, configurable |
| `NeedId` | `SATIETY`, `REST`, `SAFETY`, `SOCIAL`, `PURPOSE` | Persistée, extension possible |
| `TraitId` | `CURIOSITY`, `DILIGENCE`, `CAUTION`, `SOCIABILITY`, `ORDER` | Persistée |

**Règle d'extension.** Une valeur ajoutée en fin d'énumération ne casse pas les sauvegardes ; une valeur insérée au milieu le fait. Les migrations doivent convertir explicitement.

---

## Annexe C — Esquisse de schéma du profil

Dessin conceptuel, non compilable. Les types sont indicatifs.

```
CompanionProfile
  id: CompanionId
  schema: int
  revision: long
  identity: { name, appearanceId, origin, createdAt }
  household: { householdId, ownerId, delegates[] }
  life: { state, lastPos?, dimension?, lastSeenTick }
  needs: { satiety, rest, safety, social, purpose, updatedAtTick }
  traits: { curiosity, diligence, caution, sociability, order, archetype? }
  mood: { valence, arousal, cause? }
  skills: [ { id, level, xp } ]
  memory: { episodes[], facts[], routines[] }
  relations: [ { targetId, trust, affection, respect, debt } ]
  habits: [ { context, action, weight } ]
  job: { id, rank, station? }
  equipment: { slots[], bag[] }
  participation: [ { projectId, contractId, role, since } ]
  reservations: [ { target, kind, leaseUntil } ]
  stats: { tasksDone, distance, daysLived, failures }
  extensions: { namespace -> opaque }
```

**Bornes.** Épisodes 64–256, faits 128–512, routines 32, relations 32, compétences 16, extensions 8 espaces de noms. Ces bornes sont des **hypothèses**, à ajuster par P-01 et P-09.

---

## Annexe D — Carte des documents

| Question | Document | Section |
|---|---|---|
| Que doit faire le produit ? | Cahier des charges | A, B |
| Quelles sont les exigences non fonctionnelles ? | Cahier des charges | A.11, F |
| Comment est construit le logiciel ? | Ce document | 1–13 |
| Que garde-t-on de Touhou Little Maid ? | Ce document | 14 |
| Comment teste-t-on ? | Ce document | 15 |
| Dans quel ordre travaille-t-on ? | Roadmap | R0–R13 |
| Quelles décisions restent ouvertes ? | Cahier | Annexes B et E |
| Quelles décisions sont prises ? | `DECISIONS.md` | Toutes |
| Qu'est-ce qui a été vérifié ? | `VALIDATION.md` | Toutes |
| Où en est le projet ? | `HANDOFF.md` | — |
