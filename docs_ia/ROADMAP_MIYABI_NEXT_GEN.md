# Roadmap — Miyabi Companion Next Generation

**Version** : 1.7 — 13 décembre 2026
**Cible** : Minecraft 1.20.1, Forge, TLM 1.5.3, Monifactory comme validation finale de référence.
**Statut** : plan proposé. R1, R2 et R3 sont amorcés. G3 est franchie avec réserve le 13 décembre 2026 (DEC-50). R4 est terminée et G4 est franchie avec réserve le 13 décembre 2026 (DEC-51 à DEC-65, S0 monde). R5 est amorcée le 13 décembre 2026 (DEC-66 à DEC-75).

Marqueurs : **[V-C]** vérifié code, **[V-X]** vérifié compilation/exécution, **[D]** déduit, **[H]** hypothèse, **[P]** proposition.

---

## 1. Règles du plan

1. **Une phase, une porte.** Une phase ne passe que si ses critères sont prouvés. Un critère non prouvé est un échec, pas une exception. **[P]**
2. **Le risque d'abord.** Les incertitudes structurantes (TLM seul, capability, tâche, budget, GT, AE2) sont traitées avant les fonctionnalités. Monifactory arrive en validation finale. **[P]**
3. **Aucune fonctionnalité sans test.** Un comportement sans test automatisable reçoit un scénario manuel écrit. **[P]**
4. **Aucun chiffre sans mesure.** Les budgets et les performances sont renseignés après les scénarios de charge. **[P]**
5. **Aucune réduction d'ambition.** Une fonctionnalité difficile devient un prototype ou une phase, pas une suppression. **[P]**
6. **TLM n'est pas modifié.** Une limite de TLM se contourne par un hook officiel, sinon elle devient une décision documentée. **[P]**
7. **Un seul projet Gradle.** Les modules M-00 à M-15 sont des paquets. Un découpage Gradle ne se fait que si un adaptateur l'exige. **[P]**

**Efforts relatifs** : S (petit), M (moyen), L (grand), XL (très grand). Aucune durée calendaire n'est inventée.

---

## 2. Vue des phases

| Phase | Nom | Objectif | Modules | Porte | Effort |
|---|---|---|---|---|---|
| R0 | Fondation vérifiée | Prouver TLM + Miyabi dans l'environnement de dev et fermer les choix | build, M-15 | G0 | M |
| R1 | Amorçage sur l'exemple | Partir de TLMAdditionExample, renommer, épingler 1.5.3, poser les frontières | M-00, M-01 | G1 | M |
| R2 | Profil et identité | Profil durable, capability, miroir d'entité | M-02, M-03 | G2 | L |
| R3 | Tâche et cerveau | Une tâche Miyabi, des comportements insérés, une interface d'accès | M-00, M-08 | G3 | M |
| R4 | Scheduler et budget | File de travail, budget, instrumentation, LOD | M-04, M-15 | G4 | L |
| R5 | Besoins et personnalité | Besoins, traits, humeur, arbitrage utilitaire | M-05 | G5 | L |
| R6 | Actions et compétences | Actions atomiques, métiers, inventaire, post-conditions | M-08, M-10 | G6 | XL |
| R7 | Mémoire et relations | Mémoire bornée, relations, habitudes | M-05, M-03 | G7 | L |
| R8 | Projets HTN | Objectifs, méthodes, contrats, réservations | M-06 | G8 | XL |
| R9 | Coopération et reprise | Plusieurs maids, contremaître, baux, reprise | M-06, M-03 | G9 | L |
| R10 | Autonomie | Initiatives, propositions, consentement | M-05, M-06 | G10 | L |
| R11 | Technologie générique et GT | Capabilities, adaptateur GT, enrôlement, politique | M-09, M-13 | G11 | XL |
| R12 | AE2 et réseaux | Passerelle, stockage, artisanat, claims | M-09, M-13 | G12 | XL |
| R13 | Interface complète | Fiches, projets, mémoire, technologie, trace | M-11, M-12 | G13 | L |
| R14 | Charge et 1.0 | Scénarios, dégradation, documentation, gel de l'API | tous | G14 | XL |

---

## 3. Détail des phases et portes

**Environnements.** R0–R10 et R13 se testent dans **E0**. R11–R12 dans **E1**, avec FTB Chunks pour les claims. R14 dans **E2**. Aucun lancement de Monifactory avant R14. Versions exactes en §6.1. **[P]**

### R0 — Fondation vérifiée et cadrage

**Objectif.** Prouver que TLM 1.5.3 et un addon minimal fonctionnent dans l'environnement de développement, puis figer les choix structurants. Monifactory n'est pas lancé à cette étape.

**Travaux.**

1. Exécuter P-00 en entier.
2. Compiler l'exemple officiel contre TLM 1.5.3.
3. Créer un addon vide, le charger à côté de TLM.
4. Préparer l'instance **E0** : Minecraft 1.20.1, Forge 47.4.28, TLM 1.5.3. Aucune autre dépendance obligatoire. Détail : `MONTAGE_E0_E1.md`.
5. Vérifier le démarrage d'un serveur dédié.
6. Figer le commit TLM et les versions de l'instance.
7. Écrire la checklist de compatibilité Monifactory, sans lancer le pack.
8. Trancher les décisions bloquantes de la fondation : DEC-01 à DEC-05, DEC-13 et DEC-14.

**Porte G0.**

| Critère | Preuve |
|---|---|
| TLM 1.5.3 démarre dans l'instance E0 | journal client + serveur |
| Un addon vide se charge | log `miyabi` |
| L'exemple officiel compile | `BUILD SUCCESSFUL` |
| Aucun crash au démarrage | 2 démarrages consécutifs |
| Versions TLM et Forge figées | hash et numéro |
| Checklist Monifactory écrite | tableau de versions et de risques |
| Décisions structurantes écrites | `DECISIONS_ARCHITECTURALES.md` |

**Risque [H]** : TLM casse avec une bibliothèque du pack. Le risque est découvert en R14. Mitigation : checklist en R0, versions exactes dans E1, durée suffisante pour E2.

---

### R1 — Amorçage sur TLMAdditionExample

**Objectif.** Démarrer depuis l'exemple officiel, le renommer, l'épingler sur TLM 1.5.3 et poser les frontières de paquets.

**Travaux.**

- Copier le squelette : `build.gradle`, `settings.gradle`, wrapper, `mods.toml`, `pack.mcmeta`.
- Renommer l'identité, les paquets et les classes. Supprimer `example`.
- Passer la dépendance TLM à `curse.maven:touhou-little-maid-355044:8061847` (1.5.3).
- Déclarer TLM comme dépendance obligatoire dans `mods.toml`.
- Créer l'arborescence des paquets M-00 à M-15.
- Ajouter la tâche `checkMiyabiBoundaries`.
- Poser les squelettes : configuration, canal réseau, capability.
- Ajouter JUnit 5 et la CI (compilation + tests).
- Conserver l'attribution MIT des fichiers repris.

**Porte G1.**

| Critère | Preuve |
|---|---|
| Build depuis un clone propre | CI verte |
| Compilation contre TLM 1.5.3 | `BUILD SUCCESSFUL`, CI verte |
| Aucune trace de `example` | recherche automatique |
| TLM déclaré et chargé avant Miyabi | `mods.toml` + log |
| Le jeu refuse l'addon sans TLM | message clair, arrêt net (DEC-33) |
| Le jeu charge l'addon avec TLM | log `miyabi` |
| Aucun import TLM hors `bootstrap` | `checkMiyabiBoundaries` |
| Le garde-fou échoue sur une violation | test provoqué |
| Tests du domaine sans Minecraft | JUnit < 30 s |
| Serveur dédié démarre | log serveur |

**État au 12 décembre 2026.** Projet Gradle à la racine : `build.gradle`, `settings.gradle`, `gradle.properties`, wrapper 8.8, `src/main/java/com/miyabi/companion`. L'exemple est renommé : `Miyabi` (@Mod), `bootstrap/MiyabiExtension` (@LittleMaidExtension), paquet `com.miyabi.companion`, mod id `miyabi`. TLM est épinglé sur le fichier 8061847 et déclaré obligatoire dans `mods.toml` (`[1.5,1.6)`). `checkMiyabiBoundaries` est branché sur `check`.

*Preuves [V-X].* `BUILD SUCCESSFUL in 1m 11s`, Gradle 8.8, ForgeGradle 6.0.54, JDK 17.0.21.1. Le jar `build/libs/miyabi-1.20.1-forge-0.1.0-alpha.jar` contient un `mods.toml` avec la dépendance TLM. Le cache Gradle contient `curse.maven/touhou-little-maid-355044/8061847`, SHA-1 `9097a2a5…`, identique au jar vérifié. Une violation provoquée (import TLM dans `core`) fait échouer la tâche avec le code 1 et un message nominatif.

*Arborescence, tests et CI — 12 décembre 2026 [V-X].* 19 paquets de module, chacun avec un `package-info.java`. JUnit 5.10.2 : `PackageLayoutTest`, 2 tests, 0,099 s, 0 échec. `BUILD SUCCESSFUL in 1m 27s`. Parchment est figé sur `1.2.0`. La CI tourne sur GitHub : dépôt `Dreeper160/miyabi-companion`, run 49027849859, succès en 2 minutes.

*P-00, chargement — 12 décembre 2026 [V-X].* Le serveur E0 démarre avec TLM 1.5.3 et le jar Miyabi : `Miyabi Companion 0.1.0-alpha starting`, `Miyabi extension loaded`, `Done (64.068s)`. Le client, lancé par Prism dans la même instance, affiche les deux mêmes lignes. Le monde `New World` est créé, joué deux fois et sauvegardé proprement (`All dimensions are saved`). Sans TLM, Forge refuse le démarrage avec un message explicite. C'est le critère adopté par DEC-33 : message clair, arrêt net. Multijoueur : client Prism connecté au serveur E0 à 22:00:23, déconnecté à 22:00:57, reconnecté à 22:01:07. La reconnexion marche. Le serveur s'arrête proprement par RCON (`All dimensions are saved`).

---

### R2 — Profil et identité

**Objectif.** Un profil durable, indépendant de l'entité, avec une capability d'attachement.

**Travaux.**

- `CompanionProfile` et schéma versionné.
- `SavedData` des profils, écriture groupée.
- Capability `MiyabiProfile` sur `EntityMaid`.
- Miroir léger via `TaskDataKey`.
- Création, chargement, migration, quarantaine.
- Commande de diagnostic.

**Porte G2.**

| Critère | Preuve |
|---|---|
| Profil créé à la première rencontre | test + journal |
| Profil survit à trois redémarrages | VAL-002 |
| Profil survit à la mort et à la restauration TLM | VAL-003 |
| Profil corrompu non bloquant | quarantaine |
| Deux hôtes pour un profil traités | journal |
| 50 profils < 2 % du monde | mesure |

*Tranche 2.1 — 12 décembre 2026 [V-X].* `CompanionProfile` est un `record` immuable : `profileId`, `schemaVersion`, `ownerId`, `hostId` (nul possible), `name` de 1 à 32 caractères. `ProfileSchema` porte la version 1 (DEC-35). Le modèle et les décisions sont décrits dans `docs_ia/DECISIONS_ARCHITECTURALES.md` §8.17. `BUILD SUCCESSFUL in 59s`, 10 tests, 0 échec.

*Tranche 2.2 — 12 décembre 2026 [V-X].* `ProfileCodec` (NBT, lecture sans exception), `MiyabiProfilesData` (`SavedData`, quarantaine des versions futures), capability `MiyabiProfile` avec `ProfileHandle`, attachée aux maids par `bootstrap/MaidProfileCapability`. 25 tests, 0 échec, `checkMiyabiBoundaries : OK`. Attachement en jeu non essayé.

*Miroir TLM — 12 décembre 2026 [V-X].* `MaidProfiles` enregistre la clé `miyabi:profile_id`, crée le profil à `EntityJoinLevelEvent` et le copie dans les données TLM par `setAndSyncData`. Sur E0, quatre maids invoquées ont reçu un profil, `miyabi_profiles.dat` est écrit et le serveur s'arrête proprement. La relecture est maintenant prouvée (tranche 2.3).

*Tranche 2.3 — 12 décembre 2026 [V-X].* Commande `/miyabi profile <cible>`, sortie par `ProfileReport`. La commande a révélé un bug de codec TLM : `TaskDataRegister` exige un `CompoundTag`, pas un texte. Corrigé (DEC-40). Sur E0 : profil, miroir et capability identiques, sauvegarde sans exception, redémarrage avec la même maid et aucune création de profil.

*Tranche 2.4, mort et conflit — 12 décembre 2026 [V-X].* Règle DEC-41. Un profil survit à la mort de sa maid. Une maid qui porte le miroir d'un profil dont l'hôte est mort le reprend. Une maid qui porte le miroir d'un profil tenu par une maid vivante reçoit un profil neuf, et un avertissement est écrit. Testé sur E0 : profil repris après `/kill` et après `/damage`, conflit journalisé, redémarrage avec deux profils distincts. Restent la restauration par le film et l'autel TLM, et la mesure des 50 profils.

*Course au chargement — 12 décembre 2026 [V-X].* Une maid tuée puis sauvegardée dans le même tick revenait un instant et reprenait le profil. `MaidProfiles.isLive` ignore maintenant les maids mortes ou retirées (DEC-42). Reproduit sur E0 : mort, sauvegarde immédiate, redémarrage, aucune reprise par la maid morte ; la restauration normale marche encore.

**État de G2 au 12 décembre 2026.** Prouvés : création à la première rencontre, profil stable sur plusieurs redémarrages, survie à la mort et reprise, conflit de deux hôtes journalisé, quarantaine testée unitairement. Restent : la restauration par le film TLM, la mesure `50 profils < 2 % du monde`, et la synchronisation côté client.

---

### R3 — Tâche et cerveau

**Objectif.** Une tâche Miyabi visible, des comportements insérés, une interface d'accès.

**Travaux.**

- `IMaidTask` `miyabi:companion`.
- `IExtraMaidBrain` : un comportement core, un work, un idle.
- Bouton dans l'interface TLM via `MaidContainerGuiEvent.Init`.
- Interaction avec un objet Miyabi.
- Aucune décision : seulement un état « présent ».

**Porte G3.**

| Critère | Preuve |
|---|---|
| La tâche apparaît et s'active | capture |
| Les comportements ne cassent pas TLM | 1 h de jeu |
| Le retour aux tâches TLM fonctionne | test manuel |
| Le bouton ouvre l'écran Miyabi | capture |
| Aucun comportement hors activité | trace |

**État de G3 au 13 décembre 2026.** Franchie avec réserve.

- Prouvés : la tâche est enregistrée et apparaît dans la liste des 22 tâches ; l'affectation et le retour passent par `/miyabi task` sur E0. Le bouton, l'écran compact et le retour par `Échap` sont confirmés par l'utilisateur. Le jeton ouvre la fiche et le clic ne passe pas à TLM, confirmé par l'utilisateur.
- Partiel : un essai serveur de 4 minutes (01:49–01:52) avec une maid sur `miyabi:companion` donne 20 TPS et aucune exception Miyabi. Une seule erreur, connue : table Patchouli absente.
- Réserves : la session d'une heure n'a pas eu lieu (DEC-50) ; la sélection de la tâche depuis la liste TLM et le refus au-delà de 8 blocs ne sont pas testés. La trace des démarrages hors activité est livrée en R4 (DEC-51) : la réserve correspondante est levée.

*Tranche 3.3 — 13 décembre 2026 [V-X].* `MaidBrain` ajoute `Presence` aux activités core, work et idle (DEC-48). Le comportement est inerte, priorité 50, et ne démarre que sur la tâche `miyabi:companion`. Objet `miyabi:companion_token` : clic droit sur une entité à 8 blocs ou moins, message `OpenProfile`, ouverture de la fiche (DEC-49). Aucun onglet créatif, l'objet s'obtient par `/give`. Compilation, 37 tests et frontières OK. En jeu : jeton confirmé, essai serveur court sans erreur, heure non mesurée (DEC-50).

*Tranche 3.2 — 13 décembre 2026 [V-X].* Bouton `Miyabi` ajouté par `MaidContainerGuiEvent.Init`, sous le panneau TLM (`topPos + 260`). Il ouvre `client/ProfileScreen`, qui demande la fiche par le canal `miyabi:main` (protocole 2) et affiche les champs en forme compacte : identifiants courts, nom de la maid, nom du propriétaire, tâche. Le serveur répond en lecture seule, refuse une cible qui n'est pas une maid ou qui est à plus de 8 blocs, et accepte les clients sans Miyabi (DEC-44 à DEC-47). `Échap` demande la réouverture de la fiche TLM par `EntityMaid.openMaidGui`. Compilation, 37 tests, frontières OK ; serveur E0 démarre avec le canal. Confirmé par l'utilisateur : le bouton, son placement, l'écran compact et le retour à la fiche TLM fonctionnent. Restent le refus au-delà de 8 blocs et la session d'une heure. G3 n'est pas encore franchie.

*Tranche 3.1 — 12 décembre 2026 [V-X].* Tâche `miyabi:companion` enregistrée par `addMaidTask`, icône livre écrit, son ambiant vide. `createBrainTasks` rend un comportement de présence, priorité 10, qui démarre et rend la main dans le même tick, et seulement pour cette tâche. `/miyabi task <cible> [<id>]` lit ou affecte la tâche ; `/miyabi tasks` liste les tâches. Sur E0 : `miyabi:companion` présent dans les 22 tâches, affectation et retour à `touhou_little_maid:idle` sans erreur, tâche conservée après deux redémarrages, profil `ed5f28a3` inchangé. `List.of` était immuable alors que TLM ajoute ses comportements à la liste : `setTask` levait `UnsupportedOperationException` (DEC-43). Restent le bouton d'interface, l'écran Miyabi et le test d'une heure.

---

### R4 — Scheduler et budget

**Objectif.** Un ordonnanceur central borné, mesuré, avec report.

**Travaux.**

- File de travaux, priorités, échéances.
- Budget par tick, compteurs, histogrammes.
- Aléa déterministe par profil.
- LOD : plein, réduit, dormant.
- Commande de banc d'essai.

**Porte G4.**

| Critère | Preuve |
|---|---|
| Aucun travail perdu après report | test — report puis exécution au tick suivant, DEC-61 |
| Budget respecté sur 10 000 ticks | VAL-004 — S0, 0 dépassement, 11 travaux reportés |
| Aucune décision hors thread serveur | soumission et exécution refusent un autre thread, DEC-62 |
| LOD réduit mesurable | rapport — tranche 4.3, réduit 11 fois moins de temps |
| Scénario S0 reproductible | VAL-005 — banc identique, S0 monde 12 069 ticks |

*Tranche 4.1 — instrumentation — 13 décembre 2026 [V-X].* `sim/BrainCounters` compte les contrôles, les refus, les démarrages et les violations par activité. `sim/TickMeter` garde 256 échantillons et donne moyenne, p95 et maximum. `tools/MiyabiTick` mesure le tick serveur de START à END. `/miyabi stats` affiche tout, `/miyabi stats reset` remet à zéro. Sur E0 : 0 maid, compteurs à zéro ; une maid en idle donne 133 contrôles et 133 refus, 0 démarrage ; la même maid en `miyabi:companion` donne 130 démarrages et 0 violation. Tick serveur : moyenne 3,99 ms, p95 10,27 ms, max 40,78 ms. Un démarrage de `Presence` coûte 0,002 ms au maximum. 50 tests, 0 échec, frontières OK. G4 reste ouverte.

*Tranche 4.2 — file et budget — 13 décembre 2026 [V-X].* `sim/WorkQueue` garde 1024 travaux, triés par priorité puis par arrivée, avec échéance en tick. `sim/WorkScheduler` exécute la file dans un budget de 1 ms par tick, reporte le reste et compte les ticks saturés, les échecs et les expirations. Le planificateur tourne à la fin du tick serveur, avant l'échantillon de durée, et refuse un autre thread. `/miyabi work <n>` remplit la file ; `/miyabi stats` montre la file et le budget. Sur E0 : 500 travaux exécutés en 3 ticks saturés ; deux lots de 1024, 2548 travaux au total, 0 rejeté, 6 ticks saturés. 59 tests, 0 échec, frontières OK.

*Tranche 4.3 — LOD — 13 décembre 2026 [V-X].* `sim/Lod` définit plein, réduit et dormant par la distance au joueur le plus proche (32 et 128 blocs). La cadence est de 1, 8 et 200 ticks, décalée par identifiant de maid. `/miyabi lod <mode>` force un niveau pour l'essai ; `auto` rend la main à la distance. `sim/LodCounters` mesure vus, travaux et temps par mode. Sur E0, fenêtres de 10 s : plein 220 travaux et 0,903 ms ; réduit 31 travaux et 0,079 ms après chauffe ; dormant 1 travail en 5 s. Le réduit coûte 11 fois moins de temps et 7 fois moins de travaux. 68 tests, 0 échec, frontières OK.

*Tranche 4.4 — budget réglable et S0 — 13 décembre 2026 [V-X].* `/miyabi budget <ms>` règle le budget de 0 à 50 ms, en mémoire. `sim/ScenarioS0` simule 10 000 ticks hors horloge réelle : 1 travail de 0,1 ms par tick, rafale de 20 tous les 20 ticks, tick de 50 ms. `/miyabi bench s0 [ticks]` affiche le rapport. Sur E0 à 1 ms : 20 000 soumis, 19 989 exécutés, 11 en file, 0 rejeté, 0 dépassement, 999 ticks saturés. Deux passages identiques. À 2 ms : 19 999 exécutés, 500 saturés. À 0 ms sur 1 000 ticks : 0 exécuté, file maximale 2 000. 74 tests, 0 échec, frontières OK.

*Tranche 4.5 — file réelle et configuration — 13 décembre 2026 [V-X].* `Presence` soumet maintenant son travail à la file, priorité 10, 5 ou 1 selon le LOD et échéance de 20 ticks. La file vieillit les travaux d'un point par 20 ticks. La soumission et l'exécution refusent un autre thread. Chaque travail est chronométré et rangé dans quatre tranches. Le budget vit dans `config/miyabi-common.toml` (`budgetMs`, 0 à 50). `sim/ProfileRandom` donne un aléa déterministe par profil. Sur E0 : plein 8 s, 171 travaux soumis et exécutés, moyenne 0,012 ms ; budget 0, 297 travaux en attente ; retour à 1 ms, 341 expirés et 86 exécutés. 87 tests, 0 échec, frontières OK. Revue à œil neuf : garde de thread rendue intrinsèque et volatile, file vidée à l'arrêt du serveur, configuration déplacée dans `bootstrap`, test de famine daté, test de capacité pleine.

*Tranche 4.6 — S0 monde — 13 décembre 2026 [V-X].* Monde neuf `s0`, graine 424242, flat, sans structure, sans créature, difficulté peaceful, view et simulation 10. 602 s, 12 069 ticks, 0 maid au départ et à la fin. Tick serveur : moyenne 1,278 ms, p95 2,153 ms, maximum 142,450 ms. TPS 20,000. File vide, budget inutilisé. Comparé au banc : le banc mesure la capacité (20 000 travaux, 999 ticks saturés), le monde mesure la base (1,278 ms par tick). Deux erreurs de démarrage sans effet : preset flat sans `layers`, table Patchouli.

**État de G4 au 13 décembre 2026. Franchie avec réserve.** Preuves : report puis exécution, budget tenu sur 10 000 ticks, garde de thread, LOD mesuré, S0 reproductible. Réserves : travail de `Presence` encore mince, persistance de la file non décidée, S0 monde mesuré une fois.

---

### R5 — Besoins et personnalité

**Objectif.** Des compagnons différents, explicables.

**Travaux.**

- Besoins, décroissance, seuils.
- Six traits, préférences, aversions.
- Humeur dérivée.
- Arbitrage utilitaire, hystérésis, engagement.
- Trace de décision lisible.

**Porte G5.**

| Critère | Preuve |
|---|---|
| Quatre maids réagissent différemment | VAL-006 |
| Aucune oscillation sur 100 cycles | test |
| Toute décision a une explication | commande |
| Un besoin critique n'est jamais ignoré | test |
| Mode sans besoins sans rupture | test |

*Évaluation de G5 — 13 décembre 2026 [V-X].* Non franchie : seul VAL-006, l'observation par un tiers, reste à exécuter. Les quatre autres critères sont couverts par des tests et des commandes. Protocole d'observation : `PROTOCOLE_VAL-006.md`. Quatre maids invoquées sur E0, quatre profils distincts : `5d721112` (préfère se reposer, évite manger), `9f6736e4` (préfère manger, évite parler), `3abd2e9f` (préfère parler, évite travailler), `d652aee6` (préfère parler, évite se poser). Les traits, les goûts et le focus diffèrent dès le premier tick.

Les deux ruptures sous seuil des profils `5d721112` et `9f6736e4` venaient d'un défaut de l'arbitre : il classait par score seul, donc un besoin critique pouvait perdre contre un besoin non critique mieux noté. Les goûts ne faisaient que changer l'ordre des scores. Correction (DEC-76) : tout besoin critique passe avant les besoins non critiques, puis le score décide entre critiques. Le maintien de 40 ticks reste. Après correction, 100 cycles par profil réel : moyennes 212, 212, 208 et 210 ticks ; minimum 49, 40, 54 et 133 ; maximum 341, 368, 399 et 388 ; 0 épisode sous 20 ticks ; 0 rupture sur les quatre profils.

Le mode sans besoins (D-09, DEC-77) existe : la clé `needsEnabled` de la configuration commune le règle, `/miyabi mind` l'affiche, et `/miyabi bench mind` rend 0 changement et 0 rupture sur 20 000 ticks. Toute décision affiche son score, sa raison et sa trace. 138 tests, 0 échec.

Vérifié en jeu sur E0 avec le nouveau jar : quatre profils (`5d2442f1`, `7ae776e1`, `0ab8695e`, `c5343e5a`), 100 cycles chacun, moyennes 211, 208, 214 et 210 ticks, 0 rupture sous seuil. Avec `needsEnabled = false` et un redémarrage, le profil `5d2442f1` affiche `mode : sans besoins`, garde le focus « se reposer » (score 0, trace à 1 changement) après 10 s, et `/miyabi bench mind 100` rend « aucun changement », 0 rupture sur 20 000 ticks. La correction de l'abonnement de configuration (bus du mod) était nécessaire : la clé n'était jamais lue.

*Tranche 5.2 — seuils, goûts, mémoire et mesure — 13 décembre 2026 [V-X].* Seuils par besoin (énergie 20/35, satiété 20/30, social 15/30, purpose 25/40, confort 15/30) et maintien critique de 40 ticks. Une intention préférée (+10 %) et une évitée (-10 %) viennent du profil. Les besoins sont sauvegardés dans `miyabi_minds.dat`, toutes les 600 ticks et à l'arrêt ; au redémarrage la satiété est repartie de 8,2 au lieu du tirage initial 85,5. L'écriture fusionne l'instantané avec les besoins déjà sauvegardés et ignore un instantané vide : les profils non chargés gardent leur état. La trace garde 64 changements de focus. `/miyabi bench mind` prépare G5 : 100 cycles, moyenne 211 ticks, minimum 40, 0 épisode court, 0 rupture sous seuil. 131 tests, 0 échec. G5 n'est pas franchie.

*Tranche 5.1 — besoins, traits et arbitrage — 13 décembre 2026 [V-X].* `mind/Needs` porte cinq besoins de 0 à 100 (énergie, satiété, social, purpose, confort), avec une décroissance de 4 à 10 points par heure de jeu. `mind/Traits` tire six axes de 0 à 1 du profil. L'humeur est calculée de -100 à +100. `mind/UtilityArbiter` choisit une intention par urgence × poids, avec une marge de 5 %, un engagement de 200 ticks et un seuil critique de 20. Le score du focus est recalculé à chaque décision et tout besoin sous 20 casse l'engagement. Le travail de `Presence` fait avancer l'esprit dans la file et le budget de R4. `/miyabi mind <cible>` affiche besoins, traits, humeur et focus. Sur E0 : décroissance visible en 10 s, humeur 65 puis 62, 1236 travaux exécutés. Après la revue : esprit à 0,017 ms de moyenne à état stable, 1 travail au-delà de 1 ms sur 1236 (pause du thread), 107 tests, 0 échec, frontières OK. G5 n'est pas franchie.

---

### R6 — Actions et compétences

**Objectif.** Agir sur le monde, avec des métiers et des post-conditions.

**Travaux.**

- Actions atomiques : déplacer, poser, casser, utiliser, insérer, extraire.
- Vérification avant/après.
- Métiers et compétences en datapack.
- Inventaire, équipement, outils.
- Échecs typés.

**Porte G6.**

| Critère | Preuve |
|---|---|
| Un métier complet sans toucher au cœur | P-10 |
| Aucun double prélèvement en contention | test |
| Une action déclarée est vérifiée | test |
| Un outil cassé est remplacé ou l'action échoue | test |
| Un garde ne poursuit pas au-delà de sa zone | scénario |

---

### R7 — Mémoire et relations

**Objectif.** Un passé utile, borné, non intrusif.

**Travaux.**

- Mémoire épisodique, sémantique, procédurale.
- Relations joueur et maids.
- Purge et bornes.
- Interface de consultation.
- Règles de confidentialité.

**Porte G7.**

| Critère | Preuve |
|---|---|
| Mémoire sous budget à 20 h simulées | VAL-007 |
| Un fait oublié n'est plus utilisé | test |
| Une relation évolue de façon lisible | capture |
| Un souvenir survit au redémarrage | VAL-008 |
| Un tiers ne voit pas la mémoire détaillée | test de permission |

---

### R8 — Projets HTN

**Objectif.** Un projet mono-agent, décomposé, réservé, vérifié.

**Travaux.**

- Format de projet et de méthode.
- Décomposition bornée.
- Contrats et baux.
- Attribution.
- Post-conditions.
- Journal de projet.

**Porte G8.**

| Critère | Preuve |
|---|---|
| Un chantier de 200 blocs aboutit | VAL-009 |
| Un plan de 200 tâches reste sous seuil | VAL-010 |
| Aucune réservation orpheline | test |
| Un contrat sans candidat alerte | scénario |
| L'achèvement est vérifié, pas déclaré | test |

---

### R9 — Coopération et reprise

**Objectif.** Plusieurs maids, un chantier, zéro double consommation.

**Travaux.**

- Rôles et contremaître.
- Tableau noir.
- Réattribution.
- Reprise après crash et déconnexion.
- Baux et expiration.

**Porte G9.**

| Critère | Preuve |
|---|---|
| Trois maids terminent un chantier | VAL-011 |
| Un projet survit à la perte d'un participant | VAL-012 |
| Un projet survit à un redémarrage en cours | VAL-013 |
| Aucune double consommation | test |
| Aucune fuite de bail sur 1 h | test |

---

### R10 — Autonomie

**Objectif.** Prendre l'initiative sans devenir intrusif.

**Travaux.**

- Détection d'occasion.
- Propositions, acceptation, refus.
- Micro-projets.
- Cooldown et anti-répétition.
- Mode pacifique.

**Porte G10.**

| Critère | Preuve |
|---|---|
| Un groupe inactif propose une activité pertinente | VAL-014 |
| Aucune proposition répétée sans délai | test |
| Aucun micro-projet destructif | revue |
| Le refus n'a pas de conséquence punitive | test |
| Le mode sans autonomie désactive tout | test |

---

### R11 — Technologie générique et GT

**Objectif.** Lire et agir sur l'industrie, sans dépendance dure.

**Travaux.**

- API de capacités, endpoints, transactions.
- Adaptateur Forge.
- Adaptateur GTCEu 7.5.3.
- Enrôlement et politique.
- Journal d'actions.

**Porte G11.**

| Critère | Preuve |
|---|---|
| Lire un coffre, une machine, un réservoir | test |
| Alimenter et vider une machine GT | VAL-015 |
| Lire progression, énergie, maintenance | VAL-016 |
| Activer / désactiver | VAL-017 |
| Endpoint non enrôlé refusé | test |
| Aucun accès hors claim | P-10 |
| Aucun import GT dans le cœur | règle de build |

---

### R12 — AE2 et réseaux

**Objectif.** Participer à un réseau ME, avec des règles.

**Travaux.**

- Bloc passerelle ou hôte AE2.
- Lecture d'inventaire, insertion, extraction.
- Demande d'artisanat asynchrone.
- Politique par réseau.
- Surveillance de stock.

**Porte G12.**

| Critère | Preuve |
|---|---|
| Le réseau est joint | VAL-018 |
| L'inventaire est lu sans lag | mesure |
| Une insertion et une extraction aboutissent | test |
| Un plan d'artisanat aboutit sans bloquer le tick | VAL-019 |
| Un réseau non enrôlé est refusé | test |
| Aucune action hors claim | test |

---

### R13 — Interface complète

**Objectif.** Tout piloter sans commande.

**Travaux.**

- Écran fiche, projets, mémoire, technologie.
- Pagination et limites de payload.
- Permissions.
- Traductions.
- Accessibilité clavier.

**Porte G13.**

| Critère | Preuve |
|---|---|
| Toutes les actions de gestion existent sans commande | parcours |
| « Pourquoi il agit » trouvé en < 15 s | test utilisateur |
| Aucun panneau au-delà de la limite | test |
| Aucune clé manquante | inventaire |
| Un joueur non propriétaire ne voit rien | test |

---

### R14 — Charge, dégradation, 1.0

**Objectif.** Tenir la charge, documenter, geler l'API.

**Travaux.**

- Scénarios S0–S5.
- Réglage du budget.
- Dégradation ordonnée.
- Validation finale dans Monifactory complet (E2).
- Documentation et NOTICE.
- Gel de l'API.

**Porte G14.**

| Critère | Preuve |
|---|---|
| S3 sous l'enveloppe mesurée | VAL-020 |
| S4 dégrade sans perte | VAL-021 |
| Aucun pic non borné | rapport |
| Deux maisonnées sur un serveur | VAL-024 |
| Aucune erreur bloquante sur 2 h | VAL-025 |
| Monifactory + TLM + Miyabi démarrent et tournent 1 h | VAL-026 |
| Licences et attributions complètes | NOTICE |

---

## 4. Prototypes

| Id | Question | Étapes | Sortie |
|---|---|---|---|
| P-00 | TLM + addon dans l'instance E0 | 11 étapes : build, client, serveur, maid, interaction, sauvegarde, rechargement, reconnexion, logs, versions, décision | VAL-001 |
| P-01 | Identité et persistance | capability, profil, mort, restauration, redémarrage | VAL-002/003 |
| P-02 | Tâche Miyabi et cerveau | tâche, comportements, retour TLM | VAL-006 |
| P-03 | Scheduler | file, budget, 10/20/40 maids | VAL-004/005 |
| P-04 | GT | lecture, activation, transfert | VAL-015/016/017 |
| P-05 | AE2 | hôte, inventaire, insertion, artisanat | VAL-018/019 |
| P-06 | Charge | S2–S4, mémoire, sauvegarde | VAL-020/021 |
| P-07 | Reprise | crash, redémarrage, idempotence | VAL-013 |
| P-08 | Sauvegardes TLM | restauration, conflit de profil | VAL-003 |
| P-09 | Interface | bouton, écran, pagination | VAL-023 |
| P-10 | Permissions | claims, enrôlement, refus, dans E1 avec FTB Chunks | VAL-024 |
| P-11 | Transactions | simulation, partiel, rollback | VAL-015 |

**Règle [P]** : un prototype est un programme de test, pas une fonctionnalité. Il est jetable.

### 4.1 Registre des validations

Toutes les entrées sont **prévues**. Aucune n'est renseignée à ce jour.

| Id | Ce qui est prouvé | Phase |
|---|---|---|
| VAL-001 | TLM + addon démarrent dans l'instance E0 | R0 |
| VAL-002 | Un profil survit à trois redémarrages | R2 |
| VAL-003 | Un profil survit à la mort et à la restauration TLM | R2 |
| VAL-004 | Le budget est tenu sur 10 000 ticks | R4 |
| VAL-005 | Le scénario S0 est reproductible | R4 |
| VAL-006 | Quatre maids se comportent différemment | R5 |
| VAL-007 | La mémoire reste sous budget à 20 h | R7 |
| VAL-008 | Un souvenir survit au redémarrage | R7 |
| VAL-009 | Un chantier de 200 blocs aboutit | R8 |
| VAL-010 | Un plan de 200 tâches reste sous seuil | R8 |
| VAL-011 | Trois maids terminent un chantier | R9 |
| VAL-012 | Un projet survit à la perte d'un participant | R9 |
| VAL-013 | Un projet survit à un redémarrage en cours | R9 |
| VAL-014 | Un groupe inactif propose une activité pertinente | R10 |
| VAL-015 | Alimenter et vider une machine GT | R11 |
| VAL-016 | Lire progression, énergie et maintenance | R11 |
| VAL-017 | Activer et désactiver une machine GT | R11 |
| VAL-018 | Un réseau AE2 est joint | R12 |
| VAL-019 | Un plan d'artisanat AE2 aboutit sans bloquer le tick | R12 |
| VAL-020 | S3 respecte l'enveloppe mesurée | R14 |
| VAL-021 | S4 dégrade sans perte de travail | R14 |
| VAL-022 | Un joueur trouve « pourquoi il agit » en < 15 s | R13 |
| VAL-023 | Le bouton, l'écran et la pagination fonctionnent | R13 |
| VAL-024 | Les claims et les permissions refusent une action | R13/R14 |
| VAL-025 | Aucune erreur bloquante sur 2 h | R14 |
| VAL-026 | Monifactory + TLM + Miyabi démarrent et tournent 1 h | R14 |

---

## 5. Jalons de jeu

| Jalon | Après | Ce que le joueur voit | Preuve |
|---|---|---|---|
| M1 | R3 | Invoquer, activer Miyabi, ouvrir sa fiche, redémarrer | capture + journal |
| M2 | R6 | Quatre maids différents, un métier complet | traces |
| M3 | R9 | Trois maids terminent un chantier de 200 blocs | chronologie |
| M4 | R12 | Une ligne GT alimentée, un craft AE2 demandé | captures |
| M5 | R13 | Tout se pilote depuis l'interface | parcours |
| M6 | R14 | 20 maids, 2 réseaux, 2 h sans erreur, dans Monifactory | rapport de charge |

---

## 6. Tests

### 6.1 Environnements

| Id | Contenu | Usage |
|---|---|---|
| E0 | Minecraft 1.20.1 + Forge 47.4.28 + TLM 1.5.3 | R0–R10, R13 |
| E1 | E0 + GTCEu 7.5.3 ou AE2 15.4.x + FTB Chunks 2001.3.8, FTB Library 2001.2.13, FTB Teams 2001.3.2, Architectury 9.2.14 | R11–R12 |
| E2 | Monifactory complet + TLM + Miyabi | R14 uniquement |

TLM 1.5.3 ne déclare que Forge et Minecraft comme dépendances obligatoires. Curios reste optionnel. FTB Chunks exige sa chaîne complète : les quatre mods sont obligatoires dans E1. Le montage complet est dans `MONTAGE_E0_E1.md`. Le protocole de test des claims pour G11 et G12 est dans `PROTOCOLE_CLAIMS_E1.md`.

Aucun lancement de Monifactory avant R14. Un adaptateur se teste dans E1 avec la version exacte du pack, pas dans le pack. **[P]**

### 6.2 Niveaux

| Niveau | Outil | Portée | Fréquence |
|---|---|---|---|
| Unitaire | JUnit | domaine pur : arbitrage, HTN, baux, migrations | chaque commit |
| Intégration | GameTest Forge | tâche, cerveau, capability | chaque PR |
| Adaptateur | faux endpoints | transactions, refus, timeouts | chaque PR |
| Charge | banc M-15 | S0–S5, dans E0/E1 | chaque jalon |
| Manuel | E0/E1 | TLM, GUI, sauvegarde | chaque porte |
| Acceptation | E2 | pack complet | R14 |

**Règle [P]** : un test qui dort plus de 100 ms n'est pas un test unitaire.

---

## 7. Replanification

| Événement | Réaction |
|---|---|
| TLM change d'API | geler la version, adapter M-00, test de compilation |
| Le pack change de version | relancer la validation finale R14, pas P-00 |
| GT change d'API | désactiver l'adaptateur, ouvrir un correctif |
| AE2 change de version | vérifier le fork, tester la passerelle |
| Le budget n'est pas tenu | dégrader, mesurer, réduire la portée des décisions, pas la vision |
| Un prototype échoue | documenter l'échec, proposer une alternative, ne pas masquer |

---

## 8. Couverture des ambitions

| Ambition | Phase | Statut |
|---|---|---|
| Profil source de vérité | R2 | planifié |
| Besoins et personnalité | R5 | planifié |
| Mémoire et relations | R7 | planifié |
| Compétences et métiers | R6 | planifié |
| Projets collectifs | R8–R9 | planifié |
| Autonomie | R10 | planifié |
| Technologie GT | R11 | planifié |
| AE2 | R12 | planifié |
| Interface complète | R13 | planifié |
| Performance | R4, R14 | planifié |
| Multijoueur et permissions | R13, R14 | planifié |
| API publique | R14 | planifié |

Aucune ambition n'est retirée. Les plus difficiles ont un prototype avant leur phase.

---

## 9. Risques du plan

| Risque | Phase | Effet | Réduction |
|---|---|---|---|
| TLM incompatible avec le pack | R0 | arrêt | P-00, versions figées |
| API TLM instable | toutes | retards | M-00 isolé, tests de compilation |
| Budget insuffisant | R4 | dégradation | mesure, LOD |
| GT trop fermé | R11 | contrôle limité | capacités + `IControllable` |
| AE2 fork | R12 | adaptateur cassé | test binaire, repli |
| Contournement de progression | R11–R12 | triche | politique de mode |
| Mémoire qui fuit | R7, R14 | lag | bornes, purge |
| Interface trop lourde | R13 | bande passante | pagination |
| Intégration tardive au pack | R14 | découverte tardive | checklist R0, E1 aux versions du pack, durée E2 suffisante |

---

**Statut** : roadmap proposée, non approuvée. Les portes sont des obligations, pas des suggestions.
