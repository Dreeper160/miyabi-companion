# Registre des validations — Miyabi Companion Next Generation

**Version :** 1 (initialisé le 12 décembre 2026)
**Règle :** une fonctionnalité n'est jamais validée parce que le code compile. Elle l'est parce qu'un test ou un scénario a produit le résultat attendu, avec une preuve conservée.

---

## 0. Statuts

| Statut | Sens |
|---|---|
| **réussi** | Résultat attendu obtenu, preuve conservée |
| **échoué** | Résultat attendu non obtenu |
| **partiel** | Une partie du critère est satisfaite |
| **non exécuté** | Aucun test n'a été lancé |
| **bloqué** | Le test ne peut pas être lancé (dépendance, décision, matériel) |

---

## 1. Synthèse

| Catégorie | Nombre | Détail |
|---|---|---|
| Contrôles documentaires exécutés | 5 | `VAL-DOC-01` à `VAL-DOC-05` |
| Tests de code ou de jeu exécutés | **0** | Aucun code n'existe |
| Validations réservées, non exécutées | 22 | `VAL-001` à `VAL-022` |
| Tests échoués | 0 | — |

**Constat principal.** La fondation Touhou Little Maid n'est **pas validée** : elle est décrite, pas prouvée. Aucune affirmation de ce projet ne doit être présentée comme vérifiée en jeu tant que `VAL-001` n'est pas renseignée.

---

## 2. Contrôles documentaires exécutés

| Id | Objet | Méthode | Résultat attendu | Résultat obtenu | Preuve | Conclusion |
|---|---|---|---|---|---|---|
| **VAL-DOC-01** | Cohérence du cahier v0.1 | Script de comptage : titres, blocs de code, identifiants, renvois | Aucun identifiant orphelin, blocs équilibrés | 18 titres de niveau 2, 125 de niveau 3, 17 blocs équilibrés, écarts corrigés | Journal de script, 11/12/2026 | **réussi** après corrections |
| **VAL-DOC-02** | Faits de la fondation | API GitHub : dépôt, branches, commits, publications, licences ; lecture de `build.gradle` et `gradle.properties` au commit `73673c6` | Faits obtenus et datés | Commit `73673c66db4f43bb8f1e750611e3af3696d20bb5`, 211 commits, 4 branches, pré-versions seulement, fork de `Crystal1921` | Réponses API du 12/12/2026 | **réussi** ; trois corrections de la v0.1 |
| **VAL-DOC-03** | Arithmétique des budgets | Recalcul manuel et scripté du modèle F.3 | Total cohérent avec les paramètres | `160 + 10×98 + 15×8 + 400 + 120 + 100 + 240 = 2 120 µs` ; étapes C.5 = 2 120 µs | Calcul consigné | **réussi** |
| **VAL-DOC-04** | Renumérotation des prototypes | Expression régulière avec table de correspondance, comptage avant/après | 15 identifiants `P-00` à `P-14`, aucun orphelin | 15 identifiants, aucun hors bornes | Sortie de script | **réussi** |
| **VAL-DOC-05** | Cohérence croisée des trois documents | Contrôle des identifiants, des phases, des portes, des références, des chiffres | Aucune contradiction majeure | Écarts corrigés (voir §5) | Sortie de script | **réussi** après corrections |

**Ce que ces contrôles ne prouvent pas.** Ils prouvent la cohérence du texte, pas la véracité du monde. Un document parfaitement cohérent peut décrire une fondation qui ne compile pas.

---

## 3. Validations réservées, non exécutées

Toutes les entrées ci-dessous ont le statut **non exécuté**. Aucune preuve n'existe. Les colonnes « attendu » décrivent le critère à satisfaire.

| Id | Objet | Environnement | Procédure | Attendu | Obtenu | Conclusion |
|---|---|---|---|---|---|---|
| **VAL-001** | P-00, fondation | Client et serveur 26.1.2 / NeoForge 26.1.2.87 | Protocole du cahier §1.7, 11 étapes | Compilation, lancement, maid, interactions, sauvegarde, dédié | — | non exécuté |
| **VAL-002** | P-14 + P-02, domaine et ordonnanceur | Hors Minecraft | Tests du domaine, budget sur 10 000 ticks | Tests en secondes, budget tenu | — | non exécuté |
| **VAL-003** | Mesure à zéro compagnon | Serveur de test | Instrumentation `[PERF]` | Mesure reproductible | — | non exécuté |
| **VAL-004** | P-01, profil et persistance | Serveur de test | 50 profils, sauvegarde, rechargement, perte d'entité | Aucune perte, taille sous 2 % | — | non exécuté |
| **VAL-005** | Quarantaine | Serveur de test | Profil corrompu volontaire | Monde chargé, profil isolé | — | non exécuté |
| **VAL-006** | Compagnon visible et ordonnable (M1) | Client + serveur | Invoquer, parler, ordonner, quitter, revenir | Comportement conforme | — | non exécuté |
| **VAL-007** | Serveur dédié | Serveur sans client | Démarrage, connexion, arrêt | Aucune erreur bloquante | — | non exécuté |
| **VAL-008** | Budget à 10 compagnons | Serveur instrumenté | Scénario S1 | Sous l'enveloppe | — | non exécuté |
| **VAL-009** | Caractères distincts (M2) | Client | Quatre profils, même situation | Identification par un tiers | — | non exécuté |
| **VAL-010** | Mémoire après redémarrage (P-09) | Serveur | 20 h simulées, redémarrage | Souvenir retrouvé, budget tenu | — | non exécuté |
| **VAL-011** | Chantier à trois (M3, P-03, P-06, P-11) | Client + serveur | 200 blocs, 3 compagnons | Aboutissement, zéro conflit | — | non exécuté |
| **VAL-012** | Perte d'un participant (P-03) | Serveur | Retrait d'un compagnon en cours | Réattribution correcte | — | non exécuté |
| **VAL-013** | Redémarrage en cours de projet (P-07, M4) | Serveur | 20 sauvegardes aléatoires | Aucun doublon, aucune perte | — | non exécuté |
| **VAL-014** | Charge S3 (P-05, G12) | Serveur instrumenté | 50 compagnons, 6 projets, 3 exécutions | Enveloppe tenue au p99 | — | non exécuté |
| **VAL-015** | Charge S4 et dégradation | Serveur instrumenté | 100 compagnons dont 20 actifs | Dégradation visible, aucune perte | — | non exécuté |
| **VAL-016** | Session de deux heures (M6) | Client + serveur | Deux joueurs, sauvegarde, reprise | Aucune erreur bloquante | — | non exécuté |
| **VAL-017** | Interface complète (M5, P-12) | Client | Parcours sans commande | Tout pilotable, explication en moins de 15 s | — | non exécuté |
| **VAL-018** | P-04, autonomie | Simulation puis jeu | 30 min sans ordre | Propositions pertinentes, non envahissantes | — | non exécuté |
| **VAL-019** | P-13, pipeline de modèles | Client | Modèle propre, animations, pack | Rendu correct sans assets hérités | — | non exécuté |
| **VAL-020** | P-08, non-absurdité | Serveur | 8 h instrumentées | Aucune action destructive non demandée | — | non exécuté |
| **VAL-021** | P-09, mémoire bornée | Simulation | 20 h simulées | Sous budget, rappels utiles | — | non exécuté |
| **VAL-022** | P-10, métier en datapack | Client + serveur | Métier déclaratif complet | Aucune modification du cœur | — | non exécuté |

**Note.** Les identifiants `VAL-001` à `VAL-022` sont désormais la référence unique. `HANDOFF.md`, `TODO.md` et la roadmap renvoient à ces numéros.

---

## 4. Ce qui n'est pas validé

| Affirmation | Statut | Ce qui manque |
|---|---|---|
| La base compile sur notre cible | **non vérifié** | `VAL-001` |
| La base se lance sur 26.1.2 | **non vérifié** | `VAL-001` |
| Une maid apparaît et fonctionne | **non vérifié** | `VAL-001` |
| La sauvegarde du monde conserve l'état | **non vérifié** | `VAL-001` |
| Le serveur dédié fonctionne | **non vérifié** | `VAL-001`, `VAL-007` |
| Le profil indépendant est viable | **non vérifié** | `VAL-004` |
| L'ordonnanceur tient son budget | **non vérifié** | `VAL-002`, `VAL-008` |
| 50 compagnons tiennent 2,7 ms | **hypothèse de conception** | `VAL-014` |
| Le pipeline de rendu accepte des assets propres | **non vérifié** | `VAL-019` |
| Les addons existants fonctionnent | **non vérifié** | Non planifié avant R13 |

---

## 5. Écarts détectés et corrigés pendant l'auto-audit

| Écart | Gravité | Correction |
|---|---|---|
| Budget par compagnon de 60 µs incompatible avec la perception et l'exécution | Haute | Modèle paramétrique, 98 µs par actif, dérivation chiffrée |
| Renvoi A.8 vers le prototype de décomposition au lieu du projet collectif | Moyenne | Renvoi corrigé vers P-03 |
| Renvoi vers une fiche B.6 inexistante | Basse | Renvoi vers l'architecture §14 |
| Renvoi de F-21 vers la fiche de coexistence | Basse | Renvoi vers B.13 |
| Deux roadmaps détaillées (partie H et document séparé) | Haute | Partie H réduite à un résumé, roadmap normative |
| Sept décisions déclarées bloquantes | Moyenne | Trois bloquantes, défauts sûrs documentés |
| Contradiction « pas de serveur dédié » / F-28 | Haute | A.6 corrigé, A.10 ajouté |
| Chaîne de forks incomplète | Moyenne | Trois dépôts documentés, NOTICE à écrire |

---

## 6. Modèle d'entrée future

Toute nouvelle validation doit renseigner :

```
Id :
Objet :
Fonctionnalité ou prototype :
Environnement : système, matériel, version du jeu, version NeoForge, liste des mods
Procédure : étapes reproductibles
Résultat attendu :
Résultat obtenu :
Preuve : journal, capture, fichier de mesure, chemin
Conclusion : réussi / échoué / partiel / bloqué
Suites : correction, nouvelle tentative, décision
```
