# Rapport de synthèse — Mission 2

**Objet :** consolidation technique et préparation du développement de Miyabi Companion Next Generation
**Date :** 12 décembre 2026
**Périmètre :** analyse et documentation uniquement
**Documents produits :** cahier v0.2, architecture, roadmap, cinq registres de suivi, ce rapport

---

## 1. Ce qui a été produit

| Livrable | Rôle | Taille | État |
|---|---|---|---|
| `CAHIER_DES_CHARGES_MIYABI_NEXT_GEN.md` | Exigences, vision, catalogue, décisions ouvertes | 3 026 lignes | Version 0.2 |
| `ARCHITECTURE_TECHNIQUE_MIYABI_NEXT_GEN.md` | Modules, profil, intelligence, scheduler, TLM | 1 495 lignes | Version 0.1 |
| `ROADMAP_MIYABI_NEXT_GEN.md` | 14 phases, 14 portes, 6 jalons | 871 lignes | Version 0.1 |
| `RAPPORT.md` | Journal chronologique | 223 lignes | Initialisé |
| `TODO.md` | Tâches par phase et par système | 306 lignes | Initialisé |
| `DECISIONS.md` | 16 décisions proposées, 14 questions rappelées | 301 lignes | Initialisé |
| `VALIDATION.md` | 5 contrôles exécutés, 22 validations réservées | — | Initialisé |
| `HANDOFF.md` | Transmission entre agents | 184 lignes | Initialisé |
| `RAPPORT_DE_SYNTHESE_MISSION_2.md` | Ce rapport | — | Livré |

**Aucun code de production n'a été écrit. Aucun portage n'a été commencé. Aucun fichier existant hors de ces documents n'a été modifié ou supprimé.** Les fichiers temporaires de rédaction ont été supprimés après assemblage.

---

## 2. Changements majeurs par rapport à la version 0.1

### 2.1 Faits corrigés

1. **Chaîne de forks.** Le dépôt 26.1 est un fork de `Crystal1921/TouhouLittleMaid`, lui-même fork de `TartaricAcid/TouhouLittleMaid`. La version 0.1 parlait d'un fork direct de l'amont : l'attribution doit couvrir trois dépôts.
2. **Activité réelle.** Aucun envoi depuis le 24 août 2026, aucune version stable, uniquement des pré-versions. La 0.1 décrivait un flux actif ; le risque passe du merge à la reprise de maintenance.
3. **Dépendances.** Sept dépendances en `implementation` (JEI, Cloth Config, Jade, Curios, Patchouli, Sophisticated, Aquaculture) et trois en `compileOnly` n'étaient pas documentées.
4. **Outillage.** Java 25, ModDevGradle 2.0.141, Shadow 9.4.1 sont désormais consignés.

### 2.2 Ajouts structurants

5. **Étape P-00 obligatoire.** Protocole en 11 étapes, preuves à conserver, critères d'invalidation. La fondation n'est plus supposée : elle est à prouver.
6. **Budgets refondus.** Modèle paramétrique à huit paramètres, dérivation par scénario, correction du budget par compagnon (60 → 98 µs), enveloppe de 2,7 ms avec 27 % de marge.
7. **Multijoueur clarifié.** Modes solo, LAN, serveur dédié ; maisonnée, propriété, matrice de permissions, interactions inter-maisonnées.
8. **Décisions reclassées.** Trois bloquantes seulement, avec un défaut sûr pour les onze autres.
9. **Exigences classées.** EF, ENF, PA, HT, OLT, QO ; 24 exigences non fonctionnelles ; six objectifs à long terme.
10. **Modules nommés.** `M-01` à `M-14`, un module par raison de changer.
11. **Roadmap unique.** La partie H du cahier devient un résumé ; la roadmap détaillée est normative.
12. **Traçabilité.** Matrice exigence → module → phase → prototype.

### 2.3 Ce qui n'a pas changé

Les 30 fonctionnalités, les 15 fiches système, les 14 décisions, les 18 risques et les 17 questions sont conservés. Aucune fonctionnalité n'a été retirée pour rendre la planification plus confortable.

---

## 3. Contradictions résolues

| Contradiction | Où | Résolution |
|---|---|---|
| « Pas de serveur dédié » alors que F-28 et C.9 l'exigent | Cahier A.6 contre A.10 | A.6 corrigé : le serveur dédié est un mode normal |
| Budget par compagnon de 60 µs contre 400 µs de perception | Cahier F.3 | Modèle paramétrique, 98 µs par actif, total vérifié |
| Somme des étapes de C.5 différente du total de F.3 | Cahier C.5, F.3 | Une seule dérivation, total de 2 120 µs dans les deux |
| Sept décisions bloquantes sans justification | Cahier annexe B | Trois bloquantes, quatre classes, défauts documentés |
| Prototypes renumérotés par le brief mais références anciennes | Cahier, annexes | Renumérotation par table, vérification des renvois |
| Deux roadmaps détaillées | Cahier H et roadmap | H devient un résumé, la roadmap est normative |
| Modules de la 0.1 différents de l'architecture | Cahier C.3, architecture §2 | 14 modules identiques dans les deux |
| Renvois A.8 et B.6 erronés | Cahier A.8, 1.2.1 | Corrigés vers P-03 et architecture §14 |
| F-21 renvoyait vers la fiche de coexistence | Cahier A.5 | Corrigé vers B.13 |

---

## 4. Décisions importantes

### 4.1 Décisions d'architecture proposées

Seize décisions techniques sont documentées dans `DECISIONS.md` et dans l'architecture §18. Les plus structurantes :

| Id | Décision | Pourquoi |
|---|---|---|
| DEC-01 | Fork gelé au commit `73673c6` | Frontière nette, pas de merge continu |
| DEC-02 | Profil en `SavedData`, entité = projection | Le profil survit à l'entité et au chunk |
| DEC-03 | Arbitre unique, Utility AI | Une seule intention exécutée par compagnon |
| DEC-04 | HTN pour les projets, BT/FSM pour l'exécution | Plans lisibles, exécution simple |
| DEC-05 | Ordonnanceur coopératif mono-thread | Budget mesurable, déterminisme |
| DEC-06 | Modules Gradle, domaine Java pur | Frontières vérifiées par le compilateur |
| DEC-07 | Budgets paramétriques, six niveaux de dégradation | Pas de plafond dur, comportement visible |
| DEC-12 | Journal d'intentions | Reprise sans double effet |
| DEC-16 | Mémoire bornée et compaction | Taille tenable, oubli explicable |

**Statut.** Toutes sont « proposées ». Aucune n'est acceptée : l'acceptation appartient au porteur du projet.

### 4.2 Décisions qui restent ouvertes

Trois seulement bloquent l'architecture : **D-01** (rapport à la base), **D-04** (persistance), **D-13** (multijoueur et propriété). Onze autres reçoivent un défaut sûr, réversible ou isolé derrière un port.

---

## 5. Questions ouvertes soumises à l'arbitrage

| Priorité | Question | Défaut proposé | Pourquoi elle demande un arbitrage |
|---|---|---|---|
| 1 | **D-01** — fork suivi, fork gelé ou réimplémentation ? | C2, gel `73673c6` | Décide du dépôt, des licences et du calendrier |
| 2 | **D-04** — quelle persistance principale ? | `SavedData` par monde | Décide du schéma du profil, coûteux à changer |
| 3 | **D-13** — quel modèle de propriété en multijoueur ? | Maisonnée par joueur, permissions explicites | Décide du modèle d'autorité et du grief |
| 4 | **D-03** — mort, résurrection, copie ? | Mort réversible, copie interdite | Décide de la valeur affective et du schéma de vie |
| 5 | **D-14** — compatibilité des modèles Bedrock ? | Partielle d'abord | Décide de l'écosystème d'assets et du risque juridique |
| 6 | **D-07 / D-12** — rôle et dépendance au LLM ? | Périphérie, aucun service par défaut | Décide du déterminisme et de la vie privée |
| 7 | **Q-01 / Q-09** — curseur simulation/affect, projets destructifs ? | Équilibre ; confirmation hors zone | Décide du public et des garde-fous |

**Rappel.** Les quatorze questions de l'annexe E restent ouvertes. Elles ne bloquent pas le démarrage, mais elles doivent être tranchées avant que les choix techniques ne les rendent implicites.

---

## 6. Validations restant à faire

### 6.1 Ce qui n'a pas été exécuté

| Élément | Statut | Impact |
|---|---|---|
| Compilation de Touhou Little Maid | **non exécuté** | Toute la stratégie repose sur une hypothèse |
| Lancement client et serveur dédié | **non exécuté** | La compatibilité 26.1.2 n'est pas prouvée |
| Apparition et interactions d'une maid | **non exécuté** | Le socle jouable n'est pas démontré |
| Sauvegarde et rechargement | **non exécuté** | La persistance héritée n'est pas prouvée |
| Mesure de performance | **non exécuté** | Les budgets sont des hypothèses |
| Rendu des 21 diagrammes Mermaid | **non vérifié** | Le contenu peut être juste, la forme non |
| Compatibilité des addons | **non vérifié** | D-02 reste sans preuve |
| Pipeline de modèles avec assets propres | **non vérifié** | D-14 et l'identité visuelle en dépendent |

### 6.2 Ce qui a été exécuté

Cinq contrôles documentaires : cohérence du cahier v0.1, vérification des faits du dépôt, arithmétique des budgets, renumérotation des prototypes, cohérence croisée des trois documents. Détail et preuves dans `VALIDATION.md` §2.

**Portée de ces contrôles.** Ils prouvent la cohérence du texte, pas le comportement du logiciel.

---

## 7. Limites de la mission

1. **Aucune preuve d'exécution.** La mission est documentaire ; elle ne pouvait pas valider la fondation. Le document le dit à chaque endroit où cela compte.
2. **Aucune mesure.** Les chiffres de performance sont des paramètres de conception, avec plage et protocole de mesure.
3. **Aucune revue du code hérité.** Les jugements sur Touhou Little Maid reposent sur l'arborescence, les fichiers de build et la documentation du dépôt, pas sur une lecture complète des 1 523 fichiers.
4. **Diagrammes non rendus.** Leur syntaxe n'a pas été validée par un visualiseur.
5. **Pas de test utilisateur.** La lisibilité est un critère de conception, pas un résultat observé.
6. **Pas de chiffrage.** Aucune durée, aucun coût, aucun effectif.

---

## 8. Prochaines actions recommandées

| Ordre | Action | Pourquoi | Preuve attendue |
|---|---|---|---|
| 1 | Exécuter P-00 | Sans elle, tout le plan est une hypothèse | `VAL-001` |
| 2 | Trancher D-01, D-04, D-13 | Elles conditionnent le dépôt et le schéma | `DECISIONS.md` |
| 3 | Écrire le NOTICE et la politique d'assets | Risque juridique réel | Document de licence |
| 4 | Figer le commit de référence | Reproductibilité | Hash inscrit |
| 5 | Créer le monde de référence | Mesures comparables | Fichier de monde |
| 6 | Démarrer R1 (`M-01`, harnais) | Seulement après G0 | Premiers tests du domaine |

**Ce qu'il ne faut pas faire.** Écrire du code Miyabi avant G0. Fusionner l'amont sans décision. Présenter un budget comme une mesure. Ajouter un second décideur pour « aller plus vite ».

---

## 9. Auto-audit

### 9.1 Méthode

1. Contrôle automatisé des identifiants et des bornes (`F`, `S`, `D`, `P`, `Q`, `R`, `ENF`, `OLT`, `M`, `DEC`, `T`, `I`).
2. Contrôle de présence des 14 phases et des 14 portes dans les deux documents.
3. Contrôle des renvois croisés et des références orphelines.
4. Recalcul des budgets et vérification de l'égalité entre les tableaux.
5. Relecture ciblée des sections où une contradiction avait été signalée.

### 9.2 Résultats

| Contrôle | Résultat |
|---|---|
| Identifiants | Tous présents, aucun hors bornes |
| Phases et portes | 14 et 14, dans le cahier et la roadmap |
| Budgets | 2 120 µs dans les deux tableaux, dérivation reproductible |
| Renvois | 4 renvois erronés détectés et corrigés |
| Blocs de code | Équilibrés dans les huit documents |
| Affirmations de mesure | Aucune mesure inventée ; les budgets sont marqués hypothèses |

### 9.3 Ce qui pourrait encore être faux

- Un chiffre de performance peut être irréaliste, même correctement présenté comme hypothèse.
- Un renvoi peut être syntaxiquement valide et sémantiquement faux : seule une relecture humaine le verra.
- L'architecture peut être cohérente et impossible à implémenter dans Minecraft : P-00 et P-02 le diront.
- Le catalogue peut contenir une fonctionnalité dont le coût dépasse le bénéfice : les portes de phase sont là pour l'arrêter, pas pour le cacher.

### 9.4 Conclusion de l'auto-audit

Les trois documents sont cohérents entre eux sur les points vérifiables : identifiants, phases, modules, budgets, renvois. Aucune contradiction majeure ne subsiste. Les incertitudes restantes sont explicites et rattachées à un prototype ou à une décision, pas dissimulées.
