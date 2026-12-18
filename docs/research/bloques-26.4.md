# Bloques hielo/nieve/calcita en 26.4 (fuente: Blocks.java descompilado + data vanilla)

Ruta base: `mc-src/net/minecraft/world/level/block/Blocks.java` (B.java). Props de `register(id, props)` sin clase = `Block`.

## 1. Familia hielo / nieve / calcita

| id | B.java | Clase | Props | Cubo completo / base |
|---|---|---|---|---|
| snow (capa) | 1917 | SnowLayerBlock | `of().mapColor(SNOW).replaceable().forceSolidOff().randomTicks().strength(0.1F).requiresCorrectToolForDrops().sound(SNOW).isViewBlocking(NEAR_PLANE_INTERSECTS_BOUNDS).pushReaction(POPPED)` | No |
| ice | 1931 | IceBlock | `of().mapColor(ICE).friction(0.98F).randomTicks().strength(0.5F).sound(ICE).noOcclusion().isValidSpawn(polar bear).isRedstoneConductor(never)` | Cubo traslucido, derrite (no apto) |
| snow_block | 1944 | Block | `of().mapColor(SNOW).requiresCorrectToolForDrops().strength(0.2F).sound(SNOW)` | SI |
| snow_bricks | 1947 | Block | `of().mapColor(SNOW).friction(0.6F).requiresCorrectToolForDrops().strength(0.6F).sound(SNOW)` | SI (NUEVO 26.4) |
| packed_ice | 2980 | Block | `of().mapColor(ICE).instrument(CHIME).friction(0.98F).strength(0.5F).sound(PACKED_ICE)` | SI |
| packed_ice_bricks | 2984 | Block | `of().mapColor(ICE).instrument(CHIME).requiresCorrectToolForDrops().friction(0.6F).strength(0.5F).sound(PACKED_ICE)` | SI (NUEVO) |
| chiseled_packed_ice | 2997 | Block | `ofFullCopy(PACKED_ICE_BRICKS)` | SI (NUEVO) |
| frosted_ice | 3554 | FrostedIceBlock | `of().mapColor(ICE).friction(0.98F).strength(0.5F).sound(FROSTED_ICE).noOcclusion()...` | No (tecnico) |
| brittle_ice | 3566 | BrittleIceBlock (extends CrackingIceBlock) | `of().mapColor(ICE).friction(0.98F).strength(0.5F).sound(BRITTLE_ICE).noOcclusion().instrument(CHIME).isValidSpawn(polar bear).isRedstoneConductor(never).pushReaction(POPPED)` | No (se rompe, 4 texturas de grietas) (NUEVO) |
| blue_ice | 4010 | HalfTransparentBlock | `of().mapColor(ICE).strength(2.8F).friction(0.989F).sound(BLUE_ICE)` | SI |
| ice_crystal | 4685 | IceCrystalBlock (extends AbstractCrystalClusterBlock) | `of().mapColor(ICE).sound(ICE_CRYSTAL).instrument(CHIME).strength(1.5F,1.5F).lightLevel(s->4).pushReaction(POPPED).isRedstoneConductor(never).noOcclusion()` | No (cristal) (NUEVO) |
| powder_snow | 4836 | PowderSnowBlock | `of().mapColor(SNOW).strength(0.25F).sound(POWDER_SNOW).dynamicShape().noOcclusion().isRedstoneConductor(never)` | No |
| calcite | 4805 | Block | `of().mapColor(TERRACOTTA_WHITE).instrument(BASEDRUM).sound(CALCITE).requiresCorrectToolForDrops().strength(0.75F)` | SI |
| calcite_pillar | 4814 | RotatedPillarBlock | `ofFullCopy(CALCITE)` | SI (eje; NUEVO) |
| polished_calcite | 4818 | Block | `ofFullCopy(CALCITE)` | SI (NUEVO) |
| polished_calcite_bricks | 4822 | Block | `ofFullCopy(POLISHED_CALCITE)` | SI (NUEVO) |

Texturas vanilla (assets/.../textures/block): snow, snow_bricks, packed_ice, packed_ice_bricks, chiseled_packed_ice, blue_ice, ice, brittle_ice_0..3, ice_crystal(+mcmeta), calcite, calcite_pillar_side/top, polished_calcite, polished_calcite_bricks, polished_calcite_slab_side. Nota: `snow_block` usa textura `snow.png`.

## 2. Formas ya existentes en vanilla 26.4

Ninguna base tiene door, trapdoor, fence ni fence_gate vanilla (grep en Blocks.java: 0 coincidencias). Los 4 faltan en TODAS.

| Base | stairs | slab | wall | door/trapdoor/fence/fence_gate |
|---|---|---|---|---|
| ice | no | no | no | no |
| packed_ice | no | no | no | no |
| blue_ice | no | no | no | no |
| snow_block | no | no | no | no |
| chiseled_packed_ice | no | no | no | no |
| packed_ice_bricks | packed_ice_brick_stairs (2995) | packed_ice_brick_slab (2994) | packed_ice_brick_wall (2996) | no |
| snow_bricks | snow_brick_stairs (1952) | snow_brick_slab (1951) | snow_brick_wall (1953) | no |
| calcite | calcite_stairs (4816) | calcite_slab (4815) | calcite_wall (4817) | no |
| calcite_pillar | no | no | no | no |
| polished_calcite | polished_calcite_stairs (4820) | polished_calcite_slab (4819) | polished_calcite_wall (4821) | no |
| polished_calcite_bricks | polished_calcite_brick_stairs (4824) | polished_calcite_brick_slab (4823) | polished_calcite_brick_wall (4825) | no |

## 3. Recomendacion (cero duplicados)

| Material | Base | Pares a anadir (7) |
|---|---|---|
| Hielo | `packed_ice` (alt: `blue_ice`, ambos limpios; packed_ice mas barato y texturas lisas) | packed_ice_door, _trapdoor, _fence, _fence_gate, _wall, _stairs, _slab |
| Nieve | `snow_block` (textura snow.png; NO snow_bricks, ya tiene 3) | snow_block_door, _trapdoor, _fence, _fence_gate, _wall, _stairs, _slab |
| Calcita | `calcite_pillar` (unica base calcita sin variantes) | calcite_pillar_door, _trapdoor, _fence, _fence_gate, _wall, _stairs, _slab |

Total 21 = 3 x 7, sin duplicar. Advertencia calcita: calcite, polished_calcite y polished_calcite_bricks ya tienen stairs+slab+wall. Si se usa `calcite` (o polished) el numero real de bloques no duplicados es 4 (door, trapdoor, fence, fence_gate) por base. `calcite_pillar` es RotatedPillar: stairs/slab/wall/door necesitan decidir textura (usar `calcite_pillar_side` en todas las caras, o `calcite_pillar_top`) -- es decision de diseno, no limite tecnico. Alternativa conservadora de calcita: `calcite` con solo 4 formas nuevas -> total 7+7+4 = 18.

Detalle hielo: `packed_ice` NO usa requiresCorrectToolForDrops (los bricks si). Copiar props con `ofFullCopy(base)` hereda esto; para variantes decidir si exigir herramienta. Fricción 0.98 se hereda a escaleras/losas.

## 4. Como declara vanilla stairs/slab/wall (ejemplo calcita)

B.java:4815-4817 y helpers 5565-5587:
```java
public static final Block CALCITE_SLAB = registerSlab(BlockItemIds.CALCITE_SLAB, CALCITE);
public static final Block CALCITE_STAIRS = registerStair(BlockItemIds.CALCITE_STAIRS, CALCITE);
public static final Block CALCITE_WALL = registerWall(BlockItemIds.CALCITE_WALL, CALCITE);

registerStair: register(id, p -> new StairBlock(base.defaultBlockState(), p),
    BlockBehaviour.Properties.ofFullCopy(base).isViewBlocking(NEAR_PLANE_INTERSECTS_OUTLINE));
registerSlab:  register(id, SlabBlock::new,
    BlockBehaviour.Properties.ofLegacyCopy(base).isViewBlocking(NEAR_PLANE_INTERSECTS_BOUNDS));
registerWall:  register(id, WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(base).forceSolidOn());
```
BlockFamilies.java:592-598 (calcite):
```java
public static final BlockFamily CALCITE = familyBuilder(Blocks.CALCITE)
    .slab(Blocks.CALCITE_SLAB).stairs(Blocks.CALCITE_STAIRS).wall(Blocks.CALCITE_WALL)
    .pillar(Blocks.CALCITE_PILLAR).polished(Blocks.POLISHED_CALCITE)
    .generateStonecutterRecipe().getFamily();
```
Otras familias: PACKED_ICE 578 (solo `.bricks`), PACKED_ICE_BRICKS 579-585 (slab/stairs/wall/chiseled), SNOW_BLOCK 586 (`.bricks`, `dontGenerateModel`), SNOW_BRICKS 587-591, POLISHED_CALCITE 600-605, POLISHED_CALCITE_BRICKS 606-611. Nota: POLISHED_CALCITE_SLAB existe (4819) pero la familia POLISHED_CALCITE no declara `.slab` (los datagen de losa pulida salen del bloque, no de la familia).

Recetas vanilla (data/minecraft/recipe): `calcite_wall.json` = 6 muros con `###/###` de calcite (crafting_shaped), mas `*_from_*_stonecutting` para cada forma. No existen recetas para door/trapdoor/fence/fence_gate de estas bases (hay que crearlas; patrones vanilla de puertas/vallas usan palos/lingotes, definir ingrediente propio).
