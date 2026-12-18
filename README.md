# Variantes de bloques (Fabric, Minecraft 26.4)

Agrega puerta, trampilla, valla, portón, muro, escaleras y losa de **hielo compacto**, **nieve** y **pilar de calcita** (21 bloques). Vanilla 26.4 no trae ninguna de estas formas para estos tres bloques.

Descarga: [Modrinth](https://modrinth.com/mod/variantes-de-bloques) · [GitHub Releases](https://github.com/josemunozdiaz/Variantes-de-bloques/releases)

## Comandos

```
./gradlew runDatagen     # regenera src/main/generated (no editar a mano)
./gradlew build          # jar en build/libs
./gradlew runGameTest    # coloca y rompe los 21 bloques y comprueba que cada uno suelte su ítem
./gradlew runClient
./gradlew runServer
```

## Recetas

- Puerta (6 → 3), trampilla (6 → 2), valla y portón (con palos), escaleras (6 → 4) y losa (3 → 6) se hacen en la mesa de trabajo.
- Muros: solo en el cortapiedras, porque en la mesa su patrón choca con el de la trampilla.
- Losa de nieve: solo en el cortapiedras, porque en la mesa choca con las capas de nieve vanilla.
- Escaleras, losas y muros también salen del cortapiedras.

## Chequeo manual en `runClient`

- [ ] Las puertas y trampillas se abren con clic derecho.
- [ ] Las vallas se conectan entre sí y con los portones.
- [ ] Al poner dos losas juntas se forma la losa doble.
- [ ] Las 26 recetas aparecen en el libro de recetas al tener el bloque base.
- [ ] La pestaña creativa "Variantes de bloques" muestra los 21 ítems.
- [ ] Las texturas de puerta y trampilla se ven bien. Son de prueba: la base vanilla con el patrón de la puerta de hierro.
