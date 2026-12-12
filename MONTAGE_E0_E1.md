# Montage des environnements E0 et E1

**Version** : 1.2 — 12 décembre 2026
**Objet** : monter E0 et E1 sur Windows, avec les fichiers, versions, dossiers et réglages exacts, sans lancer le jeu.
**Cible** : Minecraft 1.20.1, Forge 47.4.28, Touhou Little Maid 1.5.3.
**Correction 1.1** : MoniLabs passe de 0.24.5 à 0.24.7. La version est lue dans le manifeste de Monifactory 0.14.1, pas dans la branche `main`.
**Correction 1.2** : le client est une instance Prism Launcher. Le dossier de jeu est `client/.minecraft`, donc les mods vont dans `.minecraft/mods`.
**État 1.2** : E0, E1-GT et E1-AE2 sont montés côté client et côté serveur. Aucun lancement du jeu.

**Marqueurs** : **[V-C]** code ou fichier lu, **[V-W]** source web ou manifeste, **[V-X]** compilation ou exécution, **[H]** hypothèse, **[P]** proposition.

---

## 1. Règles

1. Aucun lancement de Monifactory. E2 reste pour R14.
2. Aucun lancement du jeu pendant le montage.
3. Un dossier par variante. Ne jamais mélanger E0, E1-GT et E1-AE2.
4. Ne pas renommer les jars. Les noms ci-dessous sont ceux que Forge attend.
5. Vérifier les SHA-1 avant de copier un jar dans `mods/`.
6. Ne pas créer les fichiers de configuration des mods à la main. Ils apparaissent au premier démarrage.
7. Le jar Miyabi existe depuis R1 : `build/libs/miyabi-1.20.1-forge-0.1.0-alpha.jar`. Il n'entre dans E0 qu'à P-00.

---

## 2. Base commune

| Élément | Version | Preuve |
|---|---|---|
| Minecraft | 1.20.1 | manifeste du pack **[V-W]** |
| Forge | 1.20.1-47.4.28 | manifeste du pack **[V-W]** |
| Java | Temurin 17.0.21.1 | `java -version` **[V-X]** |
| Pack de référence | Monifactory Beta 0.14.1, fichier CurseForge 10180387 | `manifest.json` **[V-W]** |
| Entrées du manifeste | 222 | `manifest.json` **[V-W]** |
| Mémoire client E0 | 4 Go | proposition **[P]** |
| Mémoire client E1 | 6 Go | proposition **[P]** |
| Mémoire serveur E0 | 4 Go | proposition **[P]** |
| Mémoire serveur E1 | 6 Go | proposition **[P]** |

**Chemin Java exact.**

```text
C:\Users\Ulrich\.gradle\jdks\eclipse_adoptium-17-amd64-windows.2\bin\java.exe
```

Cette version est déjà présente sur la machine. **[V-X]**

**Installateur Forge.**

```text
https://maven.minecraftforge.net/net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-installer.jar
```

SHA-1 officiel : `585dd6071897becaed3b09bff4c3d9559e0cbc75`. **[V-W]**

**Manifeste de référence.**

```text
https://edge.forgecdn.net/files/10180/387/Monifactory-Beta-0.14.1-client.zip
SHA-1 du zip : 8a06cc4df358008d8fddc4b7f990ec44187d0f10
```

Le fichier `manifest.json` de ce zip déclare Minecraft 1.20.1, Forge `47.4.28` et 222 entrées `files`. Touhou Little Maid n'y figure pas. **[V-W]** Toutes les versions de §4 viennent de ce manifeste, sauf TLM, que Miyabi ajoute.

---

## 3. Arborescence

Créer les dossiers sous le projet, jamais dans `.minecraft` par défaut.

```text
test-envs/
├─ downloads/                  # jars, installateur, SHA1SUMS.txt
├─ E0/
│  ├─ client/                  # instance Prism Launcher
│  │  ├─ instance.cfg
│  │  ├─ mmc-pack.json
│  │  └─ .minecraft/           # dossier de jeu
│  └─ server/                  # serveur dédié
├─ E1-GT/
│  ├─ client/
│  └─ server/
└─ E1-AE2/
   ├─ client/
   └─ server/
```

Ajouter `test-envs/` au `.gitignore` si le projet devient un dépôt Git. Les jars ne doivent pas être commités.

**Dossier client après montage.**

```text
client/                        # instance Prism Launcher
├─ instance.cfg                # nom et mémoire
├─ mmc-pack.json               # Minecraft 1.20.1, Forge 47.4.28
└─ .minecraft/
   ├─ mods/
   ├─ libraries/               # écrit par l'installateur Forge
   ├─ versions/                # 1.20.1 et 1.20.1-forge-47.4.28
   ├─ launcher_profiles.json
   ├─ config/                  # créé au premier démarrage
   ├─ logs/                    # créé au premier démarrage
   ├─ saves/                   # créé au premier démarrage
   └─ options.txt              # créé au premier démarrage
```

**Dossier serveur après installation Forge.**

```text
server/
├─ libraries/
├─ mods/
├─ config/                     # créé au premier démarrage
├─ world/                      # créé au premier démarrage
├─ forge-1.20.1-47.4.28-installer.jar
├─ run.bat
├─ run.sh
├─ user_jvm_args.txt
├─ eula.txt
└─ server.properties
```

---

## 4. Fichiers à télécharger

Tous les fichiers viennent de CurseForge. Les URLs CurseMaven donnent le fichier exact sans passer par la page.

| Variante | Fichier final | Version | Fichier CurseForge | Taille | SHA-1 |
|---|---|---|---:|---:|---|
| E0 | `touhoulittlemaid-1.5.3-forge+mc1.20.1.jar` | 1.5.3 | 8061847 | 24 413 134 | `9097a2a57e7ed639bca072dd62e4a9257e86db89` |
| E1 | `gtceu-1.20.1-7.5.3.jar` | 7.5.3 | 7917773 | 18 209 988 | `2e9de016b74826d43f0d4e619a755e8ec0253784` |
| E1-AE2 | `monilabs-0.24.7.jar` | 0.24.7 | 10143894 | 9 515 757 | `37355e6279641f287b0a6b5e97683b0f842d577f` |
| E1-AE2 | `guideme-20.1.15.jar` | 20.1.15 | 8204776 | 9 414 827 | `3d432fc99cefcfd17a12635d2d220f09a069f1c7` |
| E1 | `ftb-chunks-forge-2001.3.8.jar` | 2001.3.8 | 8216874 | 1 159 043 | `ee2d0cdac6d2ca31f43da30f76dff8c6bae9d687` |
| E1 | `ftb-library-forge-2001.2.13.jar` | 2001.2.13 | 8226927 | 780 558 | `a5427d5ff07eb044144ed0b54308370d88bce17e` |
| E1 | `ftb-teams-forge-2001.3.2.jar` | 2001.3.2 | 7499810 | 252 579 | `c49023f5d471aa1ba7fc624d2565fe9e82b7117e` |
| E1 | `architectury-9.2.14-forge.jar` | 9.2.14 | 5137938 | 580 602 | `a52918a500ff421180a1cbd1a0cabee712134ec4` |

**URLs exactes.**

```text
https://cursemaven.com/curse/maven/O-355044/8061847/O-355044-8061847.jar
https://cursemaven.com/curse/maven/O-890405/7917773/O-890405-7917773.jar
https://cursemaven.com/curse/maven/O-1266569/10143894/O-1266569-10143894.jar
https://cursemaven.com/curse/maven/O-1173950/8204776/O-1173950-8204776.jar
https://cursemaven.com/curse/maven/O-314906/8216874/O-314906-8216874.jar
https://cursemaven.com/curse/maven/O-404465/8226927/O-404465-8226927.jar
https://cursemaven.com/curse/maven/O-404468/7499810/O-404468-7499810.jar
https://cursemaven.com/curse/maven/O-419699/5137938/O-419699-5137938.jar
```

**Coordonnées CurseMaven.**

```text
curse.maven:touhou-little-maid-355044:8061847
curse.maven:gregtechceu-modern-890405:7917773
curse.maven:monilabs-1266569:10143894
curse.maven:guideme-1173950:8204776
curse.maven:ftb-chunks-forge-314906:8216874
curse.maven:ftb-library-forge-404465:8226927
curse.maven:ftb-teams-forge-404468:7499810
curse.maven:architectury-api-419699:5137938
```

**Fichier `downloads/SHA1SUMS.txt`.**

```text
9097a2a57e7ed639bca072dd62e4a9257e86db89  touhoulittlemaid-1.5.3-forge+mc1.20.1.jar
2e9de016b74826d43f0d4e619a755e8ec0253784  gtceu-1.20.1-7.5.3.jar
37355e6279641f287b0a6b5e97683b0f842d577f  monilabs-0.24.7.jar
3d432fc99cefcfd17a12635d2d220f09a069f1c7  guideme-20.1.15.jar
ee2d0cdac6d2ca31f43da30f76dff8c6bae9d687  ftb-chunks-forge-2001.3.8.jar
a5427d5ff07eb044144ed0b54308370d88bce17e  ftb-library-forge-2001.2.13.jar
c49023f5d471aa1ba7fc624d2565fe9e82b7117e  ftb-teams-forge-2001.3.2.jar
a52918a500ff421180a1cbd1a0cabee712134ec4  architectury-9.2.14-forge.jar
585dd6071897becaed3b09bff4c3d9559e0cbc75  forge-1.20.1-47.4.28-installer.jar
```

Le SHA-1 de Forge vient du fichier `.sha1` officiel. Les autres ont été calculés sur les jars téléchargés le 12 décembre 2026. **[V-X]**

**Vérification.**

```bash
cd test-envs/downloads
sha1sum -c SHA1SUMS.txt
```

---

## 5. E0 — TLM seul

**Contenu de `E0/client/.minecraft/mods/` et `E0/server/mods/`.**

```text
touhoulittlemaid-1.5.3-forge+mc1.20.1.jar
```

Un seul jar. Aucun autre mod.

**Dépendances de TLM 1.5.3.**

| Dépendance | Version | Statut |
|---|---|---|
| Forge | `[46,)` | obligatoire |
| Minecraft | `[1.20,1.20.2)` | obligatoire |
| Curios | aucune | optionnel |
| Patchouli | aucune | optionnel |
| Cloth Config | aucune | optionnel |

Preuve : `META-INF/mods.toml` du jar 8061847. **[V-C]**

Curios n'est pas obligatoire. `CompatRegistry` appelle `CuriosCompat::init` seulement si `ModList.get().isLoaded("curios")`. **[V-C]**

**Installation client — instance Prism Launcher.**

1. Créer les deux fichiers d'instance ci-dessous dans `test-envs/E0/client/`.
2. Créer `test-envs/E0/client/.minecraft/launcher_profiles.json`. Sans ce fichier, Forge refuse l'installation : `There is no Minecraft launcher profile in "."`.
3. Lancer `--installClient .minecraft` depuis `client/.minecraft` avec le Java 17 ci-dessus.
4. Copier le jar TLM dans `client/.minecraft/mods/`.
5. Dans Prism Launcher, ajouter une instance depuis le dossier `...\test-envs\E0\client`. Sur cette machine, `...\PrismLauncher\instances\Miyabi E0` est un lien de dossier vers `test-envs/E0/client` : une seule copie des fichiers.
6. Vérifier la mémoire d'instance et le Java 17.
7. Ne pas cliquer sur **Launch**.

`instance.cfg` :

```text
InstanceType=OneSix
name=Miyabi E0
iconKey=default
OverrideMemory=true
MinMemAlloc=2048
MaxMemAlloc=4096
OverrideJavaLocation=false
JoinServerOnLaunch=false
```

`mmc-pack.json` :

```json
{
    "components": [
        { "cachedName": "Minecraft", "cachedVersion": "1.20.1", "important": true, "uid": "net.minecraft", "version": "1.20.1" },
        { "cachedName": "Forge", "cachedVersion": "47.4.28", "uid": "net.minecraftforge", "version": "47.4.28",
          "cachedRequires": [ { "suggests": "1.20.1", "uid": "net.minecraft" } ] }
    ],
    "formatVersion": 1
}
```

`launcher_profiles.json` minimal :

```json
{"profiles":{},"settings":{"language":"fr_FR"},"version":3}
```

Pour E1-GT et E1-AE2, changer `name`, `MaxMemAlloc=6144` et `MinMemAlloc=4096`.

**Installation serveur.**

```bash
cd "C:/Users/Ulrich/Projects/Miyabi New Generations/test-envs/E0/server"
"C:/Users/Ulrich/.gradle/jdks/eclipse_adoptium-17-amd64-windows.2/bin/java.exe" -jar forge-1.20.1-47.4.28-installer.jar --installServer
```

Cette commande installe les bibliothèques. Elle ne démarre pas le serveur.

---

## 6. E1-GT — GTCEu et claims

**Contenu de `E1-GT/client/.minecraft/mods/` et `E1-GT/server/mods/`.**

```text
touhoulittlemaid-1.5.3-forge+mc1.20.1.jar
gtceu-1.20.1-7.5.3.jar
ftb-chunks-forge-2001.3.8.jar
ftb-library-forge-2001.2.13.jar
ftb-teams-forge-2001.3.2.jar
architectury-9.2.14-forge.jar
```

Six jars. Ne pas ajouter LDLib ni Configuration : GTCEu les embarque dans son jar. **[V-C]**

**Dépendances de GTCEu 7.5.3.**

| Dépendance | Version | Statut |
|---|---|---|
| Forge | `[47,)` | obligatoire |
| Minecraft | `1.20.1` | obligatoire |
| LDLib | `[1.0.40.b,)` | embarqué |
| Configuration | `[2.2.0,)` | embarqué |

**Dépendances de FTB Chunks 2001.3.8.**

| Dépendance | Version | Statut |
|---|---|---|
| Forge | `[47.1.47,)` | obligatoire |
| Minecraft | `[1.20.1,)` | obligatoire |
| Architectury | `[9.1.12,)` | obligatoire |
| FTB Library | `[2001.2.9,)` | obligatoire |
| FTB Teams | `[2001.3.1,)` | obligatoire |

Preuves : `META-INF/mods.toml` des jars. **[V-C]**

**Pourquoi FTB Chunks dans E1.** Les portes G11 et G12 testent « aucun accès hors claim » avant R14. FTB Chunks est le mod de claims du pack. Les quatre mods de la chaîne sont obligatoires ensemble.

---

## 7. E1-AE2 — AE2, GTCEu et claims

**Contenu de `E1-AE2/client/.minecraft/mods/` et `E1-AE2/server/mods/`.**

```text
touhoulittlemaid-1.5.3-forge+mc1.20.1.jar
gtceu-1.20.1-7.5.3.jar
monilabs-0.24.7.jar
guideme-20.1.15.jar
ftb-chunks-forge-2001.3.8.jar
ftb-library-forge-2001.2.13.jar
ftb-teams-forge-2001.3.2.jar
architectury-9.2.14-forge.jar
```

Huit jars.

**Règles AE2.**

1. Ne pas ajouter un jar AE2 séparé. MoniLabs 0.24.7 embarque AE2 `15.4.10-cosmolite.36`. **[V-C]**
2. MoniLabs 0.24.7 embarque aussi MixinExtras `0.5.3` et MixinSquared `0.3.7-beta.1` par JarJar. Ne pas les ajouter en jars séparés. **[V-C]**
3. Ne pas ajouter MoniLabs dans E1-GT. MoniLabs est un coremod du pack, pas un simple addon.
4. GuideME est obligatoire pour AE2. AE2 déclare `guideme [20.1.7,20.2.0)`. **[V-C]**
5. MoniLabs exige GTCEu `[7.5.2,)`. C'est pourquoi E1-AE2 contient aussi GTCEu. **[V-C]**

**Dépendances de MoniLabs 0.24.7.**

| Dépendance | Version | Statut |
|---|---|---|
| Forge | `[47,)` | obligatoire |
| Minecraft | `[1.20.1,)` | obligatoire |
| GTCEu | `[7.5.2,)` | obligatoire |
| AE2 | `15.4.10-cosmolite.36` | embarqué |

**Dépendances d'AE2 15.4.10-cosmolite.36.**

| Dépendance | Version | Statut |
|---|---|---|
| Forge | `[47.1.3,)` | obligatoire |
| Minecraft | `[1.20.1,1.20.2)` | obligatoire |
| GuideME | `[20.1.7,20.2.0)` | obligatoire, jar séparé |

**Dépendances de GuideME 20.1.15.**

| Dépendance | Version | Statut |
|---|---|---|
| Forge | `[47.1.0,)` | obligatoire |
| Minecraft | `1.20.1` | obligatoire |

---

## 8. Réglages exacts

### 8.1 `eula.txt`

```properties
eula=true
```

Le porteur du projet accepte le CLUF de Minecraft. Ne pas mettre `true` sans accord.

### 8.2 `server.properties`

```properties
server-ip=127.0.0.1
server-port=25565
online-mode=false
white-list=false
max-players=4
motd=Miyabi E0
level-name=world
gamemode=creative
force-gamemode=false
difficulty=peaceful
allow-flight=true
spawn-protection=0
view-distance=8
simulation-distance=6
max-tick-time=180000
enable-command-block=true
enable-rcon=true
rcon.port=25575
rcon.password=miyabi-e0-rcon
broadcast-rcon-to-ops=false
```

Pour E1-GT : `motd=Miyabi E1-GT` et `server-port=25566`.
Pour E1-AE2 : `motd=Miyabi E1-AE2` et `server-port=25567`.

Les trois ports diffèrent pour que les trois serveurs puissent tourner en même temps sur la machine.

**Après le premier démarrage.** Minecraft réécrit `server.properties` et ajoute toutes les clés. Modifier les valeurs sur place, sans réécrire le fichier.

### 8.2.1 Arrêt propre par RCON

Un arrêt forcé ne sauvegarde pas le monde. Le serveur E0 accepte `stop` par RCON.

```bash
python test-envs/rcon_stop.py 25575 miyabi-e0-rcon
```

Le script `test-envs/rcon_stop.py` n'utilise que la bibliothèque standard de Python 3. Le journal doit afficher :

```text
Stopping server
Saving worlds
ThreadedAnvilChunkStorage: All dimensions are saved
```

RCON écoute sur `127.0.0.1` seulement. Le mot de passe est local. Le changer si le serveur quitte la machine.

**Avertissement.** `online-mode=false` et `server-ip=127.0.0.1` réservent le serveur à la machine locale. Ne pas ouvrir ce serveur sur Internet.

### 8.3 Mémoire serveur — `user_jvm_args.txt`

E0 :

```text
-Xms2G
-Xmx4G
```

E1-GT et E1-AE2 :

```text
-Xms4G
-Xmx6G
```

Ne pas modifier `run.bat`. Il lit `user_jvm_args.txt`.

### 8.4 Mémoire client

Dans le profil du launcher :

```text
-Xms2G -Xmx4G
```

Pour E1 :

```text
-Xms4G -Xmx6G
```

### 8.5 Configuration des mods

Ne rien écrire à la main. Au premier démarrage, les mods créent leurs fichiers dans :

```text
config/
world/serverconfig/
```

Pour E1, garder les valeurs par défaut de FTB Chunks. Les clés lues dans le jar 8216874 sont `max_claimed_chunks` (500), `max_force_loaded_chunks` (25), `disable_protection` (faux), `no_wilderness` (faux) et `ally_mode` (`DEFAULT`). **[V-C]** Le fichier est `config/ftbchunks-world.snbt`. **[D]**

---

## 9. Contrôles avant le premier lancement

1. `sha1sum -c SHA1SUMS.txt` retourne `OK` pour les neuf fichiers.
2. `java -version` affiche `17.0.21.1`.
3. Le dossier `mods/` contient le bon nombre de jars, hors jar Miyabi (ajouté à P-00) :
   - E0 : 1
   - E1-GT : 6
   - E1-AE2 : 8
4. Aucun doublon de mod.
5. Aucun jar AE2 séparé dans E1-AE2.
6. Aucun jar LDLib ou Configuration séparé dans E1.
7. `eula.txt` contient `eula=true`.
8. `server.properties` contient `server-ip=127.0.0.1` et `online-mode=false`.
9. `user_jvm_args.txt` contient la bonne mémoire.
10. L'instance Prism pointe vers le bon dossier `test-envs/<variante>/client`.

**Compter les jars.**

```bash
find test-envs/E0/client/.minecraft/mods -name "*.jar" | wc -l
find test-envs/E1-GT/client/.minecraft/mods -name "*.jar" | wc -l
find test-envs/E1-AE2/client/.minecraft/mods -name "*.jar" | wc -l
```

### 9.1 Résultats du montage — 12 décembre 2026

| Contrôle | Résultat | Preuve |
|---|---|---|
| SHA-1 des 9 fichiers | OK | `sha1sum -c` **[V-X]** |
| Java | 17.0.21.1 | `java -version` **[V-X]** |
| Serveur E0 | installé, 96 bibliothèques | `The server installed successfully` **[V-X]** |
| Serveur E1-GT | installé, 96 bibliothèques | idem **[V-X]** |
| Serveur E1-AE2 | installé, 96 bibliothèques | idem **[V-X]** |
| Client E0 | installé, 66 bibliothèques | `Successfully installed client into launcher` **[V-X]** |
| Client E1-GT | installé, 66 bibliothèques | idem **[V-X]** |
| Client E1-AE2 | installé, 66 bibliothèques | idem **[V-X]** |
| Jars client / serveur | E0 1/1, E1-GT 6/6, E1-AE2 8/8 | `find` **[V-X]** |
| Doublons dans un `mods/` | aucun | `sort -u` **[V-X]** |
| AE2 dans E1-GT | absent | `ls` **[V-X]** |

---

## 10. Ce qui n'est pas vérifié

- Premiers lancements faits le 12 décembre 2026 dans E0 (P-00) : le serveur et le client chargent TLM et Miyabi. Aucun monde joué, aucune maid.
- Installation Forge exécutée pour les trois clients et les trois serveurs, mais jamais lancée.
- Aucune vérification en jeu de TLM avec GTCEu, AE2 ou FTB Chunks.
- Aucun fichier `config/` : ils n'apparaissent qu'au premier démarrage.
- Le dossier d'instance Prism n'a pas été ouvert par Prism. Le fichier `mmc-pack.json` n'a pas été validé par le launcher.
- Aucun test de claim. Le protocole est écrit dans `PROTOCOLE_CLAIMS_E1.md`.
- Les versions viennent du `manifest.json` du zip 10180387 (0.14.1), des `mods.toml` et de CFWidget. La branche `main` n'a pas servi.
- Les clés de FTB Chunks sont lues dans le bytecode, pas testées en jeu.
- Le comportement de MoniLabs hors Monifactory n'est pas testé.

---

## 11. Maintenance

1. Si le pack change de version, reprendre les fichiers du nouveau manifeste.
2. Recalculer les SHA-1 et mettre à jour `SHA1SUMS.txt`.
3. Ne jamais mélanger deux variantes dans un même dossier.
4. Ne pas mettre à jour un seul jar d'une chaîne : FTB Chunks, GTCEu et AE2 ont des versions minimales strictes.
5. Consigner chaque changement dans `DECISIONS_ARCHITECTURALES.md` §8.

---

## 12. Références

- `ROADMAP_MIYABI_NEXT_GEN.md` §6.1 : définitions de E0, E1 et E2.
- `DECISIONS_ARCHITECTURALES.md` DEC-32 : tests hors Monifactory.
- `AUDIT_MONIFACTORY.md` §10 et §13 : versions du pack.
- `RAPPORT_AUDIT_TLM_1.20.1.md` §1 : dépendances de TLM.
- `PROTOCOLE_CLAIMS_E1.md` : protocole de test des claims pour G11 et G12.
- `MIYABI_TECHNOLOGY_API.md` §10.2 : règles de claims et d'enrôlement.
