# APIs 26.4 (Mojang names) - referencia para "Variantes de bloques"

Fuentes: MC = `...scratchpad/mc-src/net/minecraft` (decompilado, abreviado `MC/`); jars Fabric API 0.169.3+26.4 (sin -sources; firmas con `javap`):
datagen 28.0.14+a287670172, creative-tab 5.0.32+766e951b72, gametest 4.0.53+24b2efa972. Loom resuelto: fabric-loom 1.19.7.
(En la cache tambien hay Fabric API 0.161.0+26.3 : ignorar.)

## 1. BlockSetType / WoodType
`MC/world/level/block/state/properties/BlockSetType.java:11-25` - record, NO tiene nombre, NO se registra (sin `register()`, sin mapa):
```java
public record BlockSetType(boolean canOpenByHand, boolean canOpenByWindCharge, boolean canButtonBeActivatedByArrows,
  BlockSetType.PressurePlateSensitivity pressurePlateSensitivity, ResourceKey<BlockSoundSet> blockSoundSet,
  SoundEvent doorClose, SoundEvent doorOpen, SoundEvent trapdoorClose, SoundEvent trapdoorOpen,
  SoundEvent pressurePlateClickOff, SoundEvent pressurePlateClickOn, SoundEvent buttonClickOff, SoundEvent buttonClickOn)
```
Vanilla (l.27-100): `IRON` = `new BlockSetType(false,false,false,EVERYTHING,BlockSoundSets.IRON,SoundEvents.IRON_DOOR_CLOSE,...)`; `COPPER` (l.~55) con `BlockSoundSets.COPPER`, canOpenByHand=true. `STONE` = (true,true,false,MOBS,BlockSoundSets.STONE, IRON_DOOR_*/IRON_TRAPDOOR_* ...).
Si: el set referencia un `ResourceKey<BlockSoundSet>` (campo `blockSoundSet`).
Crear uno propio: simplemente `new BlockSetType(...)` en un `static final` del mod. Sin registro.
GOTCHA: `DoorBlock(type,props)` (DoorBlock.java:56) y `TrapDoorBlock` (TrapDoorBlock.java:54) hacen `super(properties.sound(type.blockSoundSet()))` -> el `.sound(...)` de tus Properties se SOBREESCRIBE por el del BlockSetType. Pon el sonido hielo/nieve/calcita en el BlockSetType.
Ejemplo ice-door: `new BlockSetType(true,true,false,BlockSetType.PressurePlateSensitivity.EVERYTHING, BlockSoundSets.ICE, SoundEvents.IRON_DOOR_CLOSE, SoundEvents.IRON_DOOR_OPEN, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundEvents.IRON_TRAPDOOR_OPEN, SoundEvents.STONE_PRESSURE_PLATE_CLICK_OFF, SoundEvents.STONE_PRESSURE_PLATE_CLICK_ON, SoundEvents.STONE_BUTTON_CLICK_OFF, SoundEvents.STONE_BUTTON_CLICK_ON)`.
(Los SoundEvents de puerta/trampilla: `SoundEvents.IRON_DOOR_*`, `WOODEN_DOOR_*`, `COPPER_DOOR_*`, etc.)

WoodType (`.../properties/WoodType.java:9-17`): `record WoodType(String name, BlockSetType setType, ResourceKey<BlockSoundSet> blockSoundSet, ResourceKey<BlockSoundSet> hangingSignSoundSet, SoundEvent fenceGateClose, SoundEvent fenceGateOpen)`; ctor corto l.~66: `WoodType(String name, BlockSetType setType)` (usa WOOD/HANGING_SIGN/FENCE_GATE_*). Tampoco se registra.
`FenceGateBlock(WoodType type, Properties)` (FenceGateBlock.java:~58) tambien hace `properties.sound(type.blockSoundSet())` y usa `type.fenceGateOpen/Close`.
=> para fence gate de hielo: `new WoodType("ice", iceSetType, BlockSoundSets.ICE, BlockSoundSets.HANGING_SIGN, SoundEvents.FENCE_GATE_CLOSE, SoundEvents.FENCE_GATE_OPEN)`.

## 2. block_sound_set (sustituye a SoundType)
- Registro dinamico (datapack): `Registries.BLOCK_SOUND_SET` = `createRegistryKey("block_sound_set")` (`MC/core/registries/Registries.java:271`); cargado en `RegistryDataLoader.java:155,204`; vanilla se genera en `BlockSoundSets.bootstrap` (`MC/world/level/block/sounds/BlockSoundSets.java:~152+`; l.158 `context.register(GLASS,new BlockSoundSet(SoundEvents.GLASS))`).
- Claves vanilla: `BlockSoundSets.ICE`(142) `BLUE_ICE` `BRITTLE_ICE` `FROSTED_ICE` `PACKED_ICE` `ICE_CRYSTAL`(147), `SNOW`(22), `POWDER_SNOW`, `CALCITE`(69), `GLASS`(18), `STONE`, `WOOD`, `IRON`, `COPPER`... Son `ResourceKey<BlockSoundSet>` (namespace minecraft).
- Properties: `BlockBehaviour.Properties.sound(ResourceKey<BlockSoundSet>)` (BlockBehaviour.java:1153), `noSound()` (1158); campo por defecto `Optional.of(BlockSoundSets.STONE)` (1014). Ya no existe `SoundType`. Uso: `.sound(BlockSoundSets.PACKED_ICE)`.
- `ofFullCopy(base)` / `ofLegacyCopy(base)` copian el blockSoundSet del base (l.1085) -> las variantes heredan el sonido solas (salvo puerta/trampilla/gate, ver arriba).
- Formato JSON (`data/minecraft/block_sound_set/ice.json`):
```json
{ "break_sound":"minecraft:block.ice.break","fall_sound":"minecraft:block.ice.fall","hit_sound":"minecraft:block.ice.hit",
  "place_sound":"minecraft:block.ice.place","step_sound":"minecraft:block.ice.step" }
```
  Codec (BlockSoundSet.java:20-30): opcionales `volume`(def 1.0, 1e-5..10), `pitch`(def 1.0, 1e-5..2), `break_sound`,`step_sound`,`place_sound`,`hit_sound`,`fall_sound` (SoundEvent.CODEC). calcite/snow/glass: mismo formato con `block.calcite.*`, `block.snow.*`, `block.glass.*`.
- Para un set propio de mod: JSON en `data/variantes/block_sound_set/x.json` + `ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath("variantes","x"))`; o datagen con `FabricDynamicRegistryProvider` + `DataGeneratorEntrypoint.buildRegistry(RegistrySetBuilder)`. NO necesario: reusa las claves vanilla.
- Identifier: `net.minecraft.resources.Identifier` (ya no ResourceLocation): `Identifier.fromNamespaceAndPath(ns,path)`, `Identifier.withDefaultNamespace(path)`, `Identifier.parse(s)`.

## 3. Constructores y registro
Constructores (MC/world/level/block/):
- `DoorBlock(BlockSetType type, BlockBehaviour.Properties)` DoorBlock.java:56
- `TrapDoorBlock(BlockSetType type, Properties)` TrapDoorBlock.java:54
- `FenceBlock(Properties)` FenceBlock.java:29
- `FenceGateBlock(WoodType type, Properties)` FenceGateBlock.java:~58
- `WallBlock(Properties)` WallBlock.java:45
- `StairBlock(BlockState baseState, Properties)` StairBlock.java:50
- `SlabBlock(Properties)` SlabBlock.java:35
Helpers vanilla (Blocks.java:5559-5588, privados): `registerStair`: `register(id, p -> new StairBlock(base.defaultBlockState(), p), Properties.ofFullCopy(base).isViewBlocking(NEAR_PLANE_INTERSECTS_OUTLINE))`; slab: `Properties.ofLegacyCopy(base).isViewBlocking(NEAR_PLANE_INTERSECTS_BOUNDS)` (ofLegacyCopy es @Deprecated, ofFullCopy no); wall: `ofLegacyCopy(base).forceSolidOn()`. Puerta vanilla (Blocks.java:1757): `Properties.of().mapColor(..).strength(5.0F).noOcclusion().pushReaction(PushReaction.POPPED)`.

Registro de bloque: `Blocks.register(ResourceKey<Block>, Function<Properties,Block>, Properties)` es PUBLIC (access widener de fabric-transitive-access-wideners-v1; Blocks.java:5605):
```java
Block block = factory.apply(properties.setId(id)); return Registry.register(BuiltInRegistries.BLOCK, id, block);
```
`Properties.setId(ResourceKey<Block>)` (BlockBehaviour.java:1325) es OBLIGATORIO: `effectiveDescriptionId()` hace `Objects.requireNonNull(id,"Block id not set")` y el loot table por defecto tambien depende del id. Si registras con `Registry.register` a mano, llama `setId` antes de construir el Block.
Item: `Items.registerBlock/registerItem` son PRIVADOS (Items.java:2946-3019). Receta mod:
```java
Item item = new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());   // Item.Properties.setId l.671, useBlockDescriptionPrefix l.681
// puertas: new DoubleHighBlockItem(block, props)  (MC/world/item/DoubleHighBlockItem.java:11)
Registry.register(BuiltInRegistries.ITEM, itemKey, item);
```
Vanilla ademas hace `blockItem.registerBlocks(Item.BY_BLOCK, item)` (Items.java:3014) -> necesario para `Block.asItem()`; `Item.BY_BLOCK`: BlockItem lo rellena en su ctor? NO: lo hace `registerBlocks`. Verifica en gametest que `block.asItem()==item` (si no, llama `blockItem.registerBlocks(Item.BY_BLOCK, item)`; es public?  comprobar al compilar). `.requiredFeatures(block.requiredFeatures())` opcional.
`BlockItemId` (MC/references/BlockItemId.java): `record BlockItemId(ResourceKey<Block> block, ResourceKey<Item> item)`, `create(Identifier,Identifier)`, `create(String,String)`, `create(String)` (solo namespace minecraft; para mod usa `create(Identifier,Identifier)`).
Codigo minimo (id `variantes:foo`):
```java
static final Identifier ID = Identifier.fromNamespaceAndPath("variantes","foo");
ResourceKey<Block> bk = ResourceKey.create(Registries.BLOCK, ID);
ResourceKey<Item>  ik = ResourceKey.create(Registries.ITEM,  ID);
Block foo = Registry.register(BuiltInRegistries.BLOCK, bk,
    new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.PACKED_ICE).setId(bk)));
Registry.register(BuiltInRegistries.ITEM, ik,
    new BlockItem(foo, new Item.Properties().setId(ik).useBlockDescriptionPrefix()));
```
(equivalente: `Blocks.register(bk, SlabBlock::new, props)`.) Propiedades sin id -> NPE "Block id not set".
GOTCHA: `ofFullCopy` copia `drops` y `descriptionId` como DependantName (se recalculan con el nuevo id, ok); copia `requiresCorrectToolForDrops`. Para muros vanilla usan `wallVariant` con `overrideLootTable/overrideDescription` solo si comparten loot.

## 4. Creative tab (fabric-creative-tab-api-v1 5.0.32; paquete `net.fabricmc.fabric.api.creativetab.v1`)
- `FabricCreativeModeTab.builder()` -> `CreativeModeTab.Builder` (sin args; vanilla pide `builder(Row,int)`).
- `CreativeModeTab.Builder`: `title(Component)`, `icon(Supplier<ItemStack>)`, `displayItems(CreativeModeTab.DisplayItemsGenerator)` (`(ItemDisplayParameters params, CreativeModeTab.Output out)`), `alignedRight()`, `hideTitle()`, `noScrollBar()`, `backgroundTexture(Identifier)`, `build()`.
- `CreativeModeTab.Output`: `accept(ItemLike)`, `accept(ItemStack)`, `accept(ItemLike,TabVisibility)`, `acceptAll(Collection<ItemStack>)`.
- Registrar: `Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ResourceKey<CreativeModeTab>/Identifier, tab)`. Ejemplo:
```java
ResourceKey<CreativeModeTab> TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("variantes","main"));
Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, TAB, FabricCreativeModeTab.builder()
    .title(Component.translatable("itemGroup.variantes.main"))
    .icon(() -> new ItemStack(ICE_DOOR))
    .displayItems((p, out) -> { out.accept(ICE_DOOR); /* ... */ }).build());
```
- Anadir a pestanas vanilla: `CreativeModeTabEvents.modifyOutputEvent(ResourceKey<CreativeModeTab>)` -> `Event<ModifyOutput>`; `ModifyOutput.modifyOutput(FabricCreativeModeTabOutput)`; `CreativeModeTabEvents.MODIFY_OUTPUT_ALL` (`(CreativeModeTab, FabricCreativeModeTabOutput)`). `FabricCreativeModeTabOutput`: `insertAfter(ItemLike, ItemLike...)`, `insertBefore(...)`, `prepend(...)`. Claves vanilla: `CreativeModeTabs.BUILDING_BLOCKS` (CreativeModeTabs.java:54). (Antes: ItemGroupEvents/FabricItemGroup; ya no.)
- Lang key titulo: `TranslationBuilder.add(ResourceKey<CreativeModeTab>, String)` / `addCreativeModeTab(...)` usa la key del Component? Mas seguro: `add("itemGroup.variantes.main","...")`.

## 5. Datagen (fabric-data-generation-api-v1 28.0.14)
CAMBIOS grandes: `FabricDataOutput` -> **`FabricPackOutput`** (`net.fabricmc.fabric.api.datagen.v1.FabricPackOutput`); `FabricBlockLootTableProvider` -> **`FabricBlockLootSubProvider`**; `FabricTagProvider.BlockTagProvider` -> **`FabricTagsProvider.BlockTagsProvider`**; `FabricModelProvider` esta en paquete CLIENT.
Entrypoint (`net.fabricmc.fabric.api.datagen.v1`):
```java
public interface DataGeneratorEntrypoint {
  void onInitializeDataGenerator(FabricDataGenerator g);
  default String getEffectiveModId(); default void buildRegistry(RegistrySetBuilder); default void buildReloadableRegistry(RegistrySetBuilder);
  default void addJsonKeySortOrders(JsonKeySortOrderCallback); }
// FabricDataGenerator: Pack createPack(); Pack.addProvider(Pack.Factory<T>)  [T create(FabricPackOutput)]
//                      Pack.addProvider(Pack.RegistryDependentFactory<T>)  [T create(FabricPackOutput, CompletableFuture<HolderLookup.Provider>)]
```
Uso: `FabricDataGenerator.Pack pack = g.createPack(); pack.addProvider(MyModels::new); pack.addProvider(MyRecipes::new);`
Providers (todos ctor `(FabricPackOutput, CompletableFuture<HolderLookup.Provider>)` salvo modelos):
- **Modelos** `net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider(FabricPackOutput)`: `abstract void generateBlockStateModels(net.minecraft.client.data.models.BlockModelGenerators)`, `abstract void generateItemModels(ItemModelGenerators)`.
  `BlockModelGenerators` (MC/client/data/models/BlockModelGenerators.java): `final BlockFamilyProvider family(Block base)` (l.1103; genera el modelo del bloque base con `TEXTURED_MODELS.getOrDefault(block, CUBE.get(block))` => textura `block/<base>`; AW public); `BlockFamilyProvider.generateFor(BlockFamily)` (l.4809) recorre `family.getVariants()` y llama SHAPE_CONSUMERS (l.261-283: DOOR, TRAPDOOR, FENCE, FENCE_GATE, WALL, SLAB, STAIRS, ...). Tambien individuales en el provider: `.slab(Block)`, `.stairs(Block)`, `.wall(Block)`, `.fence(Block)`, `.fenceGate(Block)`; y en generators `createDoor(Block)` (l.1111; textura `block/<puerta>_top` y `_bottom` via `TextureMapping.door`), `createTrapdoor(Block)` (l.1162, textura `block/<trampilla>`) / `createOrientableTrapdoor(Block)` (l.1152; el modo de `generateFor` para bloques NO vanilla). Tras `family()` hay que declarar un `BlockFamily` propio: `new BlockFamily.Builder(base).slab(s).stairs(st).wall(w).fence(f).fenceGate(g).door(d).trapdoor(t).getFamily()` (BlockFamily.java; opciones `dontGenerateModel()`, `generateStonecutterRecipe()`, `recipeGroupPrefix(String)`, `recipeUnlockedBy(String)`).
  GOTCHA: `family(base)` TAMBIEN emite blockstate/modelo del base: si el base es vanilla (p.ej. `Blocks.PACKED_ICE`) pisaria/duplicaria el vanilla -> usa `generators.new BlockFamilyProvider(TextureMapping.cube(Blocks.X))` (ctor public, clase interna no estatica) o llama los metodos sueltos. `slab()` exige `fullBlock != null` ("Full block not generated yet") -> con ctor directo llama antes `.fullBlock(block, ModelTemplates.CUBE_ALL)` o genera slab con otra via. Los modelos de cada variante salen con el id de ESA variante (`variantes:block/foo_slab`), la textura sale del mapping del base.
  Items de bloque: `registerSimpleItemModel` ya los hace cada metodo; la puerta usa item flat (`registerSimpleFlatItemModel`, textura `item/<puerta>`).
- **Recetas** `FabricRecipeProvider(FabricPackOutput, CompletableFuture<HolderLookup.Provider>)`:
```java
protected abstract RecipeProvider createRecipeProvider(HolderLookup.Provider, BootstrapContext<Recipe<?>>, BootstrapContext<Advancement>);
public String getName();   // abstract-ish: sobreescribir
```
  Implementacion: `return new RecipeProvider(recipes, advancements){ @Override public void buildRecipes(){ ... } };` (ctor protected (BootstrapContext<Recipe<?>>, BootstrapContext<Advancement>), `public abstract void buildRecipes()` RecipeProvider.java:98,136). Ahora los helpers son de INSTANCIA (`this.`), con AW public:
  `RecipeBuilder doorBuilder(ItemLike result, Ingredient base)` (l.327; 3 puertas, "##"x3, categoria REDSTONE), `RecipeBuilder fenceBuilder(ItemLike, Ingredient)` (l.334; usa STICK, 3 vallas "W#W"), `fenceGateBuilder(ItemLike, Ingredient)` (l.343, STICK), `trapdoorBuilder(ItemLike, Ingredient)` (l.399; 2), `stairBuilder(ItemLike, Ingredient)` (l.392; 4), `slabBuilder(RecipeCategory, ItemLike, Ingredient)` (l.385; 6) y `void slab(RecipeCategory, ItemLike result, ItemLike base)` (l.364), `wallBuilder(RecipeCategory, ItemLike, Ingredient)` (l.627; 6) y `void wall(RecipeCategory,result,base)` (l.620), `void stonecutterResultFromBase(RecipeCategory, ItemLike result, ItemLike base[, int count])` (l.711/718; guarda con sufijo "_stonecutting"), `void generateRecipes(BlockFamily, FeatureFlagSet)` (l.997), `shaped(RecipeCategory, ItemLike[,int])`, `shapeless(...)`.
  Desbloqueo (recipe book): `builder.unlockedBy(String name, Criterion)` con `this.has(ItemLike)` (l.1114), `has(TagKey<Item>)` (l.1128), estatico `getHasName(ItemLike)`; luego `.save(this.output)` (campo protected `output`). Ej: `stairBuilder(stairs, Ingredient.of(base)).unlockedBy(getHasName(base), has(base)).save(output);` Los builders de puerta/valla usan items vanilla STICK. El `save(RecipeOutput)` deriva el id de la clave del item de resultado (namespace del mod).
  GOTCHA: `RecipeBuilder` devuelto es la interfaz: `.unlockedBy(...)` y `.group(...)` estan en ella. `fenceBuilder` hardcodea STICK (valla nether -> NETHER_BRICK especial).
- **Loot** `net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider(FabricPackOutput, CompletableFuture<HolderLookup.Provider>)` (protected ctor): `public abstract void generate()`; ya ES un DataProvider -> `pack.addProvider(MyLoot::new)`. Hereda `BlockLootSubProvider`: `protected void dropSelf(Block)`, `dropOther(Block, ItemLike)`, `dropWhenSilkTouch(Block)`, `add(Block, LootTable.Builder)`, `add(Block, Function<Block,LootTable.Builder>)`, `public LootTable.Builder createSlabItemTable(Block)` (l.233; cuenta 2 si DOUBLE), `public LootTable.Builder createDoorTable(Block)` (l.836; solo mitad LOWER), `createSingleItemTable(ItemLike)`, `createSilkTouchDispatchTable(Block, entry)`, `createSingleItemTableWithSilkTouch(Block, ItemLike)`, `excludeFromStrictValidation(Block)`. Uso: `dropSelf(wall); add(slab, createSlabItemTable(slab)); add(door, createDoorTable(door));`. Hielo/nieve: patron "solo con seda" = `createSilkTouchOnlyTable`/`dropWhenSilkTouch(block)` (sin seda no suelta).
  `BlockLootSubProvider.run()` (l.791) falla "Missing loottable" para TODO bloque del registro con loot; la version Fabric filtra por modid. Todo bloque del mod necesita entrada (o `noLootTable()` en Properties).
- **Tags** `FabricTagsProvider<T>(FabricPackOutput, ResourceKey<? extends Registry<T>>, CompletableFuture<HolderLookup.Provider>)`, `protected abstract void addTags(HolderLookup.Provider)`; `FabricTagsProvider.BlockTagsProvider(FabricPackOutput, CompletableFuture<HolderLookup.Provider>)` con `protected BlockItemTagAppender<Block> builder(TagKey<Block>)` y `builder(BlockItemTagId)`; `FabricTagsProvider.ItemTagsProvider(FabricPackOutput, CompletableFuture<HolderLookup.Provider>[, BlockTagsProvider])` con `copy(TagKey<Block>, TagKey<Item>)`, `copy(BlockItemTagId)`, `builder(TagKey<Item>)`. `TagAppender<T>` (MC/data/tags): `add(ResourceKey<T>)`, `add(ResourceKey<T>...)`, `addTag(TagKey)`, `addOptional...`; `BlockItemTagAppender`: `add(BlockItemId...)`, `addAll(...)`. NO hay `.add(Block)`: usa `block.builtInRegistryHolder().key()` (Block.java:600; devuelve `ResourceKey<Block>`) o `BuiltInRegistries.BLOCK.getResourceKey(b).orElseThrow()`. Fabric ademas: `FabricTagAppender` (remove/setReplace/forceAddTag).
  Tags (MC/tags): bloque+item unificados en `BlockItemTags` (`BlockItemTagId(TagKey<Block> block, TagKey<Item> item)`): `BlockItemTags.DOORS`(l.17) `TRAPDOORS`(44) `FENCES`(48) `FENCE_GATES`(15) `WALLS`(38) `STAIRS`(39) `SLABS`(37) (+ `WOODEN_*`). `BlockTags.WALLS/DOORS/...` = `BlockItemTags.X.block()`; `ItemTags` solo tiene algunas (p.ej. `ItemTags.WALLS`; para el resto usa `BlockItemTags.X.item()`). `BlockTags.MINEABLE_WITH_PICKAXE` (BlockTags.java:165), `MINEABLE_WITH_SHOVEL` (166). Nieve -> pala; hielo/calcita -> pico. Puertas/trampillas de madera usan `WOODEN_DOORS`: las tuyas NO deben ir ahi (hielo). Flujo: en BlockTagsProvider `builder(BlockTags.MINEABLE_WITH_PICKAXE).add(key1,key2..)`; en ItemTagsProvider `copy(BlockItemTags.SLABS)` (copia el tag de bloque al de item, requiere pasarle el BlockTagsProvider en el ctor).
  Tambien existe tag `BlockSoundSetTags` (data/tags/BlockSoundSetTagsProvider) - irrelevante.
- **Lang** `FabricLanguageProvider(FabricPackOutput, CompletableFuture<HolderLookup.Provider>)` o `(FabricPackOutput, String langCode, CompletableFuture<...>)` (protected): `abstract void generateTranslations(HolderLookup.Provider, TranslationBuilder)`; `TranslationBuilder.add(Block,String)`, `add(Item,String)`, `add(String key,String)`, `add(ResourceKey<CreativeModeTab>,String)`, `addCreativeModeTab(...)`, `add(Path)` (mezclar archivo existente). Idioma por defecto "en_us".

## 6. Gradle / Loom (fabric-loom 1.19.7, plugin `net.fabricmc.fabric-loom`, sin remap)
DSL (clase `net.fabricmc.loom.api.fabricapi.FabricApiExtension`): `fabricApi { configureDataGeneration{...}; configureTests{...}; module(..); moduleVersion(..) }`.
```groovy
fabricApi {
	configureDataGeneration {           // DataGenerationSettings
		client = true                    // DEFAULT false (run config 'server'); FabricModelProvider es de paquete client -> necesita client=true (run 'client')
		// modId = "variantes" (default = mod del proyecto), strictValidation = true (def false), outputDirectory = file(...)
		// createRunConfiguration (def true), createSourceSet (def false), addToResources (def true)
	}
	configureTests {                     // GameTestSettings
		createSourceSet = false          // def false -> tests en src/main (si true: source set 'gametest')
		modId = "variantes"
		enableGameTests = true           // def true
		enableClientGameTests = true     // def true (solo si usas fabric-client-gametest)
		eula = true                      // def false: PON true para aceptar el EULA (crea acceptGameTestEula)
		clearRunDirectory = true         // def true
		username = "Player0"
	}
}
```
Cableado (cadenas en bytecode de Loom): salida datagen `src/main/generated` (default, anadida a resources: `addToResources=true`), propiedades JVM `fabric-api.datagen`, `fabric-api.datagen.output-dir`, `fabric-api.datagen.modid`, `fabric-api.datagen.strict-validation`, run dir `run/datagen`. Tarea Gradle: **`runDatagen`** (tambien run config "Data Generation"). Gametest: tareas **`gameTest`** (run dir `build/run/gameTest`; propiedad `fabric-api.gametest`; la anade a `check`), `clientGameTest` (`build/run/clientGameTest`, `fabric.client.gametest`), `deleteGameTestRunDir`, `acceptGameTestEula`. Alternativa manual (sin DSL): `loom { runs { datagen { inherit server; vmArg "-Dfabric-api.datagen"; vmArg "-Dfabric-api.datagen.output-dir=..."; vmArg "-Dfabric-api.datagen.modid=variantes"; runDir "build/datagen" } } }` + `sourceSets.main.resources.srcDir 'src/main/generated'`.
fabric.mod.json: `"entrypoints": { "main":[...], "fabric-datagen":["dev.variantes.datagen.VariantesDataGenerator"], "fabric-gametest":["dev.variantes.test.VariantesGameTests"], "client":[..] }`. (`fabric-gametest` confirmado: `TestAnnotationLocator.ENTRYPOINT_KEY="fabric-gametest"`; datagen: clave estandar `fabric-datagen`, la lee el modulo.) Con splitEnvironmentSourceSets (build.gradle actual) las clases datagen/modelos (usan `net.minecraft.client.*`) deben ir en el source set `client` (src/client/java) o fallara la compilacion en `main`; el entrypoint `fabric-datagen` puede declararse en el json igual. Alternativa: quitar `splitEnvironmentSourceSets()`.
Propiedad util: `-Dfabric-api.datagen.strict-validation` fuerza que todo bloque/tag tenga datos.

## 7. Gametest (fabric-gametest-api-v1 4.0.53)
- Anotacion `net.fabricmc.fabric.api.gametest.v1.GameTest` (atributos con default): `String environment()="minecraft:default"`, `String dimension()="minecraft:overworld"`, `String structure()="fabric-gametest-api-v1:empty"` (estructura vacia incluida: `data/fabric-gametest-api-v1/gametest/structure/empty.snbt`, size [8,8,8], todo aire), `int maxTicks()=20`, `int setupTicks()=0`, `boolean required()=true`, `Rotation rotation()=NONE`, `boolean manualOnly()`, `int maxAttempts()`, `int requiredSuccesses()`, `boolean skyAccess()`, `int padding()`.
- Metodo: `public`, NO static, `void`, un unico parametro `net.minecraft.gametest.framework.GameTestHelper` (errores en TestAnnotationLocator: "must be public/not static/return void/single parameter"). La clase se registra en `fabric-gametest` del fabric.mod.json (la clase puede ser cualquiera; opcional `CustomTestMethodInvoker.invokeTestMethod(GameTestHelper, Method)`). Los ids de test: `<modid>:<clase>/<metodo>` en minusculas.
- GameTestHelper (MC/gametest/framework/GameTestHelper.java; coordenadas RELATIVAS a la estructura): `setBlock(BlockPos, Block)` l.470 / `(BlockPos, BlockState)` l.478 / `(int,int,int,Block)`; `getBlockState(BlockPos)` l.111; `assertBlockPresent(Block, BlockPos)` l.514; `assertBlockNotPresent(Block,BlockPos)` l.545; `assertBlockProperty(BlockPos, Property<T>, T)` l.569; `assertBlockState(BlockPos, BlockState)` l.590 / `(BlockPos,Predicate<BlockState>,Function<BlockState,Component>)`; `assertBlockTag(TagKey<Block>, BlockPos)` l.549; `assertItemEntityPresent(Item, BlockPos, double distance)` l.720 (+`(Item)` l.736), `assertItemEntityCountIs(Item,BlockPos,double,int)` l.703; `spawnItem(Item,BlockPos)`; `makeMockPlayer(GameType)` l.364 / `makeMockServerPlayerInLevel()` l.408; `useBlock(BlockPos[,Player[,BlockHitResult]])` l.330; `absolutePos(BlockPos)` l.1062; `getLevel()` -> ServerLevel l.107; `succeed()` l.953; `fail(String)` l.1046; `assertTrue(boolean,String)` l.1115; `runAfterDelay(long,Runnable)` l.988; `succeedWhen(Runnable)`; `startSequence()`.
- GOTCHA CRITICO: `helper.destroyBlock(pos)` (l.458) hace `getLevel().destroyBlock(abs, false, null)` -> NO suelta items. Para probar drops: `helper.getLevel().destroyBlock(helper.absolutePos(pos), true)` (`LevelWriter.destroyBlock(BlockPos, boolean)` l.22). Esto ejecuta la loot table sin herramienta (los `requiresCorrectToolForDrops` no filtran aqui; para probar seda/herramienta usa un jugador mock + `ServerPlayerGameMode.destroyBlock`). El `succeed()` debe llamarse explicitamente (si no, falla por timeout maxTicks=20).
- Ejemplo minimo:
```java
package dev.variantes.test;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import dev.variantes.ModBlocks;   // tu clase

public class VariantesGameTests {
	@GameTest   // estructura vacia por defecto
	public void slabDropsItself(GameTestHelper helper) {
		BlockPos pos = new BlockPos(1, 1, 1);
		helper.setBlock(pos, ModBlocks.PACKED_ICE_SLAB);
		helper.assertBlockPresent(ModBlocks.PACKED_ICE_SLAB, pos);
		helper.getLevel().destroyBlock(helper.absolutePos(pos), true);   // dropResources=true
		helper.assertBlockNotPresent(ModBlocks.PACKED_ICE_SLAB, pos);
		helper.assertItemEntityPresent(ModBlocks.PACKED_ICE_SLAB.asItem(), pos, 2.0);
		helper.succeed();
	}
}
```
Ejecutar: `./gradlew gameTest` (o `check`); resultado en `build/run/gameTest` (+ reporte XML via SavingXmlTestReporter).

## Gotchas resumen
1. Door/Trapdoor/FenceGate pisan `.sound()` con el del BlockSetType/WoodType.
2. Todo bloque/item necesita `setId(ResourceKey)` ANTES de construirse; `Items.registerBlock` privado -> construir `BlockItem` a mano (`useBlockDescriptionPrefix()`; puertas `DoubleHighBlockItem`).
3. No hay registro de BlockSetType/WoodType ni SoundType; sonidos = `ResourceKey<BlockSoundSet>` (`BlockSoundSets.ICE/PACKED_ICE/SNOW/CALCITE`).
4. Datagen renombrado: FabricPackOutput, FabricBlockLootSubProvider, FabricTagsProvider.*; modelos en `...api.client.datagen.v1` (necesita `client = true` en `configureDataGeneration` y codigo en source set client).
5. `family(base)` regenera el base; `generateFor` trapdoor de mod = orientable.
6. RecipeProvider ahora instancia; `createRecipeProvider(...)` devuelve `new RecipeProvider(ctx1,ctx2){ buildRecipes() }`.
7. Todo bloque del mod necesita loot table (o noLootTable) o datagen/run falla.
8. `helper.destroyBlock` no dropea; usar `level.destroyBlock(abs,true)`.
9. `eula = true` en configureTests o `gameTest` no arranca.
10. Dos versiones de Fabric API en cache (26.3 y 26.4): mirar siempre 0.169.3.
