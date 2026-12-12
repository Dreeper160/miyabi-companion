# Miyabi Technology Interaction API

**Version** : 1.4 — 12 décembre 2026
**Objet** : définir comment les Miyabi interagissent avec les infrastructures technologiques de Monifactory, sans dépendre d'un mod dans le cœur.
**Statut** : proposition d'architecture. Aucun adaptateur n'est implémenté ni testé.

Marqueurs : **[V-C]** vérifié dans le code, **[V-X]** vérifié par compilation/exécution, **[D]** déduit, **[H]** hypothèse, **[P]** proposition.

---

## 1. Décision centrale

**Oui à une couche d'abstraction, non à un adaptateur par machine.**

- Le cœur de Miyabi ne connaît que des **capacités génériques** : stockage d'objets, stockage de fluides, énergie, état de machine, réseau.
- Chaque mod technologique fournit un **adaptateur** qui traduit ces capacités vers son API réelle.
- Un adaptateur générique couvre tout ce qui expose les capabilities Forge : coffres, machines GT, Ender IO, Thermal, stockage sophistiqué, tiroirs.
- Les adaptateurs spécifiques ne servent qu'aux informations qu'une capability ne donne pas : progression de recette GT, état de multibloc, réseau AE2, mode d'I/O Ender IO.

**Pourquoi [D]** : un adaptateur par machine ne passe pas à l'échelle. Monifactory contient plus de 200 mods et des milliers de machines. Une abstraction par capacité couvre l'essentiel avec un seul code.

**Ce que l'abstraction ne peut pas faire [V-C]** :

- forcer une recette GT ;
- piloter un canal XNet ;
- piloter la logique d'un réseau Pipez ou LaserIO ;
- pousser un objet dans une ME Interface avec `IItemHandler` (elle ne l'expose pas) ;
- joindre un réseau AE2 depuis une entité (il faut un bloc hôte).

---

## 2. Vocabulaire

| Terme | Définition |
|---|---|
| **Endpoint** | un bloc, une face et un adaptateur ; l'unité d'interaction |
| **Capacité** | ce qu'un endpoint sait faire : lire, insérer, extraire, activer, etc. |
| **Vue** | un snapshot en lecture d'un endpoint (stockage, état, énergie) |
| **Transaction** | simulation puis engagement d'un transfert |
| **Bail** | réservation temporaire d'un endpoint ou d'une quantité |
| **Adaptateur** | traduction entre les capacités Miyabi et un mod |
| **Enrôlement** | action explicite du joueur qui autorise un endpoint |

**[P]**

---

## 3. Modèle de capacités

### 3.1 Niveaux

| Niveau | Capacité | Exemple | Risque |
|---|---|---|---|
| T0 | Lire | compter un coffre, lire une machine | nul |
| T1 | Déplacer des objets | insérer, extraire, transférer | faible |
| T2 | Fluides et énergie | remplir un réservoir, lire EU | faible |
| T3 | Contrôler une machine | activer, désactiver, poser une cover | moyen |
| T4 | Agir sur un réseau | stocker AE2, demander un artisanat | élevé |

Chaque endpoint déclare son niveau maximal. La politique Miyabi peut l'abaisser, jamais l'élever. **[P]**

### 3.2 Capacités nommées

```
ITEM_READ, ITEM_INSERT, ITEM_EXTRACT
FLUID_READ, FLUID_INSERT, FLUID_EXTRACT
ENERGY_READ, ENERGY_INSERT
MACHINE_STATE_READ, MACHINE_ENABLE, MACHINE_DISABLE
MULTIBLOCK_READ
NETWORK_STORAGE, NETWORK_CRAFT
```

**[P]**

---

## 4. Interfaces

### 4.1 Adaptateur

```java
interface TechAdapter {
    String id();                       // "forge", "gtceu", "ae2", "enderio"
    int priority();                    // départage entre adaptateurs
    boolean supports(Level level, BlockPos pos, Direction side);
    Optional<TechEndpoint> describe(Level level, BlockPos pos, Direction side);
    TechResult read(TechEndpoint endpoint, TechQuery query, ActionContext ctx);
    TechResult execute(TechEndpoint endpoint, TechAction action, ActionContext ctx);
}
```

**[P]** — code indicatif, non compilé.

### 4.2 Endpoint

```java
record TechEndpoint(
    ResourceLocation dimension,
    BlockPos pos,
    Direction side,
    String adapterId,
    EnumSet<Capability> capabilities,
    UUID owner,
    long enrolledAt
) {}
```

**[P]**

### 4.3 Transaction

```java
interface StorageTransaction {
    long simulateInsert(ItemStack stack);
    long commitInsert(ItemStack stack);
    long simulateExtract(Predicate<ItemStack> filter, long max);
    long commitExtract(Predicate<ItemStack> filter, long max);
    void rollback();
}
```

**[P]**

### 4.4 Résultat

| Résultat | Sens | Réaction attendue |
|---|---|---|
| `OK` | action complète | vérifier la postcondition |
| `PARTIAL` | action partielle | réconcilier, réessayer le reste |
| `REFUSED_POLICY` | politique Miyabi | ne pas réessayer, journaliser |
| `NO_CAPABILITY` | endpoint sans la capacité | changer d'endpoint |
| `BUSY` | machine ou réseau occupé | réessayer avec échéance |
| `UNLOADED` | chunk non chargé | suspendre le contrat |
| `TIMEOUT` | délai dépassé | réessayer, puis alerter |
| `ERROR` | exception | désactiver l'endpoint, alerter |

**[P]**

---

## 5. Adaptateur générique Forge

### 5.1 Couverture

| Bloc | Preuve |
|---|---|
| Coffres vanilla, tonneaux | `IItemHandler` standard **[D]** |
| Machines GT | capability d'items et de fluides par face **[V-C]** |
| Machines Ender IO | capability enregistrée par `MachineBlockEntity` **[V-C]** |
| Machines Thermal | capabilities standard **[D]** |
| Stockage sophistiqué, tiroirs | capabilities standard **[D]** |
| Tanks | `IFluidHandler` **[D]** |

### 5.2 Règles

1. Lire la capability avec la face demandée ; si vide, essayer les autres faces. **[P]**
2. Ne jamais mettre en cache un `LazyOptional` au-delà du tick ; le réévaluer. **[P]**
3. Vérifier `isAlive` / `isRemoved` du block entity avant usage. **[P]**
4. Traiter `insertItem` et `extractItem` comme partiels : le retour est la vérité. **[P]**

### 5.3 Limites

- Pas de notion de recette.
- Pas de notion de réseau.
- Les covers GT peuvent filtrer ou rediriger une face. **[V-C]**

---

## 6. Adaptateur GregTech CEu Modern

### 6.1 Lecture

| Donnée | API | Preuve |
|---|---|---|
| État | `IWorkable.isActive()`, `IControllable.isWorkingEnabled()` | `api/capability/` **[V-C]** |
| Progression | `IWorkable.getProgress()`, `getMaxProgress()` | idem **[V-C]** |
| Recette | `RecipeLogic.getLastRecipe()`, `getDuration()` | `api/machine/trait/RecipeLogic.java` **[V-C]** |
| Énergie | `IEnergyContainer.getEnergyStored()`, `getEnergyCapacity()` | `api/capability/IEnergyContainer.java` **[V-C]** |
| Maintenance | `IMaintenanceMachine.getMaintenanceProblems()` | `api/machine/feature/multiblock/` **[V-C]** |
| Multibloc | `MultiblockControllerMachine.isFormed()`, `getParts()` | `api/machine/multiblock/` **[V-C]** |

### 6.2 Contrôle

| Action | API | Niveau |
|---|---|---|
| Activer / désactiver | `IControllable.setWorkingEnabled` | T3 |
| Insérer / extraire | capabilities d'items et de fluides | T1/T2 |
| Poser / retirer une cover | `ICoverable.placeCoverOnSide`, `removeCover` | T3 |
| Forcer une recette | aucune API publique vérifiée | interdit |

**[V-C]**

### 6.3 Ce que Miyabi peut faire dans Monifactory

- Alimenter une ligne de machines en intrants.
- Vider les sorties vers un stockage.
- Détecter une machine arrêtée, inactive ou en défaut de maintenance.
- Activer ou désactiver une machine selon un plan.
- Lire la progression pour estimer une durée.
- Vérifier qu'un multibloc est formé avant de l'utiliser.
- Alerter sur un multibloc cassé.

**Ce que Miyabi ne peut pas faire [V-C]** : choisir une recette par circuit (pas de setter public vérifié), lire les champs internes de `RecipeLogic`, forcer un cycle, contourner une cover.

### 6.4 Règles

1. Une action de contrôle n'a lieu que sur le thread serveur. **[P]**
2. Une machine n'est activée que si elle est déjà formée et alimentée. **[P]**
3. Une cover n'est posée que sur un endpoint enrôlé, jamais sur une machine inconnue. **[P]**
4. L'énergie est lue en EU ; FE n'est qu'un pont. **[V-C]**

---

## 7. Adaptateur Applied Energistics 2

### 7.1 Contrainte structurante

Un réseau AE2 est joignable seulement depuis un **bloc ou une part** qui héberge un nœud. Une entité ne peut pas joindre un réseau. **[V-C]**

Donc Miyabi a besoin d'un **bloc passerelle** :

- bloc Miyabi avec block entity ;
- `IManagedGridNode` créé par `GridHelper.createManagedNode` ;
- cycle de vie : `create`, `destroy`, chargement NBT ;
- enrôlement par le joueur sur le réseau.

**Alternative [H]** : utiliser un bloc AE2 existant comme hôte (`GridHelper.getExposedNode`). À tester en P-05. Si un ME Chest ou une ME Interface expose un nœud, Miyabi peut s'y accrocher sans bloc propre.

### 7.2 Stockage

| Opération | API | Preuve |
|---|---|---|
| Lire l'inventaire | `IStorageService.getInventory()` | **[V-C]** |
| Snapshot par tick | `getCachedInventory()` | **[V-C]** |
| Insérer | `MEStorage.insert(AEKey, long, Actionable, IActionSource)` | **[V-C]** |
| Extraire | `MEStorage.extract(...)` | **[V-C]** |
| Convertir | `AEItemKey.of(stack)`, `AEFluidKey` | **[V-C]** |

**Règles [P]** :

1. Une seule lecture d'inventaire par projet et par intervalle, pas par maid.
2. `Actionable.SIMULATE` avant `MODULATE`.
3. Les quantités sont des `long`, pas des stacks.
4. Un résultat partiel est normal.

### 7.3 Artisanat

| Étape | API | Thread |
|---|---|---|
| Vérifier | `isCraftable`, `getCraftingFor` | serveur |
| Planifier | `beginCraftingCalculation` → `Future<ICraftingPlan>` | asynchrone |
| Soumettre | `submitJob` | serveur |
| Suivre | services de crafting / CPU | serveur |

**[V-C]**

**Règles [P]** : un seul plan en vol par projet, N plans globaux, expiration, annulation propre, jamais d'attente bloquante dans le tick.

### 7.4 Sécurité

AE2 1.20.1 n'a **aucun** système de permission. **[V-C]**

**Conséquences [P]** :

1. Miyabi porte l'autorisation.
2. Un réseau n'est utilisable qu'après enrôlement explicite du propriétaire.
3. L'enrôlement fixe les droits : lire, insérer, extraire, artisanat.
4. Un réseau non enrôlé est invisible pour Miyabi.
5. Toute action est journalisée avec l'acteur, le réseau, la clé et la quantité.

### 7.5 Limites

- Pas d'API publique pour trouver un réseau par clé (elle n'existe plus). **[V-C]**
- Les terminaux sans fil sont internes. **[V-C]**
- La version AE2 du pack est un fork (`15.4.10-cosmolite.36`) : vérifier la compatibilité binaire au démarrage. **[V-C]** + **[H]**

---

## 8. Adaptateur Ender IO

| Capacité | API | Preuve |
|---|---|---|
| Items / fluides / énergie | capabilities Forge | **[V-C]** |
| Mode d'une face | `IIOConfig.getMode/setMode/cycleMode` | **[V-C]** |
| Conduits | registre de types et nœuds seulement | **[V-C]** |

**Usage [P]** : lire et changer le mode d'une machine (entrée, sortie, les deux), pas piloter un réseau de conduits. Les conduits restent un moyen de transport configuré par le joueur.

---

## 9. XNet, Pipez, LaserIO

| Mod | Statut | Verdict |
|---|---|---|
| XNet | optionnel | API d'enregistrement seulement ; pas de pilotage des canaux **[V-C]** |
| Pipez | requis | pas d'API de pilotage vérifiée ; endpoints seulement **[H]** |
| LaserIO | requis en normal, désactivé en expert | pas d'API de pilotage vérifiée ; endpoints seulement **[H]** |

**Décision [P]** : Miyabi ne promet pas de configurer ces réseaux. Il utilise les blocs aux extrémités comme des endpoints à capability. Une intégration plus profonde serait un projet séparé, à prouver par prototype.

---

## 10. Politique et sécurité

### 10.1 Modèle d'autorisation

| Sujet | Droit | Portée |
|---|---|---|
| Propriétaire de la maid | enrôler, configurer, révoquer | ses endpoints |
| Joueur de confiance | utiliser, pas enrôler | endpoints du propriétaire |
| Autre joueur | aucun | — |
| Miyabi | agir selon la politique | endpoint enrôlé |

**[P]**

### 10.2 Règles

1. **Enrôlement explicite.** Aucun scan global de machines. Le joueur enrôle un bloc avec un objet Miyabi. **[P]**
2. **Moindre autorité.** Chaque endpoint a un niveau maximal et une liste d'actions. **[P]**
3. **Claims.** Si FTB Chunks 2001.3.8 est présent, un endpoint hors claim du propriétaire est refusé par défaut. L'API `getChunk(ChunkDimPos)` et `ChunkTeamData.isTeamMember` est vérifiée. FTB Chunks ne protège pas une entité non-joueur : le refus est porté par Miyabi. **[V-C]** Protocole : `PROTOCOLE_CLAIMS_E1.md`.
4. **Actions destructives.** Retirer une cover, désactiver une machine de production ou consommer un stock rare exige une politique explicite. **[P]**
5. **Pas de faux joueur.** TLM refuse les `FakePlayer` pour l'interaction ; Miyabi utilise les capabilities, pas une imitation de joueur. **[V-C]** + **[P]**
6. **Journal.** Toute action T1+ est tracée : horodatage, maid, endpoint, action, quantité, résultat. **[P]**
7. **Mode pack.** En hard ou expert, les actions qui contourneraient une règle du pack sont désactivées par configuration. **[P]**

### 10.3 Anti-abus

- Pas de duplication : simulation avant engagement.
- Pas de extraction infinie : quantité bornée par contrat.
- Pas de boucle : cooldown et circuit breaker par endpoint.
- Pas d'accès inter-maisonnées sans accord.
- Pas d'usage des réseaux AE2 d'un autre joueur.

---

## 11. Performance

### 11.1 Budget par opération

Aucun chiffre fixe. Chaque opération est mesurée :

| Métrique | Où | Seuil |
|---|---|---|
| Durée d'une lecture d'endpoint | adaptateur | à mesurer |
| Durée d'une transaction | adaptateur | à mesurer |
| Durée d'un scan d'inventaire AE2 | adaptateur AE2 | à mesurer |
| Durée d'un plan d'artisanat | service AE2 | à mesurer |
| Nombre d'endpoints actifs | index | configuration |

**Règle [P]** : un seuil n'est écrit qu'après mesure, avec le scénario et la machine.

### 11.2 Cache

| Donnée | TTL | Invalidation |
|---|---|---|
| Vue de stockage d'un coffre | 20 ticks | action ou changement de bloc |
| État d'une machine | 5 ticks si suivie, sinon 20 | action |
| Inventaire AE2 | 1 tick (cache AE2) | action |
| Index des endpoints | jusqu'à déchargement | enrôlement, chunk |

**[P]**

### 11.3 Concurrence

- Une seule requête AE2 par projet à la fois. **[P]**
- Les transferts d'objets sont sérialisés par endpoint. **[P]**
- Les lectures sont parallélisables si l'API le permet ; sinon serveur. **[P]**
- Circuit breaker : après N échecs, endpoint suspendu pour une durée croissante. **[P]**

---

## 12. Ce qui est réaliste dans Monifactory

| Objectif | Faisable | Moyen | Statut |
|---|---|---|---|
| Alimenter une machine GT | oui | capability | à tester P-04 |
| Vider une machine GT | oui | capability | à tester P-04 |
| Activer / désactiver une machine | oui | `IControllable` | à tester P-04 |
| Lire la progression | oui | `IWorkable` | à tester P-04 |
| Surveiller la maintenance | oui | `IMaintenanceMachine` | à tester P-04 |
| Vérifier un multibloc | oui | `isFormed` | à tester P-04 |
| Alimenter un multibloc depuis AE2 | oui, via passerelle | `MEStorage` + capability | P-05 |
| Demander un artisanat AE2 | oui | `ICraftingService` | P-05 |
| Déposer les sorties dans AE2 | oui | `MEStorage.insert` | P-05 |
| Configurer un canal XNet | non | pas d'API | — |
| Piloter un réseau Pipez | non vérifié | pas d'API | — |
| Choisir une recette GT | non | pas d'API publique | — |
| Lire l'intérieur d'une recette GT | partiel | `GTRecipe` public | **[V-C]** |

---

## 13. Découpage en paquets

| Paquet | Contenu | Dépendances |
|---|---|---|
| `tech/api` | capacités, endpoints, transactions, politique | aucune |
| `tech/forge` | adaptateur générique | Forge |
| `tech/gt` | adaptateur GT | GTCEu `compileOnly` |
| `tech/ae2` | adaptateur AE2 + bloc passerelle | AE2 `compileOnly` |
| `tech/enderio` | adaptateur Ender IO | Ender IO `compileOnly` |
| `compat/ftbchunks` | adaptateur FTB Chunks | FTB Chunks `compileOnly` |

**[P]**

**Un seul jar dans la V1.** Ces paquets vivent dans le projet Gradle unique défini par DEC-31. Un découpage en jars séparés ne se fait que si le chargement conditionnel l'exige (R11/R12). **[P]**

**Règle [P]** : chaque paquet est chargeable indépendamment. Si le mod est absent, le paquet n'est jamais chargé. Aucune classe du cœur ne référence un type d'adaptateur.

---

## 14. Prototypes

| Id | Question | Critère de succès |
|---|---|---|
| P-04 | Lire et contrôler une machine GT 7.5.3, dans E1 | état lu, activation, transfert, aucune exception |
| P-05 | Joindre un réseau AE2, dans E1 | inventaire lu, insertion, plan d'artisanat |
| P-06 | Tenir la charge | scénario S3 sous budget mesuré |
| P-10 | Respecter les claims | action refusée hors claim |
| P-11 | Reprise après crash | aucune double consommation |

**Environnement.** P-04 et P-05 utilisent E1 (Forge + TLM + GTCEu ou AE2), jamais Monifactory. Le pack complet est réservé à R14 (DEC-32).

---

## 15. Risques

| Risque | Gravité | Réduction |
|---|---|---|
| API GT instable | moyenne | `compileOnly`, vérification de version, adaptateur isolé |
| AE2 fork du pack | élevée | test binaire, repli sur capabilities |
| Absence de sécurité AE2 | élevée | enrôlement + politique Miyabi |
| Coût des scans AE2 | élevée | cache, une requête par projet |
| Confusion EU/FE | moyenne | lire EU en priorité |
| Faux joueur | élevée | interdiction, capabilities seulement |
| Contournement de progression | élevée | politique de mode, revue |

---

**Statut** : proposition. Les capacités marquées « à tester » n'ont pas été exécutées.
