# Variantes de bloques 26.4 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Agregar puerta, trampilla, valla, portón, muro, escalera y losa a `packed_ice`, `snow_block` y `calcite_pillar` (21 bloques), todo generado por datagen, con gametest.

**Architecture:** Un record `Family` y un solo método `ModBlocks.family(...)` registra las 7 formas de un material (Ponytail: nada de una clase por bloque). Datagen (source set `client`) recorre `ModBlocks.FAMILIES` para modelos, recetas, loot, tags y traducciones. Un gametest recorre los 21 bloques.

**Tech Stack:** Minecraft 26.4 (nombres Mojang, sin remap), Fabric Loader 0.20.1, Fabric API 0.169.3+26.4, Loom 1.19-SNAPSHOT, Java 25.

**Spec:** `~\Downloads\Plan 1 variantes de los bloques nuevos de 26.4 (export).md`. Investigación: `docs/research/bloques-26.4.md`, `docs/research/apis-26.4.md`, `docs/research/vanilla-ejemplos/INDICE.md`.

## Global Constraints

- Mod id `variantes`, paquete `dev.variantes`.
- Bases elegidas por el usuario: `packed_ice`, `snow_block`, `calcite_pillar`. 26.4 no trae ninguna forma para ellas, así que no se duplica nada.
- Ids: `<prefijo>_door`, `_trapdoor`, `_fence`, `_fence_gate`, `_wall`, `_stairs`, `_slab`; los prefijos son `packed_ice`, `snow` y `calcite_pillar`.
- Texturas base para las formas: `minecraft:block/packed_ice`, `minecraft:block/snow` y `minecraft:block/calcite_pillar_side`. No uses `TextureMapping.cube(Blocks.SNOW_BLOCK)`, porque `block/snow_block` no existe.
- Ningún JSON escrito a mano duplica lo generado; todo JSON del mod sale de `runDatagen` a `src/main/generated`.
- Las texturas de puerta y trampilla van 100 % opacas (sin píxeles transparentes), así no hace falta render layer cutout.
- Sonido: `DoorBlock`, `TrapDoorBlock` y `FenceGateBlock` pisan `.sound()`, por eso el sonido del material va en su `BlockSetType`/`WoodType`.
- Traducciones en `en_us` y `es_cl`.

## Review Focus

1. Puerta: colocar solo la mitad inferior en un test la rompe; el test debe poner las dos mitades (`DoubleBlockHalf`) y esperar 1 solo ítem.
2. Losa doble: debe soltar 2 ítems (`createSlabItemTable`); el test lo comprueba con `assertItemEntityCountIs`.
3. `block.asItem()` debe devolver el ítem del mod; si no, falta `registerBlocks(Item.BY_BLOCK, item)`. El test lo afirma para los 21.
4. Valla junto a muro: en vanilla no se conectan (`FenceBlock.connectsTo` no mira `walls`). Decisión del usuario (2026-12-18): se queda como en vanilla. Las vallas se conectan entre sí y con los portones.
5. Nieve: se mina con pala (`mineable/shovel`), hielo y calcita con pico.

---

### Task 1: Gradle, entrypoints y registro de bloques (implementador)

**Files:**
- Modify: `build.gradle` (bloque `fabricApi { configureDataGeneration { client = true }; configureTests { eula = true; modId = "variantes" } }`)
- Modify: `src/main/resources/fabric.mod.json` (entrypoints `fabric-datagen`: `dev.variantes.datagen.VariantesDataGenerator`; `fabric-gametest`: `dev.variantes.test.VariantesGameTests`)
- Create: `src/main/java/dev/variantes/ModBlocks.java`
- Modify: `src/main/java/dev/variantes/Variantes.java` (llama `ModBlocks.init()`, registra la pestaña creativa)
- Create: `src/main/java/dev/variantes/test/VariantesGameTests.java`

**Interfaces:**
- Produces:
  ```java
  public record Family(String prefix, Block base, Identifier texture,
      Block door, Block trapdoor, Block fence, Block fenceGate, Block wall, Block stairs, Block slab) {
    public List<Block> all();             // las 7 en ese orden
    public BlockFamily blockFamily();      // new BlockFamily.Builder(base).door(..).trapdoor(..).fence(..).fenceGate(..).wall(..).stairs(..).slab(..).getFamily()
  }
  public final class ModBlocks {
    public static final Family PACKED_ICE, SNOW, CALCITE_PILLAR;
    public static final List<Family> FAMILIES;
    public static final ResourceKey<CreativeModeTab> TAB;   // variantes:main, título itemGroup.variantes.main
    static Family family(String prefix, Block base, Identifier texture, ResourceKey<BlockSoundSet> sound);
    public static void init();
  }
  ```
  `Family` puede ir anidado en `ModBlocks` (`ModBlocks.Family`).
- Valores: `PACKED_ICE` usa `BlockSoundSets.PACKED_ICE`, `SNOW` usa `BlockSoundSets.SNOW` y `CALCITE_PILLAR` usa `BlockSoundSets.CALCITE`. Propiedades `ofFullCopy(base)` + `setId`; puerta y trampilla con `.noOcclusion()`, y además la puerta lleva `.pushReaction(PushReaction.POPPED)`. `BlockSetType` con `canOpenByHand=true` y sonidos `IRON_DOOR_*`/`IRON_TRAPDOOR_*`; `WoodType(prefix, setType, sound, BlockSoundSets.HANGING_SIGN, SoundEvents.FENCE_GATE_CLOSE, SoundEvents.FENCE_GATE_OPEN)`. Ítem de puerta `DoubleHighBlockItem`, el resto `BlockItem`, con `useBlockDescriptionPrefix()`.

- [ ] **Step 1: Gametest que falla**: `everyBlockDropsItself`: para cada bloque de `FAMILIES` afirma `block.asItem() != Items.AIR`, lo coloca en su propia posición (puerta: mitades lower+upper), lo rompe con `helper.getLevel().destroyBlock(helper.absolutePos(pos), true)` y afirma `assertItemEntityPresent(block.asItem(), pos, 2.0)`. Caso aparte `doubleSlabDropsTwo`: losa `type=double` y `assertItemEntityCountIs(slab.asItem(), pos, 2.0, 2)`. Coloca los bloques separados para que los ítems no se mezclen (usa `structure` vacía de 8x8x8 o reparte en varios tests por familia).
- [ ] **Step 2: Implementa `ModBlocks`, la pestaña y la config de Gradle.**
- [ ] **Step 3: `./gradlew build`** compila. (El gametest pasa recién cuando existan las loot tables de la Task 2.)
- [ ] **Step 4: Commit** `feat: registrar 21 bloques de variantes y pestaña creativa`.

### Task 2: Proveedores de datagen (implementador, segundo)

**Files (todos en `src/client/java/dev/variantes/datagen/`):**
- `VariantesDataGenerator.java` (`DataGeneratorEntrypoint`, agrega todos los providers, incluidas las clases de idioma de la Task 3)
- `ModelProvider.java` (`FabricModelProvider`)
- `RecipeProvider.java` (`FabricRecipeProvider`)
- `LootProvider.java` (`FabricBlockLootSubProvider`)
- `TagProviders.java` (`BlockTagsProvider` + `ItemTagsProvider` anidados)

**Interfaces:**
- Consume: `ModBlocks.FAMILIES`, `Family.*` de la Task 1; `VariantesLang.EnUs` y `VariantesLang.EsCl` de la Task 3 (constructor `(FabricPackOutput, CompletableFuture<HolderLookup.Provider>)`).

- [ ] **Step 1: Modelos**: por familia, `generators.new BlockFamilyProvider(TextureMapping.cube(family.texture()))`; puerta con `createDoor` (texturas `variantes:block/<prefijo>_door_top`/`_bottom` e ítem `variantes:item/<prefijo>_door`), trampilla `createOrientableTrapdoor` (`variantes:block/<prefijo>_trapdoor`). La losa doble muestra la misma textura en las 6 caras (si hace falta, genera un `cube_all` propio `variantes:block/<prefijo>_slab_double`; no emitas blockstate ni modelo del bloque base vanilla).
- [ ] **Step 2: Recetas** con `unlockedBy(getHasName(base), has(base))`: `doorBuilder`, `trapdoorBuilder`, `fenceBuilder`, `fenceGateBuilder`, `wall`, `stairBuilder`, `slab`, más `stonecutterResultFromBase` para stairs, slab (2) y wall.
- [ ] **Step 3: Loot**: `createDoorTable` en puertas, `createSlabItemTable` en losas y `dropSelf` en el resto.
- [ ] **Step 4: Tags**: `BlockItemTags.DOORS/TRAPDOORS/FENCES/FENCE_GATES/WALLS/STAIRS/SLABS` (bloque + `copy` a ítem), `mineable/pickaxe` para packed_ice y calcite_pillar, `mineable/shovel` para snow.
- [ ] **Step 5: `./gradlew runDatagen`** termina sin errores y `src/main/generated` tiene 21 blockstates, 21 loot tables y recetas con advancement.
- [ ] **Step 6: Commit** `feat: datagen de modelos, recetas, loot y tags`.

### Task 3: Texturas y traducciones (datos-assets)

**Files:**
- Create: `src/main/resources/assets/variantes/textures/block/{packed_ice,snow,calcite_pillar}_door_{top,bottom}.png`, `..._trapdoor.png`
- Create: `src/main/resources/assets/variantes/textures/item/{prefijo}_door.png`
- Create: `src/client/java/dev/variantes/datagen/VariantesLang.java` (clases anidadas `EnUs` y `EsCl` que extienden `FabricLanguageProvider`, con `"es_cl"` como langCode)

- [ ] **Step 1: Texturas 16x16 opacas** a partir de las vanilla (`packed_ice.png`, `snow.png`, `calcite_pillar_side.png`) con el patrón de marco/paneles de `iron_door_*`/`iron_trapdoor` y sin transparencia. Las genera un script de Python fuera del repo.
- [ ] **Step 2: Traducciones** para los 21 bloques y `itemGroup.variantes.main` (en_us "Block Variants", es_cl "Variantes de bloques"). En es_cl: Puerta/Trampilla/Valla/Portón/Muro/Escaleras/Losa + "de hielo compacto" / "de nieve" / "de pilar de calcita".
- [ ] **Step 3: Commit** `feat: texturas de prueba y traducciones en_us/es_cl`.

### Task 4: Verificación (verificador) y revisión (revisor), en paralelo

- [ ] `./gradlew runDatagen build runGameTest`: todo verde, 0 tests fallidos. (Con Loom 1.19.7 la tarea se llama `runGameTest`, no `gameTest`.)
- [ ] `git status` limpio después de `runDatagen` (el generado está commiteado y es estable).
- [ ] Servidor dedicado: `./gradlew runServer` arranca hasta "Done" sin errores del mod (aceptar EULA en `run/eula.txt` solo para el run local).
- [ ] Revisor: requesting-code-review + ponytail-review del diff completo.

### Task 5: Cierre (orquestador)

- [ ] verification-before-completion: vuelve a correr Task 4.
- [ ] Lo que requiere manos humanas en `runClient` (abrir puertas, conexiones valla-muro, recetas en el libro) queda en una lista de chequeo manual en el README.
- [ ] finishing-a-development-branch.
