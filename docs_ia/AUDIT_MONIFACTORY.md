# Audit — Monifactory (Minecraft 1.20.1, Forge)

**Version du document** : 1.4 — 12 décembre 2026
**Objet** : vérifier l'environnement technologique réel de Monifactory avant de concevoir l'intégration de Miyabi.
**Périmètre** : dépôt du pack, manifeste, configurations, sources des mods technologiques. Lecture seule.

---

## 0. Méthode

| Source | Usage |
|---|---|
| `github.com/Omicron-Industries/Monifactory`, branche `main` | manifeste, configurations, KubeJS, README |
| `manifest.json` du dépôt | Minecraft, Forge, liste des fichiers |
| Page CurseForge du pack | version publiée, licence |
| Pages de contenu 0.14.0 | liste et versions des mods |
| Sources GTCEu Modern, AE2, Ender IO, XNet, RFToolsBase | API réelles |
| Dépôt TLM `1.20` | dépendances et mixins |

Marqueurs : **[V-C]** code source, **[V-W]** source web officielle, **[V-X]** compilation/exécution, **[D]** déduit, **[H]** hypothèse, **[P]** proposition.

**Limite.** Le pack n'est pas l'environnement de test quotidien : il sert de validation finale (DEC-32). Le dépôt du pack est une branche de développement (`manifest.json` porte `"version": "development"`). La version publiée est **Beta 0.14.1** du 10 décembre 2026. Les versions de mods listées ici viennent de la page de contenu 0.14.0 et du dépôt ; elles ne sont pas extraites du zip 0.14.1. Les écarts possibles sont marqués **[H]**.

---

## 1. Identité du pack

| Élément | Valeur | Preuve |
|---|---|---|
| Nom | Monifactory | manifeste **[V-C]** |
| Version publiée | Beta 0.14.1, 10 décembre 2026 | CurseForge **[V-W]** |
| Minecraft | 1.20.1 | `manifest.json:3` **[V-C]** |
| Forge | 47.4.28 | `manifest.json:6` **[V-C]** |
| Licence du pack | LGPLv3 | page CurseForge **[V-W]** |
| Mods | 223 (contenu 0.14.0) ; 222 entrées dans le manifeste de dev | **[V-C]/[V-W]** |
| Modes | normal, hard, expert | README **[V-C]** |
| Nature | remaster de Nomifactory CEu, GregTech moderne | README **[V-C]** |

Le pack est un pack technologique d'usine. Sa progression repose sur GregTech, l'énergie EU, les multiblocs et les réseaux de stockage. **Conséquence [D]** : un compagnon qui ignore l'énergie, les fluides et les réseaux n'est pas crédible dans cet environnement.

---

## 2. Présence des mods clés

Le manifeste ne contient que des identifiants numériques. La correspondance identifiant → mod n'est vérifiée ici que pour TLM, via la coordonnée CurseMaven de l'exemple officiel. Les autres présences sont prouvées par les fichiers du pack, pas par les identifiants.

| Mod | Preuve | Verdict |
|---|---|---|
| Touhou Little Maid | aucun `touhou` dans le pack ; identifiant 355044 absent du manifeste | **absent** **[V-C]** |
| FTB Chunks | `defaultconfigs/ftbchunks/` | présent **[V-C]** |
| Applied Energistics 2 | changelog, configurations AE2, addons AE2, `jarJar` MoniLabs | présent **[V-C]** |
| KubeJS | dossier `kubejs/`, changelog | présent **[V-C]** |
| Ender IO | `config/enderio/` | présent **[V-C]** |
| XNet | README « optional », `kubejs/.../optionalCompats/xnet.js` | **optionnel** **[V-C]** |
| Curios | identifiant au manifeste, correspondance non confirmée | **non vérifié** **[H]** |

**Point décisif.** Monifactory **ne contient pas TLM**. Miyabi + TLM est donc un ajout volontaire de l'utilisateur, pas une intégration officielle du pack. Toute compatibilité doit être testée dans une installation modifiée, et le pack ne garantit rien. **[V-C]** + **[D]**

---

## 3. Versions des mods technologiques

| Mod | Version relevée | Preuve |
|---|---|---|
| GregTech CEu Modern | `1.20.1-7.5.3` | page de contenu 0.14.0 **[V-W]** |
| Ender IO | `6.2.18-beta` | idem **[V-W]** |
| MoniLabs | `0.24.7` | manifeste 0.14.1, fichier 10143894 **[V-W]** |
| ExtendedAE | `1.4.21` | idem **[V-W]** |
| MEGA Cells | `2.4.6` | idem **[V-W]** |
| Modern AE2 Additions (mae2) | `2.1.0` | idem **[V-W]** |
| Thermal Foundation | `11.0.6.70` | idem **[V-W]** |
| Pipez | `1.2.26` | idem **[V-W]** |
| LaserIO UEL | `1.5.1` | idem **[V-W]** |
| GT Performance Fixes (`gtopt`) | `0.1.4` | ajouté en 0.14.0 **[V-W]** |
| AE2 (fork MoniLabs) | `15.4.10-cosmolite.36` | `monilabs/gradle.properties` **[V-C]** |
| Curios | 5.14.1 (fichier 6418456) | **[V-W]** |
| XNet | version du pack non vérifiée | **[H]** |

**Mise à jour 0.14.1.** MoniLabs passe de `0.24.5` à `0.24.7`. Les fichiers des autres mods de E1 sont inchangés dans le manifeste 0.14.1. Les versions de cette section qui ne concernent pas E1 n'ont pas été revérifiées. **[V-W]**

**AE2 n'est pas un mod séparé dans le manifeste.** MoniLabs l'embarque en `jarJar`. **Conséquence [D]** : le mod id reste `ae2`, mais la version est un fork. Une intégration AE2 doit vérifier la version à l'exécution et ne pas supposer une API standard à l'octet près.

Le pack ajoute lui-même un correctif de performance pour GT 7.5.3 (`gtopt`). **[V-W]** Cela indique que GT 7.5.3 a des points chauds connus. Miyabi ne doit pas ajouter de scans coûteux autour de ces machines.

---

## 4. GregTech CEu Modern 7.5.3 — API réelle

Source : `github.com/GregTechCEu/GregTech-Modern`, étiquette `v7.5.3-1.20.1`. **[V-C]**

### 4.1 Accès aux objets, fluides et énergie

| Besoin | Interface | Accès |
|---|---|---|
| Objets | Forge `IItemHandler` | capability sur `MetaMachineBlockEntity`, filtrée par face et par cover |
| Fluides | Forge `IFluidHandler` | idem |
| Énergie GT | `IEnergyContainer` | capability GT native (`GTCapabilityHelper.getEnergyContainer`) |
| Énergie Forge | `IEnergyStorage` | pont EU→FE, pas l'interface native |

Preuves : `api/blockentity/MetaMachineBlockEntity.java:146-150`, `:222-239` ; `api/capability/GTCapabilityHelper.java:34-76` ; `api/capability/IEnergyContainer.java`. **[V-C]**

### 4.2 Lecture d'état

| Information | Interface / méthode |
|---|---|
| Progression | `IWorkable.getProgress()`, `getMaxProgress()`, `isActive()` |
| Marche/arrêt | `IControllable.isWorkingEnabled()` |
| Recette courante | `RecipeLogic.getLastRecipe()`, `getProgress()`, `getDuration()` |
| Maintenance | `IMaintenanceMachine.getMaintenanceProblems()` |
| Multibloc formé | `MultiblockControllerMachine.isFormed()` |
| Erreur de structure | `MultiblockState.hasError()` |

Preuves : `api/capability/IWorkable.java:17-27`, `IControllable.java:14-21`, `api/machine/trait/RecipeLogic.java:447-488`, `api/machine/feature/multiblock/IMaintenanceMachine.java:49-116`, `api/machine/multiblock/MultiblockControllerMachine.java:50-130`. **[V-C]**

### 4.3 Contrôle

| Action | Possible | Limite |
|---|---|---|
| Activer / désactiver | oui, `IControllable.setWorkingEnabled` | public |
| Insérer / extraire objets et fluides | oui, capabilities | pas d'API transactionnelle |
| Lire la recette | oui | champs `protected`, getters Lombok |
| Choisir une recette par circuit | partiel | pas de `setProgrammedCircuit` public vérifié |
| Poser / retirer une cover | oui | `setCoverAtSide` marqué interne |
| Forcer une recette | non vérifié | aucune API publique trouvée |

**[V-C]**

### 4.4 Threads

- La vérification de structure d'un multibloc peut tourner hors du thread serveur, sous verrou, puis revenir au thread principal (`IMultiController.java:40-80`, `MultiblockControllerMachine.java:155-174`). **[V-C]**
- Aucune assertion de thread dans le code. **[V-C]**
- **Règle [P]** : Miyabi ne lit et ne modifie l'état d'une machine que sur le thread serveur.

### 4.5 Limites

- Les machines GT ne sont pas des `DeferredRegister` : elles passent par `GTRegistries.MACHINES` et `IGTAddon`. **[V-C]**
- L'énergie native est EU, pas FE. **[V-C]**
- Les handlers sont filtrés par face et par cover ; un côté peut renvoyer `null`. **[V-C]**

---

## 5. Applied Energistics 2 dans Monifactory

Source : branche `forge/1.20.1`, tête `5a544ce` ; fork MoniLabs `15.4.10-cosmolite.36`. **[V-C]**

### 5.1 Accès au réseau

- `IGrid` s'obtient par `IGridNode.getGrid()`, ou par `GridHelper.getExposedNode(level, pos, side)`. **[V-C]**
- Un nœud doit être hébergé par un **bloc ou une part**. Une entité ne peut pas rejoindre un réseau. **[V-C]**
- `GridHelper.createManagedNode(owner, listener)` crée un nœud possédé par un bloc. **[V-C]**
- Le réseau peut ne pas être chargé : `getGrid()` renvoie `null` avant l'initialisation du nœud. **[V-C]**

### 5.2 Stockage

- `IStorageService.getInventory()` renvoie le `MEStorage` complet. **[V-C]**
- `getCachedInventory()` renvoie un instantané mis à jour au plus une fois par tick, à ne pas modifier. **[V-C]**
- `MEStorage.insert(AEKey, long, Actionable, IActionSource)` et `extract(...)`. **[V-C]**
- Clés : `AEItemKey.of(ItemStack)`, `AEFluidKey`. **[V-C]**

### 5.3 Sécurité

**AE2 1.20.1 n'a plus de système de sécurité.** Le terminal de sécurité et les bits de permission ont été retirés ; aucune vérification de permission dans `NetworkStorage`. Seul `IActionSource` subsiste, sans contrôle. **[V-C]**

**Conséquence [D]** : un acteur non joueur n'est jamais refusé par AE2. L'autorisation doit être portée par Miyabi, ou par un mod de claims (FTB Chunks est présent).

### 5.4 Interface ME et capabilities

`InterfaceLogic.getCapability` n'expose que `GENERIC_INTERNAL_INV` et `STORAGE` (`MEStorage`). Il renvoie vide pour `IItemHandler` et `IFluidHandler`. **[V-C]**

**Conséquence [D]** : on ne peut pas pousser un objet dans une ME Interface avec l'automatisation Forge standard. Il faut parler `MEStorage`.

### 5.5 Artisanat

`ICraftingService` expose `getCraftingFor`, `isCraftable`, `beginCraftingCalculation` (asynchrone, retourne un `Future`), `submitJob` (thread serveur), `getCpus`. **[V-C]**

**Conséquence [D]** : un projet Miyabi peut demander un plan d'artisanat sans bloquer le tick. Le calcul doit être lancé hors tick et le résultat consommé sur le thread serveur.

### 5.6 Limites

- Pas d'API publique pour trouver un réseau par clé de sécurité (elle n'existe plus). **[V-C]**
- Les terminaux sans fil sont internes, pas API. **[V-C]**
- Un nœud doit être créé dans un bloc ; Miyabi aura besoin d'un bloc proxy ou d'un bloc « borne » s'il veut joindre un réseau. **[D]**

---

## 6. Ender IO 6.2.x

- Source set `src/api`, paquet `com.enderio.api.*`. **[V-C]**
- Les machines exposent `IItemHandler`, `IFluidHandler`, `IEnergyStorage` par capability. **[V-C]**
- `IIOConfig.getMode/setMode/cycleMode`, obtenu par `MachineBlockEntity.getIOConfig()`. **[V-C]**
- Les conduits n'exposent que le registre des types et la liste des nœuds : pas de pilotage de la logique de transport. **[V-C]**

**Conséquence [D]** : Ender IO est utilisable au niveau capability et configuration d'I/O. On ne peut pas « programmer » un réseau de conduits depuis Miyabi.

---

## 7. XNet

- XNet est open source, mais son API vit dans **RFToolsBase** : `mcjty.rftoolsbase.api.xnet.*`. **[V-C]**
- `IXNet` permet d'enregistrer des types de canaux et des blocs connectables, et de lire `IWorldBlob`. **[V-C]**
- Aucune API publique trouvée pour lire ou modifier les réglages d'un canal existant. **[V-C]**

**Conséquence [D]** : XNet n'est pas pilotable. Miyabi peut au mieux utiliser les blocs comme des endpoints à capability. XNet étant optionnel dans le pack, il ne doit pas être une dépendance de conception.

---

## 8. Autres systèmes pertinents

| Mod | Statut | Intégration possible |
|---|---|---|
| Thermal (Foundation, Expansion, Innovation) | requis | capabilities standard **[D]** |
| Pipez | requis | capabilities aux extrémités ; pas de contrôle du réseau **[D]** |
| LaserIO UEL | requis en normal, désactivé en expert | capabilities ; pas d'API de pilotage vérifiée **[H]** |
| Modular Routers | optionnel | ne pas cibler **[D]** |
| Compact Machines | optionnel | dimensions imbriquées : attention aux coordonnées **[D]** |
| Create | optionnel | ne pas cibler **[D]** |
| CC:Tweaked | optionnel | ne pas cibler **[D]** |
| Advanced AE | optionnel | ne pas cibler **[D]** |

---

## 9. Progression et modes du pack

| Contrainte | Effet sur Miyabi |
|---|---|
| Progression GregTech par paliers | Un compagnon ne doit pas contourner les paliers (pas de minerai gratuit, pas de recette interdite) |
| Énergie EU native | L'adaptateur GT doit lire EU ; FE n'est qu'un pont |
| Mode hard : paix forcée | Les comportements de combat doivent rester optionnels |
| Mode expert : pas de conversion RF→EU, LaserIO désactivé | Les hypothèses d'énergie et de logistique changent |
| Quêtes FTB | Miyabi ne doit pas valider des quêtes à la place du joueur |

**[V-C]** pour les modes (README), **[D]** pour les conséquences.

**Principe [P]** : Miyabi agit comme un ouvrier, pas comme une triche. Il utilise les machines et les réseaux du joueur, avec les mêmes règles.

---

## 10. Conflits et risques avec TLM

| Sujet | Constat | Preuve |
|---|---|---|
| TLM absent du pack | ajout manuel | manifeste **[V-C]** |
| Curios | présent, 5.14.1 (fichier 6418456) | **[V-W]** |
| KubeJS | pack en build.26, TLM compile contre build.16 | **[V-C]** |
| Mixins TLM | cibles vanilla uniquement | **[V-C]** |
| Mods de performance | ModernFix, BadOptimizations, AllTheLeaks, Smooth Chunk Save, Entity Culling | **[V-W]** |
| Claims | FTB Chunks 2001.3.8 (fichier 8216874) + Architectury 9.2.14, FTB Library 2001.2.13, FTB Teams 2001.3.2 | **[V-W]** |

Aucune preuve de conflit direct. Les risques sont les chevauchements de mixins sur les classes vanilla et les écarts de version des bibliothèques. **Aucun test en jeu n'a été fait.** **[H]**

---

## 11. Performance du serveur

Faits :

- Le pack ajoute `gtopt` pour GT 7.5.3. **[V-W]**
- AE2 met en cache l'inventaire au plus une fois par tick ; `getAvailableStacks()` parcourt les mounts. **[V-C]**
- GT peut vérifier les structures de multiblocs hors thread, sous verrou. **[V-C]**
- TLM profile déjà `maidBrain` et journalise les dépassements. **[V-C]**

**Conséquences [D]** :

1. Interdire les scans de réseau AE2 par tick et par maid.
2. Interdire les scans de blocs autour de chaque maid à chaque tick.
3. Mettre en cache les endpoints technologiques et invalider sur événement ou sur expiration.
4. Borner le nombre de requêtes d'artisanat simultanées.
5. Mesurer avant de fixer un budget.

---

## 12. Matrice de faisabilité

| Capacité | Niveau | Moyen | Limite |
|---|---|---|---|
| Lire un coffre / une machine | direct | `IItemHandler`, `IFluidHandler` | face et cover |
| Insérer / extraire des objets | direct | capability | pas de transaction |
| Gérer les fluides | direct | `IFluidHandler` | idem |
| Lire l'énergie | direct | `IEnergyStorage` ou `IEnergyContainer` | EU natif |
| Lire l'état d'une machine GT | adaptateur | `IWorkable`, `IControllable` | pas de détail de recette complet |
| Activer / désactiver une machine GT | adaptateur | `setWorkingEnabled` | pas de recette forcée |
| Lire un multibloc GT | adaptateur | `isFormed`, `getParts` | lecture seule |
| Stockage AE2 | adaptateur | `MEStorage` via nœud | nécessite un bloc hôte |
| Artisanat AE2 | adaptateur | `ICraftingService` | plan asynchrone, job serveur |
| Pousser dans une ME Interface | **non** | pas de `IItemHandler` | utiliser `MEStorage` |
| Machines Ender IO | direct | capabilities + `IIOConfig` | pas de conduits |
| Réseaux XNet | **non** | API insuffisante | endpoints uniquement |
| Réseaux Pipez / LaserIO | **non vérifié** | pas d'API de pilotage | endpoints uniquement |
| Claims FTB Chunks | adaptateur | API à vérifier | **[H]** |

---

## 13. Conséquences pour l'architecture Miyabi

1. **Le cœur ne dépend d'aucun mod technologique.** Les adaptateurs sont isolés et chargés seulement si le mod est présent.
2. **La capability Forge est le socle.** Elle couvre les coffres, les machines GT, Ender IO et Thermal.
3. **GT demande un adaptateur de lecture et de contrôle limité.** Pas d'accès aux recettes internes.
4. **AE2 demande un adaptateur réseau et un bloc hôte.** Une entité seule ne peut pas joindre un réseau.
5. **AE2 n'offre aucune sécurité en 1.20.1.** Miyabi doit porter sa propre autorisation.
6. **XNet, Pipez et LaserIO ne sont pas pilotables.** Les cibler serait une promesse impossible.
7. **Le pack ne contient pas TLM.** L'installation de référence est « Monifactory + TLM + Miyabi », à valider en R14 (E2). Le pack n'est pas lancé avant.
8. **Les modes hard et expert changent les règles.** La configuration Miyabi doit en tenir compte.

---

## 14. Prototypes pour lever les doutes

| Incertitude | Prototype |
|---|---|
| Monifactory + TLM + Miyabi (validation finale) | R14 |
| Les capabilities GT sont-elles accessibles au runtime 7.5.3 ? | P-04 |
| Peut-on lire l'état d'une machine et l'activer ? | P-04 |
| Peut-on joindre un réseau AE2 avec un bloc proxy ? | P-05 |
| Les performances tiennent-elles avec 20 maids et 3 réseaux AE2 ? | P-06 |
| FTB Chunks 2001.3.8 peut-il refuser une action Miyabi ? | P-10, dans E1 |
| Curios et KubeJS du pack sont-ils binaires-compatibles avec TLM ? | P-00 |

**Statut de cet audit** : sources vérifiées, aucune exécution en jeu, versions 0.14.1 non extraites du zip. Le pack sert de validation finale (DEC-32), pas d'environnement de test quotidien.
