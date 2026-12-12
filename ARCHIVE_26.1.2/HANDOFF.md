# Transmission — Miyabi Companion Next Generation

**Mise à jour :** 12 décembre 2026
**Objet :** permettre à un autre agent de reprendre le projet sans relire l'historique de conversation
**Règle :** ce document décrit l'état réel, pas l'état souhaité. Ce qui n'est pas fait est écrit comme non fait.

---

## 1. État actuel

| Élément | État |
|---|---|
| Phase du projet | **Documentation terminée ; phase R0 non démarrée** |
| Code de production | Aucun. Aucun dépôt de code Miyabi n'existe |
| Portage | Aucun. Aucun fichier de Touhou Little Maid n'a été copié |
| Livrables documentaires | Cahier v0.2, architecture, roadmap, rapport de synthèse, cinq registres |
| Fondation technique | **Non validée.** P-00 n'a pas été exécutée |
| Décisions bloquantes | **Non tranchées** : D-01, D-04, D-13 |
| Décisions d'architecture | 16 propositions (`DEC-01` à `DEC-16`), aucune acceptée |
| Tests exécutés | Aucun test de jeu. Seuls des contrôles documentaires et des vérifications de dépôt |

**Ce que cela signifie pour la suite.** Le projet est prêt à démarrer R0, pas R1. Toute personne qui commence à écrire du code avant G0 travaille sur une fondation non prouvée.

---

## 2. Phase en cours

**Phase R0 — Validation de la fondation et cadrage**, non commencée.

La première action est l'exécution de **P-00** (cahier §1.7) : identification de la source, licences, dépendances, compilation, client, serveur dédié, apparition d'une maid, interactions, sauvegarde, rechargement, analyse des journaux.

Tant que P-00 n'a pas de journal, la porte G0 reste fermée.

---

## 3. Dernières interventions

| Date | Intervention | Résultat |
|---|---|---|
| 11/12/2026 | Rédaction du cahier des charges v0.1 | Livré, 14 décisions, 18 risques, 17 questions |
| 12/12/2026 | Vérification de la fondation (API GitHub, build) | Trois corrections de faits, dépendances documentées |
| 12/12/2026 | Cahier v0.2 | P-00, budgets paramétriques, multijoueur, classes de décisions |
| 12/12/2026 | Architecture technique | 14 modules, profil, intelligence, scheduler, TLM |
| 12/12/2026 | Roadmap | 14 phases, 14 portes, 6 jalons |
| 12/12/2026 | Registres de suivi | Créés et initialisés |

Détail complet dans `RAPPORT.md`.

---

## 4. Décisions à respecter

### 4.1 Décisions déjà structurantes (proposées, à ne pas contredire sans entrée)

| Id | Décision | Conséquence pratique |
|---|---|---|
| DEC-01 | Fork gelé au commit `73673c6` | Ne pas merger l'amont sans décision |
| DEC-02 | Profil en `SavedData`, entité = projection | Ne jamais écrire le métier dans l'entité |
| DEC-03 | Arbitre unique | Ne pas ajouter un second décideur |
| DEC-04 | HTN projets, BT/FSM exécution | Ne pas mettre de planification dans l'exécution |
| DEC-05 | Ordonnanceur mono-thread | Ne pas lire le monde depuis un thread |
| DEC-06 | Modules Gradle, domaine pur | Ne pas importer Minecraft dans le domaine |
| DEC-07 | Budgets paramétriques, dégradation | Ne pas introduire de plafond dur |
| DEC-08 | Intentions montantes, vues paginées | Ne pas envoyer d'état total |
| DEC-09 | Maisonnée par joueur | Ne pas créer de copropriété |
| DEC-10 | LLM en périphérie | Ne jamais laisser un LLM décider |
| DEC-11 | Réservations avec bail | Ne pas créer de verrou permanent |
| DEC-12 | Journal d'intentions | Ne pas modifier le monde sans trace |
| DEC-13 | API partiellement compatible | Ne pas casser un addon sans dépréciation |
| DEC-14 | Aucune simulation hors ligne | Ne pas simuler sans joueur |
| DEC-15 | Bedrock partiel d'abord | Ne pas promettre la compatibilité totale |
| DEC-16 | Mémoire bornée | Ne pas stocker une mémoire illimitée |

### 4.2 Décisions ouvertes à ne pas trancher seul

D-01 (base), D-02 (API), D-03 (mort/copie), D-04 (persistance), D-05 (apprentissage), D-06 (plafond), D-07 (LLM), D-08 (hors ligne), D-09 (besoins), D-10 (threads), D-11 (format), D-12 (service), D-13 (multijoueur), D-14 (assets Bedrock). Voir cahier annexe B et `DECISIONS.md` §3.

**Règle.** Un agent peut appliquer le défaut sûr documenté, mais il doit l'écrire comme défaut, pas comme décision acceptée.

---

## 5. Architecture actuelle

| Module | Nom | Rôle |
|---|---|---|
| M-01 | `miyabi-core` | Valeurs, identifiants, événements, invariants |
| M-02 | `miyabi-profile` | Profil, cycle de vie, migrations |
| M-03 | `miyabi-persist` | Codecs, `SavedData`, journal, quarantaine |
| M-04 | `miyabi-sim` | Horloge, aléa, ordonnanceur, budgets, LOD |
| M-05 | `miyabi-mind` | Besoins, traits, humeur, mémoire, relations, arbitre |
| M-06 | `miyabi-projects` | Objectifs, plans HTN, contrats, réservations, reprise |
| M-07 | `miyabi-world` | Perception, navigation, blocs, conteneurs |
| M-08 | `miyabi-actor` | Entité, matérialisation, exécution, équipement, combat |
| M-09 | `miyabi-content` | Métiers, compétences, recettes, tenues |
| M-10 | `miyabi-net` | Payloads, vues, pagination, validation |
| M-11 | `miyabi-client` | Écrans, HUD, rendu |
| M-12 | `miyabi-compat` | TLM, Jade, JEI, Curios |
| M-13 | `miyabi-api` | Surface publique, extensions |
| M-14 | `miyabi-tools` | Diagnostic, commandes, instrumentation |

**Règles non négociables.** Le domaine ne connaît pas Minecraft. Le client ne décide pas. L'entité n'est pas la source de vérité. Un seul arbitre par compagnon.

Détail : `ARCHITECTURE_TECHNIQUE_MIYABI_NEXT_GEN.md`.

---

## 6. Problèmes connus

| Problème | Gravité | Effet | Piste |
|---|---|---|---|
| Fondation non compilée ni lancée | **Haute** | Tout le plan repose sur une hypothèse | P-00 |
| Budgets non mesurés | Moyenne | Chiffres de conception, pas de mesure | P-02, P-05 |
| Chaîne d'attribution à trois dépôts | Moyenne | Risque juridique si NOTICE incomplet | Inventaire en R0 |
| Assets non commerciaux | **Haute** | Interdiction de redistribution commerciale | Politique d'assets propres |
| Base inactive depuis août 2026 | Moyenne | Maintenance NeoForge à notre charge | Veille, P-00 rejoué |
| Mémoire = poste dominant de taille | Moyenne | Risque sur ENF-09 | P-01, P-09 |
| Aucun addon testé | Basse | Compatibilité inconnue | R0-15, COMPAT-03 |
| Interface non maquettée | Basse | Risque de retard en R11 | Piste contenu |

---

## 7. Tâches prioritaires

1. **Exécuter P-00** et consigner le résultat dans `VALIDATION.md`.
2. Trancher **D-01**, **D-04**, **D-13**.
3. Écrire la politique de **NOTICE** et d'assets.
4. Figer le **commit de référence**.
5. Créer le **monde de référence** et le protocole de mesure.
6. Seulement ensuite : R1, avec `M-01` et le harnais.

Liste complète : `TODO.md`.

---

## 8. Tests à effectuer

| Test | Quand | Où consigner |
|---|---|---|
| P-00, 11 étapes | Maintenant | `VAL-001` |
| P-14 isolation et P-02 ordonnanceur | R1, R4 | `VAL-002`, `VAL-003` |
| P-01 profil et persistance | R2 | `VAL-004`, `VAL-005` |
| Compagnon visible et ordonnable | R3 | `VAL-006`, `VAL-007` |
| Budget à 10 compagnons | R4 | `VAL-008` |
| Caractères distincts | R5 | `VAL-009` |
| Mémoire après redémarrage | R7 | `VAL-010` |
| P-03, P-06, P-11 projet collectif | R8 | `VAL-011` |
| P-07 reprise et perte de participant | R9 | `VAL-012`, `VAL-013` |
| P-05 charge | R12 | `VAL-014`, `VAL-015` |
| P-12 interface | R11 | `VAL-017` |
| P-04 autonomie | R10 | `VAL-018` |
| P-13 pipeline de modèles | R0 | `VAL-019` |
| P-08 non-absurdité, P-09 mémoire | R5, R7 | `VAL-020`, `VAL-021` |
| P-10 métier en datapack | R6 | `VAL-022` |

**Attention.** Le registre `VALIDATION.md` fait foi. Aucun de ces tests n'a été exécuté à la date de cette transmission.

---

## 9. Documents à consulter

| Ordre | Document | Pourquoi |
|---|---|---|
| 1 | `HANDOFF.md` | État et priorités |
| 2 | `TODO.md` | Ce qui reste à faire |
| 3 | `DECISIONS.md` | Ce qui est décidé ou proposé |
| 4 | `VALIDATION.md` | Ce qui est prouvé, et ce qui ne l'est pas |
| 5 | `CAHIER_DES_CHARGES_MIYABI_NEXT_GEN.md` | Exigences, §1.7 (P-00), §1.9 (décisions), annexes |
| 6 | `ARCHITECTURE_TECHNIQUE_MIYABI_NEXT_GEN.md` | Modules, profil, scheduler, TLM |
| 7 | `ROADMAP_MIYABI_NEXT_GEN.md` | Phases, portes, critères |
| 8 | `RAPPORT.md` | Historique détaillé |

---

## 10. Prochaine mission recommandée

**Mission 3 — Exécution de P-00 et revue de la fondation.**

Contenu suggéré :

1. Exécuter les 11 étapes de P-00 avec un journal reproductible.
2. Auditer les mixins, les points d'entrée et les dépendances réelles.
3. Vérifier la chaîne d'attribution et rédiger le NOTICE.
4. Rendre les trois décisions bloquantes, ou appliquer les défauts avec date de réexamen.
5. Mettre à jour `VALIDATION.md`, `DECISIONS.md`, `TODO.md`, `HANDOFF.md`.
6. Ne pas écrire de code Miyabi avant G0.

**Condition de réussite.** Un dossier de preuves permet à un tiers de reproduire la compilation et le lancement, et la conclusion de P-00 est explicite : validée, validée avec réserves, ou non validée.
