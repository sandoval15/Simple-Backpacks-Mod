# Simple Backpacks

Mod de mochilas para **Minecraft 1.20.1** (Forge). Las mochilas se llevan en la ranura de espalda de
[Curios](https://www.curseforge.com/minecraft/mc-mods/curios) y se dibujan sobre el jugador con
[GeckoLib](https://www.curseforge.com/minecraft/mc-mods/geckolib).

## Contenido

| Objeto | Ranuras | Notas |
|---|---|---|
| Backpack | 27 | |
| Big Backpack | 54 | Requiere Ravager Leather |
| Armored Backpack | 39 | +6 de armadura mientras se lleva puesta |
| Ender Backpack | 27 + 27 | Incluye el cofre de Ender del jugador |
| Ravager Leather | — | La suelta el Ravager |
| Pocket Inventory | — | Encantamiento de tesoro: permite abrir la mochila desde la mano y llevarla llena en el inventario. Solo se obtiene como libro encantado en cofres de estructuras del End (2 % por cofre) |

- **B** (configurable) abre la mochila de la espalda.
- Una mochila con objetos y sin *Pocket Inventory* no se puede llevar en el inventario: se equipa sola en la
  espalda si está libre; si no, suelta su contenido.

## Desarrollo

Requisitos: JDK 17 (Gradle lo descarga automáticamente si no está instalado).

```bash
./gradlew build        # genera el .jar en build/libs/
./gradlew runClient    # abre Minecraft con el mod
```

Las versiones de Minecraft, Forge y las dependencias están en `gradle.properties`.

### Estructura

```
src/main/java/net/anzhi/simplebackpacks/
├── SimpleBackpacks.java   punto de entrada del mod
├── item/                  BackpackItem, BackpackType (datos de cada variante), inventario
├── menu/                  contenedor de la mochila
├── registry/              registros de Forge (items, menús, sonidos, ...)
├── network/               paquete para abrir la mochila con la tecla
├── enchantment/           Pocket Inventory
├── loot/                  loot modifier del Ravager
└── client/                pantalla, renderizado en la espalda y tecla
```

Para añadir una mochila nueva basta con añadir una entrada en `BackpackType`, registrarla en `ModItems`
y añadir sus recursos (modelo, texturas, receta).
