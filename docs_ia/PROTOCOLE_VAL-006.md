# Protocole VAL-006 — quatre maids réagissent différemment

**Version** : 1.0 — 13 décembre 2026
**Objet** : fournir la dernière preuve de G5, l'observation par un tiers. L'observateur est le propriétaire, jamais l'agent.
**Environnement** : E0, Minecraft 1.20.1, Forge 47.4.28, TLM 1.5.3, jar Miyabi du commit `288b75c`.
**Statut** : protocole écrit, non exécuté.

## Ce que VAL-006 doit montrer

Quatre maids, dans la même situation, ne réagissent pas de la même façon. À R5, aucune action n'est encore branchée : la réaction observable est le **focus choisi**, son score, sa raison et la **trace**. Aucun déplacement n'est attendu.

Le mode sans besoins doit rester à `needsEnabled = true` pendant ce test.

## Préparation

1. Démarrer E0 avec le jar courant. Se connecter en créatif, avec le niveau de permission 2.
2. Se placer dans un endroit plat et dégagé.
3. Invoquer les quatre maids, une commande chacune :

```
/summon touhou_little_maid:maid ~ ~ ~ {Tags:["val-a"],PersistenceRequired:1b,Invulnerable:1b}
/summon touhou_little_maid:maid ~1 ~ ~ {Tags:["val-b"],PersistenceRequired:1b,Invulnerable:1b}
/summon touhou_little_maid:maid ~2 ~ ~ {Tags:["val-c"],PersistenceRequired:1b,Invulnerable:1b}
/summon touhou_little_maid:maid ~3 ~ ~ {Tags:["val-d"],PersistenceRequired:1b,Invulnerable:1b}
```

4. Régler le niveau de détail et affecter la tâche :

```
/miyabi lod plein
/miyabi task @e[tag=val-a,limit=1] miyabi:companion
/miyabi task @e[tag=val-b,limit=1] miyabi:companion
/miyabi task @e[tag=val-c,limit=1] miyabi:companion
/miyabi task @e[tag=val-d,limit=1] miyabi:companion
```

5. Attendre 5 secondes.

## Ce qu'on note

Lire chaque esprit avec `/miyabi mind @e[tag=val-a,limit=1]` (puis `val-b`, `val-c`, `val-d`). Remplir une ligne par maid :

| Maid | Profil | Préfère / évite | Focus à t0 | Focus après 2 min | Raison affichée | Trace |
|---|---|---|---|---|---|---|
| A |  |  |  |  |  |  |
| B |  |  |  |  |  |  |
| C |  |  |  |  |  |  |
| D |  |  |  |  |  |  |

Noter le profil en 8 caractères, les goûts, le focus, le score et la raison. La trace donne le tick et le changement.

## Observation 1 — les départs diffèrent

Lire les quatre esprits à la suite, sans rien forcer.

Attendu :

- quatre profils distincts, ou au moins trois couples de goûts différents ;
- au moins deux focus différents au même moment ;
- chaque raison cite un besoin, un poids et un goût.

## Observation 2 — une perturbation ne touche qu'une maid

Forcer la satiété de A seulement :

```
/miyabi mind @e[tag=val-a,limit=1] set satiete 10
```

Attendre 15 secondes, puis relire les quatre esprits.

Attendu :

- A choisit « manger » et l'écrit dans sa trace ;
- B, C et D gardent leur focus et leur trace.

Si le temps le permet, refaire le test sur B avec un autre besoin.

## Comment conclure

VAL-006 est franchie si les trois points sont vrais :

1. les quatre profils sont distincts (goûts et traits) ;
2. au moins deux focus différents coexistent, chacun avec une raison lisible ;
3. la perturbation de A ne change que A.

Si un point manque, noter la maid, l'écart et l'heure. G5 reste ouverte.

## Limites

Aucune action de R6 : le comportement observé est le focus et la trace, pas un déplacement. Deux minutes d'observation ne valent pas 100 cycles ; les 100 cycles sont couverts par les tests et par `/miyabi bench profile`. Le mode sans besoins n'est pas testé ici.

## Ce qu'on renvoie

Le tableau rempli, la sortie des quatre `/miyabi mind` avant et après, et la réponse à la question 3. L'agent met G5 à jour dans la roadmap et dans les décisions.
