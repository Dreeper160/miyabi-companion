# Protocole de test des claims — E1

**Version** : 1.0 — 12 décembre 2026
**Objet** : tester les claims FTB Chunks pour les portes G11 et G12, dans E1, sans lancer le jeu.
**Cible** : Minecraft 1.20.1, Forge 47.4.28, FTB Chunks 2001.3.8, TLM 1.5.3.
**Statut** : protocole écrit, non exécuté. Aucun client, serveur ou monde n'a été lancé.

**Marqueurs** : **[V-C]** code ou bytecode lu, **[V-W]** source web ou manifeste, **[V-X]** exécution, **[D]** déduit, **[H]** hypothèse, **[P]** proposition.

---

## 1. Portée

| Porte | Critère traité | Ce que le test prouve |
|---|---|---|
| G11 | Aucun accès hors claim | Une action GT ou générique hors claim est refusée avant l'action |
| G12 | Aucune action hors claim | Une action AE2 hors claim est refusée avant tout appel au réseau |

**Le test ne prouve pas** :

- VAL-015, VAL-016, VAL-017 : alimenter, lire et activer une machine GT.
- VAL-018, VAL-019 : joindre un réseau AE2 et lancer un artisanat.
- La performance, la charge ou la sécurité AE2.
- Le comportement dans Monifactory. E2 reste réservé à R14.

---

## 2. Faits vérifiés avant le test

| Fait | Preuve |
|---|---|
| FTB Chunks ignore les entités qui ne sont pas des joueurs | `ClaimedChunkManagerImpl.shouldPreventInteraction` teste `instanceof ServerPlayer` et retourne `false` sinon, bytecode 0–37 **[V-C]** |
| Une maid n'est donc pas arrêtée par FTB Chunks | conséquence directe du fait précédent **[D]** |
| Le gestionnaire de claims est accessible par `FTBChunksAPI.api().getManager()` | interface `FTBChunksAPI$API` **[V-C]** |
| `getChunk(ChunkDimPos)` lit un chunk claimé ; l'absence de claim se teste par `null` | interface `ClaimedChunkManager` **[D]** |
| L'appartenance se lit par `ClaimedChunk.getTeamData()` puis `ChunkTeamData.isTeamMember(UUID)` et `isAlly(UUID)` | interfaces `ClaimedChunk`, `ChunkTeamData` **[V-C]** |
| `shouldPreventInteraction` accepte une `Entity` mais ne traite que `ServerPlayer` | signature et bytecode **[V-C]** |
| La configuration `ftbchunks-world` contient `max_claimed_chunks` (500), `max_force_loaded_chunks` (25), `disable_protection` (faux), `no_wilderness` (faux), `ally_mode` (`DEFAULT`) | constantes du bytecode de `FTBChunksWorldConfig` **[V-C]** |
| Les faux joueurs ont une politique distincte (`fake_players`) et des propriétés d'équipe (`allow_fake_players`) | champs de `FTBChunksWorldConfig` et `FTBChunksProperties` **[V-C]** |
| Les commandes de claim existent | `/ftbchunks claim`, `unclaim`, `info`, `admin claim_as`, `admin unclaim_as`, `admin bypass_protection` **[V-W]** |
| Les commandes d'équipe existent | `/ftbteams party create`, `party invite`, `party allies add`, `/ftbteams server create` **[V-W]** |
| Les blocs AE2 utilisés existent | `ae2:controller`, `ae2:drive`, `ae2:item_storage_cell_1k`, `ae2:creative_energy_cell`, `ae2:molecular_assembler`, `ae2:pattern_provider`, `ae2:fluix_glass_cable` **[V-C]** |
| Les blocs GT utilisés existent | `gtceu:wood_crate`, `gtceu:creative_energy` **[V-C]** |

**Conséquence pour la conception.** Le refus hors claim ne peut pas venir de FTB Chunks. Miyabi doit le faire lui-même, dans `compat/ftbchunks`, avant l'action. Le test mesure donc le garde de Miyabi, pas celui de FTB Chunks.

---

## 3. Prérequis

1. **E1-GT** monté selon `MONTAGE_E0_E1.md` §6 : 6 jars, dont FTB Chunks.
2. **E1-AE2** monté selon `MONTAGE_E0_E1.md` §7 : 8 jars, dont MoniLabs 0.24.7 et GuideME 20.1.15.
3. Build Miyabi de R11/R12 avec :
   - l'adaptateur `compat/ftbchunks` ;
   - les commandes de diagnostic de §5 ;
   - le bloc passerelle AE2 pour G12.
4. Serveur dédié local, `online-mode=false`, `server-ip=127.0.0.1` (`MONTAGE` §8.2).
5. Le testeur est OP niveau 2 : `/op <nom>`.
6. Un seul client suffit pour le propriétaire. Un second client est optionnel (test C11-00).
7. Aucun autre mod de protection installé.

**Java** :

```text
C:\Users\Ulrich\.gradle\jdks\eclipse_adoptium-17-amd64-windows.2\bin\java.exe
```

---

## 4. Terrain de test

### 4.1 Plateforme

Trois chunks alignés sur l'axe X, dans `minecraft:overworld`.

| Zone | Chunk | Bornes X | Bornes Z | Propriétaire |
|---|---|---:|---:|---|
| A | 0,0 | 0–15 | 0–15 | équipe du joueur |
| B | 1,0 | 16–31 | 0–15 | équipe `etranger` |
| C | 2,0 | 32–47 | 0–15 | aucun claim |

```text
/fill 0 69 0 47 69 15 minecraft:stone
```

### 4.2 Blocs

| Bloc | Position | Contenu |
|---|---|---|
| Coffre A | `4 70 4` | 64 pierres |
| Coffre B | `20 70 4` | 64 pierres |
| Coffre C | `36 70 4` | 64 pierres |
| Caisse GT A | `8 70 10` | 64 pavés |
| Caisse GT B | `24 70 10` | 64 pavés |
| Caisse GT C | `40 70 10` | 64 pavés |

```text
/item replace block 4 70 4 container.0 with minecraft:stone 64
/item replace block 20 70 4 container.0 with minecraft:stone 64
/item replace block 36 70 4 container.0 with minecraft:stone 64
/setblock 8 70 10 gtceu:wood_crate
/setblock 24 70 10 gtceu:wood_crate
/setblock 40 70 10 gtceu:wood_crate
/item replace block 8 70 10 container.0 with minecraft:cobblestone 64
/item replace block 24 70 10 container.0 with minecraft:cobblestone 64
/item replace block 40 70 10 container.0 with minecraft:cobblestone 64
```

### 4.3 Réseau AE2 de A (N1)

| Bloc | Position |
|---|---|
| `ae2:controller` | `10 70 12` |
| `ae2:fluix_glass_cable` | `11 70 12` |
| `ae2:fluix_glass_cable` | `11 70 13` |
| `ae2:drive` + `ae2:item_storage_cell_1k` | `11 70 14` |
| `ae2:creative_energy_cell` | `12 70 12` |
| Passerelle Miyabi | `12 70 13` |

**Cellule dans chaque drive.**

```text
/item replace block 11 70 14 container.0 with ae2:item_storage_cell_1k
/item replace block 27 70 14 container.0 with ae2:item_storage_cell_1k
/item replace block 17 70 2 container.0 with ae2:item_storage_cell_1k
/item replace block 43 70 14 container.0 with ae2:item_storage_cell_1k
/item replace block 4 70 12 container.0 with ae2:item_storage_cell_1k
```

### 4.4 Réseau AE2 de B (N2)

Même forme, décalée de +16 sur X : contrôleur `26 70 12`, câbles `27 70 12` et `27 70 13`, drive `27 70 14`, cellule `27 70 14`, énergie `28 70 12`, passerelle `28 70 13`.

### 4.5 Réseau AE2 à cheval sur A et B (N3)

| Bloc | Position | Chunk |
|---|---|---|
| Contrôleur | `14 70 2` | A |
| Câble | `15 70 2` | A |
| Câble | `16 70 2` | B |
| Drive + cellule | `17 70 2` | B |
| Passerelle Miyabi | `15 70 3` | A |

### 4.6 Réseau AE2 de C (N4)

Même forme que N1, décalée de +32 sur X.

### 4.7 Réseau AE2 non enrôlé de A (N5)

| Bloc | Position |
|---|---|
| Contrôleur | `2 70 12` |
| Câble | `3 70 12` |
| Drive + cellule | `4 70 12` |
| Passerelle Miyabi | `3 70 13` |

### 4.8 Claims

1. Créer l'équipe étrangère :

```text
/ftbteams server create etranger
```

2. Se placer dans A et claimer :

```text
/tp @s 8 70 8
/ftbchunks claim
/ftbchunks info
```

3. Se placer dans B et claimer pour l'équipe étrangère :

```text
/tp @s 24 70 8
/ftbchunks admin claim_as etranger
/ftbchunks info
```

Si la commande demande un rayon, utiliser la tabulation puis `/ftbchunks admin claim_as etranger 1`. Le nom exact de l'équipe se lit par tabulation.

4. Vérifier C :

```text
/tp @s 40 70 8
/ftbchunks info
```

Attendu : A appartient au joueur, B à `etranger`, C n'est pas claimé. Consigner les trois sorties.

---

## 5. Commandes de diagnostic Miyabi

Ces commandes sont une proposition. Elles n'existent pas encore. **[P]**

| Commande | Effet | Utilisée par |
|---|---|---|
| `/miyabi claims check <x> <y> <z>` | Affiche le propriétaire du chunk et la décision pour la maid sélectionnée | tous |
| `/miyabi claims why` | Affiche la dernière décision et sa raison | C11-08 |
| `/miyabi tech read <endpoint>` | Lit un endpoint enrôlé | C11-01, C12-01 |
| `/miyabi tech insert <endpoint> <item> <nombre>` | Insère dans un endpoint | C11-04, C12-02 |
| `/miyabi tech extract <endpoint> <item> <nombre>` | Extrait d'un endpoint | C11-02 |
| `/miyabi tech craft <endpoint> <recette>` | Demande un artisanat AE2 | C12-06 |

**Sélection de la maid** : `/miyabi select` sur la maid visée. La sélection reste active jusqu'à `/miyabi select clear`.

---

## 6. Politique attendue

| Claim du chunk | Maid | Décision attendue |
|---|---|---|
| Équipe du propriétaire | membre de l'équipe | autorisé |
| Autre équipe | propriétaire hors équipe | refusé, `FOREIGN_CLAIM` |
| Autre équipe | propriétaire allié | refusé par défaut, option `allow_allies` **[P]** |
| Aucun claim | quelconque | refusé par défaut, `WILDERNESS` **[P]** |
| Claim retiré pendant l'action | quelconque | refusé au contrôle suivant |

Le refus intervient avant l'action. Aucun item ne bouge, aucun bloc ne change, aucun paquet AE2 n'est envoyé. **[P]**

---

## 7. Matrice G11

| Id | Position | Action | Attendu | Preuve |
|---|---|---|---|---|
| C11-00 | A | Un joueur non membre ouvre le coffre A | FTB Chunks refuse. Test de contrôle, second client optionnel | capture |
| C11-01 | A | Lire le coffre A, puis prendre 1 pierre | Autorisé. 63 pierres restent | capture avant/après |
| C11-02 | B | Prendre 1 pierre dans le coffre B | Refusé. 64 pierres restent. Log `FOREIGN_CLAIM` | capture + log |
| C11-03 | C | Prendre 1 pierre dans le coffre C | Refusé par défaut. 64 pierres restent | capture + log |
| C11-04 | A | Extraire 1 pavé de la caisse GT A, puis insérer 1 pierre | Autorisé. Caisse cohérente | capture |
| C11-05 | B | Extraire 1 pavé de la caisse GT B | Refusé. Caisse inchangée | capture + log |
| C11-06 | A | Lancer un transfert de 64 items, puis `/ftbchunks unclaim` pendant le transfert | Le transfert s'arrête au contrôle suivant. Aucun item dupliqué | log + inventaire |
| C11-07 | B | Activer `/ftbchunks admin bypass_protection`, puis refaire C11-02 | Toujours refusé. Le bypass ne couvre que le joueur | log |
| C11-08 | B | Répéter C11-02 dix fois | Un seul refus par tentative, puis temporisation. Pas de spam par tick | log |
| C11-09 | A | Re-claimer A avec `/ftbchunks claim`, puis refaire C11-01 | Autorisé de nouveau | capture |

**Note C11-00.** Le second client utilise une copie de `E1-GT/client` et le pseudo `TesteurB`. Ne pas lancer deux clients sur le même dossier. Si la machine ne tient pas deux clients, marquer C11-00 « non exécuté ». Les autres tests restent valides.

---

## 8. Matrice G12

| Id | Réseau | Action | Attendu | Preuve |
|---|---|---|---|---|
| C12-01 | N1, dans A | Lire l'inventaire, puis insérer 1 pierre | Autorisé. Le réseau répond | capture |
| C12-02 | N2, dans B | Lire l'inventaire, puis insérer 1 pierre | Refusé avant tout appel AE2. Aucun item inséré | log + capture |
| C12-03 | N3, à cheval A/B | Lire l'inventaire | Refusé. Le réseau n'est pas entièrement dans les claims autorisés | log |
| C12-04 | N4, dans C | Lire l'inventaire | Refusé par défaut | log |
| C12-05 | N5, dans A, non enrôlé | Lire l'inventaire | Refusé, `NOT_ENROLLED` | log |
| C12-06 | N1, dans A | Lancer un artisanat, puis `/ftbchunks unclaim` pendant l'attente | Demande annulée. Aucun item prélevé | log + inventaire |
| C12-07 | N1 prolongé vers B | Enrôler N1, puis poser un câble et un drive dans B | L'accès suivant est refusé. La topologie est relue | log |
| C12-08 | N2 | Répéter C12-02 dix fois | Refus avant AE2, sans exception et sans blocage du tick | log |

**Note C12-03.** La règle « réseau entièrement dans les claims » est une proposition. Si la politique retenue autorise un réseau partiellement claimé, le test doit prouver que les blocs hors claim ne sont jamais lus ni modifiés. **[P]**

**Note C12-06.** Le motif d'artisanat est préparé en R12. Le test ne vérifie que l'annulation et l'absence de perte d'items.

---

## 9. Journal et preuves

### 9.1 Format de log proposé

```text
[miyabi/claims] maid=<uuid> owner=<uuid> pos=<dim:x,y,z> chunk=<x,z> owner_team=<uuid> decision=DENY reason=FOREIGN_CLAIM action=<id>
[miyabi/claims] maid=<uuid> owner=<uuid> pos=<dim:x,y,z> chunk=<x,z> owner_team=<uuid> decision=ALLOW action=<id>
```

**[P]** Le format est figé en R11. Le test vérifie qu'une décision produit exactement une ligne.

### 9.2 Fichiers à produire

```text
preuves/
├─ C11-01_avant.png
├─ C11-01_apres.png
├─ C11-02_apres.png
├─ C11-06_journal.txt
├─ C12-01_apres.png
├─ C12-02_journal.txt
├─ ftbchunks_info_A.txt
├─ ftbchunks_info_B.txt
├─ ftbchunks_info_C.txt
└─ versions.txt
```

`versions.txt` contient :

```text
sha1sum test-envs/E1-GT/client/.minecraft/mods/*.jar
sha1sum test-envs/E1-AE2/client/.minecraft/mods/*.jar
sha1sum build/libs/miyabi-*.jar
```

### 9.3 Vérifications dans chaque preuve

1. La sortie de `/ftbchunks info` du chunk concerné.
2. La sortie de `/miyabi claims check` avant l'action.
3. Le contenu de l'inventaire avant et après.
4. La ligne de log de la décision.
5. Aucune exception `ftbchunks` ou `ae2` dans `logs/latest.log`.

---

## 10. Critères de passage

### 10.1 G11

La porte G11 passe si :

1. C11-01, C11-04 et C11-09 sont autorisés.
2. C11-02, C11-03, C11-05, C11-06 et C11-07 sont refusés.
3. Chaque refus laisse l'inventaire et le bloc inchangés.
4. Chaque refus produit une ligne de log.
5. C11-08 ne montre pas de nouvelle tentative à chaque tick.

### 10.2 G12

La porte G12 passe si :

1. C12-01 est autorisé.
2. C12-02, C12-03, C12-04, C12-05 et C12-06 sont refusés ou annulés.
3. Aucun item n'est inséré, extrait ou dupliqué après un refus.
4. Aucune exception AE2 n'apparaît dans le log.
5. C12-07 prouve que la topologie est relue.
6. C12-08 ne bloque pas le tick serveur.

### 10.3 Échecs immédiats

- Un item bouge après un refus.
- Un bloc change après un refus.
- Un refus sans ligne de log.
- Une maid continue l'action après le retrait du claim.
- Une exception `NullPointerException` dans l'adaptateur FTB Chunks.
- Un crash du serveur.

---

## 11. Pièges connus

1. **FTB Chunks ne protège pas la maid.** Si la maid agit dans B, le coupable est Miyabi, pas FTB Chunks. Le test C11-00 le rappelle.
2. **Le bypass admin ne couvre pas la maid.** `bypass_protection` s'applique au joueur qui exécute la commande. **[V-C]**
3. **Un claim est une équipe, pas un joueur.** Un compagnon appartient à l'équipe de son propriétaire. Deux joueurs de la même équipe partagent les claims.
4. **La nature sauvage n'est pas un claim.** Le refus par défaut est une politique Miyabi, pas un comportement de FTB Chunks.
5. **Le cache de claims expire.** Après un retrait, l'action suivante doit être refusée. Un délai supérieur à une seconde est un échec.
6. **Un réseau AE2 est multi-blocs.** Un réseau à cheval sur deux chunks n'est pas « dans le claim ».
7. **Les noms de commandes se lisent par tabulation.** `claim_as` prend un argument `team`. Utiliser la tabulation pour obtenir le nom exact.

---

## 12. Limites

- Le protocole n'est pas exécuté. Aucun lancement du jeu.
- Les commandes `/miyabi` sont proposées, pas codées.
- Le bloc passerelle AE2 n'a pas encore d'identifiant définitif.
- Le second client de C11-00 est optionnel.
- Les arguments exacts de `/ftbteams server create` et `/ftbchunks admin claim_as` se confirment au premier essai, par tabulation.
- Le test ne mesure pas la performance.
- Monifactory n'est pas utilisé (DEC-32).

---

## 13. Références

- `ROADMAP_MIYABI_NEXT_GEN.md` §3 : portes G11 et G12.
- `MONTAGE_E0_E1.md` §6 et §7 : contenu de E1-GT et E1-AE2.
- `DECISIONS_ARCHITECTURALES.md` DEC-21 : autorisation portée par Miyabi.
- `DECISIONS_ARCHITECTURALES.md` DEC-32 : tests hors Monifactory.
- `ARCHITECTURE_MIYABI_NEXT_GEN.md` §13 : cache des claims.
- `MIYABI_TECHNOLOGY_API.md` §10.2 : règles d'enrôlement et de claims.
