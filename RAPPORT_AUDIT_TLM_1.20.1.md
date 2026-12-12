# Rapport d'audit — Touhou Little Maid 1.20.1 (1.5.3)

**Version du document** : 1.3 — 12 décembre 2026
**Objet** : auditer la fondation Touhou Little Maid (TLM) avant la conception de l'addon Miyabi Companion.
**Périmètre** : code source TLM branche `1.20`, exemple officiel `TLMAdditionExample`, lecture seule. Aucun code Miyabi écrit, aucun fichier TLM modifié.

---

## 0. Méthode et niveaux de preuve

Chaque affirmation porte un marqueur :

| Marqueur | Signification |
|---|---|
| **[V-C]** | Vérifié dans le code source, avec chemin et ligne. |
| **[V-W]** | Vérifié sur une source officielle (dépôt, page de version, licence). |
| **[V-X]** | Vérifié par compilation ou exécution. |
| **[D]** | Déduit de l'architecture ou du code, sans test. |
| **[H]** | Hypothèse à valider. |
| **[P]** | Proposition de conception. |

**Sources.**

- Dépôt `github.com/TartaricAcid/TouhouLittleMaid`, branche `1.20`, tête `8a3ac5e9eacf0c6d63adf8832949f3ce81484fe6` du 9 mai 2026. **[V-W]**
- `gradle.properties` : `mod_version=1.5.3-forge+mc1.20.1`, `forge_version=1.20.1-47.2.0`, `mc_version=1.20.1`. **[V-C]**
- 1 488 fichiers Java, aucun répertoire `src/test`. **[V-C]**
- Dépôt `github.com/TartaricAcid/TLMAdditionExample`, branche `master`, tête `0493dcb64e22f4985dc63f1ce9442cbd97e1f83d`. **[V-W]**
- Page Modrinth de `1.5.3-forge+mc1.20.1`, publiée le 9 mai 2026. **[V-W]**
- Licences `LICENSE-MIT` et `LICENSE-CC` du dépôt. **[V-C]**

**Limite importante.** Aucun test en jeu n'a été exécuté pour ce rapport. L'exemple officiel a été compilé avec succès contre TLM 1.3.5, puis contre TLM 1.5.3. Les résultats sont au §13.3 et au §13.4. Les signatures décrites ici sont vérifiées dans le source et, pour celles que l'exemple utilise, par le compilateur 1.5.3.

---

## 1. Identité de la fondation

| Élément | Valeur | Preuve |
|---|---|---|
| Identifiant | `touhou_little_maid` | `META-INF/mods.toml` **[V-C]** |
| Version étudiée | `1.5.3-forge+mc1.20.1` | `gradle.properties` **[V-C]** |
| Minecraft | 1.20.1 | idem **[V-C]** |
| Loader | Forge 47.2.0 (compilation), `[46,)` déclaré | `mods.toml` **[V-C]** |
| Java | 17 (toolchain Gradle) | `build.gradle` **[V-C]** |
| Licence code | MIT, © 2019-2025 tartaric_acid | `LICENSE-MIT` **[V-C]** |
| Licence assets | CC BY-NC-SA 4.0 | `LICENSE-CC` **[V-C]** |
| Taille | 1 488 fichiers Java, modèle Bedrock inclus | comptage **[V-C]** |
| Tests | aucun test dans le dépôt | `src/test` absent **[V-C]** |
| Dépendances dures | Forge `[46,)` et Minecraft `[1.20,1.20.2)` uniquement | `mods.toml` du jar 8061847 **[V-C]** |

Le `mods.toml` ne déclare ni Curios, ni Jade, ni KubeJS, ni Cloth Config. Ces bibliothèques sont des dépendances de compilation ou d'intégration, pas des dépendances de chargement. **Conséquence [V-C]** : TLM démarre sans elles. `CompatRegistry` appelle `CuriosCompat::init` seulement si `ModList.get().isLoaded("curios")`, et `CommonRegistry` garde l'enregistrement du menu. Miyabi ne doit pas les supposer présentes, sauf dans un adaptateur dédié.

Le dépôt contient aussi `AGENTS.md`, qui fixe une politique de langue et de commandes pour les contributions. Ce fichier ne décrit pas une API.

### 1.1 Licences et conditions de réutilisation

Ce tableau décrit les fichiers de licence lus. Ce n'est pas un avis juridique.

| Élément | Licence lue | Preuve | Conséquence pratique |
|---|---|---|---|
| Code TLM 1.5.3 | MIT | `LICENSE-MIT` | Réutilisation, modification et redistribution autorisées avec conservation de la notice. |
| Assets TLM 1.5.3 | CC BY-NC-SA 4.0 | `LICENSE-CC` | Attribution, usage non commercial, partage à l'identique des adaptations. |
| Jar TLM 1.3.5 | CC BY-NC-SA 4.0 (déclaration globale) | `mods.toml` du jar | La séparation MIT/CC est postérieure ; les anciens jars sont plus restrictifs. |
| Modèles téléchargés par TLM | licences propres aux packs | système de téléchargement | Ne pas les intégrer au livrable. |
| Pack Monifactory | LGPLv3 | page CurseForge | Réutiliser des scripts ou configurations impose de respecter cette licence. |

**Ce que Miyabi peut faire.** Réutiliser le code TLM sous MIT, avec attribution. Étendre l'API publique. Distribuer Miyabi gratuitement. **[V-C]**

**Ce que Miyabi ne doit pas faire.** Redistribuer les assets TLM, les modifier et les republier, ou les inclure dans un produit commercial. Ne pas réutiliser les modèles téléchargés sans vérifier leur licence. **[V-C]** + **[D]**

**Ce qui reste à vérifier avant toute redistribution.** Les licences de Forge, Curios, Jade, JEI, Patchouli, KubeJS, GTCEu, AE2, Ender IO et du pack. Elles ne sont pas auditées ici. Un fichier `NOTICE` est prévu en R14. **[P]**

**Point d'attention.** Le jar 1.3.5 déclare `license = "CC BY-NC-SA 4.0"` pour l'ensemble du mod, alors que le dépôt 1.5.3 sépare MIT et CC. Un addon qui compile contre 1.3.5 ne doit pas en déduire les droits du code 1.5.3. **[V-C]**

---

## 2. Cycle de vie de l'entité

`EntityMaid` étend `TamableAnimal` et compte 2 844 lignes. Sa déclaration est en `entity/passive/EntityMaid.java:172`. **[V-C]**

| Élément | Détail | Preuve |
|---|---|---|
| Type d'entité | `EntityType.Builder.<EntityMaid>of(EntityMaid::new, MobCategory.CREATURE)` | `EntityMaid.java:173-174` **[V-C]** |
| Cerveau | `brainProvider()` = `Brain.provider(MaidBrain.getMemoryTypes(), MaidBrain.getSensorTypes())` | `:491` **[V-C]** |
| Construction | `makeBrain` appelle `MaidBrain.registerBrainGoals` | `:496` **[V-C]** |
| Rechargement | `refreshBrain` arrête tout, copie le cerveau sans comportements, réenregistre | `:502` **[V-C]** |
| Tick | `MaidTickEvent` annulable avant `super.tick()` | `:531` **[V-C]** |
| IA serveur | `customServerAiStep` profile la section `maidBrain` et journalise les dépassements | `:510-529` **[V-C]** |
| Sauvegarde | `addAdditionalSaveData` et `readAdditionalSaveData` écrivent le NBT de l'entité | `:1344`, `:1390` **[V-C]** |
| Interaction | `mobInteract` refuse les `FakePlayer`, puis événement, objet, interface | `:657-675` **[V-C]** |
| Apprivoisement | capacité `MaidNumCapability` par joueur, limite de maids | `:677-710` **[V-C]** |
| Sauvegarde de secours | `MaidBackupsManager.save` toutes les N secondes, décalage par hash d'UUID | `:531-560` **[V-C]** |

**Conséquences pour Miyabi. [D]**

1. L'entité est une projection : elle porte le modèle, le cerveau, l'inventaire et le NBT. Elle n'est pas un bon support pour une identité durable, car elle peut mourir, être sauvegardée à part, ou être recréée depuis une sauvegarde.
2. Miyabi doit s'accrocher à `EntityMaid`, pas créer un second type d'entité, sous peine de réimplémenter le cerveau, la navigation, l'inventaire, l'interface et les sauvegardes.
3. L'UUID de l'entité est la seule clé stable disponible. Il doit servir de lien vers un profil stocké ailleurs.

---

## 3. Navigation et déplacements

| Élément | Détail | Preuve |
|---|---|---|
| Navigation | `MaidPathNavigation` remplace la navigation vanilla | `entity/ai/navigation/MaidPathNavigation.java` **[V-C]** |
| Évaluation | `MaidNodeEvaluator` avec cache `ICachedEvaluator` | `entity/ai/navigation/` **[V-C]** |
| Zone | centre et rayon de restriction synchronisés (`RESTRICT_CENTER`, `RESTRICT_RADIUS`) | `EntityMaid.java:221-222` **[V-C]** |
| Vitesse | `INavigationMixin` expose `touhouLittleMaid$GetSpeedModifier()` | `api/mixin/INavigationMixin.java` **[V-C]** |

**Point d'attention.** `api/mixin` n'est pas une API d'extension. C'est une interface « canard » appliquée par un mixin interne. Un addon ne peut pas l'implémenter pour changer la navigation ; il peut seulement lire ce modificateur si l'objet le possède. **[V-C]** + **[D]**

**Conséquence [D]** : Miyabi réutilise la navigation TLM telle quelle. Une adaptation de déplacement passe par les `BehaviorControl` et par le rayon de restriction, pas par un remplacement du pathfinder.

---

## 4. Tâches et comportements

### 4.1 Une seule tâche active

`IMaidTask` (`api/task/IMaidTask.java`) définit :

- `getUid()`, `getIcon()`, `getAmbientSound(maid)` ;
- `createBrainTasks(maid)` : liste de paires `(priorité, BehaviorControl)` ;
- `createRideBrainTasks(maid)` pour les états montés ;
- `isEnable`, `isHidden`, `enableLookAndRandomWalk`, `enablePanic`, `enableEating`, `workPointTask`, `canSitInJoy` ;
- `getTaskConfigGuiProvider(maid)` et `getTaskInfoGuiProvider(maid)`.

L'entité ne stocke qu'une tâche : `DATA_TASK` (chaîne) et `task` (champ). `getTask()` relit l'identifiant et retombe sur la tâche idle ; `setTask()` écrit la donnée synchronisée et appelle `refreshBrain` sur le serveur. Preuves : `EntityMaid.java:211`, `:2347-2358`. **[V-C]**

**Conséquence [D]** : TLM ne sait pas exécuter deux tâches en parallèle. Miyabi ne peut pas empiler « construire » et « se nourrir » comme deux tâches TLM. Il lui faut une tâche unique qui décide en interne, ou des comportements ajoutés au cerveau existant.

### 4.2 Registre des tâches

`TaskManager` est une classe statique :

- `init()` ajoute une liste codée en dur (attaque, agriculture, pêche, etc.), puis les tâches des extensions, puis KubeJS ;
- la carte et l'index sont copiés en immuables à la fin de `init()` ;
- `add(task)` n'est plus utilisable après cette copie.

Preuve : `entity/task/TaskManager.java`. **[V-C]**

**Conséquence [D]** : l'enregistrement d'une tâche Miyabi doit avoir lieu pendant l'initialisation de TLM, via `ILittleMaid.addMaidTask`. Aucun ajout dynamique après le démarrage.

### 4.3 Cerveau

`MaidBrain.registerBrainGoals` construit les activités `CORE`, `IDLE`, `WORK`, `REST`, `PANIC` et les trois activités de monte (`RIDE_IDLE`, `RIDE_WORK`, `RIDE_REST`). Les activités `CORE` et `IDLE` sont fixées avec `setCoreActivities` et `setDefaultActivity`. Preuve : `entity/ai/brain/MaidBrain.java:55-206`. **[V-C]**

`IExtraMaidBrain` permet d'ajouter :

- des `MemoryModuleType` et des `SensorType` ;
- des comportements « core », « panic », « idle », « work », « rest », « ride idle/work/rest ».

Preuve : `api/entity/ai/IExtraMaidBrain.java`. **[V-C]**

**Limite majeure [V-C]** : l'interface ne permet pas de créer une nouvelle `Activity`, ni de modifier l'ordre des activités, ni de remplacer les comportements TLM. Un addon peut seulement insérer des comportements dans les activités existantes. Une activité Miyabi dédiée demanderait un mixin ou une modification de TLM, ce qui est exclu par la mission.

**Conséquence [D]** : le « mode Miyabi » doit être une `IMaidTask` dont les comportements s'insèrent dans `WORK` et `IDLE`. L'arbitrage interne de Miyabi vit à l'intérieur de ces comportements.

### 4.4 Données de tâche

`TaskDataKey<T>` fournit `writeSaveData` / `readSaveData` et, en option, `writeSyncData` / `readSyncData`. `EntityMaid` expose `getData`, `getOrCreateData`, `setData`, `setAndSyncData`. Les données sont écrites dans le NBT de l'entité, puis synchronisées par un unique `CompoundTag` (`TASK_DATA_SYNC`). Preuves : `api/entity/data/TaskDataKey.java`, `EntityMaid.java:280`, `:453`, `:467`, `:474`, `:596-598`, `:1384-1393`, `:251`. **[V-C]**

**Conséquence [D]** : ce mécanisme convient à un état léger et synchronisé (humeur, tâche courante, indicateur de projet). Il ne convient pas au profil complet : le composé synchronisé est unique, non paginé, et rechargé avec l'entité.

---

## 5. Interactions avec le joueur

| Étape | Comportement | Preuve |
|---|---|---|
| 1 | `FakePlayer` refusé | `EntityMaid.java:658-660` **[V-C]** |
| 2 | Main principale d'un propriétaire : `InteractMaidEvent` | `:662-665` **[V-C]** |
| 3 | Si non annulé : `ItemStack.interactLivingEntity` | `:666` **[V-C]** |
| 4 | Sinon : `openMaidGui(player)` | `:667` **[V-C]** |
| 5 | Sinon (autre main ou non-propriétaire) : apprivoisement | `:671-672` **[V-C]** |

`InteractMaidEvent` est annulable, déclenché sur client et serveur, et expose joueur, maid, objet et monde (`api/event/InteractMaidEvent.java`). **[V-C]**

`openMaidGui` envoie `NetworkHooks.openScreen` avec l'identifiant de l'entité (`EntityMaid.java:1506-1518`). **[V-C]**

**Conséquence [D]** : Miyabi peut ouvrir sa propre interface avec un objet dédié, en annulant `InteractMaidEvent`. Il peut aussi ajouter des boutons à l'interface TLM avec `MaidContainerGuiEvent.Init` (`api/event/client/MaidContainerGuiEvent.java`). Il ne peut pas ajouter un onglet complet sans modifier TLM.

---

## 6. Inventaires et objets

`EntityMaid.getCapability` expose un unique `IItemHandler` :

- face `null` : armure + mains + inventaire + bijoux ;
- face verticale : mains ;
- face horizontale : armure.

Preuve : `EntityMaid.java:1531-1543`. **[V-C]**

Il n'expose ni `IFluidHandler`, ni `IEnergyStorage`. **[V-C]**

Autres points :

- sacs à dos : `IMaidBackpack` et `BackpackManager` (`api/backpack/`) ;
- bijoux : `IMaidBauble` et `BaubleManager` (`api/bauble/`) ;
- types de coffres pour l'effet «隙间 » : `IChestType` et `ChestManager` ;
- transfert sans fil : `MaidWirelessIOEvent`, annulable, avec inventaires maid, coffre, filtre et configuration de slots (`api/event/MaidWirelessIOEvent.java`). **[V-C]**

**Conséquence [D]** : pour les fluides et l'énergie, Miyabi doit passer par les blocs et les machines, pas par la maid. La maid reste un porteur d'objets.

---

## 7. Persistance

| Mécanisme | Contenu | Portée | Preuve |
|---|---|---|---|
| NBT de l'entité | état complet de la maid, données de tâche | entité | `EntityMaid.java:1344-1502` **[V-C]** |
| `MaidWorldData` | index des maids par propriétaire, pierres tombales | overworld, `SavedData` | `world/data/MaidWorldData.java` **[V-C]** |
| Sauvegardes | fichiers `.dat` par propriétaire et par maid, thread unique | disque | `world/backups/MaidBackupsManager.java` **[V-C]** |

`MaidWorldData` ne stocke **pas** le profil : seulement dimension, position, propriétaire, UUID, date et nom. C'est un index pour l'interface de rappel. **[V-C]**

**Conséquences [D]**

1. Miyabi doit créer son propre `SavedData` pour les profils. Aucune API TLM ne le fournit.
2. Le profil doit être la source de vérité, et l'entité un miroir. Sinon, une sauvegarde TLM restaurée écrase l'état Miyabi.
3. Les sauvegardes TLM sont asynchrones et forcées. Une écriture Miyabi concurrente sur les mêmes fichiers serait un conflit ; Miyabi doit écrire dans son propre espace.

---

## 8. Réseau et synchronisation

TLM utilise un `SimpleChannel` unique, `touhou_little_maid:network`, avec des identifiants de message numérotés à la main (`network/NetworkHandler.java:24-80`). **[V-C]**

Aucune méthode publique ne permet à un addon d'enregistrer un message dans ce canal. **[V-C]**

La synchronisation des données de tâche passe par `TASK_DATA_SYNC`, un `CompoundTag` d'entité. **[V-C]**

**Conséquences [D]**

1. Miyabi crée son propre canal, avec ses propres identifiants et sa propre version.
2. Le serveur fait autorité. Le client reçoit des vues, jamais des ordres exécutables.
3. Les données volumineuses (mémoire, projets) doivent être paginées et demandées à la carte, pas poussées à chaque tick.

---

## 9. Interfaces et rendu

| Point | Ce qui est possible | Preuve |
|---|---|---|
| Boutons dans l'interface TLM | `MaidContainerGuiEvent.Init.addButton`, `Render`, `Tooltip` | `api/event/client/MaidContainerGuiEvent.java` **[V-C]** |
| Interface Miyabi | menu et écran Forge classiques, ouverts par `NetworkHooks.openScreen` | `EntityMaid.java:1515` **[V-C]** |
| Couche de rendu | `addAdditionMaidLayer`, `addAdditionGeckoMaidLayer` | `ILittleMaid.java` **[V-C]** |
| Animations | `addHardcodeAnimation`, `registerMagicCastingAnimation` | idem **[V-C]** |
| Infobulle | `addMaidTips` | idem **[V-C]** |

Tous les hooks de rendu sont annotés `@OnlyIn(Dist.CLIENT)`. **[V-C]**

**Conséquence [D]** : l'identité visuelle Miyabi peut se greffer sur le modèle TLM (couche, animation, infobulle). Une interface complète (projets, mémoire, priorités) sera un écran Miyabi séparé, avec un bouton d'accès dans l'interface TLM.

---

## 10. Enregistrement d'entités et d'objets

Les registres Forge sont globaux. Un addon peut enregistrer ses propres `EntityType`, items, blocs, menus, sons, activités et types de mémoire avec `DeferredRegister`. TLM le fait lui-même dans `init/InitEntities.java`. **[V-C]**

En revanche, les gestionnaires TLM n'acceptent que leurs propres types :

- `TaskManager.add(IMaidTask)` ;
- `BaubleManager.bind(Item, IMaidBauble)` ;
- `BackpackManager` ;
- `ChestManager` ;
- `MaidMealManager` ;
- `ExtraMaidBrainManager.addExtraMaidBrain(IExtraMaidBrain)`.

**[V-C]**

**Conséquence [D]** : un nouveau type d'entité est techniquement enregistrable, mais il ne bénéficierait ni des tâches, ni du cerveau, ni de l'interface, ni des sauvegardes TLM. Ce serait un second projet, pas un addon.

---

## 11. Inventaire des points d'extension

| Hook | Où | Ce qu'il permet | Limite vérifiée |
|---|---|---|---|
| `@LittleMaidExtension` + `ILittleMaid` | `api/ILittleMaid.java` | point d'entrée unique de l'addon | constructeur sans argument obligatoire |
| `addMaidTask` | idem | ajouter des tâches | une seule tâche active |
| `addExtraMaidBrain` | idem | mémoires, capteurs, comportements | pas de nouvelle activité |
| `registerTaskData` | idem | données persistées et synchronisées | un seul composé, non paginé |
| `bindMaidBauble` | idem | bijoux | effets via événements |
| `addMaidBackpack` | idem | sacs | slots et rendu à gérer |
| `addChestType` | idem | coffres reconnus par l'effet sans fil | — |
| `addMaidMeal` | idem | nourriture | — |
| `registerMaidEdibleBlock` | idem | blocs comestibles | — |
| `addMultiBlock` | idem | structures | rendu et activation à gérer |
| `registerChatBubble` | idem | bulles de dialogue | — |
| `registerAITool`, `registerAIMaidContext` | idem, depuis 1.5.1 | outils et contexte pour l'IA conversationnelle TLM | dépend d'un service LLM externe |
| `registerAIFunctionCall` | idem | obsolète depuis 1.5.1 | ne rien construire dessus |
| `registerBroomControl` | idem | contrôle du balai | — |
| `registerSpecialCropHandler` | idem | cultures spéciales | — |
| `MaidTickEvent` | `api/event/MaidTickEvent.java` | observation par tick | annulable : ne pas l'utiliser pour planifier |
| `InteractMaidEvent` | `api/event/InteractMaidEvent.java` | interaction personnalisée | propriétaire, main principale |
| `MaidWirelessIOEvent` | `api/event/MaidWirelessIOEvent.java` | transfert sans fil | objets uniquement |
| `MaidContainerGuiEvent` | `api/event/client/` | boutons dans l'interface TLM | client seulement |
| `addAdditionMaidLayer` | `ILittleMaid` | rendu | client seulement |
| Événements de maid | `api/event/*` | dégâts, mort, soin, équipement, apprivoisement, fav. | liste fermée |

---

## 12. Ce que TLM ne permet pas (négatifs vérifiés)

1. **Ajouter une tâche après l'initialisation.** La carte est immuable. **[V-C]**
2. **Créer une activité de cerveau.** `IExtraMaidBrain` n'expose que des listes de comportements pour les activités existantes. **[V-C]**
3. **Remplacer les comportements TLM.** Aucune API de remplacement ou de priorité globale. **[V-C]**
4. **Enregistrer un message dans le canal TLM.** Aucun point d'entrée. **[V-C]**
5. **Ajouter un onglet à l'interface TLM.** Seuls des boutons sont ajoutables. **[V-C]**
6. **Stocker un profil dans TLM.** `MaidWorldData` ne contient qu'un index. **[V-C]**
7. **Ajouter un fluide ou de l'énergie à la maid.** Seul `IItemHandler` est exposé. **[V-C]**
8. **Compter sur une API versionnée.** Pas de version d'API, pas de `@ApiStatus.Stable` ; seules quelques annotations `AvailableSince`. **[V-C]**
9. **Compter sur des tests.** Aucun test dans le dépôt. **[V-C]**
10. **Compter sur une compatibilité binaire entre 1.5.x.** Aucun engagement visible. **[H]**

---

## 13. Exemple officiel `TLMAdditionExample`

### 13.1 Structure

| Fichier | Rôle |
|---|---|
| `Example.java` | `@Mod`, identifiant `example` |
| `compat/LittleMaidCompat.java` | `@LittleMaidExtension`, implémente `ILittleMaid` |
| `compat/task/CustomTask.java` | `IMaidTask` minimal, sans IA |
| `compat/brain/CustomExtraMaidBrain.java` | `IExtraMaidBrain` vide |
| `compat/event/AppleInteractMaidEvent.java` | `InteractMaidEvent` |
| `compat/bauble/CustomBauble.java` | `IMaidBauble` + événements de dégâts |

**[V-C]**

### 13.2 Ce que l'exemple démontre

- Le point d'entrée par annotation, sans dépendance Java dure à TLM. **[V-C]**
- L'enregistrement d'une tâche et d'un cerveau. **[V-C]**
- L'usage des événements et des bijoux. **[V-C]**
- Rien sur : la persistance, le réseau, les interfaces, les projets, les entités. **[V-C]**

### 13.3 Compilation

Le `build.gradle` de l'exemple cible Java 17, ForgeGradle 6, Parchment `2023.08.20-1.20.1`, et TLM par CurseMaven (`curse.maven:touhou-little-maid-355044:6613821-sources-6613853`). **[V-C]**

**Résultat vérifié.** L'exemple compile sans erreur avec Java 17 contre le fichier CurseMaven `6613821`. Le manifeste de ce jar porte `Implementation-Version: 1.3.5`. **[V-X]**

Ce n'est donc pas une preuve pour 1.5.3 : le pin de l'exemple est ancien de deux versions mineures, et son API n'est pas une référence suffisante. Une compilation contre 1.5.3 est décrite au §13.4.

### 13.4 Compilation contre TLM 1.5.3

| Élément | Valeur |
|---|---|
| Dépendance | `curse.maven:touhou-little-maid-355044:8061847` |
| Version du jar | `1.5.3-forge+mc1.20.1` (manifeste) |
| JDK | Temurin 17.0.21.1 |
| Commande | `./gradlew clean compileJava` |
| Résultat | `BUILD SUCCESSFUL`, 2 tâches exécutées, 44 s |

**Ce que cela prouve [V-X].** Les six classes de l'exemple compilent contre l'API de 1.5.3 : entrée `@LittleMaidExtension`, `IMaidTask`, `IExtraMaidBrain`, `InteractMaidEvent`, `IMaidBauble`. Les signatures utilisées existent donc dans cette version.

**Ce que cela ne prouve pas.** Le comportement à l'exécution, les hooks client, la compatibilité avec les mods du pack, ni les API apparues depuis 1.3.5 que l'exemple n'utilise pas (outils IA, contexte, etc.).

### 13.5 Initialisation réelle de l'extension

La séquence est vérifiée dans le code de TLM 1.5.3 :

| Étape | Mécanisme | Preuve |
|---|---|---|
| 1 | Forge charge les classes `@Mod`, dont `Example` et `TouhouLittleMaid` | `Example.java` **[V-C]** |
| 2 | TLM enregistre ses `DeferredRegister` dans son constructeur | `TouhouLittleMaid.java:28-29`, `:37-64` **[V-C]** |
| 3 | `FMLCommonSetupEvent` : TLM enfile `modApiInit` | `CommonRegistry.java:38-42` **[V-C]** |
| 4 | `modApiInit` scanne les annotations de tous les mods | `CommonRegistry.java:59-60` **[V-C]** |
| 5 | `AnnotatedInstanceUtil` lit `ModList.getAllScanData`, puis `Class.forName` | `AnnotatedInstanceUtil.java:21-38` **[V-C]** |
| 6 | L'instance est créée par `asSubclass(...).newInstance()` | `:36-40` **[V-C]** |
| 7 | Les gestionnaires TLM sont initialisés et appellent les hooks | `CommonRegistry.java:61-68` **[V-C]** |

**Conséquences vérifiées.**

1. L'extension est instanciée **après** les constructeurs `@Mod`. Les registres et la configuration Miyabi peuvent donc déjà exister. **[V-C]**
2. Elle est instanciée sur le client et sur le serveur. **[D]**
3. `newInstance()` impose une classe publique, non abstraite, avec un constructeur public sans argument. **[V-C]**
4. Les erreurs de chargement sont journalisées, pas relancées. Une classe absente ou un mauvais type ne bloque pas TLM. **[V-C]**
5. Une `RuntimeException` dans le constructeur n'est **pas** attrapée : elle peut interrompre l'initialisation de TLM. **[V-C]**
6. Le scan lit les octets des mods. Une classe placée dans une bibliothèque qui n'est pas un mod n'est pas trouvée. **[D]**
7. L'annotation n'a pas de rétention runtime explicite. La réflexion `isAnnotationPresent` ne doit pas être utilisée. **[V-C]**

### 13.6 Ce que l'exemple fait et ne fait pas

| Sujet | Fait | Preuve |
|---|---|---|
| Build ForgeGradle 6, Java 17, Parchment | oui | `build.gradle` **[V-C]** |
| Entrée `@Mod` + `@LittleMaidExtension` | oui | `Example.java`, `LittleMaidCompat.java` **[V-C]** |
| Tâche, cerveau, événement, bijou | oui, squelettes | fichiers `compat/` **[V-C]** |
| Infobulle client | oui | `addMaidTips` **[V-C]** |
| Configuration | non | aucun fichier **[V-C]** |
| Réseau | non | aucun canal **[V-C]** |
| Persistance | non | aucun `SavedData` **[V-C]** |
| Interface | non | aucun écran **[V-C]** |
| Capability | non | aucun `RegisterCapabilitiesEvent` **[V-C]** |
| Tests | non | aucun `src/test` **[V-C]** |
| Dépendance TLM déclarée | non | `mods.toml` ne liste que Forge et Minecraft **[V-C]** |

### 13.7 Verdict comme base

**Repris directement.** Le squelette Gradle, les configurations de lancement, le `mods.toml` avec expansion, le double point d'entrée, les patrons d'enregistrement. **[V-C]**

**Adapté.** La version TLM (1.5.3), la dépendance obligatoire, les noms de paquets, la séparation client, la gestion d'erreur, les tests, la CI. **[P]**

**Développé indépendamment.** Profil, persistance, scheduler, besoins, mémoire, projets, technologie, réseau, interface. **[P]**

**Ce que la base ne doit pas imposer.** Elle ne doit pas dicter l'architecture des systèmes Miyabi. Elle ne doit pas être copiée sans comprendre l'ordre d'initialisation. Elle ne doit pas rester sur TLM 1.3.5. **[D]**

---

## 14. Risques pour Miyabi

| Risque | Gravité | Preuve / raison |
|---|---|---|
| Dérive de l'API entre versions 1.5.x | élevée | aucune garantie, signatures concrètes **[H]** |
| Conflit de mixins avec les mods de performance | moyenne | TLM mixe des classes vanilla **[V-C]** |
| Versions Curios / KubeJS différentes dans le pack | moyenne | TLM compile contre Curios 5.14.1 et KubeJS build.16 **[V-C]** |
| Charge CPU de l'IA TLM | moyenne | TLM profile `maidBrain` et journalise les dépassements **[V-C]** |
| Duplication des sauvegardes | moyenne | TLM sauvegarde déjà les maids **[V-C]** |
| Assets non commerciaux | élevée | CC BY-NC-SA 4.0 **[V-C]** |
| Absence de tests | moyenne | aucun test **[V-C]** |

---

## 15. Conclusion : réutiliser, construire, éviter

### 15.1 À réutiliser tel quel

- L'entité `EntityMaid` et son cycle de vie.
- La navigation, la restriction de zone, le pathfinding.
- Le cerveau et les `BehaviorControl` vanilla.
- Les tâches TLM comme modes de travail.
- L'inventaire et les sacs à dos.
- Les événements d'interaction, de dégâts, de mort et de tick.
- Les hooks de rendu et les boutons d'interface.

### 15.2 À construire dans Miyabi

- Le profil durable, stocké hors de l'entité.
- L'arbitrage individuel et les besoins.
- La mémoire et les relations.
- Les projets collectifs, la décomposition et la reprise.
- L'API technologique et ses adaptateurs.
- Le scheduler à budget.
- Les interfaces Miyabi.
- Le canal réseau Miyabi.

### 15.3 À éviter

- Un nouveau type d'entité « Miyabi ».
- Un second système d'IA en parallèle du cerveau TLM.
- Une tâche par projet ou par rôle.
- Le canal réseau TLM.
- La réutilisation d'assets TLM.
- Toute dépendance dure à Curios, Jade, KubeJS ou à un service LLM.

---

## 16. Questions ouvertes et prototypes

| Question | Prototype |
|---|---|
| Une capability Forge peut-elle s'attacher à `EntityMaid` sans conflit ? | P-01 |
| Une tâche Miyabi peut-elle coexister avec les tâches TLM sans casser le cerveau ? | P-02 |
| Le scheduler tient-il son budget avec 10, 20, 40 maids ? | P-03 |
| Le profil survit-il à la mort, à la sauvegarde TLM et à un redémarrage ? | P-01, P-07 |
| Les boutons d'interface TLM suffisent-ils, ou faut-il un écran séparé ? | P-09 |
| L'addon se charge-t-il avec TLM seul (E0) ? | P-00 |
| La validation finale dans Monifactory (E2) tient-elle ? | R14 |

E0 = Minecraft 1.20.1 + Forge 47.4.28 + TLM 1.5.3 ; aucune autre dépendance obligatoire. E2 = Monifactory complet + TLM + Miyabi. Aucun lancement de Monifactory avant R14.

---

**Statut de ce rapport** : vérifié dans le code, compilation de l'exemple réussie contre 1.3.5 et 1.5.3, non vérifié en jeu.
