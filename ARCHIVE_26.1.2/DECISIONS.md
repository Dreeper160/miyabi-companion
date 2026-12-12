# Registre des décisions — Miyabi Companion Next Generation

**Version :** 1 (initialisé le 12 décembre 2026)
**Portée :** décisions d'architecture et de projet
**Règle :** une décision acceptée ne se modifie pas silencieusement. Toute évolution produit une nouvelle entrée.

---

## 0. Comment utiliser ce registre

### 0.1 Statuts

| Statut | Sens | Conséquence |
|---|---|---|
| **proposé** | Rédigé, non approuvé par le porteur du projet | Peut être utilisé pour prototyper, pas pour figer |
| **accepté** | Validé explicitement | Ne change plus sans nouvelle entrée |
| **rejeté** | Refusé | Conservé pour mémoire, avec la raison |
| **à réexaminer** | Défaut appliqué, révision prévue | Une date ou une phase de réexamen est indiquée |

### 0.2 Deux familles d'identifiants

| Préfixe | Sens | Où |
|---|---|---|
| `DEC-xx` | Décision prise ou proposée par les documents | Ce registre |
| `D-xx` | Décision ouverte réservée au porteur du projet | Cahier des charges, annexe B |

Une `D-xx` peut devenir une `DEC-xx` quand elle est tranchée. L'inverse n'est pas vrai : une `DEC-xx` ne redevient pas une question ouverte sans nouvelle entrée.

### 0.3 Date et contexte

Toutes les entrées initiales sont datées du **12 décembre 2026** et proviennent de la mission de consolidation technique. Elles s'appuient sur le cahier des charges 0.2 et sur `ARCHITECTURE_TECHNIQUE_MIYABI_NEXT_GEN.md`.

---

## 1. Index

| Id | Sujet | Statut | Réexamen |
|---|---|---|---|
| DEC-01 | Fondation : fork gelé et extraction | proposé | après P-00 |
| DEC-02 | Profil en `SavedData`, entité = projection | proposé | après P-01 |
| DEC-03 | Arbitre unique et Utility AI | proposé | après P-02 |
| DEC-04 | HTN pour les projets, BT/FSM pour l'exécution | proposé | après P-06 |
| DEC-05 | Ordonnanceur coopératif mono-thread | proposé | après P-02 |
| DEC-06 | Modules Gradle multiples, domaine Java pur | proposé | après P-14 |
| DEC-07 | Budgets paramétriques et dégradation à six niveaux | proposé | après P-05 |
| DEC-08 | Intentions montantes, vues paginées | proposé | après R11 |
| DEC-09 | Maisonnée par joueur, permissions explicites | proposé | après R2 |
| DEC-10 | LLM en périphérie, désactivé par défaut | proposé | après R10 |
| DEC-11 | Réservations avec bail et expiration | proposé | après P-11 |
| DEC-12 | Journal d'intentions pour les actions irréversibles | proposé | après P-07 |
| DEC-13 | API versionnée, compatibilité partielle | proposé | après R13 |
| DEC-14 | Aucune simulation hors ligne | proposé | après R13 |
| DEC-15 | Compatibilité Bedrock partielle d'abord | proposé | après P-13 |
| DEC-16 | Mémoire bornée et compaction par saillance | proposé | après P-09 |

**Décisions ouvertes associées.** `D-01`, `D-02`, `D-03`, `D-04`, `D-06`, `D-07`, `D-08`, `D-09`, `D-10`, `D-11`, `D-12`, `D-13`, `D-14` restent dans le cahier, annexe B. Elles sont rappelées au §3.

---

## 2. Décisions détaillées

### DEC-01 — Fondation : fork gelé et extraction

- **Date :** 12/12/2026
- **Contexte :** le dépôt `TouhouLittleMaid/TouhouLittleMaid-26.1` est un fork d'un fork, inactif depuis le 24 août 2026, sous MIT pour le code et CC BY-NC-SA 4.0 pour les assets.
- **Problème :** partir d'un fork suivi expose aux merges et à la contamination d'identité ; réimplémenter jette le pipeline de rendu, actif le plus coûteux.
- **Solutions envisagées :** C1 fork suivi ; C2 fork gelé + extraction ; C3 réimplémentation sélective.
- **Retenue :** C2, gel au commit `73673c66db4f43bb8f1e750611e3af3696d20bb5`, modules Miyabi à côté, code hérité modifié en dernier recours.
- **Raisons :** frontière nette, migration mesurable, pas de merge continu, assets immédiatement disponibles.
- **Conséquences positives :** démarrage rapide, compatibilité de rendu, dette héritée visible.
- **Conséquences négatives :** deux styles de code, maintenance des montées NeoForge à notre charge, duplication temporaire.
- **Alternatives écartées :** C1 (dépendance au rythme amont), C3 (coût de reconstruction du rendu).
- **Statut :** proposé. **Dépend de :** D-01 et P-00.

### DEC-02 — Profil en `SavedData`, entité = projection

- **Date :** 12/12/2026
- **Contexte :** la base héritée stocke les données dans l'entité ; un compagnon sans entité n'existe pas.
- **Problème :** faire survivre l'identité à l'entité, au chunk, au redémarrage et à la déconnexion.
- **Solutions envisagées :** attache d'entité ; `SavedData` par monde ; stockage par fichier ; hybride.
- **Retenue :** `SavedData` par monde pour le métier ; attache d'entité pour la présentation seulement.
- **Raisons :** survie hors chunk, indépendance de l'entité, mécanisme natif NeoForge.
- **Conséquences positives :** reprise fiable, dormants possibles, sauvegarde découplée du chargement.
- **Conséquences négatives :** taille à surveiller, écriture groupée à concevoir, migration à maintenir.
- **Alternatives écartées :** attache d'entité (ne couvre pas les dormants), fichier par profil (coût d'I/O et d'index).
- **Statut :** proposé. **Dépend de :** D-04 et P-01.

### DEC-03 — Arbitre unique et Utility AI

- **Date :** 12/12/2026
- **Contexte :** la base héritée empile des tâches sans arbitre global ; un projet et une envie personnelle peuvent se contredire.
- **Problème :** garantir une seule intention exécutée par compagnon et par cycle.
- **Solutions envisagées :** deux planificateurs ; GOAP ; utility AI ; priorité statique.
- **Retenue :** arbitre unique, utility AI, avec hystérésis et détecteur d'oscillation.
- **Raisons :** choix nuancé, personnalité intégrable, coût faible, explicable avec une trace.
- **Conséquences positives :** cohérence, lisibilité, personnalité effective.
- **Conséquences négatives :** réglage délicat, risque d'oscillation, dépendance à une trace de qualité.
- **Alternatives écartées :** GOAP (coût et explicabilité), priorité statique (rigide).
- **Statut :** proposé. **Dépend de :** P-02.

### DEC-04 — HTN pour les projets, BT/FSM pour l'exécution

- **Date :** 12/12/2026
- **Contexte :** un projet est un objectif, pas une liste de tâches ; l'exécution doit rester simple et reprenable.
- **Problème :** décomposer un objectif en tâches lisibles et bornées, puis exécuter sans re-planifier à chaque tick.
- **Solutions envisagées :** HTN ; GOAP ; scripts ; arbres de comportement seuls.
- **Retenue :** HTN pour les projets, BT/FSM pour l'exécution, GOAP borné en secours local.
- **Raisons :** plans lisibles, profondeur bornée, séparation décision/exécution.
- **Conséquences positives :** explicabilité, coût maîtrisé, réparation locale possible.
- **Conséquences négatives :** rigidité hors méthodes prévues, bibliothèque de méthodes à écrire.
- **Alternatives écartées :** GOAP partout (plans illisibles), scripts (non composables).
- **Statut :** proposé. **Dépend de :** P-06.

### DEC-05 — Ordonnanceur coopératif mono-thread

- **Date :** 12/12/2026
- **Contexte :** le tick par entité ne permet ni budget global ni ordre déterministe.
- **Problème :** répartir un budget entre réflexes, besoins, planification et entretien, sans famine.
- **Solutions envisagées :** boucle par entité ; ordonnanceur coopératif ; multi-thread ; hybride.
- **Retenue :** ordonnanceur coopératif mono-thread, threads uniquement pour calculs purs sur instantané.
- **Raisons :** déterminisme, budget mesurable, aucune corruption d'état.
- **Conséquences positives :** p99 contrôlable, instrumentation naturelle, reprise possible.
- **Conséquences négatives :** point de contention, tout travail doit être découpable.
- **Alternatives écartées :** multi-thread général (non déterministe, accès au monde interdit).
- **Statut :** proposé. **Dépend de :** D-10 et P-02.

### DEC-06 — Modules Gradle multiples, domaine Java pur

- **Date :** 12/12/2026
- **Contexte :** la base héritée est un projet unique sans tests ; un domaine noyé dans Minecraft n'est pas testable.
- **Problème :** garantir mécaniquement l'absence de dépendance au jeu dans le domaine.
- **Solutions envisagées :** mono-projet avec paquets ; multi-projets Gradle.
- **Retenue :** multi-projets, `core`, `profile`, `sim`, `mind`, `projects` sans Minecraft.
- **Raisons :** frontière vérifiée par le compilateur, tests en secondes.
- **Conséquences positives :** testabilité réelle, remplacement de module possible.
- **Conséquences négatives :** build plus lourd, publication interne, configuration initiale.
- **Alternatives écartées :** paquets (frontière conventionnelle, non vérifiée).
- **Statut :** proposé. **Dépend de :** P-14.

### DEC-07 — Budgets paramétriques et dégradation à six niveaux

- **Date :** 12/12/2026
- **Contexte :** la version 0.1 du cahier affichait un total de 2,7 ms sans modèle ni cohérence par compagnon.
- **Problème :** disposer d'un budget qui se recalcule par scénario et qui ne devienne pas un plafond arbitraire.
- **Solutions envisagées :** table fixe ; plafond de population ; modèle paramétrique + dégradation.
- **Retenue :** modèle paramétrique à huit paramètres, enveloppe de 2,7 ms en S3, six niveaux de dégradation.
- **Raisons :** honnêteté des chiffres, révision possible après mesure, pas de plafond dur.
- **Conséquences positives :** budget vérifiable, comportement dégradé visible, pas de promesse fausse.
- **Conséquences négatives :** paramètres à mesurer, réglage de la dégradation, risque d'oscillation.
- **Alternatives écartées :** plafond fixe (contraire au brief), table fixe (fausse précision).
- **Statut :** proposé. **Dépend de :** P-05.

### DEC-08 — Intentions montantes, vues paginées

- **Date :** 12/12/2026
- **Contexte :** un projet complexe ne tient pas dans un payload de 32 Kio ; le client ne doit pas décider.
- **Problème :** synchroniser sans saturer et sans faire confiance au client.
- **Solutions envisagées :** synchronisation totale ; intentions + vues paginées ; calcul client.
- **Retenue :** intentions validées côté serveur, vues paginées, deltas agrégés.
- **Raisons :** bande passante bornée, sécurité, client simple.
- **Conséquences positives :** pas de saturation à l'ouverture, pas de triche par client modifié.
- **Conséquences négatives :** pagination à concevoir, latence de consultation.
- **Alternatives écartées :** total (pic réseau), calcul client (incohérence).
- **Statut :** proposé. **Dépend de :** R11.

### DEC-09 — Maisonnée par joueur, permissions explicites

- **Date :** 12/12/2026
- **Contexte :** le multijoueur est un mode normal, pas une exception ; la propriété doit être claire.
- **Problème :** définir qui possède, qui ordonne, qui valide une action destructive.
- **Solutions envisagées :** solo de fait ; maisonnée par joueur ; partage communautaire.
- **Retenue :** maisonnée par joueur, propriétaire unique, droits délégués, matrice de permissions.
- **Raisons :** modèle simple, prévisible, compatible serveur dédié.
- **Conséquences positives :** pas de copropriété ambiguë, grief traçable.
- **Conséquences négatives :** inter-maisonnées à construire, migration si le modèle change.
- **Alternatives écartées :** partage communautaire (conflits), solo de fait (contraire à F-28).
- **Statut :** proposé. **Dépend de :** D-13 et P-01.

### DEC-10 — LLM en périphérie, désactivé par défaut

- **Date :** 12/12/2026
- **Contexte :** la base héritée contient un agent LLM de 138 fichiers ; un LLM n'est ni déterministe ni vérifiable.
- **Problème :** garder un dialogue de qualité sans mettre le LLM dans le chemin de décision.
- **Solutions envisagées :** LLM planificateur ; LLM en périphérie ; aucun LLM.
- **Retenue :** LLM en périphérie (dialogue, résumés), désactivé par défaut, derrière un port.
- **Raisons :** déterminisme préservé, aucune dépendance réseau obligatoire.
- **Conséquences positives :** fonction optionnelle, sécurité, coût nul par défaut.
- **Conséquences négatives :** dialogue moins riche par défaut, port à maintenir.
- **Alternatives écartées :** LLM décideur (non testable), aucun LLM (perte d'affect).
- **Statut :** proposé. **Dépend de :** D-07 et D-12.

### DEC-11 — Réservations avec bail et expiration

- **Date :** 12/12/2026
- **Contexte :** plusieurs compagnons peuvent viser le même bloc, le même coffre ou le même objet.
- **Problème :** éviter le double travail et les blocages permanents.
- **Solutions envisagées :** verrou permanent ; aucune réservation ; bail avec expiration.
- **Retenue :** réservation avec propriétaire, bail, expiration, journal.
- **Raisons :** pas de fuite, reprise possible, contention visible.
- **Conséquences positives :** zéro double consommation en théorie, récupération après incident.
- **Conséquences négatives :** contention à gérer, expiration à régler.
- **Alternatives écartées :** verrou permanent (fuite garantie), aucune réservation (doublons).
- **Statut :** proposé. **Dépend de :** P-11.

### DEC-12 — Journal d'intentions pour les actions irréversibles

- **Date :** 12/12/2026
- **Contexte :** une coupure pendant une action destructive peut laisser un plan faux.
- **Problème :** reprendre sans double effet ni tâche perdue.
- **Solutions envisagées :** sauvegarde seule ; journal d'intentions ; transaction monde.
- **Retenue :** journal append-only, intention → effet → confirmation, idempotence par `opId`.
- **Raisons :** reprise vérifiable, coût d'écriture limité aux actions irréversibles.
- **Conséquences positives :** aucune double consommation après plantage.
- **Conséquences négatives :** écriture supplémentaire, troncature à gérer.
- **Alternatives écartées :** sauvegarde seule (perte d'information), transaction impossible sur le monde.
- **Statut :** proposé. **Dépend de :** P-07.

### DEC-13 — API versionnée, compatibilité partielle

- **Date :** 12/12/2026
- **Contexte :** 74 fichiers d'API héritée, des addons existants, une identité de produit différente.
- **Problème :** préserver une partie de l'écosystème sans figer l'architecture neuve.
- **Solutions envisagées :** compatibilité totale ; partielle ; rupture.
- **Retenue :** compatibilité partielle, ponts explicites, dépréciation annoncée, version d'API.
- **Raisons :** liberté de conception, respect des addons, dette bornée.
- **Conséquences positives :** addons préservés en partie, API neuve non contrainte.
- **Conséquences négatives :** couche de compatibilité à maintenir, documentation double.
- **Alternatives écartées :** totale (fige l'architecture), rupture (perte sèche).
- **Statut :** proposé. **Dépend de :** D-02.

### DEC-14 — Aucune simulation hors ligne

- **Date :** 12/12/2026
- **Contexte :** simuler un monde sans joueur coûte du CPU et produit des surprises.
- **Problème :** décider ce qui se passe quand personne n'est connecté.
- **Solutions envisagées :** aucune simulation ; abstraite ; complète.
- **Retenue :** aucune simulation hors ligne ; les projets sont suspendus et reprennent au chargement.
- **Raisons :** coût nul, comportement prévisible, pas d'exploitation.
- **Conséquences positives :** serveur économe, aucun événement inattendu.
- **Conséquences négatives :** les projets n'avancent pas en l'absence du joueur.
- **Alternatives écartées :** simulation complète (coût et surprise).
- **Statut :** proposé. **Dépend de :** D-08.

### DEC-15 — Compatibilité Bedrock partielle d'abord

- **Date :** 12/12/2026
- **Contexte :** le pipeline de rendu hérité est le principal actif technique ; les assets hérités sont sous licence non commerciale.
- **Problème :** réutiliser le pipeline sans hériter des assets ni promettre une compatibilité totale non testée.
- **Solutions envisagées :** compatibilité complète ; partielle ; format propre.
- **Retenue :** compatibilité partielle d'abord, assets propres, extension après P-13.
- **Raisons :** démarrage rapide, conformité de licence, promesse tenable.
- **Conséquences positives :** rendu immédiat, aucune dépendance aux assets NC.
- **Conséquences négatives :** certains packs ne fonctionneront pas, à documenter.
- **Alternatives écartées :** complète (non prouvée), format propre (coût élevé).
- **Statut :** proposé. **Dépend de :** D-14 et P-13.

### DEC-16 — Mémoire bornée et compaction par saillance

- **Date :** 12/12/2026
- **Contexte :** la mémoire est le poste dominant de la taille du profil ; une mémoire illimitée est intenable.
- **Problème :** garder des souvenirs utiles dans un budget fixé.
- **Solutions envisagées :** mémoire illimitée ; aucune mémoire ; bornée avec compaction.
- **Retenue :** épisodes bornés (64–256), faits bornés, compaction par saillance.
- **Raisons :** budget tenable, oubli explicable, qualité préservée.
- **Conséquences positives :** taille maîtrisée, oubli narrativement cohérent.
- **Conséquences négatives :** perte d'information, réglage de la saillance.
- **Alternatives écartées :** illimitée (taille), aucune (perte de crédibilité).
- **Statut :** proposé. **Dépend de :** P-09.

---

## 3. Décisions ouvertes rappelées

| Id | Sujet | Classe | Défaut appliqué | Réexamen |
|---|---|---|---|---|
| D-01 | Rapport à la base 26.1 | B | C2, gel `73673c6` | G0 |
| D-02 | API héritée et addons | I | Compatibilité partielle | R13 |
| D-03 | Mort, résurrection, copie | I | Mort réversible, copie interdite | R2 |
| D-04 | Persistance principale | B | `SavedData` par monde | P-01 |
| D-05 | Apprentissage des capacités | R | Par pratique, désactivable | R6 |
| D-06 | Plafond et dégradation | I | Aucun plafond dur | R12 |
| D-07 | Rôle du LLM | P | Périphérie, désactivé | R10 |
| D-08 | Monde sans joueur | I | Aucune simulation | R13 |
| D-09 | Mode sans besoins | I | Désactivable, signalé | R5 |
| D-10 | Multi-thread | I | Calculs purs seulement | R12 |
| D-11 | Format de contenu | I | Ouvert, import validé | R13 |
| D-12 | Service de génération | P | Aucun par défaut | R10 |
| D-13 | Multijoueur et permissions | B | Maisonnée par joueur | R2 |
| D-14 | Modèles Bedrock | P | Partielle d'abord | P-13 |

**Rappel.** Les classes sont définies au cahier §1.9 : B bloquante, I importante et reportable, P périphérique, R réglage. Une décision de classe P ne bloque aucune porte.

---

## 4. Journal des modifications

| Date | Entrée | Changement |
|---|---|---|
| 12/12/2026 | DEC-01 à DEC-16 | Création du registre |
| 12/12/2026 | — | Aucune décision acceptée à ce jour : toutes sont proposées |
