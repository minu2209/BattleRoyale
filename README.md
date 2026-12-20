# BattleRoyale

Proyecto final de POO: simulación de Battle Royale en Java con personajes, herramientas (armas), turnos y registro de la partida. Trabajo en grupo de Diego y Miguel.

## Modos de juego

Un único programa (`app.Main`) con un menú:

1. **Match** (partida por consola): jugadores y bots se pelean por turnos hasta que queda uno. Se elige el número de jugadores y de bots, la dificultad, el nombre y la clase de cada jugador. Cada tres turnos las armas de los supervivientes mejoran, y al final se puede guardar el historial de la partida en un fichero.
2. **Dungeon** (mazmorra): un mapa generado al azar (salas, pasillos y puertas) que se recorre con el teclado. Cuando el grupo pisa la zona que vigila un grupo de enemigos empieza un combate por turnos con menús.

Se puede saltar el menú con un argumento: `match` o `dungeon`. Además, el argumento `plain` desactiva los colores y los códigos ANSI.

## Requisitos

- **JDK 21 o superior** (se usa `Math.clamp`, que apareció en Java 21). Se descarga de <https://adoptium.net/> (Temurin). Para comprobarlo: `java -version` y `javac -version`.
- **Un terminal moderno** que entienda secuencias de escape ANSI, idealmente con color de 24 bits: Windows Terminal en Windows, o un terminal actual en Linux. No hay que instalar nada más: JNA ya viene en `lib/`.
- **Fuente**: el juego no incluye ninguna fuente ni puede cambiar la del terminal (eso lo decide el propio terminal). No hace falta una especial: el mapa se dibuja solo con caracteres ASCII (`# + ' @ E` y espacios) y cualquier fuente monoespaciada los muestra. La única excepción es el símbolo de espadas de la cabecera del modo Match, que necesita un terminal en UTF-8; si la fuente no lo tiene se verá un cuadrado, pero el juego funciona igual.
- La consola de Eclipse **no es un terminal**: allí el modo Dungeon se dibuja en texto plano (sin colores) y cada tecla hay que confirmarla con Enter. El modo Match funciona igual que en un terminal.

## Cómo ejecutar

Desde la carpeta raíz del proyecto.

### Linux / macOS

```
./run.sh
```

(Si no tiene permiso de ejecución: `chmod +x run.sh`.)

### Windows

Los scripts de shell (`.sh`) no funcionan en Windows, así que hay un equivalente. En **Windows Terminal, cmd o PowerShell**:

```
run.bat
```

(En PowerShell: `.\run.bat`.)

### Sin scripts

```
mkdir out
javac -sourcepath src -cp lib/jna-5.19.1.jar -d out src/app/Main.java
java -cp out:lib/jna-5.19.1.jar --enable-native-access=ALL-UNNAMED app.Main
```

En Windows el separador del classpath es `;` y va entre comillas: `java -cp "out;lib/jna-5.19.1.jar" --enable-native-access=ALL-UNNAMED app.Main`. Si se ha compilado antes con otra versión de Java, hay que borrar la carpeta `out` antes (`rm -rf out` en Linux, `rmdir /s /q out` en Windows); si no, quedan clases antiguas que Java rechaza con `UnsupportedClassVersionError`. El parámetro `--enable-native-access=ALL-UNNAMED` es necesario para que JNA cargue código nativo sin avisos en Java 21 o posterior.

### Eclipse

1. File > New > Project... > Java > Java Project, desmarcar "Use default location" y elegir la carpeta del proyecto.
2. Entorno de ejecución **JavaSE-21**, sin `module-info.java`. `lib/jna-5.19.1.jar` ya está en el build path.
3. Run As > Java Application con la clase `app.Main`. Opcional: `--enable-native-access=ALL-UNNAMED` en VM arguments para quitar los avisos de JNA.

## Controles

- **Dungeon**: moverse con `W A S D`, las flechas o `H J K L`. `Q` sale.
- **Menús del combate**: `W`/`S` o flechas para moverse, `E`, espacio o Enter para confirmar, `B`, retroceso o Esc para volver atrás. `Q` sale del juego.
- Mientras el juego lee teclas, Ctrl+C no corta el programa: cuenta como `Q`.
- **Match**: se escribe la respuesta y Enter.

## Pruebas

```
./run_checks.sh        (Linux / macOS)
run_checks.bat         (Windows)
```

Compilan el juego con la carpeta `test/` y ejecutan unas 3500 comprobaciones: combate con las clases reales, partida por consola completa con guardado del historial, enemigos, menús, teclas, zonas de peligro y pantallas de combate. Cada comprobación que falla se imprime, y el programa termina con código 1 si alguna falla.

El generador del mapa se puede ver funcionar paso a paso con su propio programa de prueba:

```
javac -sourcepath src -cp lib/jna-5.19.1.jar -d out src/map/generation/MapGenerationDemo.java
java -cp out:lib/jna-5.19.1.jar map.generation.MapGenerationDemo
```

## Estructura del código

```
src/
├── app/            Main: el único main, muestra el menú
├── game/           (Miguel) partida por consola: Match, MatchConsole, GameFacade, Player, Difficulty, MatchHistory, FileManager
├── characters/     (Miguel) Character, Human, Elf, Dwarf, Wizard, CharacterType; attacks/ (ataques) y states/ (estados)
├── weapons/        (Miguel) Weapon, Sword, Axe, Bow, MagicStaff y la interfaz Modifiable
├── exceptions/     (Miguel) GameException y sus subclases
├── util/           (Miguel) RandomUtils
├── dungeon/        modo mazmorra: DungeonGame, MapWalkSession
├── map/            celdas del mapa (Cell, Wall, Floor, Door); generation/ genera salas y pasillos; checker/ comprueba el espacio libre
├── player/         el avatar del grupo en el mapa y su movimiento
├── enemy/          grupos de enemigos y su colocación en el mapa
├── encounter/      qué pasa cuando el grupo pisa la zona de un enemigo
├── combat/         el combate por turnos del modo mazmorra; abilities/ (habilidades), turns/ (cola y orden de turnos), sides/ (bandos)
├── screen/         pantallas, mapa visible y ColorPalette (todos los colores)
├── input/          lectura de teclas
└── helpers/        ansi/ (códigos ANSI y glifos) con color/ (colores), terminal/ (detección y restauración del terminal), logging/, files/, enums/, interfaces/, os/
test/               comprobaciones automáticas
lib/                jna-5.19.1.jar
```

## Colores y glifos

Todos los colores del juego (mapa y pantallas de combate) están en `screen/ColorPalette.java`. Está pensada para un terminal oscuro, y sus colores se eligieron para que, en terminales de 16 o 256 colores, el suelo, la pared y la zona de peligro sigan siendo tres colores distintos. Los glifos son ASCII a propósito (véase el TODO de `screen/ScreenSettings.java`: si algún día se usan símbolos, hará falta una alternativa en ASCII para las fuentes que no los tengan).

## Librerías y código de terceros

- **JNA 5.19.1** (`lib/jna-5.19.1.jar`), para llamar a funciones del sistema operativo desde Java. Licencia LGPL 2.1 o Apache 2.0.
- **`RawConsoleInput`** (`helpers.terminal`): clase de terceros para leer teclas sin esperar a Enter. Se incluye con su cabecera original de autoría y licencia (LGPL/EPL), que no se ha quitado, y está adaptada a este proyecto.

## Probado en

- La capa de terminal (detección, colores y lectura de teclas) se probó en Windows 11 con Windows Terminal y Temurin JDK 21.0.5, y en Linux (NixOS).
- El juego completo se ha comprobado con las comprobaciones automáticas y ejecutándolo en un pseudo-terminal de Linux (menú, mazmorra con colores, flechas y teclas, partida por consola, vuelta al menú). **En Windows el juego completo todavía no se ha probado.**
- Eclipse: la consola no es un terminal, así que el modo Dungeon cae a texto plano (ver Requisitos).
- macOS: **no probado**. La lectura de teclado usa una estructura de `termios` específica de Linux, así que puede no funcionar.
