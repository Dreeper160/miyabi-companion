# Décisions architecturales — Miyabi Companion Next Generation

**Version** : 1.33 — 13 décembre 2026
**Cible** : Minecraft 1.20.1, Forge, TLM 1.5.3, Monifactory.
**Statut global** : toutes les décisions sont **proposées**. Aucune n'est acceptée. Les décisions marquées « bloquante » doivent être tranchées avant la phase indiquée.

Marqueurs : **[V-C]** vérifié code, **[V-X]** vérifié compilation/exécution, **[D]** déduit, **[H]** hypothèse, **[P]** proposition.

---

## 0. Méthode

Chaque décision suit le même format :

- **Contexte** : le problème et les faits vérifiés.
- **Choix** : ce qui est proposé.
- **Alternatives** : ce qui est écarté.
- **Justification** : pourquoi ce choix, avec les faits.
- **Conséquences** : ce que cela impose.
- **Vérification** : le prototype ou le test qui confirme.
- **Statut** : proposé, accepté, refusé, remplacé.

Une décision n'est acceptée que par le porteur du projet, avec une date. Une décision non vérifiée reste une hypothèse, même si elle est acceptée.

---

## 1. Index

| Id | Décision | Classe | Phase |
|---|---|---|---|
| DEC-01 | Addon de TLM, pas fork | bloquante | R0 |
| DEC-02 | Étendre `EntityMaid`, pas créer une entité | bloquante | R0 |
| DEC-03 | Une seule tâche TLM | bloquante | R0 |
| DEC-04 | Réutiliser le cerveau TLM | structurelle | R0 |
| DEC-05 | Profil source de vérité | bloquante | R0 |
| DEC-06 | Capability sur `EntityMaid` | structurelle | R2 |
| DEC-07 | Un seul arbitre | structurelle | R5 |
| DEC-08 | Triade HTN / Utility / BT | structurelle | R5 |
| DEC-09 | Mémoire bornée et typée | structurelle | R7 |
| DEC-10 | Projets = contrats + baux | structurelle | R8 |
| DEC-11 | Contremaître élu | structurelle | R9 |
| DEC-12 | Autonomie par proposition | produit | R10 |
| DEC-13 | Scheduler central, thread serveur | bloquante | R4 |
| DEC-14 | Budget mesuré, jamais inventé | bloquante | R4 |
| DEC-15 | Dégradation ordonnée | structurelle | R14 |
| DEC-16 | Trois niveaux de LOD | structurelle | R4 |
| DEC-17 | Aucune simulation hors ligne | structurelle | R2 |
| DEC-18 | API par capacités + adaptateurs | bloquante | R11 |
| DEC-19 | GT limité à l'API publique | technique | R11 |
| DEC-20 | AE2 via bloc hôte et `MEStorage` | technique | R12 |
| DEC-21 | Autorisation portée par Miyabi | sécurité | R11 |
| DEC-22 | Pas de pilotage XNet/Pipez/LaserIO | technique | R11 |
| DEC-23 | Dépendances optionnelles isolées | technique | R1 |
| DEC-24 | Canal réseau Miyabi | technique | R13 |
| DEC-25 | Journal et idempotence | structurelle | R8 |
| DEC-26 | Propriétaire et permissions | sécurité | R13 |
| DEC-27 | Assets originaux seulement | licence | R1 |
| DEC-28 | Contenu en datapack | produit | R6 |
| DEC-29 | Monifactory = validation finale | produit | R14 |
| DEC-30 | API versionnée | produit | R14 |
| DEC-31 | TLMAdditionExample comme base de départ | fondation | R1 |
| DEC-32 | Tests de développement hors Monifactory | méthode | R0 |

---

## 2. Fondation

### DEC-01 — Addon de TLM, pas fork

**Contexte.** TLM est sous MIT pour le code et CC BY-NC-SA pour les assets. Le code fait 1 488 fichiers, sans tests. Le pack ne contient pas TLM.

**Choix.** Miyabi est un mod séparé, dépendant de `touhou_little_maid` à l'exécution, qui utilise `@LittleMaidExtension` et les événements.

**Alternatives.** Fork de TLM ; portage autonome ; remplacement de l'entité.

**Justification.** Le fork oblige à maintenir 1 488 fichiers, les mixins et les modèles. Il interdit de suivre les mises à jour de TLM. L'addon garde la fondation maintenue par amont et limite la surface de code Miyabi. **[D]**

**Conséquences.** Toute limite de TLM devient une décision, pas un patch. Une rupture d'API TLM oblige à adapter M-00.

**Vérification.** P-00 : compilation et chargement avec TLM 1.5.3.

**Statut.** Proposé, bloquant.

### DEC-02 — Étendre `EntityMaid`, pas créer une entité

**Contexte.** Les tâches, le cerveau, la navigation, l'inventaire, l'interface et les sauvegardes TLM sont liés à `EntityMaid`. **[V-C]**

**Choix.** Miyabi s'attache à l'entité existante. Aucun nouveau type d'entité.

**Alternatives.** Sous-classe d'`EntityMaid` ; entité indépendante.

**Justification.** Une entité indépendante réimplémente le cycle de vie, la navigation, l'inventaire, le rendu et les sauvegardes. Une sous-classe reste dépendante des casts et des constructeurs internes. L'attachement est le chemin le moins coûteux et le plus réversible. **[D]**

**Conséquences.** L'identité durable vit dans un profil séparé (DEC-05). Le rendu passe par les couches TLM.

**Vérification.** P-01 : capability et persistance sur une maid réelle.

**Statut.** Proposé, bloquant.

### DEC-03 — Une seule tâche TLM

**Contexte.** TLM n'a qu'une tâche active ; `setTask` réenregistre le cerveau. **[V-C]**

**Choix.** Une tâche `miyabi:companion`, avec un arbitrage interne.

**Alternatives.** Une tâche par métier ; une tâche par projet ; une activité dédiée.

**Justification.** Une tâche par métier force des `refreshBrain` fréquents, change l'icône et empêche la coopération. Une activité dédiée est impossible sans mixin (DEC-04). La tâche unique est le seul point d'entrée officiel. **[V-C]** + **[D]**

**Conséquences.** Toute la diversité vient des comportements et du profil, pas des tâches.

**Vérification.** P-02.

**Statut.** Proposé, bloquant.

### DEC-04 — Réutiliser le cerveau TLM

**Contexte.** `IExtraMaidBrain` ajoute des mémoires, des capteurs et des comportements aux activités existantes. Il ne crée pas d'activité. **[V-C]**

**Choix.** Miyabi insère des `BehaviorControl` dans `CORE`, `WORK` et `IDLE`. Aucun second système d'IA.

**Alternatives.** Cerveau parallèle ; mixin sur `MaidBrain`.

**Justification.** Deux cerveaux produisent deux intentions concurrentes et deux budgets. Un mixin est exclu par la mission. Les hooks officiels suffisent pour l'exécution. **[D]**

**Conséquences.** Les priorités doivent être choisies avec soin. Un comportement Miyabi rend la main vite.

**Vérification.** P-02.

**Statut.** Proposé.

### DEC-05 — Le profil est la source de vérité

**Contexte.** L'entité peut mourir, être sauvegardée et restaurée. TLM sauvegarde déjà les maids. **[V-C]**

**Choix.** `CompanionProfile` dans un `SavedData` Miyabi. L'entité ne porte qu'un identifiant et un miroir.

**Alternatives.** Tout dans le NBT de l'entité ; tout dans `MaidWorldData`.

**Justification.** `MaidWorldData` ne contient qu'un index. **[V-C]** Le NBT de l'entité est écrasé par les restaurations. Un stockage séparé survit aux deux.

**Conséquences.** Un profil orphelin est possible ; il doit être géré.

**Vérification.** P-01, P-08.

**Statut.** Proposé, bloquant.

---

## 3. Intelligence

### DEC-06 — Capability sur `EntityMaid`

**Contexte.** Forge permet d'attacher une capability à un type d'entité existant. **[D]**

**Choix.** Capability `MiyabiProfile` sur `EntityMaid`, liée au profil.

**Alternatives.** `TaskDataKey` seul ; `WeakHashMap` statique.

**Justification.** La capability est le mécanisme Forge prévu, avec un cycle de vie connu. `TaskDataKey` est limité en taille et synchronisé en bloc. Une map statique fuit. **[V-C]** + **[D]**

**Conséquences.** Un test de collision avec d'autres mods est nécessaire.

**Vérification.** P-01.

**Statut.** Proposé.

### DEC-07 — Un seul arbitre

**Contexte.** Un projet et un individu peuvent produire deux intentions contradictoires. **[D]**

**Choix.** Utility AI individuel décide. Le projet propose un contrat.

**Alternatives.** Deux planificateurs ; priorité fixe ; premier arrivé.

**Justification.** Une règle unique évite les conflits non résolus. L'individu garde la responsabilité de son état, le projet garde la responsabilité du résultat. **[D]**

**Conséquences.** Un contrat peut rester sans preneur ; il faut une alerte.

**Vérification.** P-03, P-06.

**Statut.** Proposé.

### DEC-08 — Triade HTN / Utility / BT

**Contexte.** L'étude précédente proposait cette triade. Elle reste pertinente, mais doit être réévaluée pour 1.20.1.

**Choix.** HTN pour décomposer, Utility pour arbitrer, Behavior Tree / `BehaviorControl` pour exécuter. GOAP en secours local borné.

**Alternatives.** GOAP partout ; machine à états globale ; scripts.

**Justification.** HTN est lisible, borné et explicable. Utility gère la nuance et la personnalité. BT s'insère dans le cerveau vanilla. GOAP est coûteux et opaque. **[D]**

**Conséquences.** Trois responsabilités, un seul point de contact : le contrat.

**Vérification.** P-03, P-06.

**Statut.** Proposé.

### DEC-09 — Mémoire bornée et typée

**Contexte.** Une mémoire illimitée fait grossir les sauvegardes et le temps de chargement.

**Choix.** Quatre types (épisodique, sémantique, relationnelle, procédurale), avec bornes, purge et index.

**Alternatives.** Un journal unique ; pas de mémoire.

**Justification.** Un journal unique rend les requêtes lentes et la purge impossible. Des types séparés permettent des bornes et des usages distincts. **[D]**

**Conséquences.** Un fait oublié doit cesser d'influencer les décisions.

**Vérification.** P-07.

**Statut.** Proposé.

### DEC-10 — Projets = contrats + baux

**Contexte.** Plusieurs maids peuvent vouloir le même coffre ou le même bloc.

**Choix.** Contrat atomique, titulaire unique, réservation avec bail, postcondition vérifiée.

**Alternatives.** Verrou global ; attribution par proximité seule ; aucune réservation.

**Justification.** Le verrou global sérialise tout. Sans réservation, deux maids consomment deux fois. Le bail permet la reprise après crash. **[D]**

**Conséquences.** complexité de gestion des baux expirés.

**Vérification.** P-11.

**Statut.** Proposé.

### DEC-11 — Contremaître élu

**Contexte.** Un projet collectif a besoin d'un coordinateur.

**Choix.** Élection déterministe par score, mandat borné, révocation.

**Alternatives.** Le joueur choisit ; le plus ancien ; aucun coordinateur.

**Justification.** Le choix du joueur ne passe pas à l'échelle. Le plus ancien ignore les compétences. L'élection garde la coordination automatique et explicable. **[D]**

**Conséquences.** Un mauvais mandat doit être révocable.

**Vérification.** P-06.

**Statut.** Proposé.

### DEC-12 — Autonomie par proposition

**Contexte.** Un compagnon autonome peut devenir intrusif ou destructeur.

**Choix.** Une proposition n'est jamais une exécution pour un projet coûteux. Micro-projet avec notification.

**Alternatives.** Exécution libre ; aucune initiative.

**Justification.** L'exécution libre casse la confiance et la progression. L'absence d'initiative vide la promesse du compagnon. La proposition garde les deux. **[D]**

**Conséquences.** Il faut une interface de proposition et un délai.

**Vérification.** P-09.

**Statut.** Proposé.

---

## 4. Exécution et performance

### DEC-13 — Scheduler central, thread serveur

**Contexte.** TLM n'offre pas de scheduler global. Un tick par maid ne passe pas à l'échelle. **[V-C]**

**Choix.** Une file centrale, alimentée par les profils actifs, exécutée sur le thread serveur.

**Alternatives.** Un tick par maid ; pool parallèle pour tout ; threads par projet.

**Justification.** L'état du monde n'est pas thread-safe. Un tick par maid multiplie les coûts fixes. La file centrale permet le budget, le report et la mesure. **[D]**

**Conséquences.** Les calculs purs peuvent sortir du thread ; les mutations non.

**Vérification.** P-03.

**Statut.** Proposé, bloquant.

### DEC-14 — Budget mesuré, jamais inventé

**Contexte.** Les budgets de l'étude précédente n'étaient pas mesurés.

**Choix.** Aucun chiffre de performance dans la documentation sans scénario, machine, version et rapport.

**Alternatives.** Budget fixe en µs ; budget par maid.

**Justification.** Un chiffre inventé devient une fausse exigence. La mesure seule donne une base. **[D]**

**Conséquences.** La phase R14 peut ajuster le budget ; elle ne peut pas inventer.

**Vérification.** S0–S5.

**Statut.** Proposé, bloquant.

### DEC-15 — Dégradation ordonnée

**Contexte.** Un serveur chargé doit rester jouable.

**Choix.** Six niveaux de dégradation, du moins visible au plus visible. Aucun travail accepté n'est perdu.

**Alternatives.** Tout ou rien ; abandon des projets.

**Justification.** L'abandon de travail est pire qu'un ralentissement. La dégradation progressive préserve la confiance. **[D]**

**Conséquences.** Il faut un indicateur lisible.

**Vérification.** P-06.

**Statut.** Proposé.

### DEC-16 — Trois niveaux de LOD

**Contexte.** Une maid lointaine ne mérite pas le même coût qu'une maid proche.

**Choix.** Plein, réduit, dormant. Le dormant ne simule rien.

**Alternatives.** Deux niveaux ; aucun LOD.

**Justification.** Trois niveaux couvrent les cas réels : proche du joueur, chargée mais loin, non chargée. **[D]**

**Conséquences.** Le passage de niveau doit être réversible.

**Vérification.** P-03.

**Statut.** Proposé.

### DEC-17 — Aucune simulation hors ligne

**Contexte.** Simuler les maids quand le monde est fermé pose des problèmes de triche et de cohérence.

**Choix.** Aucun calcul hors ligne. Les besoins reprennent à la reconnexion avec une décroissance bornée.

**Alternatives.** Simulation accélérée ; simulation complète.

**Justification.** Le serveur n'est pas un simulateur de vie. Une reprise bornée suffit. **[D]**

**Conséquences.** Un joueur absent longtemps retrouve des maids dans un état prévisible.

**Vérification.** P-01.

**Statut.** Proposé.

---

## 5. Technologie

### DEC-18 — API par capacités + adaptateurs

**Contexte.** Monifactory contient plus de 200 mods. Un adaptateur par machine ne passe pas à l'échelle.

**Choix.** Capacités génériques, adaptateurs par mod, cœur sans dépendance.

**Alternatives.** Adaptateur par machine ; dépendance directe à GT et AE2.

**Justification.** Les capabilities Forge couvrent les coffres, GT, Ender IO et Thermal. Les adaptateurs ajoutent seulement ce que les capabilities ne donnent pas. **[V-C]**

**Conséquences.** Les adaptateurs doivent être isolés et testés séparément.

**Vérification.** P-04, P-05.

**Statut.** Proposé, bloquant.

### DEC-19 — GT limité à l'API publique

**Contexte.** GT expose `IWorkable`, `IControllable`, `IEnergyContainer`, `ICoverable`, mais pas de setter public de recette. **[V-C]**

**Choix.** Lire l'état, transférer, activer/désactiver, gérer les covers. Ne pas forcer de recette.

**Alternatives.** Accès aux champs internes ; mixin ; réflexion.

**Justification.** Les champs internes changent entre versions. Une recette forcée contourne la progression du pack. **[D]**

**Conséquences.** Un projet qui dépend d'une recette précise doit configurer la machine par le circuit, si un jour un setter public existe.

**Vérification.** P-04.

**Statut.** Proposé.

### DEC-20 — AE2 via bloc hôte et `MEStorage`

**Contexte.** Une entité ne peut pas joindre un réseau AE2. Une ME Interface n'expose pas `IItemHandler`. **[V-C]**

**Choix.** Bloc passerelle Miyabi (ou hôte AE2 existant) + `MEStorage` + `AEKey`.

**Alternatives.** `IItemHandler` sur une interface ; faux joueur ; terminal sans fil interne.

**Justification.** C'est la seule voie publique vérifiée. Le faux joueur est refusé par TLM et contourne les protections. **[V-C]**

**Conséquences.** Un bloc de plus à enregistrer et à sécuriser.

**Vérification.** P-05.

**Statut.** Proposé.

### DEC-21 — Autorisation portée par Miyabi

**Contexte.** AE2 1.20.1 n'a plus de système de sécurité. **[V-C]**

**Choix.** Enrôlement explicite, niveaux de capacité, claims, journal.

**Alternatives.** Faire confiance à AE2 ; faire confiance au joueur ; aucun contrôle.

**Justification.** AE2 ne refuse rien. Sans contrôle Miyabi, un compagnon peut vider un réseau. **[V-C]**

**Conséquences.** L'enrôlement est obligatoire, même pour un réseau ami.

**Vérification.** P-10.

**Statut.** Proposé, sécurité.

### DEC-22 — Pas de pilotage XNet/Pipez/LaserIO

**Contexte.** XNet n'expose que l'enregistrement de canaux. Pipez et LaserIO n'ont pas d'API de pilotage vérifiée. **[V-C]** / **[H]**

**Choix.** Ne pas promettre le pilotage. Utiliser les blocs comme endpoints.

**Alternatives.** Développer un adaptateur profond ; ignorer ces mods.

**Justification.** Promettre l'impossible est pire que ne pas promettre. Les endpoints suffisent pour la plupart des tâches. **[D]**

**Conséquences.** Un joueur qui attend le contrôle de XNet doit être informé.

**Vérification.** P-04 (endpoints).

**Statut.** Proposé.

### DEC-23 — Dépendances optionnelles isolées

**Contexte.** Le pack peut changer de version ou retirer un mod.

**Choix.** `compileOnly`, classes isolées, chargement conditionnel, vérification de version.

**Alternatives.** `implementation` partout ; un jar par mod.

**Justification.** Une dépendance dure casse le chargement. Un jar par mod multiplie la maintenance. L'isolation donne la sûreté sans le coût. **[D]**

**Conséquences.** Le build doit empêcher les imports croisés.

**Vérification.** R1, R11.

**Statut.** Proposé.

---

## 6. Données, réseau, produit

### DEC-24 — Canal réseau Miyabi

**Contexte.** TLM n'expose pas d'enregistrement dans son canal. **[V-C]**

**Choix.** Canal `miyabi:main`, versionné, C2S/S2C, pagination, limitation de débit.

**Alternatives.** Réutiliser le canal TLM ; passer par les données d'entité.

**Justification.** Le canal TLM est fermé. Les données d'entité ne conviennent pas aux volumes. **[V-C]**

**Conséquences.** Un protocole à maintenir et à versionner.

**Vérification.** R13.

**Statut.** Proposé.

### DEC-25 — Journal et idempotence

**Contexte.** Un crash au milieu d'une action peut doubler une consommation.

**Choix.** Journal d'intention, d'effet et de résultat ; rejeu idempotent ; postcondition.

**Alternatives.** Sauvegarde unique en fin de projet ; aucune reprise.

**Justification.** Sans journal, un crash perd l'état. Sans idempotence, le rejeu double. **[D]**

**Conséquences.** Coût d'écriture à borner.

**Vérification.** P-07, P-11.

**Statut.** Proposé.

### DEC-26 — Propriétaire et permissions

**Contexte.** Un serveur peut héberger plusieurs maisonnées.

**Choix.** Profil lié au propriétaire ; droits par endpoint ; boutons et écrans filtrés.

**Alternatives.** Tout le monde voit tout ; tout le monde agit.

**Justification.** La vie privée et la sécurité des machines l'exigent. **[D]**

**Conséquences.** Les tests multijoueurs sont obligatoires.

**Vérification.** P-10.

**Statut.** Proposé.

### DEC-27 — Assets originaux seulement

**Contexte.** Les assets TLM sont CC BY-NC-SA 4.0. Le code est MIT. **[V-C]**

**Choix.** Aucun asset TLM redistribué. Assets Miyabi originaux ou compatibles. Attribution du code MIT.

**Alternatives.** Réutiliser les modèles TLM ; les modifier.

**Justification.** La clause NC interdit un usage commercial et la clause SA impose le partage. La réutilisation créerait une dépendance juridique. **[V-C]**

**Conséquences.** Un travail d'art est nécessaire.

**Vérification.** Revue NOTICE.

**Statut.** Proposé, licence.

### DEC-28 — Contenu en datapack

**Contexte.** Les métiers, méthodes et mappings changent souvent.

**Choix.** Métiers, compétences, méthodes HTN et mappings en datapack, validés au chargement.

**Alternatives.** Tout en Java ; tout en KubeJS.

**Justification.** Le datapack permet l'itération sans recompiler et la compatibilité avec les packs. KubeJS reste optionnel. **[D]**

**Conséquences.** Il faut un validateur et des messages d'erreur clairs.

**Vérification.** R6.

**Statut.** Proposé.

### DEC-29 — Monifactory = validation finale

**Contexte.** Le pack ne contient pas TLM et il est lourd à démarrer. **[V-C]**

**Choix.** Monifactory est l'environnement de **validation finale**, pas une dépendance et pas l'environnement de test quotidien. Miyabi fonctionne sans le pack, avec moins de fonctions.

**Alternatives.** Dépendre du pack ; ignorer le pack ; tester dans le pack à chaque phase.

**Justification.** Une dépendance au pack interdit les autres usages. L'ignorer rate la cible principale. Tester dans le pack à chaque phase ralentit la boucle et mélange les causes. **[D]**

**Conséquences.** E0 et E1 servent au développement. E2 sert à l'acceptation, en R14. Le risque d'intégration tardive est accepté et documenté.

**Vérification.** VAL-026, en R14.

**Statut.** Proposé, précisé par DEC-32.

### DEC-30 — API versionnée

**Contexte.** TLM n'a pas d'API versionnée. **[V-C]**

**Choix.** Miyabi expose une version d'API, des événements stables et une politique de dépréciation.

**Alternatives.** Aucune API publique ; API non versionnée.

**Justification.** Une API non versionnée casse les addons tiers. Une API absente limite l'écosystème. **[D]**

**Conséquences.** Un test de compatibilité à chaque version.

**Vérification.** R14.

**Statut.** Proposé.

### DEC-31 — TLMAdditionExample comme base de départ

**Contexte.** L'exemple officiel fournit un build ForgeGradle 1.20.1, un point d'entrée `@Mod` + `@LittleMaidExtension`, et quatre patrons d'intégration. Il compile contre TLM 1.3.5 et contre 1.5.3. Il ne fournit ni configuration, ni réseau, ni persistance, ni interface, ni tests, et il ne déclare pas TLM comme dépendance. **[V-C]** + **[V-X]**

**Choix.** Utiliser l'exemple comme **modèle de démarrage**. Reprendre le build, le `mods.toml`, le double point d'entrée et les patrons d'enregistrement. Ne pas le prendre comme dépendance. Ne pas copier ses classes vides. Rester sur un seul projet Gradle, avec les modules M-00 à M-15 en paquets.

**Alternatives.** Projet vierge écrit à la main ; fork de l'exemple ; dépendance à l'exemple ; multi-projets Gradle dès le départ.

**Justification.** L'exemple encode l'ordre d'initialisation réel de TLM : extensions scannées pendant `FMLCommonSetupEvent`, après les `@Mod`. Le réécrire à la main exposerait à des erreurs de timing. Le reprendre comme dépendance n'a pas de sens : ce n'est pas une bibliothèque. Le multi-projets complique ForgeGradle sans bénéfice prouvé. **[V-C]** + **[D]**

**Conséquences.** Les noms et paquets changent. La version TLM passe à 1.5.3. Une dépendance obligatoire est ajoutée. Les frontières de paquets sont vérifiées par une tâche Gradle. Le client est isolé. Le constructeur de l'extension est défensif. L'attribution MIT est conservée pour les fichiers repris.

**Vérification.** R1 (build et garde-fou), P-00 (chargement réel), P-01 (dépendance et identité), P-02 (tâche).

**Statut.** **Acceptée** le 12 décembre 2026 par le porteur du projet.

### DEC-32 — Tests de développement hors Monifactory

**Contexte.** Monifactory contient 223 mods et demande un démarrage long. Les tests de développement ont besoin d'une boucle courte et d'une cause unique. Le porteur a décidé que Monifactory ne serait lancé qu'à la fin, pour vérifier le mod terminé.

**Choix.** Tous les tests de développement se font dans **E0** (Forge + TLM 1.5.3) ou **E1** (E0 + GTCEu ou AE2 + FTB Chunks et ses dépendances). **E2** (Monifactory complet + TLM + Miyabi) n'est lancé qu'en R14, après la fin des fonctionnalités.

**Alternatives.** Tester dans Monifactory à chaque phase ; ne jamais tester dans le pack ; tester dans un pack réduit permanent.

**Justification.** E0 isole les erreurs de Miyabi et de TLM. E1 isole les adaptateurs avec les versions exactes du pack. E2 garde la vérité du pack pour la fin. La boucle de développement reste courte. **[D]**

**Conséquences.**

1. R0 ne lance pas Monifactory. Il prépare E0 et une checklist de compatibilité.
2. R11 et R12 testent GTCEu, AE2 et les claims dans E1, aux versions du pack.
3. R14 porte la validation E2 et l'entrée VAL-026.
4. Le risque d'intégration tardive est accepté. Il est réduit par la checklist, les versions exactes et une durée de validation suffisante.

**Vérification.** VAL-026. Aucun lancement de Monifactory avant R14.

**Statut.** **Acceptée** le 12 décembre 2026 par le porteur du projet.

| Ordre | Décision | Pourquoi |
|---|---|---|
| 1 | DEC-01, DEC-02, DEC-03 | déterminent la forme du projet |
| 2 | DEC-05, DEC-06 | déterminent l'identité |
| 3 | DEC-13, DEC-14 | déterminent la performance |
| 4 | DEC-18, DEC-20, DEC-21 | déterminent la technologie |
| 5 | DEC-27 | détermine le travail artistique |

**Règle** : aucune phase ne commence si une décision bloquante de son périmètre n'est pas tranchée.

---

## 8. Journal de travail

Ce journal remplace `RAPPORT.md` pour la nouvelle étude. L'ancien journal 26.1.2 est archivé dans `ARCHIVE_26.1.2/`.

### 8.1 Décision du 12 décembre 2026 — DEC-31

| Champ | Contenu |
|---|---|
| Décision | Utiliser TLMAdditionExample comme base technique de départ |
| Portée | Build, point d'entrée, patrons d'enregistrement |
| Hors portée | Profil, intelligence, projets, technologie, interface |
| Statut | Acceptée par le porteur du projet |
| Preuves | Compilation de l'exemple contre TLM 1.3.5 et 1.5.3 **[V-X]** |

**Justification.** L'exemple est la seule base officielle qui montre l'ordre réel d'initialisation d'un addon TLM. Il compile contre 1.5.3. Il réduit le risque de démarrage sans limiter les systèmes Miyabi.

**Conséquences sur l'architecture.**

1. Un seul projet Gradle. Les modules M-00 à M-15 deviennent des paquets.
2. `bootstrap` est le seul paquet qui importe TLM.
3. La dépendance TLM devient obligatoire dans `mods.toml`.
4. La version TLM passe de 1.3.5 à 1.5.3.
5. Le code client est isolé derrière `@OnlyIn`.
6. Le constructeur de l'extension est défensif : aucune exception ne doit remonter.
7. Une tâche Gradle vérifie les frontières de paquets.

**Éléments encore à vérifier.**

- La plage de version est-elle acceptée par Forge avec le qualificatif TLM ? Tester `[1.5,1.6)`, avec repli sur `[1.5.3-forge,1.6)`.
- L'extension se charge-t-elle sur un serveur dédié avec les méthodes client ?
- Le jar compile-t-il dans une CI propre, sans cache CurseMaven ?
- La tâche Miyabi cohabite-t-elle avec les tâches TLM ?
- Le garde-fou de paquets détecte-t-il réellement une violation ?

**Prochaines étapes.**

1. R1 : créer le projet à partir de l'exemple, renommer, épingler 1.5.3, ajouter la dépendance et le garde-fou.
2. P-00 : charger TLM + Miyabi dans E0, client et serveur.
3. P-01 : capability, profil, persistance.
4. P-02 : tâche Miyabi et cerveau.

---

### 8.2 Auto-audit de cette mise à jour

**Vérifié dans le code ou par compilation.**

- Structure de l'exemple : 6 classes, build, `mods.toml`, licence MIT. **[V-C]**
- Mécanisme de découverte : `FMLCommonSetupEvent` → `modApiInit` → scan ASM → `newInstance()`. **[V-C]**
- Ordre : extension instanciée après les constructeurs `@Mod`. **[V-C]**
- Erreurs de chargement journalisées, exceptions d'exécution non attrapées. **[V-C]**
- Compilation de l'exemple contre TLM 1.3.5 et 1.5.3. **[V-X]**
- Absence de TLM dans Monifactory. **[V-C]**

**Hypothèses non vérifiées.**

- Chargement réel dans E0, client et serveur. **[H]**
- Validation finale dans Monifactory (E2), en R14. **[H]**
- Comportement du nettoyage client/serveur de Forge sur les méthodes `@OnlyIn`. **[H]**
- Acceptation de la plage de version TLM par Forge. **[H]**
- Fonctionnement de la tâche `checkMiyabiBoundaries`. **[P]**
- Compatibilité de Forge 47.4.28 avec TLM 1.5.3 en jeu. **[H]**
- Disponibilité de CurseMaven en CI propre. **[H]**
- Choix de licence MIT pour le code Miyabi : proposition, pas décision. **[P]**
- Nom de paquet `com.miyabi.companion` : provisoire. **[P]**

**Points faibles de cette mise à jour.**

1. Aucun test en jeu. Le rapport décrit un mécanisme, pas un comportement observé.
2. La proposition « un seul projet Gradle » est un choix de simplicité, pas une mesure.
3. La structure de paquets n'a pas été validée par un build réel.
4. Le pin CurseMaven 8061847 a compilé, mais le jar n'a pas été chargé.
5. L'audit ne couvre pas l'API IA de TLM 1.5.x, hors périmètre.

**Contradictions corrigées pendant l'audit.**

- Ancienne roadmap : « build multi-modules » remplacé par un projet unique et des paquets.
- Ancien document technologie : modules Gradle remplacés par des paquets.
- Références de lignes TLM corrigées après vérification.

**Prochaine vérification nécessaire.** P-00, puis R1. Tant que P-00 n'a pas produit de journal, le statut reste « hypothèse ». **[H]**

---

### 8.3 Décision du 12 décembre 2026 — DEC-32

| Champ | Contenu |
|---|---|
| Décision | Tester hors Monifactory pendant le développement ; valider dans le pack à la fin |
| Portée | Tous les tests R0–R13 |
| Exception | R14 : Monifactory complet |
| Statut | Acceptée par le porteur du projet |

**Justification.** La boucle de développement reste courte. Les erreurs Miyabi ne se mélangent pas aux 223 mods du pack. Les adaptateurs se testent quand même aux versions exactes du pack, dans E1.

**Conséquences.**

1. R0 prépare E0 et une checklist, sans lancer le pack.
2. R11 et R12 utilisent E1.
3. R14 utilise E2 et porte VAL-026.
4. Le risque d'intégration tardive est accepté.

**Éléments encore à vérifier.**

- E0 suffit-il pour toutes les fonctions hors technologie ?
- E1 reproduit-il assez fidèlement GTCEu et AE2 du pack ?
- Combien de temps faut-il prévoir pour E2 ?
- Le pack démarre-t-il avec TLM et Miyabi sans conflit ?

**Prochaines étapes.**

1. R0 : préparer E0 et la checklist.
2. R11–R12 : préparer E1.
3. R14 : préparer E2 et VAL-026.

### 8.4 Vérification des dépendances — 12 décembre 2026

| Élément | Résultat | Preuve |
|---|---|---|
| TLM 1.5.3, dépendances obligatoires | Forge `[46,)`, Minecraft `[1.20,1.20.2)` | `mods.toml` du jar 8061847 **[V-C]** |
| Curios | optionnel | `CompatRegistry` garde `CuriosCompat::init` par `ModList.isLoaded` **[V-C]** |
| FTB Chunks du pack | 2001.3.8, fichier 8216874 | manifeste + jar **[V-W]** |
| Dépendances FTB Chunks | Architectury 9.2.14, FTB Library 2001.2.13, FTB Teams 2001.3.2 | `mods.toml` + manifeste **[V-W]** |

**Conséquences.** E0 reste Forge + TLM. E1 ajoute FTB Chunks et sa chaîne pour tester les claims en G11 et G12. Aucun mod supplémentaire n'est obligatoire pour démarrer TLM.

### 8.5 Document de montage E0/E1 — 12 décembre 2026

| Champ | Contenu |
|---|---|
| Fichier | `MONTAGE_E0_E1.md`, 7e livrable à la racine, demandé par le porteur |
| Contenu | 9 fichiers, versions, SHA-1, dossiers, `server.properties`, mémoire |
| Variantes | E0, E1-GT, E1-AE2 |
| Preuves | `mods.toml`, manifeste 0.14.1, CFWidget, `sha1sum` |
| Lancement | aucun |

**Points vérifiés.** GTCEu 7.5.3 embarque LDLib et Configuration. MoniLabs 0.24.5 exige GTCEu et embarque AE2. AE2 exige GuideME 20.1.15, jar séparé. FTB Chunks 2001.3.8 exige Architectury, FTB Library et FTB Teams.

**Points non vérifiés.** Installation Forge, lancement client ou serveur, comportement des claims, réglages internes de FTB Chunks.

### 8.6 Manifeste 0.14.1 et protocole de claims — 12 décembre 2026

| Champ | Contenu |
|---|---|
| Fichier | `PROTOCOLE_CLAIMS_E1.md`, 8e livrable à la racine |
| Manifeste | zip client 10180387, SHA-1 `8a06cc4df358008d8fddc4b7f990ec44187d0f10`, 222 entrées |
| Correction | MoniLabs 0.24.7, fichier 10143894, SHA-1 `37355e6279641f287b0a6b5e97683b0f842d577f` |
| Preuves | `mods.toml`, `metadata.json`, bytecode de `ClaimedChunkManagerImpl` |
| Lancement | aucun |

**Points vérifiés.** Le manifeste 0.14.1 déclare Forge 47.4.28 et 222 entrées. TLM n'y figure pas. Les fichiers des six autres mods de E1 sont inchangés. MoniLabs 0.24.7 exige GTCEu `[7.5.2,)` et embarque AE2 `15.4.10-cosmolite.36`, MixinExtras 0.5.3 et MixinSquared 0.3.7-beta.1.

**Point nouveau.** `ClaimedChunkManagerImpl.shouldPreventInteraction` retourne `false` pour une entité qui n'est pas un `ServerPlayer`. FTB Chunks ne protège donc pas une maid. Le garde hors claim doit être dans Miyabi, avec `getChunk` et `ChunkTeamData.isTeamMember`.

**Écart de comptage.** L'audit mentionne 223 mods pour 0.14.0. Le manifeste 0.14.1 contient 222 entrées `files`. L'écart n'est pas expliqué et ne change pas E1.

**Points non vérifiés.** Aucun test en jeu, aucun claim créé, aucune commande `/ftbchunks` exécutée. Les noms d'équipe et les arguments de `claim_as` se confirment au premier essai.

### 8.7 Montage E0 et E1 exécuté — 12 décembre 2026

| Champ | Contenu |
|---|---|
| Dossiers | `test-envs/downloads`, `E0`, `E1-GT`, `E1-AE2` |
| Téléchargements | 8 jars et l'installateur Forge, tailles et SHA-1 conformes |
| Serveurs | Forge 47.4.28 dans les trois `server/`, 96 bibliothèques chacun |
| Clients | instances Prism, 66 bibliothèques, versions 1.20.1 et 1.20.1-forge-47.4.28 |
| Mods | E0 1/1, E1-GT 6/6, E1-AE2 8/8, client/serveur, aucun doublon |
| Réglages | `eula=true`, ports 25565/25566/25567, mémoire 4 Go E0 et 6 Go E1 |
| Lancement | aucun |

**Points vérifiés [V-X].** `sha1sum -c` retourne OK pour les neuf fichiers. Les trois serveurs affichent `The server installed successfully`. Les trois clients affichent `Successfully installed client into launcher`. Java 17.0.21.1. Aucun jar AE2 ou GuideME dans E1-GT. Aucun doublon dans un dossier `mods/`.

**Choix nouveau.** Le client est une instance Prism Launcher, sur indication du porteur. Le dossier de jeu devient `client/.minecraft`, donc les mods vont dans `.minecraft/mods`. Les ports des trois serveurs diffèrent pour qu'ils puissent tourner ensemble.

**Point d'attention.** Forge refuse `--installClient` sans `launcher_profiles.json` dans le dossier cible. Il faut créer ce fichier minimal avant l'installation.

**Points non vérifiés.** Aucun lancement client ou serveur, aucun fichier `config/` généré, aucun test de claim, aucune ouverture des instances par Prism Launcher.

### 8.8 R1 — projet Gradle créé — 12 décembre 2026

| Champ | Contenu |
|---|---|
| Projet | racine du dépôt, Gradle 8.8, ForgeGradle 6.0.54, Parchment 2023.08.20-1.20.1 |
| Identité | `com.miyabi.companion`, mod id `miyabi`, version `0.1.0-alpha` |
| TLM | `curse.maven:touhou-little-maid-355044:8061847`, `mods.toml` `[1.5,1.6)`, `AFTER` |
| Classes | `Miyabi` (@Mod), `bootstrap/MiyabiExtension` (@LittleMaidExtension) |
| Garde-fou | `checkMiyabiBoundaries`, branché sur `check` |
| Build | `BUILD SUCCESSFUL in 1m 11s` |
| Lancement | aucun |

**Points vérifiés [V-X].** Le jar `build/libs/miyabi-1.20.1-forge-0.1.0-alpha.jar` contient `Miyabi.class`, `bootstrap/MiyabiExtension.class`, `mods.toml` avec la dépendance TLM. Le cache Gradle contient `curse.maven/touhou-little-maid-355044/8061847`, SHA-1 `9097a2a57e7ed639bca072dd62e4a9257e86db89`, identique au jar du montage. Une violation provoquée (import TLM dans `core`) fait échouer `checkMiyabiBoundaries` avec le code 1 et un message qui nomme le fichier et la ligne.

**Point nouveau — ILittleMaid.** L'interface 1.5.3 déclare 22 méthodes, toutes avec un corps par défaut (drapeaux `ACC_PUBLIC` sans `ACC_ABSTRACT`). L'exemple n'en surcharge que 5 et compile contre 8061847 : `BUILD SUCCESSFUL in 49s`. Miyabi surcharge les 22 pour rendre la surface explicite, dont 5 en `@OnlyIn(Dist.CLIENT)`.

**Point nouveau — frontière client.** `bootstrap` importe `net.minecraft.client` pour les signatures client de `ILittleMaid`. La règle du garde-fou autorise ce paquet en plus de `client`. À revoir si TLM sépare un jour l'interface client.

**Risque de reproductibilité — levé le 12 décembre 2026.** Le plugin Parchment était en `1.+` et résolvait `1.2.0.7-dev-SNAPSHOT`. Il est maintenant figé sur la version stable `1.2.0` (§8.16). ForgeGradle est fixé à 6.0.54.

**Points non vérifiés.** Aucun lancement client ou serveur, aucun test JUnit, aucune CI, aucune arborescence M-00 à M-15, aucun comportement sans TLM.

### 8.9 Relecture du socle R1 — 12 décembre 2026

| Champ | Contenu |
|---|---|
| Build | allégé : plugins `eclipse` et `idea`, bloc `idea`, `copyIdeResources`, runs `gameTestServer` et `data`, propriétés Mixin, `jvmArgs`, journalisation, `src/generated/resources`, expansion de `pack.mcmeta` retirés |
| Garde-fou | 4 règles, une seule boucle, pas de relance forcée ; règle « serveur interdit dans `client` » retirée |
| Version | `Miyabi.version()` lit `Implementation-Version` du manifeste, repli `dev` |
| Build | `BUILD SUCCESSFUL in 42s` |

**Points vérifiés [V-X].** Le manifeste du jar contient `Implementation-Version: 0.1.0-alpha`. Une violation provoquée échoue toujours avec le code 1 et nomme le fichier et la ligne. Après retrait, la tâche affiche `checkMiyabiBoundaries : OK`.

**Raison.** Le socle doit rester lisible. Les blocs retirés ne servaient à rien : Gradle applique déjà `eclipse` et `idea`, aucun test de jeu n'existe, aucun Mixin n'est déclaré, aucun datagen n'est branché. Une règle de frontière non utile coûte plus qu'elle ne protège.

**Conséquence.** Le retour du datagen ou d'un Mixin demandera de rétablir un bloc, pas de réécrire le build.

### 8.10 P-00, partie serveur — 12 décembre 2026

| Champ | Contenu |
|---|---|
| Instance | E0, serveur dédié, Forge 47.4.28 |
| Mods | TLM 1.5.3 (8061847) et `miyabi-1.20.1-forge-0.1.0-alpha.jar` |
| Lignes | `Miyabi Companion 0.1.0-alpha starting`, `Miyabi extension loaded`, `Done (64.068s)` |
| Arrêt | processus terminé, code 1 |
| Client | non lancé |

**Points vérifiés [V-X].** Le serveur démarre, TLM charge son pack par défaut, Miyabi lit sa version dans le manifeste (`0.1.0-alpha`) et l'extension est instanciée après l'initialisation de TLM.

**Avertissements observés, sans gravité en E0.** La table de butin `grant_book_on_first_join` est refusée car `patchouli:guide_book` est absent (dépendance optionnelle de TLM). La recette `memorizable_gensokyo` est ignorée, son sérialiseur est nul. Les fichiers de configuration affichent `not correct. Correcting` au premier lancement. Le serveur signale `Can't keep up` pendant la génération du monde.

**Point de méthode.** La commande `stop` envoyée sur l'entrée standard n'a pas été lue par la console du serveur. L'arrêt s'est fait par terminaison du processus, sans sauvegarde propre. Pour les prochaines sessions : activer RCON ou lancer le serveur dans un terminal interactif.

**Non vérifié.** Client, interactions, sauvegarde, rechargement, reconnexion.

### 8.11 Arrêt propre par RCON — 12 décembre 2026

| Champ | Contenu |
|---|---|
| Réglages | `enable-rcon=true`, `rcon.port=25575`, `rcon.password=miyabi-e0-rcon` |
| Outil | `test-envs/rcon_stop.py`, Python 3.14.7, bibliothèque standard seule |
| Preuve | `Stopping server`, `Saving worlds`, `All dimensions are saved`, code de sortie 0 |

**Raison.** L'arrêt forcé du 12 décembre n'a pas sauvegardé le monde. RCON donne un arrêt propre sans terminal interactif.

**Détail.** Minecraft réécrit `server.properties` au premier démarrage et ajoute toutes les clés avec leurs valeurs par défaut. Les valeurs RCON se modifient après ce premier démarrage, sur place.

**Sécurité.** RCON écoute sur `127.0.0.1` seulement. Le mot de passe est local et ne protège rien hors de la machine.

**Non vérifié.** Client, interactions, sauvegarde à chaud, redémarrage.

### 8.12 Instance E0 liée à Prism Launcher — 12 décembre 2026

| Champ | Contenu |
|---|---|
| Lien | `...\PrismLauncher\instances\Miyabi E0` → `test-envs/E0/client` |
| Type | jonction de dossier Windows, créée sans droit administrateur |
| Java | instance forcée sur le JDK 17 Temurin |
| Mémoire | 2048 Mo mini, 4096 Mo maxi |

**Raison.** Prism lit ses instances dans son propre dossier. Une jonction évite une seconde copie de 314 Mo et évite deux versions des mods qui divergent.

**Vérifié [V-X].** La jonction existe, `instance.cfg` et `mmc-pack.json` sont vus à travers, les deux jars sont dans `.minecraft/mods`.

**Limite.** Si le dossier du projet change de place, la jonction casse. Il faudra la recréer.

**Non vérifié.** Aucun lancement par Prism, aucun affichage de l'instance dans le launcher.

### 8.13 P-00, partie client — 12 décembre 2026

| Champ | Contenu |
|---|---|
| Lanceur | Prism Launcher, instance `Miyabi E0` liée à `test-envs/E0/client` |
| Mods | TLM 1.5.3 et Miyabi `0.1.0-alpha` |
| Lignes | `Miyabi Companion 0.1.0-alpha starting`, `Miyabi extension loaded` |
| Erreur | table de butin Patchouli, identique au serveur |
| Monde | aucun |

**Points vérifiés [V-X].** Le client démarre, Forge 47.4.28 charge les deux mods, TLM initialise son pack commun (`common default pack init`), l'extension Miyabi est instanciée sur le thread de rendu. Le journal est `test-envs/E0/client/.minecraft/logs/latest.log`.

**Observation.** Côté client, `Miyabi extension loaded` arrive après le chargement des ressources TLM, sur le thread de rendu. Côté serveur, la même ligne arrive sur `main`. L'ordre relatif à TLM reste le même.

**Reste pour P-00.** Monde, apparition d'une maid, interaction, sauvegarde, rechargement, reconnexion, comportement sans TLM.

### 8.14 P-00, bilan des essais — 12 décembre 2026

Trois sessions client, lues dans les journaux.

| Session | Mods | Résultat |
|---|---|---|
| 20:09–20:17 | TLM + Miyabi | monde `New World` créé à 20:12, sauvegarde complète, `Stopping!` |
| 21:17–21:23 | TLM + Miyabi | monde rechargé à 21:21, sauvegarde complète à 21:23 |
| 21:24–21:50 | Miyabi seul | refus de chargement, rapport de crash `crash-2026-12-12_21.24.30-fml.txt` |

**Sauvegarde [V-X].** Les deux sessions jouées finissent par `Saving worlds` puis `All dimensions are saved`, y compris `DIM-1` et `DIM1`. Le monde se recharge ensuite sans erreur.

**Cas sans TLM [V-X].** Forge refuse de charger et écrit : `Mod ID: 'touhou_little_maid', Requested by: 'miyabi', Expected range: '[1.5,1.6)', Actual version: '[MISSING]'`. Le jeu s'arrête sur l'écran d'erreur FML.

**Décision DEC-33 (12 décembre 2026).** TLM reste une dépendance obligatoire. Le critère du cas sans TLM devient : message clair, arrêt net, aucun monde corrompu. Le jeu ne démarre pas, mais le message nomme le mod manquant et la plage `[1.5,1.6)`. Un chargement partiel de Miyabi sans TLM est écarté : `MiyabiExtension` implémente une interface de TLM et ne peut pas exister sans elle.

**Motif.** Un addon sans son socle n'a rien à faire. Un mode dégradé demanderait une garde avant chaque point d'entrée TLM et donnerait un mod qui ne fait presque rien.

**Multijoueur [V-X].** Serveur E0 prêt à 21:55:09. Client Prism connecté à 22:00:23 depuis `127.0.0.1`, déconnecté à 22:00:57 (`left the game`), reconnecté à 22:01:07. La reconnexion fonctionne. Un premier essai sur `fe80::1e12:…` a été refusé : le nom résolvait en IPv6, le serveur n'écoute que sur `127.0.0.1`. Arrêt propre par RCON à 22:01:49, code 0, `All dimensions are saved`.

**Charge.** `Can't keep up` à 22:00:57 (16,3 s de retard) et à 22:01:28 (2,1 s). Serveur et client tournent sur la même machine : i5-10310U, 4 cœurs, 4 Go pour le client. Ce n'est pas un défaut de Miyabi.

**Non vérifié.** Aucune trace de maid ni d'interaction dans les journaux. Ces points reposent sur l'essai manuel de l'utilisateur.

**Intégrité.** TLM dans le client : SHA-1 `9097a2a5…`, le même que la copie de référence.

### 8.15 Arborescence des modules, JUnit 5 et CI — 12 décembre 2026

| Champ | Contenu |
|---|---|
| Paquets | 19 : `bootstrap`, `core`, `profile`, `persist`, `sim`, `mind`, `projects`, `world`, `actor`, `tech/api`, `tech/forge`, `tech/gt`, `tech/ae2`, `content`, `net`, `client`, `compat`, `api`, `tools` |
| Contenu | un `package-info.java` par paquet : module, rôle, dépendances, imports interdits |
| Tests | JUnit 5.10.2, `PackageLayoutTest`, 2 tests, 0,099 s |
| CI | `.github/workflows/build.yml`, JDK 17 Temurin, `./gradlew build --no-daemon` |
| Preuve | `BUILD SUCCESSFUL in 1m 27s`, `checkMiyabiBoundaries : OK`, 2 tests, 0 échec |

**Raison.** Les modules M-00 à M-15 sont des paquets d'un seul projet Gradle, pas des projets séparés (ARCHITECTURE §3). Le `package-info.java` place la frontière là où on la lit.

**Tests.** Ils vérifient la présence des 19 paquets et la bonne déclaration de chacun. Aucun chargement de Minecraft : 0,099 s pour deux tests.

**Limite à cette date.** La CI n'a pas encore tourné. Le dossier n'est pas un dépôt git. Voir §8.16.

### 8.16 Parchment figé, dépôt GitHub, CI verte — 12 décembre 2026

| Champ | Contenu |
|---|---|
| Parchment | `1.2.0`, version stable (`<release>1.2.0</release>` dans `maven.parchmentmc.org`) |
| Dépôt | `https://github.com/Dreeper160/miyabi-companion`, branche `main`, public |
| Commit | `4089d56`, 52 fichiers |
| CI | run 49027849859, `success`, étape de build 113 s, fin à 21:23:59 |
| Rebuild local | `BUILD SUCCESSFUL in 36s` avec `1.2.0` |

**Pourquoi un nouveau dépôt.** `Dreeper160/MOD-MIYABI` contient l'ancienne génération, poussée le 10 décembre. L'écraser aurait perdu cette archive. `miyabi-companion` repart d'un premier commit propre.

**Pourquoi `1.2.0`.** La métadonnée du dépôt donne `<release>1.2.0</release>` et `<latest>1.2.0.7-dev-SNAPSHOT</latest>`. `1.+` prenait le SNAPSHOT, qui peut changer sans prévenir. `1.2.0` ne bouge pas.

**Vérifié [V-X].** Build local avec `1.2.0` : 36 s, 2 tests sur 2, `checkMiyabiBoundaries : OK`. CI GitHub : succès, étape de build de 113 s, aucune erreur. Le fichier `.gitattributes` force les fins de ligne LF, pour que la CI Linux voie les mêmes fichiers que Windows.

**Non vérifié.** La CI ne lance pas le jeu. Elle ne prouve que la compilation, les tests et le garde-fou.

### 8.17 R2 — modèle du profil et capability d'attachement — 12 décembre 2026

**Portée.** R2 donne une identité durable aux maids. Le profil vit indépendamment de l'entité. La capability relie une maid TLM à son profil.

#### Modèle v1

| Champ | Type | Règle |
|---|---|---|
| `profileId` | UUID | stable, créé une fois, jamais réutilisé |
| `schemaVersion` | `int` | `1` pour cette version |
| `ownerId` | UUID | joueur propriétaire, obligatoire |
| `hostId` | UUID ou nul | maid actuelle, nul si aucune |
| `name` | chaîne | 1 à 32 caractères |

Champs prévus, hors de la tranche 2.1 : traits, préférences, besoins, compétences, relations, mémoire, projets, permissions, flags.

**Immuabilité.** `CompanionProfile` est un `record`. Une modification produit une copie (`withHost`). Une écriture concurrente ne peut donc pas laisser un profil à moitié changé.

**Ce qui est stocké, ce qui est calculé.**

| Donnée | Où | Raison |
|---|---|---|
| Identité, traits, préférences, compétences | profil | durable, lent |
| Besoins | profil, décroissance | doit survivre au redémarrage |
| Humeur, intention courante | calculées | dérivées |
| Position, santé, inventaire | entité TLM | TLM fait autorité |

#### Décisions

**DEC-34 — Identité.** `profileId` est un UUID indépendant de l'entité. `hostId` peut être nul. `ownerId` est obligatoire. Une maid détruite ne détruit pas le profil.

**DEC-35 — Version de schéma.** `schemaVersion` est un entier dans le profil, version 1. Un profil d'une version inconnue part en quarantaine et n'est pas supprimé. Aucune migration silencieuse.

**DEC-36 — Capability.** La capability `MiyabiProfile` expose un `profileId`. Elle est déclarée dans `profile` (M-02), sans type TLM. Elle est attachée à `EntityMaid` dans `bootstrap` (M-00), seul paquet qui connaît TLM. La capability ne remplace pas les données TLM.

**DEC-37 — Tranches.**

| Tranche | Contenu | Test |
|---|---|---|
| 2.1 | `CompanionProfile`, `ProfileSchema`, tests JUnit | sans Forge ni TLM |
| 2.2 | `MiyabiProfilesData`, attachement dans `bootstrap`, miroir `TaskDataKey` | en jeu |
| 2.3 | commande de diagnostic | en jeu |

**Pourquoi commencer sans Forge.** Le modèle doit rester testable en moins de 30 s, sans charger Minecraft. La persistance et la capability arrivent quand le modèle est fixe.

**Non vérifié.** Aucun essai en jeu à cette étape.

### 8.18 Documents déplacés — 12 décembre 2026

Les neuf documents Markdown actifs passent de la racine à `docs_ia/`. `ARCHIVE_26.1.2/` garde ses propres fichiers. Les liens relatifs entre documents restent valides, puisqu'ils sont dans le même dossier.

### 8.19 Tranche 2.2 — sauvegarde et capability — 12 décembre 2026

| Champ | Contenu |
|---|---|
| Codec | `persist/ProfileCodec` : NBT, lecture en `Optional`, jamais d'exception |
| Sauvegarde | `persist/MiyabiProfilesData` : `SavedData` de l'overworld, fichier `miyabi_profiles` |
| Capability | `profile/MiyabiProfile` (`@AutoRegisterCapability`), jeton `ProfileCapability` |
| Porteur | `profile/ProfileHandle`, `volatile`, `attach` et `detach` |
| Attachement | `bootstrap/MaidProfileCapability`, `AttachCapabilitiesEvent<Entity>` sur `EntityMaid` |
| Preuve | `BUILD SUCCESSFUL in 59s`, 21 tests, 0 échec, `checkMiyabiBoundaries : OK` |

**Décisions de mise en œuvre.**
- Le codec ne jette pas : un champ manquant, une version inconnue ou un nom invalide donnent un `Optional` vide. L'appelant met en quarantaine.
- La quarantaine garde le tag NBT brut d'une version future, sous la clé `quarantine`. Elle ne migre rien (DEC-35).
- Une entrée corrompue sans identifiant est écartée sans erreur. Elle n'est pas quarantainée, faute de clé stable.
- La capability est sérialisée avec l'entité par son `Provider`. Le `profileId` reste une copie : la source de vérité est `MiyabiProfilesData`.
- `CapabilityManager.get(new CapabilityToken<>() {})` : API Forge 47. `Capability.create` n'existe pas dans cette version.

**Écart assumé.** Les tests de `persist` chargent `CompoundTag` et `SavedData` du classpath Minecraft. Aucune initialisation de jeu n'est faite, et la suite reste sous la seconde. Le critère « tests du domaine sans Minecraft » vaut pour le modèle, pas pour le codec NBT.

**Vérifié [V-X].** Aller-retour NBT avec et sans hôte, refus d'une version future, refus d'un nom vide, quarantaine conservée après un nouvel enregistrement, remplacement et suppression.

**Non vérifié.** Attachement réel sur une maid en jeu, écriture sur disque au moment de la sauvegarde du monde, synchronisation côté client. À faire en tranche 2.3.

### 8.20 Miroir TLM branché — 12 décembre 2026

| Champ | Contenu |
|---|---|
| Clé TLM | `TaskDataKey<UUID>` sous `miyabi:profile_id`, codec `UUIDUtil.CODEC` |
| Enregistrement | `MiyabiExtension.registerTaskData` appelle `MaidProfiles.register` |
| Déclencheur | `EntityJoinLevelEvent`, monde serveur seulement |
| Création | `CompanionProfile`, hôte = UUID de la maid, nom tronqué à 32 caractères |
| Propriétaire | UUID du joueur, ou `Util.NIL_UUID` si la maid est sauvage |
| Écriture | `setAndSyncData` dans les données TLM, plus `MiyabiProfilesData.store` |
| Capability | `MaidProfileCapability.remember` remplit le `ProfileHandle` |

**DEC-38 — Création à l'entrée dans le monde.** Le profil est créé à `EntityJoinLevelEvent`, côté serveur. Une maid sauvage reçoit `Util.NIL_UUID` comme propriétaire. Une creation par apprivoisement n'est pas encore outillée : le propriétaire sera corrigé au premier chargement ultérieur, ou plus tard par un événement dédié.

**DEC-39 — Réparation par le même identifiant.** Si le miroir TLM pointe vers un profil absent de `MiyabiProfilesData`, le profil est recréé avec ce même `profileId`. L'identité survit à une perte de la sauvegarde des profils.

**Vérifié sur le serveur E0 [V-X].** Jar copié, serveur démarré, maid invoquée par RCON (`summon touhou_little_maid:maid`). Le journal affiche quatre fois `Miyabi profile <uuid> for maid <uuid> (nouveau)`. `save-all flush` écrit `world/data/miyabi_profiles.dat` (588 octets à la fin). Arrêt propre par RCON, code de sortie 0, `All dimensions are saved`.

**Non vérifié.**
- Relecture du miroir après redémarrage : les maids invoquées ne réapparaissent pas après un redémarrage sans joueur connecté. Le test n'a donc pas abouti.
- Remplissage de la capability : pas de commande pour le lire encore (tranche 2.3).
- Maid sauvage et correction du propriétaire : non testé.
- Redimensionnement d'une vraie sauvegarde sous charge : non testé.

**Observation.** Une maid invoquée à l'intérieur de blocs disparaît (suffocation probable). Celle invoquée au sol survit pendant toute la session.

### 8.21 Tranche 2.3 et correction du codec TLM — 12 décembre 2026

| Champ | Contenu |
|---|---|
| Commande | `/miyabi profile <cible>`, niveau de permission 2 |
| Lecture | `MaidProfiles.view` : profil, miroir, capability |
| Texte | `tools/ProfileReport`, pur, 5 tests |
| Bug corrigé | codec de `miyabi:profile_id` |

**DEC-40 — Codec TLM en compound.** `TaskDataRegister` caste le résultat du codec en `CompoundTag` (`TaskDataRegister$1.writeSaveData`). `UUIDUtil.CODEC` produit un texte : la sauvegarde de l'entité levait `ClassCastException` et la maid disparaissait au redémarrage. Le codec est maintenant un `RecordCodecBuilder` à un champ, qui produit `{id: [I; …]}` (UUID en tableau d'entiers).

**Découverte.** Le crash de sauvegarde expliquait la disparition des maids invoquées notée en §8.20. Ce n'était pas un problème de despawn.

**Vérifié sur E0 [V-X].**
- La commande renvoie `id`, `mirror` et `capability`, tous égaux.
- `save-all flush` sans exception.
- Arrêt propre par RCON, code 0.
- Après redémarrage : la maid revient, aucune création de profil, la commande renvoie le même identifiant. Le miroir et la capability sont donc relus correctement.

**Non vérifié.** Client et synchronisation de la capability côté client, deux maids pour un profil, migration d'un profil quarantainé.

### 8.22 R2 — mort, restauration et conflit d'hôtes — 12 décembre 2026

**DEC-41 — Deux hôtes.** Une maid qui porte un profil tenu par une maid **vivante** reçoit un profil neuf ; l'ancienne garde le sien ; un avertissement est journalisé. Si la porteuse est morte ou absente, la maid **reprend** le profil : l'hôte est mis à jour, l'identifiant ne change pas.

| Test | Résultat |
|---|---|
| Mort par `/kill`, restauration avec le même miroir | profil repris, hôte mis à jour |
| Mort par `/damage 1000`, restauration avec le même miroir | profil repris, même identifiant |
| Deux maids, même miroir, première vivante | nouvelle maid : profil neuf ; ancienne : profil inchangé |
| Redémarrage après ces tests | deux maids, deux profils distincts, hôtes corrects |

**Vérifié sur E0 [V-X].**
- Maid `d440d0ca` crée `93b89c10`. Après sa mort, la maid `d8e56862` porte le même miroir : le journal affiche `taken over by maid d8e56862`, et la commande renvoie le même `id`, le nouvel hôte, le même miroir et la capability.
- Maid `8c2fbce4`, morte par dégâts (`/damage 1000 minecraft:generic`), laisse le profil `ed5f28a3` dans la sauvegarde. Une maid invoquée avec ce miroir le reprend.
- Maid `e2e760b3`, invoquée avec le miroir `93b89c10` alors que `d8e56862` vit, reçoit `590e0d82`. Le journal affiche un avertissement `still held by maid d8e56862`. Les deux commandes montrent deux identifiants différents.
- Après redémarrage : deux maids présentes, profils `93b89c10` et `590e0d82`, hôtes corrects.

**Observation.** Au chargement, des entités en instance de suppression réapparaissent un instant et reprennent le profil, puis la porteuse vivante le reprend à son tour. L'état final est correct, mais l'hôte dépend de l'ordre de chargement. **[H]**

**Non vérifié.**
- Restauration par l'autel ou la chapelle TLM : le film n'est pas tombé sur E0 (maid sans propriétaire connecté), donc le chemin n'a pas été exercé. Le miroir, lui, conserve l'identifiant (test ci-dessus).
- Client et synchronisation de la capability.

### 8.23 Course au chargement corrigée — 12 décembre 2026

**DEC-42 — Une maid mourante ne décide pas.** Une maid dont les points de vie sont à zéro, ou qui est marquée pour suppression, ne reçoit pas de profil et ne compte pas comme porteuse vivante. Elle ne peut donc plus reprendre un profil au chargement et le retirer à sa porteuse.

**Cause.** Une maid tuée puis sauvegardée dans le même tick reste dans le fichier du monde. Au chargement suivant, elle existe un instant avec zéro point de vie. L'ancienne règle la voyait vivante et lui faisait reprendre le profil.

**Correctif.** `MaidProfiles.isLive` exige `isAlive()`, `!isRemoved()` et `!isDeadOrDying()`. Il filtre les deux côtés : la maid qui entre (`ensure`) et l'ancienne porteuse (`claim`).

**Vérifié sur E0 [V-X].** Maid `e3bebd20` (profil `b531c286`) tuée, puis `save-all flush` immédiat, puis redémarrage. Au chargement : **aucune** ligne de profil, pas de reprise par la maid morte. Restauration ensuite : une maid invoquée avec le miroir `b531c286` reprend le profil, hôte `327b336e`, même identifiant. Arrêt propre, code 0. Seule exception du journal : Patchouli absent (connue).

### 8.24 R3 — tâche `miyabi:companion` visible — 12 décembre 2026

| Champ | Contenu |
|---|---|
| Tâche | `MiyabiTask`, `miyabi:companion`, icône livre écrit, son ambiant vide |
| Cerveau | un comportement de présence, priorité 10 |
| Commande | `/miyabi task <cible> [<id>]`, `/miyabi tasks` |
| Texte | `tools/TaskReport`, pur, 4 tests |
| Bug corrigé | liste de cerveau immuable (DEC-43) |

**DEC-43 — Liste de cerveau modifiable.** `IMaidTask.createBrainTasks` doit rendre une liste **modifiable**. TLM y ajoute ses propres comportements de travail (`MaidBrain.registerWorkGoals`, ligne 135). Une liste `List.of` fait échouer `setTask` sur `UnsupportedOperationException`, après que le champ de tâche a déjà changé. `MiyabiTask` rend donc une `ArrayList`.

**Présence.** Le comportement démarre et rend la main dans le même tick. Il ne déplace rien, ne cible rien, et ne démarre que si la tâche active de la maid est `miyabi:companion`. Aucun comportement Miyabi ne tourne sur une autre tâche. **[D]** — vérifié dans le code, pas tracé à l'exécution.

**Vérifié sur E0 [V-X].**
- `/miyabi tasks` liste 22 tâches, dont `miyabi:companion`, trié.
- Maid `8c2fbce4`, tâche globale `touhou_little_maid:idle`. Affectation `miyabi:companion` : `Affectation refusee` avant le correctif, puis `active : oui` sans erreur.
- Retour à `touhou_little_maid:idle`, puis de nouveau `miyabi:companion` : succès, aucune exception.
- 20 s d'attente avec la tâche active : aucune erreur de tick.
- Deux redémarrages : la tâche revient `miyabi:companion`, le profil `ed5f28a3` reste identique, aucune création de profil. Arrêt propre, code 0.

**Non vérifié.**
- Bouton et écran Miyabi : tranche 3.2, aucun essai client.
- Nom, icône et position dans l'interface TLM : non regardés.
- Session d'une heure : pas faite. Le critère « les comportements ne cassent pas TLM » reste partiel.

### 8.25 R3 — bouton et fiche, conception — 12 décembre 2026

| Champ | Contenu |
|---|---|
| Bouton | `MaidContainerGuiEvent.Init`, clé `miyabi`, écran client |
| Écran | `client/ProfileScreen`, texte repris de `ProfileReport` |
| Canal | `miyabi:main`, version `1`, deux messages |
| Données | demande C2S par identifiant d'entité ; réponse S2C en lecture seule |

**DEC-44 — Bouton dans l'interface TLM.** Le bouton est ajouté par `MaidContainerGuiEvent.Init`, sous l'interface TLM. Il ouvre un écran Miyabi séparé. TLM n'accepte pas d'onglet ; l'architecture §13.2 le prévoyait déjà. Aucun paquet client n'est chargé sur un serveur dédié.

**DEC-45 — Canal minimal dès R3.** Le canal `miyabi:main` (DEC-24) ouvre avec deux messages : `ProfileRequest` (identifiant d'entité) et `ProfileReply` (profil, miroir, capability, tâche). Le serveur refuse une cible qui n'est pas une maid ou qui est à plus de 8 blocs. Aucune écriture. Le protocole est un entier ; un client et un serveur désaccordés affichent l'alerte au lieu de lire des champs décalés.

**DEC-46 — Clients sans Miyabi acceptés.** Le serveur accepte un client qui ne présente pas le canal (`NetworkRegistry.acceptMissingOr`). Le client, lui, exige la version 1 du serveur. Un joueur sans Miyabi peut donc rester connecté ; il ne voit simplement pas le bouton. Sans cette règle, le canal strict aurait refusé la connexion de tout client sans l'addon.

**Hors portée.** Onglets, pagination, permissions, actions. Le canal restera en version 1 jusqu'à R13.

**DEC-47 — Retour à la fiche TLM.** Le bouton était placé à `topPos + 166`, donc dans le panneau, dont l'image mesure 256 unités. Il est maintenant sous le panneau (`topPos + 260`), avec la largeur 80. À la fermeture, l'écran envoie `MaidGuiRequest` au serveur ; `MaidGuis.open` appelle `EntityMaid.openMaidGui`, le chemin officiel de TLM. La commande `/miyabi gui <cible>` fait la même chose.

**Protocole 2.** La réponse ajoute `ownerName`, résolu par le cache de profils du serveur. L'écran n'affiche plus que des identifiants courts, le nom de la maid à la place des clés `model.*`, et « identique », « absent » ou l'UUID complet en cas de désaccord. Le format complet reste dans `/miyabi profile`.

**Vérifié [V-X].** Compilation, 37 tests, `checkMiyabiBoundaries : OK`. Serveur E0 dédié : démarre avec le canal, aucune classe client chargée. CI du commit `47add41` (tranche 3.1) : run `49038038681`, succès.

**Confirmé par l'utilisateur, 13 décembre 2026.** Le bouton, son placement sous le panneau, l'affichage compact et le retour à la fiche TLM par `Échap` fonctionnent. Protocole 2 échangé sans erreur.

**Non vérifié.** Refus au-delà de 8 blocs, connexion d'un client sans Miyabi, session d'une heure.

### 8.26 R3 — cerveau inerte et jeton, conception — 13 décembre 2026

| Champ | Contenu |
|---|---|
| Cerveau | `MaidBrain`, `IExtraMaidBrain` : core, work, idle |
| Comportement | `Presence`, priorité 50, démarre et rend la main dans le même tick |
| Condition | tâche active `miyabi:companion` seulement |
| Objet | `miyabi:companion_token`, clic droit sur une entité |
| Effet | message `OpenProfile` (S2C), puis fiche Miyabi |

**DEC-48 — Trois points d'insertion, aucun choix.** `IExtraMaidBrain` ajoute le même comportement `Presence` aux activités `CORE`, `WORK` et `IDLE`. Il ne déplace rien, ne cible rien et n'écrit aucune mémoire. Un comportement qui reste démarré bloque les priorités suivantes : `Presence` rend donc la main dans le même tick. Il ne démarre que si la tâche active est `miyabi:companion`.

**DEC-49 — Jeton Miyabi.** Un objet `miyabi:companion_token` intercepte le clic droit sur une entité avant l'interface TLM. Le serveur vérifie la portée (8 blocs), puis envoie `OpenProfile`. Le client ouvre `ProfileScreen` et demande la fiche. Aucun onglet créatif pour l'instant : l'objet s'obtient par `/give`. Le modèle et la texture sont originaux (DEC-27).

**Hors portée.** Décisions, mémoire, cibles, déplacement, consommation de l'objet.

**Vérifié [V-X].** `BUILD SUCCESSFUL in 2m 7s`, 37 tests, 0 échec, `checkMiyabiBoundaries : OK`.

**Confirmé en jeu, 13 décembre 2026.** Le jeton s'obtient par `/give`, ouvre la fiche et ne laisse pas passer le clic vers TLM. Essai serveur de 4 minutes (01:49–01:52) avec une maid sur `miyabi:companion` : 20 TPS, aucune exception Miyabi, une erreur Patchouli connue au démarrage.

**DEC-50 — Le critère « 1 h de jeu » de G3 devient une limite théorique.** Le porteur du projet ne peut pas laisser le jeu tourner une heure. Le critère n'est pas mesuré. G3 est franchie avec réserve : les comportements compilent et un court essai serveur ne montre aucune erreur, mais aucune heure de jeu réelle n'est prouvée. La réserve sera levée à la première session longue (R4 ou plus tard). Aucun autre critère de G3 n'est modifié.

**Non vérifié.** Les trois comportements pendant une session longue (DEC-50). La trace des démarrages hors activité est livrée en R4 (DEC-51).

### 8.27 R4 — instrumentation, conception — 13 décembre 2026

| Champ | Contenu |
|---|---|
| Compteurs | `sim/BrainCounters` : contrôles, refus, démarrages, violations par activité |
| Mesure | `sim/TickMeter` : 256 échantillons, moyenne, p95, maximum |
| Crochet | `tools/MiyabiTick` : `ServerTickEvent`, phases START et END |
| Commande | `/miyabi stats` et `/miyabi stats reset` |

**DEC-51 — Compteur de démarrages et de violations.** Chaque contrôle de `Presence` incrémente un compteur par activité (core, work, idle, task). Quand la tâche active n'est pas `miyabi:companion`, le contrôle est un refus. Chaque démarrage incrémente aussi un compteur ; un démarrage avec une tâche différente incrémente les violations. `/miyabi stats` affiche les quatre colonnes par activité et le total. Le total des violations doit rester à zéro.

**DEC-52 — Mesure du temps de tick.** `TickMeter` garde le nombre d'échantillons, la moyenne et le maximum sur toute la vie du compteur, et le 95e centile sur une fenêtre glissante de 256 mesures. Deux compteurs : le tick serveur entier (START à END) et le démarrage de `Presence`. Aucun seuil n'est appliqué : R4 s'en servira pour le budget.

**Vérifié [V-X].** `BUILD SUCCESSFUL in 1m 6s`, 50 tests, 0 échec, `checkMiyabiBoundaries : OK`.

**Vérifié en jeu, 13 décembre 2026, E0.**

- Aucune maid : tous les compteurs à zéro.
- Une maid en tâche idle, 6 s : 133 contrôles, 133 refus, 0 démarrage, 0 violation.
- Même maid en `miyabi:companion`, 6 s : 130 démarrages, 0 violation. Coût du démarrage : 0,002 ms au maximum.
- Tick serveur sur 385 échantillons : moyenne 3,99 ms, p95 10,27 ms, maximum 40,78 ms.
- 20 contrôles refusés pendant la bascule de tâche : TLM garde l'ancienne tâche un instant. Aucun démarrage n'a eu lieu pendant ces contrôles.

**Conséquences.** `/miyabi stats` devient la preuve du critère « aucun comportement hors activité ». La réserve de G3 sur la trace est levée. Le budget de R4 se mesurera sur `serveur` et `presence`.

### 8.28 R4 — file de travaux et budget, conception — 13 décembre 2026

| Champ | Contenu |
|---|---|
| File | `sim/WorkQueue` : 1024 travaux, priorité décroissante, FIFO à priorité égale, échéance en tick |
| Budget | `sim/WorkScheduler` : 1 ms par tick, arrêt au dépassement, report au tick suivant |
| Crochet | fin de tick serveur, avant l'échantillon de durée, assertion de thread |
| Commande | `/miyabi work <n>` remplit la file pour l'essai |

**DEC-53 — File bornée.** Une priorité plus grande passe avant ; à priorité égale, l'ordre d'arrivée décide. Une échéance positive est un tick : un travail dont l'échéance est passée est jeté au prélèvement et compté. Une file pleine refuse le travail et le compte. La file est en mémoire : elle est perdue à l'arrêt du serveur. Aucune persistance avant qu'un besoin réel l'exige.

**DEC-54 — Budget coopératif.** Le budget vaut 1 ms par tick. La boucle vérifie l'horloge avant chaque travail. Un travail plus long que le budget n'est pas interrompu : le dépassement est mesuré, pas corrigé. Le reste de la file attend le tick suivant. Une exception dans un travail est comptée, le travail est perdu et le tick continue. L'horloge est injectée : les tests sont déterministes.

**DEC-55 — Crochet et thread.** Le planificateur tourne à la fin du tick serveur, avant l'échantillon de durée : son coût entre donc dans la mesure du tick. Il refuse de tourner hors du thread serveur (`MinecraftServer.isSameThread()`) et lève une exception. `/miyabi work <n>` soumet des travaux vides, priorité 0, sans échéance, pour l'essai.

**Vérifié [V-X].** `BUILD SUCCESSFUL in 1m 3s`, 59 tests, 0 échec, `checkMiyabiBoundaries : OK` (tâche `check`).

**Vérifié en jeu, 13 décembre 2026, E0.**

- 500 travaux : 500 soumis, 500 exécutés, 0 rejeté, 3 ticks saturés. Dernier passage : 0,001 ms.
- Deux lots de 1024 : 2548 soumis et exécutés, 0 rejeté, 6 ticks saturés. File vide à la lecture.
- Aucune exception Miyabi. Une erreur, connue : table Patchouli absente.
- Tick serveur sur 766 échantillons : moyenne 14,1 ms, p95 7,7 ms, maximum 132,5 ms. Les pics de démarrage restent dans la moyenne et le maximum ; le p95 porte sur la fenêtre.
- `Presence` : moyenne 0,001 ms, maximum 0,157 ms.

**Conséquences.** La file et le budget sont posés et mesurés. G4 reste ouverte : échéances éprouvées, priorités réellement utilisées, persistance éventuelle, LOD, scénario S0 et budget réglable manquent.

### 8.29 R4 — LOD, conception — 13 décembre 2026

| Champ | Contenu |
|---|---|
| Niveaux | `sim/Lod` : plein, réduit, dormant |
| Seuils | 32 et 128 blocs du joueur le plus proche ; aucun joueur : dormant |
| Périodes | 1, 8 et 200 ticks, décalage par identifiant de maid |
| Forçage | `/miyabi lod <plein\|reduit\|dormant\|auto>` |
| Mesure | `sim/LodCounters` : vus, travaux, nanosecondes par mode |

**DEC-56 — Trois niveaux par distance.** Plein jusqu'à 32 blocs, réduit jusqu'à 128, dormant au-delà. Sans joueur, la maid est dormante. TLM cesse déjà de faire ticker une entité loin d'un joueur ; le niveau dormant sert donc surtout au travail planifié et au banc d'essai. Les seuils sont provisoires : R14 les ajustera sur mesure.

**DEC-57 — Cadence et décalage.** Le niveau plein travaille chaque tick, le réduit un tick sur huit, le dormant un tick sur deux cents. Le décalage vient de l'identifiant de la maid, pour répartir la charge. Le mode peut être forcé par commande pour l'essai ; le forçage reste en mémoire et disparaît au redémarrage. `auto` rend la main à la distance.

**DEC-58 — Mesure par mode.** `LodCounters` compte les contrôles vus, les travaux exécutés et le temps cumulé, par mode. `/miyabi stats` les affiche. La comparaison plein / réduit prouve l'effet du LOD.

**Vérifié [V-X].** `BUILD SUCCESSFUL in 1m 2s`, 68 tests, 0 échec, `checkMiyabiBoundaries : OK`.

**Vérifié en jeu, 13 décembre 2026, E0.** Une maid en `miyabi:companion`, forcée par commande, fenêtres de 10 s. Le forçage précède la remise à zéro, sinon les ticks d'avant le forçage comptent.

- Plein : 220 vus, 220 travaux, 0,903 ms.
- Réduit, après 4 s de chauffe : 245 vus, 31 travaux, 0,079 ms.
- Dormant : 133 vus, 1 travail en 5 s, cohérent avec la période de 200 ticks.
- Auto sans joueur : dormant, 133 vus, 1 travail.

La première fenêtre réduite valait 0,428 ms à cause d'un seul passage à 0,414 ms au démarrage. Après chauffe, le temps cumulé est 11 fois plus bas qu'en plein et les travaux 7 fois moins nombreux. Le coût par passage reste voisin : c'est la fréquence qui baisse.

**Conséquences.** Le critère « LOD réduit mesurable » de G4 est rempli. G4 reste ouverte : échéances éprouvées, priorités réellement utilisées, persistance éventuelle et budget réglable manquent.

### 8.30 R4 — budget réglable et scénario S0 — 13 décembre 2026

| Champ | Contenu |
|---|---|
| Budget | réglable de 0 à 50 ms, défaut 1 ms, en mémoire |
| Commande | `/miyabi budget` et `/miyabi budget <ms>` |
| S0 | `sim/ScenarioS0` : 10 000 ticks, 1 travail de 0,1 ms par tick, rafale de 20 tous les 20 ticks |
| Rapport | `/miyabi bench s0 [ticks]`, texte `ScenarioReport` |

**DEC-59 — Budget réglable.** `/miyabi budget <ms>` change le budget du prochain tick, de 0 à 50 ms, sans redémarrage. La valeur reste en mémoire : un redémarrage revient à 1 ms. Aucun fichier de configuration avant qu'un besoin réel l'exige. Un budget de 0 affame la file ; c'est utile au banc, pas en jeu.

**DEC-60 — S0 du banc.** S0 signifie ici : aucune maid, aucun monde, une charge synthétique déterministe. Le tick dure 50 ms simulées. Chaque tick soumet un travail de 0,1 ms ; tous les 20 ticks, une rafale de 20 travaux ajoute 2 ms. Le scénario tourne hors de l'horloge réelle et ne dépend pas du monde : deux passages donnent le même rapport. Le S0 monde de l'architecture (10 min, 0 maid) reste une validation séparée, plus tard.

**Vérifié [V-X].** `BUILD SUCCESSFUL in 1m 28s`, 74 tests, 0 échec, `checkMiyabiBoundaries : OK`.

**Vérifié en jeu, 13 décembre 2026, E0.**

- Budget 1 ms, 10 000 ticks : 20 000 soumis, 19 989 exécutés, 11 en file à la fin, 0 rejeté, 0 échec, file maximale 11, 999 ticks saturés, 0 dépassement, 1998,9 ms de travail simulé.
- Deux passages identiques : `diff` vide.
- Budget 2 ms : 19 999 exécutés, 500 ticks saturés, 0 dépassement.
- Budget 0 ms sur 1 000 ticks : 0 exécuté, file maximale 2 000, 0 rejeté, 1 000 ticks saturés.
- Aucune exception Miyabi. Budget remis à 1 ms.

**Réessayé après la réécriture de la file (DEC-61).** Mêmes chiffres à budget 1 ms : 20 000 soumis, 19 989 exécutés, 11 en file, 999 ticks saturés, 0 dépassement ; deux passages identiques. Rien à corriger.

**Lecture.** Le budget est tenu : aucun passage ne dépasse 1 ms et aucun travail n'est perdu. Les 11 travaux restants viennent de la rafale du dernier tick ; ils sont comptés, pas oubliés. Un budget nul ne perd rien tant que la file n'est pas pleine : le travail attend.

**Conséquences.** VAL-004 et VAL-005 sont remplis au niveau du banc. G4 reste ouverte : priorités réellement utilisées, échéances éprouvées, persistance éventuelle et S0 monde à faire.

### 8.31 R4 — file réelle, priorité et configuration — 13 décembre 2026

| Champ | Contenu |
|---|---|
| File | vieillissement de 1 point par 20 ticks, plafond 10 ; soumission datée |
| Travail réel | `Presence` soumet un travail par démarrage, priorité 10, 5 ou 1 selon le LOD, échéance 20 ticks |
| Mesure | chronométrage par travail, quatre tranches |
| Budget | `config/miyabi-common.toml`, `budgetMs` de 0 à 50, défaut 1 |
| Aléa | `sim/ProfileRandom`, SplitMix64, graine tirée du profil et d'un sel |

**DEC-61 — Vieillissement.** Un travail qui attend gagne un point de priorité toutes les 20 ticks, jusqu'à 10 points. À priorité égale, l'ordre d'arrivée décide. Un travail ancien finit donc par passer devant un travail neuf de forte priorité. La file garde 1024 places et la même politique d'échéance.

**DEC-62 — Travail de présence par la file.** `Presence` ne fait plus ses compteurs en direct : il soumet un travail au planificateur, priorité 10, 5 ou 1 selon le LOD, échéance 20 ticks. Le compteur de cerveau reste dans le tick du comportement ; les compteurs LOD et la mesure de présence viennent du travail exécuté. Ce travail reste un jalon mince : deux incréments. `lod temps` mesure ce jalon, pas un coût de jeu. La soumission et l'exécution refusent un autre thread quand la file est liée ; la liaison est volatile et tombe à l'arrêt du serveur, qui vide aussi la file.

**DEC-63 — Chronométrage par travail.** Le planificateur mesure chaque travail avec son horloge, garde la moyenne, le maximum et quatre tranches : moins de 10 µs, moins de 100 µs, moins de 1 ms, au-delà. `/miyabi stats` affiche tout.

**DEC-64 — Budget en configuration.** `budgetMs` vit dans `config/miyabi-common.toml`, de 0 à 50, défaut 1. Il est appliqué au chargement et au rechargement de la configuration. `/miyabi budget` reste un réglage de session pour les essais.

**DEC-65 — Aléa déterministe par profil.** `ProfileRandom` est une suite SplitMix64 dont la graine vient de l'identifiant du profil et d'un sel. Même profil, même sel, même suite, sur toute machine. R5 s'en servira pour reproduire une décision.

**Vérifié [V-X].** `BUILD SUCCESSFUL in 1m 8s`, 87 tests, 0 échec, `checkMiyabiBoundaries : OK`.

**Vérifié en jeu, 13 décembre 2026, E0.**

- `config/miyabi-common.toml` créé avec `budgetMs = 1` ; `/miyabi budget` lit 1 au démarrage.
- Plein, 8 s : 171 soumis, 171 exécutés, 0 rejeté, 0 expiré. Moyenne 0,012 ms par travail, maximum 0,079 ms. Tranches : 71 sous 10 µs, 100 sous 100 µs.
- Budget 0, 8 s : 297 travaux en file, 0 exécuté, 297 ticks saturés. Aucune expiration, car sans budget la file n'est pas lue.
- Retour à 1 ms : 341 expirés, 86 exécutés, file vide, 0 rejeté. L'échéance de 20 ticks fonctionne.
- Un travail a mesuré 14,9 ms : c'est une pause du thread, pas le coût du travail (deux incréments atomiques). L'histogramme le compte au-delà de 1 ms.
- Aucune exception Miyabi.

**Bug corrigé pendant l'essai.** La première version datait l'échéance avec le temps de niveau et la comparait au compteur de ticks du serveur. Les deux valeurs n'ont pas la même origine : aucun travail n'expirait. Les deux viennent maintenant de `MinecraftServer.getTickCount()`.

**Revue à œil neuf, corrections.** Configuration déplacée dans `bootstrap`, faute de paquet hors convention. `boundThread` est volatile et vérifié aussi à l'exécution. La file et les compteurs sont vidés à l'arrêt du serveur : plus de travaux d'un monde à l'autre. Le prélèvement ne parcourt plus la liste deux fois. Les références DEC sont corrigées. Le test de famine vérifie le tick de passage (200) ; un test remplit les 1024 places et les vide sans perte.

**Conséquences.** Les critères « aucun travail perdu après report » et « aucune décision hors thread » ont maintenant un test et un usage réel. G4 reste ouverte pour le S0 monde et la décision de persistance.

### 8.32 R4 — S0 monde et clôture de G4 — 13 décembre 2026

| Champ | Contenu |
|---|---|
| Monde | `s0`, graine 424242, `minecraft:flat`, sans structure |
| Réglages | difficulté peaceful, view et simulation 10, aucune créature, aucun joueur |
| Durée | 602 s, 12 069 ticks |
| Maids | 0 au départ, 0 à la fin |
| Tick serveur | moyenne 1,278 ms, p95 2,153 ms, maximum 142,450 ms |
| TPS | 20,000 sur les trois dimensions |
| File | 0 soumis, 0 exécuté, 0 rejeté, 0 expiré |

**Mesure.** Le monde est neuf, généré avec la graine fixe. Le serveur démarre, ne reçoit aucun joueur et aucune maid, puis tourne 602 s. Le relevé vient de `/miyabi stats` et de `/forge tps`. Deux erreurs au démarrage, sans effet : clé `layers` absente du preset flat (vanilla utilise le preset par défaut) et table Patchouli.

**Comparaison avec le S0 du banc.** Le banc simule 10 000 ticks avec 20 000 travaux et 1 ms de budget : 999 ticks saturés, 0 dépassement, 1 998,9 ms de travail simulé. Le monde ne soumet aucun travail : la file reste vide et le budget n'est pas utilisé. Le monde mesure la base réelle du serveur, 1,278 ms par tick en moyenne, avec un p95 de 2,153 ms. Le banc mesure la capacité du planificateur ; le monde mesure la marge disponible. Les deux sont reproductibles : le banc donne deux rapports identiques, le monde a une graine et des réglages figés.

**État de G4 au 13 décembre 2026. Franchie avec réserve.** Les cinq critères ont une preuve : report puis exécution (test et jeu), budget tenu sur 10 000 ticks (S0 banc), aucun thread étranger accepté (garde et tests), LOD réduit mesuré (11 fois moins de temps), S0 reproductible (banc identique, monde figé). Réserves : le travail de `Presence` reste un jalon mince ; la persistance de la file n'est pas décidée ; le S0 monde n'a été mesuré qu'une fois.

### 8.33 R5 — besoins, traits et arbitrage — 13 décembre 2026

| Champ | Contenu |
|---|---|
| Besoins | 5 : énergie, satiété, social, purpose, confort ; 0 à 100 |
| Décroissance | 4 à 10 points par heure de jeu (1 000 ticks) |
| Traits | 6 axes de 0 à 1 : curiosité, diligence, sociabilité, prudence, ordre, générosité |
| Humeur | calculée de -100 à +100, jamais stockée |
| Arbitrage | urgence × poids, marge de 5 %, engagement de 200 ticks, seuil critique 20 |
| Intégration | le travail de `Presence` fait avancer l'esprit dans la file et le budget |

**DEC-66 — Cinq besoins.** Chaque besoin vaut de 0 à 100 et démarre entre 70 et 90, tiré du profil. La décroissance dépend du temps écoulé, pas de la cadence de décision : un passage en LOD réduit ne change pas la faim. Les taux sont des constantes de cette version ; ils passeront en datapack quand un équilibrage réel les réclamera.

**DEC-67 — Six traits.** Chaque axe vaut de 0 à 1 et vient du profil par `ProfileRandom`. Les traits ne changent pas les capacités : ils changent le poids d'un besoin dans l'arbitrage et la teinte de l'humeur. Une même maid garde ses traits après un redémarrage.

**DEC-68 — Humeur dérivée.** L'humeur vaut la moyenne des besoins ramenée de -100 à +100, plus une teinte de traits. Elle n'est jamais stockée : elle se recalcule à chaque tick d'esprit.

**DEC-69 — Arbitrage utilitaire.** Une seule intention active. Chaque intention vaut urgence × poids du trait. Une intention engagée depuis moins de 200 ticks garde la main, sauf si son besoin tombe sous 20. Sinon, une autre intention ne la remplace qu'avec 5 % de gain. Toute décision porte sa raison, affichée par `/miyabi mind`.

**DEC-70 — Intégration à la file.** Le travail que `Presence` soumet fait avancer l'esprit : décroissance, humeur, arbitrage. Il passe donc par la file, le budget, l'échéance et le LOD de R4. Les esprits vivent en mémoire, un par profil ; un redémarrage recrée les besoins et garde les traits. Aucune action n'est encore branchée : le focus est un état, pas un geste. R6 s'en chargera.

**Vérifié [V-X].** `BUILD SUCCESSFUL`, 107 tests, 0 échec, `checkMiyabiBoundaries : OK`.

**Vérifié en jeu, 13 décembre 2026, E0.** Profil `5d2442f1`, maid en `miyabi:companion`, LOD forcé en plein.

- À t0 : énergie 80,8, satiété 86,3, social 85,8, purpose 74,5, confort 85,8. Humeur 65. Focus « travailler », purpose 0,26 × 1,13.
- Après 10 s : énergie 79,7, satiété 84,5, social 83,6, purpose 73,2, confort 84,9. Humeur 62. Même focus, score 0,302.
- File : 321 travaux soumis et exécutés sur 328 ticks, 0 rejeté, 0 expiré.
- Aucune exception Miyabi.

**Revue à œil neuf, 13 décembre 2026.** Trois défauts corrigés avant commit.

- Le score du focus était mémorisé et devenait faux. Il est maintenant recalculé à chaque décision : un besoin satisfait ne garde plus un vieux score. Test `aSatisfiedFocusLosesItsOldScore`.
- Un besoin critique hors du focus attendait 200 ticks. L'engagement casse dès qu'un besoin quelconque tombe sous 20. Tests `aCriticalNeedOutsideTheFocusBreaksTheEngagement` et `aCriticalNeedBreaksTheEngagement`.
- Le trait `caution` ne servait à rien. Il pèse maintenant sur le confort, avec l'ordre. Test `cautionWeighsOnComfort`.

Deux corrections de qualité suivent : l'UUID de profil est lu une fois par `Presence` au lieu de chaque tick, et `Metrics.MIND` sépare le calcul d'esprit du temps mural du travail. `/miyabi stats` affiche la ligne `esprit`.

**Pourquoi des travaux dépassaient 1 ms.** Le calcul est mince ; la cause était la chaîne de raison.

- `String.format` pour la raison, à chaque tick, coûtait l'essentiel du temps tant que le code n'était pas compilé par la JVM. Remplacé par une concaténation : banc local, 0,57 µs par tick à chaud, 19,2 µs sur les 1 000 premiers.
- Avant correction, sur E0 à état stable : esprit 0,207 ms de moyenne, p95 0,319 ms, max 7,407 ms, 7 travaux sur 413 au-delà de 1 ms.
- Après correction, sur E0 à état stable (remise à zéro puis 20 s) : esprit 0,017 ms de moyenne, p95 0,033 ms, max 0,539 ms. Travail complet 0,020 ms de moyenne, max 1,695 ms. 807 travaux sur 1 236 sous 10 µs, 1 seul au-delà de 1 ms.
- La présence seule (deux compteurs) mesure jusqu'à 1,468 ms : ces dépassements restants sont des pauses du thread, pas du calcul Miyabi. Le budget compte le temps mural, donc il les inclut.
- Le premier passage (0,504 ms de moyenne, max 32,709 ms) mêlait chargement du monde, JIT et pauses. Il ne représente pas un état stable.

**Conséquences.** R5 est amorcée : besoins, traits, humeur et arbitrage fonctionnent et passent par la file. La table `Minds` ne retire pas encore les esprits des profils disparus : un esprit par profil vu, borné par le nombre de profils. G5 n'est pas franchie.

### 8.34 R5 — seuils, goûts, mémoire et mesure — 13 décembre 2026

| Champ | Contenu |
|---|---|
| Seuils | Un seuil critique et un seuil de gêne par besoin |
| Maintien critique | 40 ticks avant qu'un autre besoin critique prenne la main |
| Goûts | Une intention préférée (+10 %), une évitée (-10 %), tirées du profil |
| Persistance | `miyabi_minds.dat`, cinq besoins par profil, écrit toutes les 600 ticks et à l'arrêt |
| Trace | Anneau de 64 changements de focus, avec tick, score, raison et humeur |
| Mesure | `/miyabi bench mind [épisodes]`, 100 cycles par défaut |

**DEC-71 — Seuils par besoin et maintien critique.** Énergie 20/35, satiété 20/30, social 15/30, purpose 25/40, confort 15/30 (critique/gêne). Un besoin critique casse l'engagement, mais le focus garde 40 ticks avant qu'un autre besoin critique le remplace. Le scénario d'engagement a montré 3 épisodes de 1 tick sans ce maintien ; il n'en montre plus.

**DEC-72 — Préférences et aversions.** Le profil tire une intention préférée et une évitée, distinctes. Le score vaut urgence × poids × goût. Les goûts ne changent pas les capacités et ne se perdent pas au redémarrage, car ils viennent du profil.

**DEC-73 — Persistance des besoins.** Un `SavedData` séparé, `miyabi_minds`, garde cinq besoins par profil. Écriture toutes les 600 ticks et à l'arrêt. La fusion conserve les profils non chargés ; un instantané vide n'écrit rien, donc le tick 0 ne vide plus le fichier. Au chargement, les besoins reprennent leur valeur et le temps de jeu repart de zéro : aucun besoin ne décroît pendant que le serveur est arrêté. Un tag illisible est ignoré.

**Correction de persistance, 13 décembre 2026.** L'écriture remplaçait tout l'ensemble : un profil non chargé perdait ses besoins, et l'écriture du tick 0 vidait le fichier avant le premier tick de maid. `MiyabiMindsData.merge` fusionne désormais l'instantané avec l'état déjà sauvegardé et ignore un instantané vide. Trois tests couvrent le cas : `mergeKeepsUnloadedProfiles`, `mergeUpdatesOneProfileWithoutTouchingOthers`, `anEmptySnapshotWritesNothing`. Éprouvé sur E0 le 13 décembre 2026 : satiété forcée à 10, 9,5 à l'arrêt, 8,3 après redémarrage, focus « manger », trace repartie à un départ. Le tirage initial du profil vaut 85,5 : la valeur vient bien de la sauvegarde.

**DEC-74 — Trace complète.** Anneau de 64 entrées, une par changement de focus. Chaque entrée porte le tick, l'intention d'origine, la nouvelle, le score, la raison et l'humeur. Le diagnostic affiche les trois dernières et le nombre total de changements. La trace n'est pas sauvegardée.

**DEC-75 — Mesure de l'engagement.** `mind/EngagementScenario` simule un esprit neutre, cinq besoins à 80, une satisfaction de 0,02 point par tick sur le focus et une remise à 80 sous 5. Un épisode va d'un changement de focus au suivant. `/miyabi bench mind [épisodes]` rend le nombre d'épisodes, la durée moyenne, minimum et maximum, les épisodes sous 20 ticks et les ruptures sous seuil. `EngagementScenario.run(cycles, profil)` et `/miyabi bench profile <cible> [cycles]` rejouent la mesure avec les traits et les goûts réels d'un profil. C'est la préparation de G5, pas sa preuve.

**DEC-76 — Un besoin critique passe avant tout besoin non critique.** La mesure G5 a montré deux ruptures sous seuil sur quatre profils réels. À `5d721112`, le focus `WORK` (purpose 24,51, seuil 25) était quitté après 40 ticks pour `TALK` (social 32,8, non critique). À `9f6736e4`, `TALK` (social 14,48, seuil 15, évité) était quitté pour `REST` (énergie 25,4, non critique). Dans les deux cas, `best()` classait par score seul et le drapeau critique ne servait qu'à casser l'engagement : un besoin critique pouvait perdre contre un besoin non critique mieux noté. C'était un défaut de l'arbitre, pas un effet des goûts. Désormais, tout besoin actif sous son seuil critique passe avant les besoins non critiques ; entre critiques, le score décide. Le maintien de 40 ticks reste. Après correction, les quatre profils rendent 0 rupture et 0 épisode court sur 100 cycles.

**DEC-77 — Mode sans besoins (D-09).** `mind/NeedPolicy` retire un besoin du calcul sans le mettre à zéro : ni score, ni seuil critique. `NeedPolicy.WITHOUT_NEEDS` désactive les cinq besoins ; l'arbitre garde alors un focus stable, le goût préféré du profil ou « se poser ». Les besoins continuent de décroître pour le diagnostic. La clé `needsEnabled` (vrai par défaut) de la configuration commune choisit le mode au chargement ; `Minds.setPolicy` l'applique aux esprits créés ensuite. `/miyabi mind` affiche `mode : besoins` ou `mode : sans besoins`. `/miyabi bench mind` suit le mode : sans besoins, il rend 0 changement sur 20 000 ticks. Un esprit déjà créé garde son mode jusqu'au redémarrage.

**Correction de configuration, 13 décembre 2026.** La clé `needsEnabled` restait sans effet : `ConfigEvents` était abonné au bus Forge, alors que `ModConfigEvent` passe par le bus du mod. Aucun gestionnaire ne recevait l'événement. `ConfigEvents` passe désormais par `Bus.MOD`. La correction vaut aussi pour `budgetMs`.

**Preuves de la correction [V-X].** Six tests couvrent le cas : `aCriticalNeedOutranksANonCriticalNeed`, `anAvoidedCriticalFocusIsNotAbandoned`, `withoutNeedsTheFocusIsStable`, `theProfilesThatBrokeTheThresholdNoLongerBreakIt`, `withoutNeedsOneHundredCyclesKeepOneFocus` et `withoutNeedsTheFocusNeverChanges`. Mesure après correction, 100 cycles par profil réel : `5d721112` moyenne 212 ticks, min 49, max 341 ; `9f6736e4` moyenne 212, min 40, max 368 ; `3abd2e9f` moyenne 208, min 54, max 399 ; `d652aee6` moyenne 210, min 133, max 388. Zéro rupture, zéro épisode sous 20 ticks, 21 243, 21 260, 20 804 et 21 056 ticks simulés. Sans besoins : 0 changement, 0 rupture sur 20 000 ticks.

**Vérifié en jeu, 13 décembre 2026, E0.** Nouveau jar dans `mods`, quatre maids invoquées, quatre profils : `5d2442f1`, `7ae776e1`, `0ab8695e`, `c5343e5a`. `/miyabi bench profile` sur 100 cycles : moyennes 211, 208, 214 et 210 ticks ; minimum 67, 40, 52 et 77 ; maximum 375, 382, 383 et 400 ; 0 épisode sous 20 ticks ; 0 rupture sous seuil sur les quatre profils. Ensuite `needsEnabled = false` et redémarrage : profil `5d2442f1`, `mode : sans besoins`, focus « se reposer » (goût préféré, score 0), trace à 1 changement, même focus 10 s plus tard. `/miyabi bench mind 100` rend « aucun changement », 0 rupture, 20 000 ticks. Les besoins continuent de décroître (social 4,1 puis 1,6) sans guider l'arbitrage.

**Vérifié [V-X].** `BUILD SUCCESSFUL`, 138 tests, 0 échec, `checkMiyabiBoundaries : OK`.

**Vérifié en jeu, 13 décembre 2026, E0.** Profil `5d2442f1`.

- Besoins affichés avec leur seuil : énergie 80,3 (20), satiété 85,5 (20), social 84,8 (15), purpose 73,9 (25), confort 85,4 (15).
- Goûts : préfère « se reposer », évite « parler ». Score du focus « travailler » 0,294, avec purpose 0,26 × 1,13.
- Trace : 2 changements après avoir forcé la satiété à 10. `t=26 depart -> WORK`, puis `t=127 WORK -> EAT (0,812, satiete 0,90 x 0,90, humeur 29)`. Focus « manger ».
- Arrêt avec satiété 9,5. Redémarrage : satiété 8,2, focus « manger », trace repartie à un départ. La valeur vient de la sauvegarde, pas du tirage initial (85,5).
- Engagement sur 100 cycles : moyenne 211 ticks, minimum 40, maximum 379, 0 épisode sous 20 ticks, 0 rupture sous seuil, 21 135 ticks simulés. Avant le maintien critique : minimum 1 tick, 3 épisodes courts.
- Aucune exception Miyabi.

**Limites.** La trace et les goûts ne sont pas sauvegardés ; seuls les besoins le sont. Le scénario d'engagement rejoue les traits et les goûts réels, mais sans monde ni actions : il éprouve l'arbitre, pas les actions de R6. Le mode sans besoins se règle au chargement ; un esprit déjà créé garde son mode jusqu'au redémarrage. G5 n'est pas franchie : VAL-006 attend l'observation par un tiers.

---

**Statut** : 77 décisions, 40 acceptées (DEC-31 à DEC-42, DEC-50 à DEC-77), 34 vérifiées en jeu (DEC-33, DEC-38, DEC-40, DEC-41, DEC-42, DEC-43, DEC-49, DEC-51, DEC-52, DEC-53, DEC-54, DEC-55, DEC-56, DEC-57, DEC-58, DEC-59, DEC-60, DEC-61, DEC-62, DEC-63, DEC-64, DEC-65, DEC-66, DEC-67, DEC-68, DEC-69, DEC-70, DEC-71, DEC-72, DEC-73, DEC-74, DEC-75, DEC-76, DEC-77).
