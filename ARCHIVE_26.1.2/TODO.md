# Suivi des tâches — Miyabi Companion Next Generation

**Version :** 1 (initialisé le 12 décembre 2026)
**Périmètre :** tâches du projet, par phase et par système
**Règle :** une tâche n'est `[x]` que si ses critères d'acceptation sont satisfaits et consignés.

---

## 0. Statuts

| Statut | Sens |
|---|---|
| `[ ]` | À faire |
| `[/]` | En cours |
| `[x]` | Terminé et vérifié |
| `[?]` | À investiguer |
| `[!]` | Bloqué |

**Rappel.** Une tâche documentaire peut être `[x]` ; une tâche de code ne l'est jamais sur la seule compilation. Elle exige un test ou une validation en jeu consignée dans `VALIDATION.md`.

---

## 1. Documentation et cadrage

| Id | Tâche | Statut | Critère |
|---|---|---|---|
| DOC-01 | Cahier des charges v0.1 | `[x]` | Document livré le 11/12/2026 |
| DOC-02 | Cahier des charges v0.2 | `[x]` | P-00, budgets, multijoueur, classes de décisions, exigences |
| DOC-03 | Architecture technique | `[x]` | 14 modules, profil, intelligence, scheduler, TLM |
| DOC-04 | Roadmap | `[x]` | 14 phases, 14 portes, 6 jalons |
| DOC-05 | Registres de suivi | `[x]` | `RAPPORT`, `TODO`, `DECISIONS`, `VALIDATION`, `HANDOFF` |
| DOC-06 | Rapport de synthèse mission 2 | `[x]` | Changements, contradictions, questions, suites |
| DOC-07 | Revue externe des trois documents | `[ ]` | Aucune contradiction majeure signalée |
| DOC-08 | Glossaire anglais/français pour les moddeurs | `[ ]` | Termes techniques traduits |
| DOC-09 | Guide de reprise pour un nouvel agent | `[ ]` | Lecture de `HANDOFF.md` suffisante |

---

## 2. Phase R0 — Fondation et cadrage

| Id | Tâche | Statut | Critère |
|---|---|---|---|
| R0-01 | Exécuter P-00, étape 1 (identifier la source) | `[ ]` | Commit et branche consignés |
| R0-02 | Exécuter P-00, étape 2 (licences et attribution) | `[ ]` | Trois dépôts inventoriés |
| R0-03 | Exécuter P-00, étape 3 (dépendances) | `[ ]` | Résolution complète |
| R0-04 | Exécuter P-00, étape 4 (compilation JDK 25) | `[ ]` | Journal conservé |
| R0-05 | Exécuter P-00, étapes 5–6 (client et serveur) | `[ ]` | Démarrage et arrêt propres |
| R0-06 | Exécuter P-00, étapes 7–10 (maid, interactions, sauvegarde, dédié) | `[ ]` | Journal et captures |
| R0-07 | Exécuter P-00, étape 11 (analyse des logs) | `[ ]` | Toutes les erreurs expliquées |
| R0-08 | Trancher D-01 | `[ ]` | Entrée dans `DECISIONS.md` |
| R0-09 | Trancher D-04 | `[ ]` | Entrée dans `DECISIONS.md` |
| R0-10 | Trancher D-13 | `[ ]` | Entrée dans `DECISIONS.md` |
| R0-11 | Figer le commit de référence | `[ ]` | Hash inscrit dans le dépôt |
| R0-12 | Écrire la politique de NOTICE | `[ ]` | MIT code, NC assets |
| R0-13 | Créer le monde de référence | `[ ]` | Fichier reproductible |
| R0-14 | Poser le protocole de mesure | `[ ]` | Matériel, graine, durée |
| R0-15 | Auditer les mixins hérités | `[?]` | Liste justifiée |
| R0-16 | Vérifier P-13 (pipeline avec assets propres) | `[ ]` | Rendu correct |
| R0-17 | Franchir G0 | `[!]` | Dépend de R0-01 à R0-16 |

---

## 3. Phase R1 — Socle et harnais

| Id | Tâche | Statut | Critère |
|---|---|---|---|
| R1-01 | Arborescence Gradle multi-modules | `[ ]` | Compile |
| R1-02 | Règle d'import interdite | `[ ]` | Échec CI si violation |
| R1-03 | Valeurs et identifiants (M-01) | `[ ]` | Tests unitaires |
| R1-04 | Horloge et aléa déterministe | `[ ]` | Deux exécutions identiques |
| R1-05 | Ordonnanceur à budget (M-04) | `[ ]` | P-02 |
| R1-06 | Instrumentation `[PERF]` | `[ ]` | Mesure lisible dans les logs |
| R1-07 | Harnais `SimulatedWorld` | `[ ]` | Scénario de démonstration |
| R1-08 | Intégration continue | `[ ]` | Compilation + tests + règle |
| R1-09 | P-14 isolation du domaine | `[ ]` | Tests sans Minecraft |
| R1-10 | Franchir G1 | `[!]` | Dépend de R1-01 à R1-09 |

---

## 4. Phase R2 — Profil et persistance

| Id | Tâche | Statut | Critère |
|---|---|---|---|
| R2-01 | Schéma du profil versionné | `[ ]` | Revue et bornes |
| R2-02 | `ProfileService` | `[ ]` | Mutations contrôlées |
| R2-03 | Codecs et écriture atomique | `[ ]` | Test de coupure |
| R2-04 | Registre `miyabi_profiles` | `[ ]` | 50 profils |
| R2-05 | Chaîne de migration | `[ ]` | Test v1 → v2 |
| R2-06 | Quarantaine | `[ ]` | Profil corrompu isolé |
| R2-07 | Cycle de vie | `[ ]` | Transitions testées |
| R2-08 | P-01 identité et persistance | `[ ]` | Aucune perte |
| R2-09 | Mesure taille et durée | `[ ]` | `VAL-004` |
| R2-10 | Franchir G2 | `[!]` | Dépend de R2-01 à R2-09 |

---

## 5. Phase R3 — Entités et interactions

| Id | Tâche | Statut | Critère |
|---|---|---|---|
| R3-01 | Matérialisation depuis le profil | `[ ]` | Entité liée |
| R3-02 | Démantèlement propre | `[ ]` | Aucune perte |
| R3-03 | Ordres de base | `[ ]` | Trois ordres |
| R3-04 | Exécution BT/FSM minimale | `[ ]` | Navigation héritée |
| R3-05 | Panneau compagnon minimal | `[ ]` | Affichage lisible |
| R3-06 | Pont TLM | `[ ]` | Aucun import dans le domaine |
| R3-07 | Commande de diagnostic | `[ ]` | Trace accessible |
| R3-08 | Serveur dédié sans client | `[ ]` | `VAL-007` |
| R3-09 | Sauvegarde et rechargement d'entité | `[ ]` | `VAL-006` |
| R3-10 | Franchir G3 | `[!]` | Dépend de R3-01 à R3-09 |

---

## 6. Phase R4 — Ordonnanceur et arbitrage

| Id | Tâche | Statut | Critère |
|---|---|---|---|
| R4-01 | Arbitre utilitaire | `[ ]` | Une décision par cycle |
| R4-02 | Hystérésis et anti-oscillation | `[ ]` | 100 cycles stables |
| R4-03 | Niveaux de détail | `[ ]` | Fréquences conformes |
| R4-04 | Branchement décisions réelles | `[ ]` | Aucun travail factice |
| R4-05 | Trace de décision | `[ ]` | Trois alternatives |
| R4-06 | Dégradation progressive | `[ ]` | Réversible |
| R4-07 | Mesure à 10 compagnons | `[ ]` | `VAL-008` |
| R4-08 | Franchir G4 | `[!]` | Dépend de R4-01 à R4-07 |

---

## 7. Phase R5 — Besoins et personnalité

| Id | Tâche | Statut | Critère |
|---|---|---|---|
| R5-01 | Cinq besoins | `[ ]` | Bornes testées |
| R5-02 | Cinq traits | `[ ]` | Effet borné |
| R5-03 | Humeur | `[ ]` | Retour au neutre |
| R5-04 | Routines | `[ ]` | Formation par répétition |
| R5-05 | Actions de besoin | `[ ]` | Manger, dormir, parler |
| R5-06 | Refus motivés | `[ ]` | Motif tracé |
| R5-07 | Mode sans besoins | `[ ]` | Signalé |
| R5-08 | P-08 non-absurdité | `[ ]` | 0 action absurde |
| R5-09 | Équilibrage des paramètres | `[?]` | Valeurs consignées |
| R5-10 | Franchir G5 | `[!]` | Dépend de R5-01 à R5-09 |

---

## 8. Phase R6 — Métiers et compétences

| Id | Tâche | Statut | Critère |
|---|---|---|---|
| R6-01 | Schéma de métier déclaratif | `[ ]` | Validation stricte |
| R6-02 | Compétences et progression | `[ ]` | Effet mesurable |
| R6-03 | Primitives d'action | `[ ]` | Post-conditions |
| R6-04 | Inventaire et réservations | `[ ]` | P-11 |
| R6-05 | Logistique | `[ ]` | Prélèvement unique |
| R6-06 | Combat défensif et fuite | `[ ]` | Limite de poursuite |
| R6-07 | Équipement durable | `[ ]` | Survit au redémarrage |
| R6-08 | P-10 métier en datapack | `[ ]` | Aucune modification du cœur |
| R6-09 | Franchir G6 | `[!]` | Dépend de R6-01 à R6-08 |

---

## 9. Phase R7 — Mémoire et relations

| Id | Tâche | Statut | Critère |
|---|---|---|---|
| R7-01 | Mémoire épisodique bornée | `[ ]` | Budget respecté |
| R7-02 | Faits sémantiques | `[ ]` | Confiance et invalidation |
| R7-03 | Index de récupération | `[ ]` | Par lieu, personne, étiquette |
| R7-04 | Relations à quatre composantes | `[ ]` | Évolution lisible |
| R7-05 | Habitudes | `[ ]` | Effet sur le coût |
| R7-06 | Branchement perception/exécution | `[ ]` | Épisodes écrits |
| R7-07 | P-09 mémoire utile et petite | `[ ]` | Sous budget |
| R7-08 | Consultation et effacement | `[ ]` | Permission respectée |
| R7-09 | Franchir G7 | `[!]` | Dépend de R7-01 à R7-08 |

---

## 10. Phase R8 — Projets collectifs v1

| Id | Tâche | Statut | Critère |
|---|---|---|---|
| R8-01 | Modèle de projet | `[ ]` | États et transitions |
| R8-02 | Tableau noir | `[ ]` | Faits, pas d'ordres |
| R8-03 | Méthodes HTN | `[ ]` | Construction, récolte, logistique |
| R8-04 | Décomposition bornée | `[ ]` | P-06 |
| R8-05 | Attribution et contremaître | `[ ]` | Un seul titulaire |
| R8-06 | Réservations | `[ ]` | Bail et expiration |
| R8-07 | Suivi et comptes rendus | `[ ]` | Progression exacte |
| R8-08 | Vérification d'achèvement | `[ ]` | Post-condition |
| R8-09 | Vue projet minimale | `[ ]` | Progression visible |
| R8-10 | P-03 projet à trois | `[ ]` | `VAL-011` |
| R8-11 | Franchir G8 | `[!]` | Dépend de R8-01 à R8-10 |

---

## 11. Phase R9 — Coopération et reprise

| Id | Tâche | Statut | Critère |
|---|---|---|---|
| R9-01 | Actions jointes | `[ ]` | Rôles et abandon |
| R9-02 | Paquet de passation | `[ ]` | Quatre éléments |
| R9-03 | Réattribution automatique | `[ ]` | Sur absence ou mort |
| R9-04 | Réconciliation au chargement | `[ ]` | Journal + monde |
| R9-05 | Reprise d'un projet interrompu | `[ ]` | Rapport |
| R9-06 | Entraide spontanée bornée | `[ ]` | Non destructive |
| R9-07 | P-07 sauvegardes aléatoires | `[ ]` | 0 doublon |
| R9-08 | Scénarios A3, A4, A5 | `[ ]` | Aucune fuite |
| R9-09 | Franchir G9 | `[!]` | Dépend de R9-01 à R9-08 |

---

## 12. Phase R10 — Autonomie

| Id | Tâche | Statut | Critère |
|---|---|---|---|
| R10-01 | Objectifs personnels | `[ ]` | Dérivés et bornés |
| R10-02 | Détection d'occasion | `[ ]` | Bornée |
| R10-03 | Proposition de projet | `[ ]` | Acceptable et refusable |
| R10-04 | Micro-projets | `[ ]` | Non destructifs |
| R10-05 | Anti-harcèlement | `[ ]` | Délais respectés |
| R10-06 | Événements de vie (option) | `[ ]` | Contenu disponible |
| R10-07 | Dialogue isolé (option) | `[ ]` | Désactivé par défaut |
| R10-08 | P-04 initiatives | `[ ]` | Propositions pertinentes |
| R10-09 | Franchir G10 | `[!]` | Dépend de R10-01 à R10-08 |

---

## 13. Phase R11 — Interface

| Id | Tâche | Statut | Critère |
|---|---|---|---|
| R11-01 | Vues serveur | `[ ]` | Bornées |
| R11-02 | Pagination et débit | `[ ]` | Aucun dépassement |
| R11-03 | Panneau « pourquoi ? » | `[ ]` | Trois alternatives |
| R11-04 | Tableau de projets | `[ ]` | Blocages visibles |
| R11-05 | Ordres contextuels | `[ ]` | Confirmations |
| R11-06 | Notifications et journal | `[ ]` | Agrégés |
| R11-07 | Accessibilité | `[ ]` | Clavier, contraste |
| R11-08 | Rendu 26.1 | `[ ]` | `GuiGraphicsExtractor` |
| R11-09 | P-12 compréhension | `[ ]` | Moins de 15 s |
| R11-10 | Franchir G11 | `[!]` | Dépend de R11-01 à R11-09 |

---

## 14. Phase R12 — Charge et optimisation

| Id | Tâche | Statut | Critère |
|---|---|---|---|
| R12-01 | Monde de référence complet | `[ ]` | Reproductible |
| R12-02 | S0 à S6 | `[ ]` | 3 exécutions |
| R12-03 | A1 à A6 | `[ ]` | Pics bornés |
| R12-04 | Optimisation du poste dominant | `[ ]` | Gain mesuré |
| R12-05 | Dégradation à six niveaux | `[ ]` | Réversible |
| R12-06 | Sauvegarde à 200 profils | `[ ]` | Sous seuil |
| R12-07 | Réseau à 4 joueurs | `[ ]` | Sous seuil |
| R12-08 | P-05 charge | `[ ]` | `VAL-014` |
| R12-09 | Révision des budgets | `[ ]` | Hypothèses closes |
| R12-10 | Franchir G12 | `[!]` | Dépend de R12-01 à R12-09 |

---

## 15. Phase R13 — Finition et 1.0

| Id | Tâche | Statut | Critère |
|---|---|---|---|
| R13-01 | API gelée et documentée | `[ ]` | Guide de moddeur |
| R13-02 | Référence de contenu | `[ ]` | Complète |
| R13-03 | Métiers, tenues, événements | `[ ]` | Contenu minimum |
| R13-04 | Compatibilités | `[ ]` | Jade, JEI, Curios |
| R13-05 | Licences et NOTICE | `[ ]` | Complet |
| R13-06 | Traductions | `[ ]` | Aucune clé manquante |
| R13-07 | Mode minimal | `[ ]` | Jouable sans option |
| R13-08 | Deux maisonnées | `[ ]` | Permissions correctes |
| R13-09 | Nettoyage des prototypes | `[ ]` | Aucun code mort |
| R13-10 | Franchir G13 | `[!]` | Dépend de R13-01 à R13-09 |

---

## 16. Pistes parallèles

| Id | Tâche | Statut |
|---|---|---|
| ART-01 | Direction artistique | `[ ]` |
| ART-02 | Jeu de modèles minimal | `[ ]` |
| ART-03 | Animations et sons | `[ ]` |
| ART-04 | Écriture des tempéraments | `[ ]` |
| COMPAT-01 | Pont TLM | `[ ]` |
| COMPAT-02 | Jade, JEI, Curios | `[ ]` |
| COMPAT-03 | Revue des addons existants | `[?]` |
| TOOL-01 | Commandes de diagnostic | `[ ]` |
| TOOL-02 | Banc d'essai | `[ ]` |
| DOC-10 | Guide de moddeur | `[ ]` |
| DOC-11 | Notes de version | `[ ]` |

---

## 17. Tâches bloquées

| Id | Tâche | Bloquée par |
|---|---|---|
| R0-17 | Franchir G0 | P-00 non exécuté |
| R1-01 à R1-11 | Toute la phase R1 | G0 |
| R0-08 à R0-10 | Décisions bloquantes | Arbitrage du porteur du projet |

**Rappel.** Aucune tâche de code ne doit démarrer avant G0. C'est la seule règle de cette liste qui protège le projet d'un démarrage sur une fondation non prouvée.
