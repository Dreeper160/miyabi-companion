# Architecture — Miyabi Companion Next Generation

**Version** : 1.7 — 12 décembre 2026
**Cible** : Minecraft 1.20.1, Forge 47.x, Touhou Little Maid 1.5.3, environnement de référence Monifactory.
**Nature** : addon de TLM. Le socle R1 est écrit et compile ; les fonctionnalités restent à faire.

Marqueurs : **[V-C]** vérifié dans le code, **[V-X]** vérifié par compilation/exécution, **[D]** déduit, **[H]** hypothèse, **[P]** proposition.

---

## 1. Principes directeurs

1. **TLM fournit le corps, Miyabi fournit l'esprit.** L'entité, la navigation, le cerveau, l'inventaire et le rendu restent à TLM. Miyabi ajoute le profil, la décision, la mémoire, les projets et la technologie. **[P]**
2. **Le profil est la source de vérité.** L'entité est une projection remplaçable. Une sauvegarde d'entité ne doit jamais écraser un profil. **[P]**
3. **Un seul arbitre.** Le projet propose, l'individu décide. Deux planificateurs concurrents produisent des ordres contradictoires. **[P]**
4. **Une seule tâche TLM.** Le mode Miyabi est une tâche unique ; l'arbitrage vit à l'intérieur. **[D]**
5. **Le serveur fait autorité.** Aucune décision côté client. Le client affiche et demande. **[P]**
6. **Tout est borné.** Temps, files, profondeur de plan, réservations, requêtes technologiques. **[P]**
7. **Tout est explicable.** Chaque décision laisse une trace : entrées, scores, choix, raison du refus. **[P]**
8. **Aucune dépendance dure à un mod technologique.** Le cœur ignore GT, AE2 et Ender IO. **[P]**
9. **Ne pas contourner la progression du pack.** Miyabi utilise les machines et les règles du joueur. **[P]**
10. **Le doute se prototyppe.** Aucune hypothèse technique ne devient une exigence sans prototype. **[P]**

---

## 2. Vue d'ensemble

```
                         ┌──────────────────────────────┐
                         │        TLM (fondation)       │
                         │ entité · cerveau · nav · GUI │
                         └──────────────┬───────────────┘
                                        │ M-00 pont TLM
┌───────────────────────────────────────┴───────────────────────────────────────┐
│                                  MIYABI                                        │
│                                                                                │
│  Intelligence individuelle          Intelligence collective                   │
│  ┌──────────────┐  ┌────────────┐   ┌──────────────┐  ┌────────────────────┐  │
│  │ M-02 Profil  │  │ M-05 Mind  │   │ M-06 Projets │  │ M-08 Exécution     │  │
│  │ besoins      │→ │ arbitrage  │ → │ HTN contrats │→ │ BT / actions       │  │
│  │ traits       │  │ mémoire    │   │ réservations │  │ post-conditions    │  │
│  └──────┬───────┘  └─────┬──────┘   └──────┬───────┘  └─────────┬──────────┘  │
│         │                │                 │                    │             │
│         └────────────────┴────────┬────────┴────────────────────┘             │
│                                   │                                            │
│                        ┌──────────┴──────────┐                                │
│                        │ M-04 Sim / Scheduler│                                │
│                        │ horloge · aléa      │                                │
│                        │ budget · files      │                                │
│                        └──────────┬──────────┘                                │
│                                   │                                            │
│  ┌────────────┐  ┌────────────┐   │   ┌──────────────┐  ┌──────────────────┐  │
│  │ M-03 Persist│ │ M-07 Monde │   │   │ M-09 Tech    │  │ M-11 Net / M-12  │  │
│  │ SavedData  │  │ perception │   │   │ endpoints    │  │ Client           │  │
│  │ journal    │  │ POI cache  │   │   │ adaptateurs  │  │ écrans / HUD     │  │
│  └────────────┘  └────────────┘   │   └──────────────┘  └──────────────────┘  │
│                                                                                │
│  M-01 Core · M-10 Contenu · M-13 Compat · M-14 API · M-15 Outils              │
└────────────────────────────────────────────────────────────────────────────────┘
```

**[P]**

---

## 3. Modules

| Id | Module | Responsabilité | Ne fait pas | Dépend de |
|---|---|---|---|---|
| M-00 | Pont TLM | Seul module qui importe TLM : entité, tâche, cerveau, événements, GUI | Logique métier | TLM |
| M-01 | Core | Identifiants, valeurs immuables, résultats, événements internes | Règles métier | — |
| M-02 | Profil | `CompanionProfile`, schéma, traits, compétences, préférences, migration | Décision, rendu | M-01 |
| M-03 | Persistance | `SavedData`, codecs, journal, quarantaine, sauvegarde | Décision | M-01, M-02 |
| M-04 | Sim | Horloge, aléa déterministe, scheduler, budget, files, LOD | Monde, besoins | M-01 |
| M-05 | Mind | Besoins, humeur, personnalité, mémoire, relations, arbitrage | Plan de projet | M-01, M-02, M-04 |
| M-06 | Projets | Objectifs, HTN, contrats, réservations, attribution, reprise | Exécution d'action | M-01, M-04 |
| M-07 | Monde | Perception, cache de POI, requêtes de navigation | Pathfinding maison | M-00, M-01 |
| M-08 | Exécution | Comportements BT, actions atomiques, post-conditions | Choix d'intention | M-00, M-06, M-07 |
| M-09 | Technologie | API d'interaction, endpoints, registre d'adaptateurs | Dépendance dure à un mod | M-01, M-03, M-07 |
| M-10 | Contenu | Métiers, compétences, méthodes HTN, mappings, validation datapack | Décision | M-01, M-14 |
| M-11 | Réseau | Canal Miyabi, payloads, vues, pagination, limitation de débit | Vérité métier | M-01, M-03 |
| M-12 | Client | Écrans, HUD, overlays, entrées | Calcul de jeu | M-11, M-14 |
| M-13 | Compat | Adaptateurs GT, AE2, Ender IO, FTB Chunks, Curios, Jade | Règle métier | M-09, M-14 |
| M-14 | API | Surface publique pour addons tiers, versionnement | Implémentation interne | M-01 |
| M-15 | Outils | Commandes, trace, instrumentation, banc d'essai | Fonction de jeu | lecture de tous |

**Règle de dépendance [P]** : les flèches vont vers le domaine. M-00 dépend de TLM ; aucun autre module n'importe TLM. M-09 ne connaît aucun mod technologique ; seuls les adaptateurs de M-13 en connaissent.

**Modules logiques, pas modules Gradle.** La première version est un **seul projet Gradle**. Les modules M-00 à M-15 sont des paquets Java, avec des règles d'import vérifiées. Un découpage Gradle ne devient nécessaire que si un adaptateur doit être isolé au niveau du chargeur de classes (R11/R12). Cette décision évite la complexité de ForgeGradle multi-projets tant que le besoin n'est pas prouvé.

---

## 4. Le pont TLM (M-00)

### 4.1 Ce que le pont expose

| Port | Source TLM | Usage Miyabi |
|---|---|---|
| `MaidRef` | `EntityMaid` + UUID | identité de l'hôte |
| `MaidTaskPort` | `IMaidTask`, `TaskManager` | une tâche Miyabi |
| `BrainPort` | `IExtraMaidBrain`, `BehaviorControl` | insertion de comportements |
| `InventoryPort` | `IItemHandler` de la maid | objets portés |
| `InteractionPort` | `InteractMaidEvent` | ouverture d'interface |
| `GuiPort` | `MaidContainerGuiEvent` | bouton Miyabi |
| `LifecyclePort` | `MaidTickEvent`, mort, dégâts, apprivoisement | événements |
| `DataPort` | `TaskDataKey`, `getData/setData` | miroir léger |
| `RenderPort` | couches, animations, infobulles | identité visuelle |

**[V-C]** pour l'existence des points ; **[P]** pour l'encapsulation.

### 4.2 Décision structurante : une seule tâche

Miyabi enregistre **une** tâche `miyabi:companion` via `ILittleMaid.addMaidTask`. Cette tâche :

- ne contient pas de logique de projet ;
- installe un comportement « cerveau Miyabi » qui appelle l'arbitre à intervalle borné ;
- laisse TLM gérer le déplacement, le combat de base, la nourriture et le sommeil ;
- peut être désactivée par le joueur comme n'importe quelle tâche TLM.

**Pourquoi pas une tâche par métier.** TLM n'a qu'une tâche active. Une tâche par métier forcerait des `refreshBrain` fréquents, un changement visible d'icône, et empêcherait la coopération. **[D]**

**Pourquoi pas une nouvelle activité.** `IExtraMaidBrain` n'expose que les activités existantes. Créer une activité demanderait un mixin TLM, interdit ici. **[V-C]**

### 4.3 Comportements insérés

| Activité | Comportement Miyabi | Priorité | Rôle |
|---|---|---|---|
| `CORE` | `MiyabiPresenceBehavior` | 10 | publier l'état, détecter la mort, nettoyer les réservations |
| `WORK` | `MiyabiIntentBehavior` | 20 | exécuter l'intention courante |
| `WORK` | `MiyabiTechBehavior` | 21 | exécuter une action technologique |
| `IDLE` | `MiyabiIdleBehavior` | 30 | proposer une initiative, se reposer |
| `PANIC` | aucun | — | TLM garde la main |
| `REST` | aucun | — | TLM garde la main |

**[P]**

**Règle [P]** : Miyabi ne remplace aucun comportement TLM. Il s'insère à des priorités libres et rend la main dès qu'il n'a rien à faire.

---

## 5. Profil et identité

### 5.1 Modèle

```
CompanionProfile
├─ profileId : UUID                 # stable, indépendant de l'entité
├─ schemaVersion : int
├─ ownerId : UUID
├─ hostId : UUID | null             # entité actuelle
├─ name, modelId, soundId
├─ traits : 6 axes [0..1]
├─ preferences / aversions : tags, activités, biomes
├─ needs : énergie, satiété, social, purpose, confort
├─ mood : dérivé
├─ skills : métier → {niveau, xp}
├─ relations : joueur, maids
├─ memory : références + résumés
├─ projects : identifiants
├─ permissions : agir sur machines, réseaux, zones
└─ flags : autonomie, mode pacifique, langue
```

**[P]**

### 5.2 Ce qui est stocké, ce qui est calculé

| Donnée | Stockage | Raison |
|---|---|---|
| Traits, préférences, compétences | profil | durable, lent |
| Besoins | profil, décroissance | doit survivre au redémarrage |
| Humeur | calculée | dérivée des besoins et événements |
| Relations | profil, résumé | durable, borné |
| Mémoire détaillée | journal séparé, indexée | volume |
| Intention courante | profil + journal | reprise |
| Position, santé, inventaire | entité TLM | TLM fait autorité |

**[P]**

### 5.3 Cycle de vie

1. Première rencontre : création du profil, `profileId` neuf, `hostId` = UUID de la maid.
2. Chargement : le pont lit `profileId` depuis le NBT de la maid, puis charge le profil.
3. Mort : le profil reste ; la maid peut être restaurée par TLM (pierre tombale ou sauvegarde).
4. Restauration : si une maid porte le même `profileId`, le profil est réattaché.
5. Conflit : deux maids avec le même `profileId` → la plus ancienne garde le profil, l'autre reçoit un profil neuf, l'événement est journalisé.
6. Suppression : le profil n'est jamais supprimé automatiquement ; une commande explicite le fait.

**[P]**

### 5.4 Identité visuelle et sonore

- Modèle : TLM fournit le système de modèles et les couches de rendu (`addAdditionMaidLayer`). **[V-C]**
- Miyabi ajoute une couche et des animations propres, sans modifier le modèle de base. **[P]**
- Les assets Miyabi sont originaux ou sous licence compatible. Aucun asset TLM n'est redistribué (CC BY-NC-SA). **[V-C]**
- Le son suit le même principe : sons Miyabi, pas de copie des sons TLM. **[P]**

---

## 6. Persistance

### 6.1 Stockage

| Donnée | Support | Clé | Fréquence |
|---|---|---|---|
| Profils | `MiyabiProfilesData` (`SavedData` overworld) | `profileId` | au changement, groupé |
| Journal de projets | `SavedData` séparé ou fichier | `projectId` | transaction |
| Mémoire | index dans le profil + journal | `profileId` | par événement |
| Miroir d'entité | `TaskDataKey` | `profileId`, intention | au changement |
| Trace | fichier de log structuré | horodatage | optionnel |

**[P]**

### 6.2 Règles

1. **Source unique.** Le `SavedData` est autoritaire. Le NBT de l'entité n'est qu'un cache. **[P]**
2. **Écriture différée.** Les modifications sont marquées, puis écrites en fin de tick ou par lot. **[P]**
3. **Journal.** Une opération de projet écrit d'abord l'intention, puis l'effet, puis le résultat. Une reprise rejoue les opérations non confirmées. **[P]**
4. **Quarantaine.** Un profil illisible est isolé, sauvegardé, et remplacé par un profil minimal. Le monde continue. **[P]**
5. **Version.** Chaque profil porte `schemaVersion` ; une migration explicite s'applique au chargement. **[P]**
6. **Pas de simulation hors ligne.** Aucun calcul quand la maid n'est pas chargée. **[P]**

### 6.3 Conflit avec les sauvegardes TLM

TLM sauvegarde les maids dans `maid_backups/` sur un thread dédié. **[V-C]** Miyabi ne touche pas à ces fichiers. Si une maid restaurée revient avec un ancien état, le profil reste la référence et corrige les champs durables. **Risque [H]** : une restauration partielle peut produire un `hostId` orphelin ; le pont doit revalider à chaque chargement.

---

## 7. Scheduler et budget

### 7.1 Modèle

```
à chaque tick serveur :
  now = nanoTime()
  deadline = now + budget_du_tick
  tant que file non vide et now < deadline :
      travail = file.pop()
      exécuter(travail)
      comptabiliser(travail, durée)
  si file non vide :
      reporter au tick suivant (jamais perdre)
```

**[P]**

### 7.2 Types de travail

| Type | Période | Coût attendu | Report |
|---|---|---|---|
| Décision individuelle | 10–40 ticks, décalée par hash | moyen | oui |
| Mise à jour des besoins | 100 ticks | faible | oui |
| Réservation / attribution | sur événement | moyen | oui |
| Planification HTN | sur événement, hors tick si pure | élevé | oui |
| Requête technologique | sur demande, cache | variable | oui |
| Synchronisation réseau | sur changement | faible | non |

**[P]**

### 7.3 Budget

Aucun chiffre n'est fixé ici. Le budget est **mesuré** :

```
budget_tick = part_max × durée_tick_cible
part_max    = configuration serveur, défaut à valider
durée_tick  = 50 ms (20 ticks/s)
```

Le scheduler enregistre : temps total, temps par type, profondeur de file, reports, décisions annulées. **[P]**

**Scénarios de mesure** (à exécuter, pas à supposer) :

| Scénario | Maids actives | Projets | Réseaux AE2 | Durée |
|---|---|---|---|---|
| S0 | 0 | 0 | 0 | 10 min |
| S1 | 4 | 1 | 0 | 10 min |
| S2 | 10 | 2 | 1 | 10 min |
| S3 | 20 | 4 | 2 | 10 min |
| S4 | 40 | 8 | 3 | 10 min |
| S5 | 20, un joueur en combat | 2 | 2 | 5 min |

**Règle [P]** : un chiffre de performance n'entre dans la documentation qu'avec le scénario, la machine, la version et le rapport brut.

### 7.4 Dégradation

Ordre de dégradation, du moins visible au plus visible :

1. Espacer les décisions non urgentes.
2. Différer les projets non critiques.
3. Réduire la portée de perception.
4. Suspendre les requêtes technologiques coûteuses.
5. Mettre les maids lointaines en LOD réduit.
6. Journaliser une alerte ; ne jamais perdre un travail accepté.

**[P]**

### 7.5 Threads

| Travail | Thread | Raison |
|---|---|---|
| Décision, arbitrage, réservation | serveur | état du monde |
| Lecture d'inventaire / machine | serveur | capability non thread-safe |
| Plan HTN pur sur snapshot | pool dédié, résultat appliqué au serveur | coût |
| Plan d'artisanat AE2 | API asynchrone AE2, résultat au serveur | API |
| Sauvegarde disque | thread d'écriture, snapshot immuable | I/O |

**[P]** + **[V-C]** pour l'API asynchrone AE2.

---

## 8. Intelligence individuelle

### 8.1 Besoins

| Besoin | Décroissance | Seuil d'alerte | Action |
|---|---|---|---|
| Énergie | sommeil, effort | bas | dormir, se reposer |
| Satété | temps, travail | bas | manger |
| Social | isolement | bas | parler, rejoindre |
| Purpose | inactivité | bas | proposer un projet |
| Confort | météo, danger | bas | rentrer, se chauffer |

Les valeurs exactes sont des paramètres de datapack, pas des constantes codées. **[P]**

### 8.2 Personnalité

Six axes : curiosité, diligence, sociabilité, prudence, ordre, générosité. Chaque axe biaise les scores d'utilité. Les traits ne changent pas la capacité : ils changent la préférence. **[P]**

### 8.3 Arbitrage

```
U(intention) = Σ poids_i × valeur_i(état)
             + biais_traits
             + affinité_projet
             − coût_estimé
             − risque
             − pénalité_de_changement
```

Règles :

- Une seule intention active par maid.
- Hystérésis : il faut un gain minimal pour changer d'intention.
- Fenêtre d'engagement : une intention urgente ne peut pas être interrompue avant N ticks.
- Cooldown par type d'action.
- Toute décision produit une trace : scores, gagnant, raison.

**[P]**

### 8.4 Mémoire et relations

| Type | Contenu | Durée |
|---|---|---|
| Épisodique | événement, lieu, acteur, émotion | quelques jours en jeu |
| Sémantique | fait résumé (« le four est à l'ouest ») | durable |
| Relationnelle | affinité, confiance, griefs | durable, borné |
| Procédurale | méthode apprise, spécialité | durable |

**Bornes [P]** : nombre d'entrées par profil, taille par entrée, purge par ancienneté et par utilité. Un fait oublié ne doit plus influencer une décision.

---

## 9. Intelligence collective

### 9.1 Projet

```
Projet
├─ id, nom, propriétaire, maisonnée
├─ objectif (état final vérifiable)
├─ contraintes (zone, budget, délai, mode)
├─ priorité, statut
├─ participants, rôles
├─ graphe de contrats
└─ journal
```

**[P]**

### 9.2 Décomposition HTN

- Méthodes déclaratives en datapack : préconditions, sous-tâches ordonnées, ressources, postconditions. **[P]**
- Profondeur bornée ; une méthode qui boucle est rejetée au chargement. **[P]**
- Une postcondition non vérifiable est refusée : pas de « projet terminé » déclaratif. **[P]**
- GOAP reste un secours local borné, jamais le plan principal. **[P]**

**Pourquoi HTN.** Une méthode se relit, se teste et s'explique. Le plan produit est une preuve. GOAP produit des plans difficiles à expliquer et coûteux à chercher. **[D]**

### 9.3 Contrats et réservations

Un contrat est l'unité atomique :

- un seul titulaire ;
- préconditions vérifiées avant attribution ;
- réservation d'objets, de blocs ou de machine ;
- bail avec expiration ;
- postcondition vérifiée après exécution ;
- échec → réattribution ou abandon, jamais de blocage silencieux.

**Types de réservation** : quantité d'objets, positions de blocs, créneau machine, verrou de réseau. **[P]**

### 9.4 Attribution

```
score(maid, contrat) = compétence × disponibilité × proximité
                     × affinité − coût − risque
```

Départage déterministe par UUID. Un contrat sans candidat produit une alerte lisible, pas une boucle. **[P]**

### 9.5 Coopération et reprise

- Un contremaître est élu par score déterministe, avec mandat borné. **[P]**
- Le tableau noir du projet est la seule source partagée. **[P]**
- Un participant qui meurt ou se déconnecte libère ses baux après expiration. **[P]**
- Au redémarrage : revalider les préconditions, rejouer les opérations non confirmées, ne jamais consommer deux fois. **[P]**

### 9.6 Autonomie

| Source d'initiative | Condition | Sortie |
|---|---|---|
| Besoin personnel | seuil franchi | action personnelle |
| Occasion perçue | ressource, chantier | proposition au joueur |
| Inititiative de groupe | inactivité + objectif | proposition, jamais exécution destructive |

Une proposition n'est pas une décision. Un projet destructif, long ou inter-maisonnées exige un accord. **[P]**

---

## 10. Exécution

- Chaque intention devient un arbre de comportements vanilla (`BehaviorControl`) ou une machine à états locale. **[P]**
- Une action atomique a : préconditions, effet, postcondition, coût, annulation. **[P]**
- Aucune mutation du monde hors de la couche d'action. **[P]**
- Les actions technologiques passent par M-09, jamais par un appel direct à GT ou AE2. **[P]**
- L'échec est normal : il produit un résultat typé (`succès`, `refus`, `conflit`, `indisponible`, `erreur`). **[P]**

---

## 11. Perception et monde

| Donnée | Source | Cache |
|---|---|---|
| Blocs proches | niveau, lecture bornée | par chunk, TTL |
| Entités | `Level.getEntities` | par tick de décision |
| POI (coffres, machines, lits) | scan borné + événements | index par maison |
| Navigation | TLM | aucune duplication |
| Claims | FTB Chunks si présent | TTL |

**Règles [P]** : rayon borné, nombre de résultats borné, pas de scan par tick, invalidation sur changement de bloc si disponible, sinon TTL.

---

## 12. Technologie

Voir `MIYABI_TECHNOLOGY_API.md`. Résumé :

- socle : capabilities Forge (`IItemHandler`, `IFluidHandler`, `IEnergyStorage`) ;
- adaptateur GT : état, activation, énergie EU, multiblocs ;
- adaptateur AE2 : nœud hôte, `MEStorage`, artisanat asynchrone ;
- adaptateur Ender IO : capabilities + `IIOConfig` ;
- XNet, Pipez, LaserIO : pas de pilotage, endpoints seulement ;
- autorisation Miyabi : propriétaire, claims, liste blanche, mode pack.

---

## 13. Réseau et client

### 13.1 Canal

- Canal `miyabi:main`, versionné, enregistré par Miyabi. **[P]**
- Messages C2S : demander une vue, changer une politique, annuler un projet. **[P]**
- Messages S2C : résumé de profil, besoins, page de projets, trace. **[P]**
- Aucune action exécutable envoyée par le client. **[P]**
- Limite de débit par joueur ; pagination ; taille de payload bornée. **[P]**

### 13.2 Interface

| Écran | Contenu | Accès |
|---|---|---|
| Fiche | nom, traits, humeur, besoins | bouton dans l'interface TLM |
| Projets | liste, statut, participants, alertes | onglet Miyabi |
| Mémoire | faits, relations, historique | onglet Miyabi |
| Technologie | endpoints, autorisations, journal | onglet Miyabi |
| Trace | dernière décision, scores | commande / mode debug |

**Contrainte [V-C]** : TLM n'accepte que des boutons dans son interface. Les onglets Miyabi vivent donc dans un écran Miyabi séparé, ouvert par ce bouton ou par un objet.

---

## 14. Compatibilité et API

### 14.1 Adaptateurs optionnels

- Dépendances `compileOnly` pour GT, AE2, Ender IO, FTB Chunks, Curios, Jade. **[P]**
- Classes d'adaptateur isolées ; chargement conditionnel par `ModList.get().isLoaded`. **[P]**
- Vérification de version au démarrage ; adaptateur désactivé si incompatible. **[P]**
- Aucune classe du cœur ne référence un type d'un mod technologique. **[P]**

### 14.2 API publique

- Événements : profil créé, besoin franchi, projet créé, contrat attribué, action technologique.
- Points d'extension : méthode HTN, métier, adaptateur technologique, type de mémoire.
- Versionnement explicite ; dépréciation annoncée. **[P]**

---

## 15. Testabilité

| Niveau | Outil | Ce qui est testé |
|---|---|---|
| Domaine pur | JUnit | arbitrage, HTN, réservations, migrations |
| Intégration TLM | GameTest Forge | tâche, cerveau, données |
| Technologie | tests d'adaptateur avec faux endpoints | capabilities, refus, timeouts |
| Charge | banc d'essai M-15 | scénarios S0–S5 |
| Jeu | manuel | E0/E1 en développement, E2 en validation finale |

**[P]**

**Environnements.** E0 = Minecraft 1.20.1 + Forge 47.4.28 + TLM 1.5.3. TLM ne déclare que Forge et Minecraft ; Curios reste optionnel. E1 = E0 + GTCEu 7.5.3 ou AE2 15.4.x + FTB Chunks 2001.3.8, avec FTB Library 2001.2.13, FTB Teams 2001.3.2 et Architectury 9.2.14. E2 = Monifactory complet + TLM + Miyabi. Aucun lancement de Monifactory avant R14 (DEC-32). Le montage exact est dans `MONTAGE_E0_E1.md`. Le protocole de test des claims est dans `PROTOCOLE_CLAIMS_E1.md`.

**Règle [P]** : le domaine ne dépend ni de Minecraft ni de TLM ; les ports sont injectés. Un test de décision doit tourner en millisecondes, sans monde.

---

## 16. Défaillances et récupération

| Défaillance | Détection | Réaction |
|---|---|---|
| Profil corrompu | lecture NBT | quarantaine, profil minimal |
| Maid supprimée | chargement | profil dormant |
| Deux hôtes pour un profil | chargement | priorité au plus ancien, journal |
| Réservation orpheline | expiration | libération, revalidation |
| Projet bloqué | aucun progrès | alerte, réattribution |
| Mod technologique absent | démarrage | adaptateur désactivé |
| Surcharge serveur | budget | dégradation ordonnée |
| Crash en cours d'action | journal | rejeu idempotent |

**[P]**

---

## 17. Ce que Miyabi ne fait pas

- Il ne remplace pas l'entité TLM.
- Il ne remplace pas le cerveau TLM.
- Il n'ajoute pas d'activité de cerveau.
- Il ne duplique pas la navigation.
- Il ne simule pas hors ligne.
- Il ne contourne pas les claims ni la progression.
- Il ne promet pas le pilotage de XNet, Pipez ou LaserIO.
- Il ne dépend pas d'un service LLM pour fonctionner.

**[D]**

---

## 18. Bootstrap sur TLMAdditionExample

**Décision.** DEC-31, acceptée le 12 décembre 2026. L'exemple officiel devient la base technique de départ.

### 18.1 Rôle de la base

TLMAdditionExample est un **modèle de démarrage**, pas une dépendance. On reprend son squelette de build et son point d'entrée. On ne reprend ni son nom, ni ses classes vides, ni sa version TLM.

### 18.2 Séquence d'initialisation vérifiée

```
Forge
 ├─ constructeurs @Mod : Miyabi, TLM
 ├─ RegisterEvent : registres Forge
 ├─ FMLCommonSetupEvent
 │   └─ TLM CommonRegistry.modApiInit (enqueueWork)
 │       ├─ scan des @LittleMaidExtension
 │       ├─ newInstance() → MiyabiExtension
 │       ├─ ExtraMaidBrainManager.init() → addExtraMaidBrain
 │       ├─ TaskManager.init()      → addMaidTask
 │       ├─ TaskDataRegister.init() → registerTaskData
 │       └─ BaubleManager.init(), etc.
 └─ démarrage du monde
```

Preuves : `CommonRegistry.java:38-68`, `AnnotatedInstanceUtil.java:21-40`. **[V-C]**

**Règles [P].**

1. Le constructeur de `MiyabiExtension` ne fait presque rien : il enregistre des écouteurs et délègue. Il ne touche ni au monde, ni à un joueur, ni à un serveur.
2. Tout le constructeur est entouré d'un `try/catch`. Une exception non attrapée interromprait l'initialisation de TLM. **[V-C]**
3. Les enregistrements passent par les hooks de `ILittleMaid`, jamais par un bloc statique.
4. Ne pas supposer que le `FMLCommonSetupEvent` de Miyabi passe avant ou après `modApiInit`. Les deux sont mis en file. Les hooks TLM sont le point de synchronisation.
5. Les `DeferredRegister` et la configuration sont créés dans le constructeur `@Mod`, qui s'exécute avant. **[V-C]**
6. L'extension est instanciée sur client et serveur. Aucun type client dans le code commun. **[D]**

### 18.3 Structure initiale proposée

```
miyabi/
├─ docs_ia/                       # documents actifs
├─ build.gradle
├─ settings.gradle
├─ gradle.properties
├─ gradle/wrapper/
├─ src/main/java/com/miyabi/companion/
│  ├─ Miyabi.java                 # @Mod, registres, config, réseau
│  ├─ MiyabiExtension.java        # @LittleMaidExtension, hooks TLM
│  ├─ bootstrap/                  # M-00, seul paquet qui importe TLM
│  ├─ core/                       # M-01
│  ├─ profile/                    # M-02
│  ├─ persist/                    # M-03
│  ├─ sim/                        # M-04, scheduler
│  ├─ mind/                       # M-05
│  ├─ projects/                   # M-06
│  ├─ world/                      # M-07
│  ├─ actor/                      # M-08
│  ├─ tech/
│  │  ├─ api/                     # M-09, capacités
│  │  ├─ forge/                   # adaptateur générique
│  │  ├─ gt/                      # adaptateur GTCEu
│  │  └─ ae2/                     # adaptateur AE2
│  ├─ content/                    # M-10
│  ├─ net/                        # M-11
│  ├─ client/                     # M-12, client uniquement
│  ├─ compat/                     # M-13 : ftbchunks, curios, jade
│  ├─ api/                        # M-14
│  └─ tools/                      # M-15
├─ src/main/resources/META-INF/mods.toml
├─ src/main/resources/assets/miyabi/
├─ src/main/resources/data/miyabi/
├─ src/test/java/
└─ src/generated/resources/
```

Le nom `com.miyabi.companion` est provisoire. Il sera fixé avec l'identité du projet. **[P]**

**Pourquoi un seul projet Gradle.** L'exemple est mono-module. ForgeGradle multi-projets complique le remapping, le jar et les runs. Les frontières utiles sont les paquets, et elles se vérifient par une tâche Gradle. **[D]**

**Pourquoi `bootstrap` séparé.** Un seul paquet importe `com.github.tartaricacid.touhoulittlemaid`. Le reste du code reste testable sans TLM. **[D]**

**Pourquoi `tech/gt` et `tech/ae2` séparés.** Ils importent des API de mods absents du classpath de base. Ils ne doivent être chargés que si le mod est présent. **[D]**

### 18.4 Build et dépendances

| Élément | Exemple | Miyabi | Raison |
|---|---|---|---|
| Gradle | 8.8 | 8.8 | même chaîne **[V-C]** |
| ForgeGradle | `[6.0.16,6.2)` | version fixée | reproductibilité **[P]** |
| Java | 17 | 17 | Forge 1.20.1 **[V-C]** |
| Parchment | `2023.08.20-1.20.1` | identique | mêmes noms **[V-C]** |
| Forge | 47.4.0 | 47.4.28 | version du pack Monifactory **[V-C]** |
| TLM | 1.3.5 (6613821) | 1.5.3 (8061847) | cible du projet **[V-X]** |
| TLM au runtime | non déclarée | dépendance obligatoire | éviter un chargement partiel **[P]** |
| Dépendances TLM | Forge, Minecraft | Forge, Minecraft | Curios non obligatoire **[V-C]** |
| Tests | aucun | JUnit 5 | domaine testable **[P]** |
| Adaptateurs | aucun | plus tard | ne pas alourdir R1 **[P]** |

**Extrait de `gradle.properties` proposé.**

```properties
mod_id=miyabi
mod_name=Miyabi Companion
mod_version=0.1.0-alpha
mod_group_id=com.miyabi
mod_license=MIT
minecraft_version=1.20.1
forge_version=47.4.28
mapping_channel=parchment
mapping_version=2023.08.20-1.20.1
```

La licence du code reste à confirmer. Elle ne peut pas être copiée de l'exemple sans décision. **[P]**

**Dépendance TLM.** `implementation fg.deobf('curse.maven:touhou-little-maid-355044:8061847')`. Cette coordonnée a compilé l'exemple avec le jar 1.5.3. **[V-X]**

**`mods.toml`.** Ajouter une dépendance obligatoire :

```toml
[[dependencies.miyabi]]
modId = "touhou_little_maid"
mandatory = true
versionRange = "[1.5,1.6)"
ordering = "AFTER"
side = "BOTH"
```

La plage exacte est à valider. Le numéro TLM contient un qualificatif (`1.5.3-forge+mc1.20.1`). Maven peut classer ce qualificatif **avant** `1.5.3`, donc `[1.5.3,1.6)` risque de refuser la version réelle. `[1.5,1.6)` est le repli proposé. **[H]**

### 18.5 Frontières de paquets

| Paquet | Peut importer | Ne peut pas importer | Garde |
|---|---|---|---|
| `bootstrap` | TLM, Forge, `core` | rien d'interdit | seul paquet TLM |
| `core` | Java, types de valeur MC | TLM, GT, AE2, client | test de paquet |
| `profile`, `persist`, `sim`, `mind`, `projects` | `core` | TLM, monde, client | test de paquet |
| `actor`, `world` | `core`, `bootstrap` | GT, AE2, client | test |
| `tech/api`, `tech/forge` | `core` | GT, AE2 | test |
| `tech/gt` | GTCEu, `tech/api` | AE2, client | chargement conditionnel |
| `tech/ae2` | AE2, `tech/api` | GT, client | chargement conditionnel |
| `client` | tout côté client | serveur | `@OnlyIn` |
| `api` | `core` | implémentations | test |

**Garde-fou concret.** Une tâche Gradle `checkMiyabiBoundaries` lit les sources et échoue si un paquet interdit apparaît. Elle ne remplace pas une revue, mais elle bloque une régression évidente. **[P]**

Quatre règles suffisent : TLM hors `bootstrap`, GTCEu hors `tech.gt`, AE2 hors `tech.ae2`, code client hors `client` (`bootstrap` toléré pour les signatures de `ILittleMaid`). La règle « pas de code serveur dans `client` » n'est pas outillée : une classe client qui importe du code serveur ne casse rien. **[V-X]**

### 18.6 Repris, adapté, indépendant

| Élément | Statut | Détail |
|---|---|---|
| `build.gradle` (plugins, runs, processResources) | repris | renommer, fixer les versions |
| `settings.gradle` (dépôts, toolchain) | repris | changer le nom |
| `mods.toml` + expansion | repris | ajouter TLM, changer l'identité |
| `@Mod` vide | adapté | ajouter registres, config, réseau |
| `@LittleMaidExtension` + `ILittleMaid` | repris | squelette conservé, contenu Miyabi |
| `CustomTask` | remplacé | tâche Miyabi réelle, avec comportements |
| `CustomExtraMaidBrain` | remplacé | mémoires et comportements Miyabi |
| `AppleInteractMaidEvent` | repris comme patron | interaction Miyabi |
| `CustomBauble` | non repris | pas de bijou au démarrage |
| `addMaidTips` | repris | bouton/infobulle Miyabi |
| Profil, persistance, scheduler | indépendant | aucun équivalent dans l'exemple |
| Projets, mémoire, technologie | indépendant | aucun équivalent |
| Réseau, interface | indépendant | aucun équivalent |
| Tests, CI | indépendant | aucun équivalent |

### 18.7 Limites et incompatibilités

1. **Version TLM périmée.** L'exemple épingle 1.3.5. Il faut 1.5.3. La compilation 1.5.3 réussit, mais le pin doit changer. **[V-X]**
2. **Dépendance TLM absente.** L'exemple ne déclare pas TLM. Sans dépendance, l'ordre de chargement n'est pas garanti et l'erreur est tardive. **[V-C]**
3. **Échec silencieux.** Une extension qui ne se charge pas ne bloque pas TLM ; elle laisse seulement une ligne de log. Il faut un contrôle de démarrage Miyabi. **[V-C]**
4. **Exception non attrapée.** Une `RuntimeException` dans le constructeur de l'extension n'est pas gérée par TLM. **[V-C]**
5. **Constructeur public obligatoire.** `newInstance()` impose une classe publique et un constructeur public sans argument. **[V-C]**
6. **Scan limité aux mods.** Une classe dans un jar non-mod n'est pas trouvée. Le projet reste un seul jar. **[D]**
7. **Client et serveur.** L'extension est chargée des deux côtés. Les méthodes client doivent être `@OnlyIn` et ne pas contaminer le code commun. **[D]**
8. **Une seule tâche.** Le modèle TLM reste une tâche active. L'exemple ne montre pas ce cas. **[V-C]**
9. **Pas d'API versionnée.** Le pin 1.5.3 et un test de compilation sont la seule protection. **[V-C]**
10. **CurseMaven.** La dépendance dépend d'un service externe. Prévoir un cache ou un miroir pour la CI. **[H]**
11. **JDK.** Gradle 8.8 et Forge 1.20.1 exigent Java 17. Foojay peut le télécharger, mais un CI hors ligne doit le fournir. **[V-C]**
12. **Licence.** L'exemple est MIT. Une copie substantielle doit conserver l'attribution. Les assets TLM restent exclus. **[V-C]**

### 18.8 Ce qu'il faut vérifier avant d'implémenter

| Question | Prototype | Critère |
|---|---|---|
| L'extension Miyabi est-elle instanciée dans E0 ? | P-00 | log de démarrage |
| Le serveur dédié supporte-t-il les méthodes client ? | P-00 | démarrage sans erreur |
| La plage de version TLM est-elle acceptée par Forge ? | P-01 | démarrage avec 1.5.3 |
| Une tâche Miyabi cohabite-t-elle avec les tâches TLM ? | P-02 | retour de tâche sans crash |
| Le garde-fou de paquets détecte-t-il une violation ? | R1 | échec provoqué |
| La compilation est-elle reproductible sans cache ? | R1 | CI propre |

### 18.9 État de R1 au 12 décembre 2026

| Élément | État | Preuve |
|---|---|---|
| Projet Gradle à la racine | créé | `BUILD SUCCESSFUL in 1m 11s` **[V-X]** |
| Renommage de l'exemple | fait | paquet `com.miyabi.companion`, mod id `miyabi` **[V-C]** |
| TLM 1.5.3 | épinglé | fichier 8061847, SHA-1 `9097a2a5…` dans le cache **[V-X]** |
| Dépendance TLM obligatoire | déclarée | `mods.toml` `[1.5,1.6)`, `AFTER` **[V-C]** |
| `checkMiyabiBoundaries` | actif | 4 règles, 2 fichiers, 0 violation ; échec provoqué code 1 **[V-X]** |
| Arborescence M-00 à M-15 | créée | 19 paquets, un `package-info.java` par paquet **[V-X]** |
| JUnit 5 | en place | `PackageLayoutTest`, 2 tests, 0,099 s, 0 échec **[V-X]** |
| CI | verte | `.github/workflows/build.yml`, run 49027849859 en 2 min, dépôt `Dreeper160/miyabi-companion` **[V-X]** |
| Chargement en jeu | testé | serveur E0 et client Prism : `Miyabi extension loaded`, reconnexion OK **[V-X]** |

**Précision sur `ILittleMaid`.** Les 22 méthodes de l'interface ont un corps par défaut. Une extension peut n'en surcharger aucune. Miyabi les surcharge toutes pour rendre la surface visible.

**Exception de frontière.** `bootstrap` importe `net.minecraft.client` à cause des signatures client de l'interface. C'est la seule exception, et elle est encodée dans le garde-fou.

---

## 19. Questions ouvertes

| Question | Prototype | Impact |
|---|---|---|
| Capability sur `EntityMaid` sans conflit | P-01 | identité |
| Une tâche Miyabi cohabite avec TLM | P-02 | intégration |
| Budget tenable à 40 maids | P-03 | performance |
| Accès GT réel en 7.5.3 | P-04 | technologie |
| Nœud AE2 via bloc proxy | P-05 | technologie |
| Reprise après crash | P-07 | fiabilité |
| Claims FTB Chunks | P-10 | sécurité |
| Interface TLM suffisante | P-09 | UX |

---

**Statut** : architecture proposée, non implémentée, non testée. Les points marqués **[P]** ou **[H]** doivent passer par les prototypes de la roadmap.
