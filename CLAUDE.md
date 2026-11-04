# CLAUDE.md — Fluorite Mod

Mod Fabric per **Minecraft 1.21.11** che aggiunge la fluorite: un minerale che brilla di notte, un blocco puro
craftabile e — la meccanica principale — **i mostri ostili sono attratti dai blocchi di fluorite pura**.

Autore: Alessandro Zolet (repo: `github.com/azolet/fluorite-mod`). Lingua di lavoro con l'utente: italiano.
Codice, commenti, identificatori e commit in inglese.

## Stack

| Cosa | Versione | Dove |
|---|---|---|
| Minecraft | 1.21.11 | `gradle.properties` |
| Fabric Loader | 0.18.2 | `gradle.properties` |
| Fabric API | 0.139.4+1.21.11 | `gradle.properties` |
| Mappings | **Yarn** 1.21.11+build.1 | `gradle.properties` |
| Loom | 1.14-SNAPSHOT (`net.fabricmc.fabric-loom-remap`) | `build.gradle` |
| Gradle | 9.2.1 (wrapper) | `gradle/wrapper/` |
| Java | 21 | `build.gradle`, CI |

- I nomi di classi/metodi sono **Yarn** (`net.minecraft.entity.mob.HostileEntity`, `Identifier.of`, `world.isDay()`…),
  non Mojang mappings. Non mescolare le due nomenclature.
- 1.21.11 è l'ultima versione offuscata/supportata da Yarn: un eventuale porting a versioni successive
  richiederà la migrazione a Mojang mappings.
- Source set separati (`splitEnvironmentSourceSets()`): codice client-only **solo** in `src/client/`.
  `src/main/` non deve importare classi `net.minecraft.client.*`.

## Comandi

```bash
./gradlew genSources   # sorgenti Minecraft decompilati (utile per verificare le API Yarn)
./gradlew build        # jar in build/libs/
./gradlew runClient    # avvia il client di sviluppo (cartella run/)
./gradlew runServer
```

CI: `.github/workflows/build.yml` esegue `./gradlew build` con JDK 21 a ogni push/PR.

## Struttura

```
src/main/java/it/argo/mc/
  FluoriteMod.java              entrypoint main: registrazione blocchi, item, particella, item group, worldgen
  block/FluoriteOreBlock.java   minerale con proprietà LIT (acceso di notte via randomTick)
  world/FluoriteWorldGen.java   aggiunge il placed feature a tutti i biomi dell'Overworld
  ai/FluoriteAttractionGoal.java  goal AI: i mob ostili raggiungono e "fissano" la fluorite pura
  mixin/HostileEntityMixin.java   (target: MobEntity) inietta il goal nei HostileEntity al costruttore
  mixin/FluoriteMixin.java        template vuoto
src/client/java/it/argo/mc/
  FluoriteModClient.java        entrypoint client: factory particella + emissione particelle dai minerali accesi
  particle/FluoriteGlowParticle.java  particella verde che sale e sfuma
  mixin/client/FluoriteClientMixin.java  template vuoto
src/main/resources/
  fabric.mod.json, fluorite.mixins.json
  assets/fluorite/   blockstates, items (item model definitions 1.21.4+), models, textures, particles, lang
  data/fluorite/     worldgen (configured/placed feature), recipe, loot_table
  data/minecraft/tags/block/  mineable/pickaxe, needs_iron_tool
```

## Contenuti del mod

| ID | Tipo | Note |
|---|---|---|
| `fluorite:fluorite_ore_block` | Blocco (`FluoriteOreBlock`) | Proprietà `lit`; luce 7 quando acceso; piccone di ferro; droppa 1 `fluorite_dust` |
| `fluorite:pure_fluorite_block` | Blocco | Luce 15 fissa, durezza 5/6, piccone di ferro; **attrae i mostri** |
| `fluorite:fluorite_dust` | Item | Nel tab *Ingredients* |
| `fluorite:fluorite_glow` | Particle type | Solo client; texture `textures/particle/fluorite_glow.png` |

Ricette: 9 dust → 1 blocco puro (shaped 3x3); 1 blocco puro → 9 dust (shapeless).
Worldgen: vena `size 17`, `count 20` per chunk, trapezio da fondo mondo a Y=192, sostituisce stone e deepslate.

## Convenzioni per aggiungere contenuti

Per ogni nuovo blocco servono, coerenti con l'ID:
1. Registrazione in `FluoriteMod` con `RegistryKey` e `.registryKey(...)` nelle `Settings` (obbligatorio da 1.21.2);
   per il `BlockItem` usare `.useBlockPrefixedTranslationKey()`.
2. `assets/fluorite/blockstates/<id>.json`
3. `assets/fluorite/models/block/<id>.json` (+ `models/item/<id>.json` se serve)
4. `assets/fluorite/items/<id>.json` (item model definition, necessaria da 1.21.4)
5. Texture in `textures/block/` (e `textures/item/`)
6. Chiave in `lang/en_us.json` (`block.fluorite.<id>` / `item.fluorite.<id>`)
7. `data/fluorite/loot_table/blocks/<id>.json`
8. Tag di mining in `data/minecraft/tags/block/` se richiede attrezzi
9. Inserimento in un item group (`ItemGroupEvents`)

Percorsi data 1.21+: cartelle al singolare (`recipe/`, `loot_table/`, `tags/block/`).

## Problemi noti / TODO

- `FluoriteAttractionGoal.canStart()` contiene un `System.out.println` di debug: spamma la console per ogni mob
  ostile ogni 2–3 s. Rimuovere o usare `FluoriteMod.LOGGER.debug`.
- **Performance**: `findFluoriteBlock()` scansiona un cubo 33³ (~36k blocchi) per mob ogni 2–3 s; il client
  scansiona 25³ (~15k blocchi) ogni ~3 tick. Da valutare: POI, cache delle posizioni per chunk, o scansione a spirale
  con early exit.
- Nel goal, `shouldContinue()` usa `searchRange` (32) mentre la ricerca è limitata a 16: incoerenza voluta?
- Il goal azzera `setTarget(null)` a ogni tick: vicino alla fluorite i mostri ignorano del tutto il giocatore
  (è la meccanica attuale; va deciso se è il comportamento desiderato).
- Il minerale si accende/spegne solo sui random tick e in base a `world.isDay()`, anche sottoterra.
  Le due varianti `lit` del blockstate usano lo stesso modello.
- Loot del minerale: niente Silk Touch, Fortune né XP.
- `pure_fluorite_block` e `fluorite_ore_block` non sono in nessun item group (solo creative search).
- `fabric.mod.json`: `contact` e `suggests: another-mod` sono residui del template; `license` dice MIT mentre
  `LICENSE`/README sono CC0.
- `build.gradle`: repo Maven Modrinth dichiarato ma non usato.
- Mixin `FluoriteMixin` / `FluoriteClientMixin` sono template vuoti; `HostileEntityMixin` in realtà punta a `MobEntity`.
- Solo `en_us.json` (valutare `it_it.json`).

## Note per Claude

- Il progetto vive sul Mac dell'utente (`/Volumes/WD_BLACK/dev/personal/mc/fluorite-mod/fluorite-mod`);
  lavorare sui file in-place. `build/`, `run/`, `.gradle/` sono generati: non modificarli.
- Prima di usare un'API di Minecraft non ovvia, verificare la firma in Yarn 1.21.11 (le API cambiano spesso tra
  minor version: es. `addParticleClient`, `BillboardParticle`, `getEntityWorld()`).
- Non fare commit/push se non richiesto.
