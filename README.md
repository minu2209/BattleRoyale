# BattleRoyale

Proyecto final de POO: simulación de Battle Royale en Java con personajes, herramientas, turnos y registro de la partida.

## Estado

Versión parcial. Lo que está implementado y probado es la capa de terminal (detección del terminal, colores y glifos ANSI, restauración del terminal al salir), la celda del mapa (`Cell`) y una sala de prueba hecha a mano que se dibuja con la demo `TuiRpgDemo`. El resto del juego está en desarrollo.

## Requisitos

- **JDK 21 o superior** (se usa `Math.clamp`, que apareció en Java 21).
- **Un terminal moderno** que entienda secuencias de escape ANSI, idealmente con color de 24 bits. Por ejemplo, Windows Terminal en Windows o un terminal actual en Linux.
- La consola de Eclipse **no es un terminal**: allí el programa avisa de que no hay soporte de secuencias de escape y termina. Para ver la demo hay que ejecutarla en un terminal real.

## Compilar y ejecutar la demo

Desde la carpeta raíz del proyecto.

### Linux / Unix

```
mkdir -p out
javac -sourcepath src -cp lib/jna-5.19.1.jar -d out src/demo/TuiRpgDemo.java
java -cp out:lib/jna-5.19.1.jar --enable-native-access=ALL-UNNAMED demo.TuiRpgDemo
```

### Windows (cmd o PowerShell)

```
mkdir out
javac -sourcepath src -cp lib/jna-5.19.1.jar -d out src/demo/TuiRpgDemo.java
java -cp "out;lib/jna-5.19.1.jar" --enable-native-access=ALL-UNNAMED demo.TuiRpgDemo
```

En Windows el separador del classpath es `;` y va entre comillas (en PowerShell las comillas son obligatorias).

La demo muestra el estado de detección del terminal, dibuja una sala de prueba de 7 × 9 en la pantalla alternativa y espera una tecla. Al pulsar cualquier tecla (Ctrl-C cuenta como una tecla más) el programa termina y el terminal queda como estaba.

Si has compilado antes con otra versión de Java, borra la carpeta `out` antes de compilar de nuevo (`rm -rf out` en Linux, `rmdir /s /q out` en Windows). Si no, quedan clases antiguas que Java rechaza con `UnsupportedClassVersionError`.

El parámetro `--enable-native-access=ALL-UNNAMED` es necesario para que JNA pueda cargar código nativo sin avisos en Java 21 o posterior.

## Eclipse

1. File > New > Project... > Java > Java Project.
2. Desmarcar "Use default location" y elegir la carpeta del proyecto.
3. Entorno de ejecución **JavaSE-21**, sin `module-info.java`. El compilador debe quedar en nivel 21.
4. `lib/jna-5.19.1.jar` ya está en el build path.
5. Para quitar los avisos de JNA, añadir `--enable-native-access=ALL-UNNAMED` en Run Configurations > Arguments > VM arguments.

## Estructura del código

- `demo`: `TuiRpgDemo`, el programa de prueba.
- `helpers.ansi`: códigos de escape (`ANSI_Control`, `ANSI_Screen`), colores (`Color`, `ForegroundColor`, `BackgroundColor`) y `GlyphFormat`.
- `helpers.terminal`: detección de capacidades del terminal, lectura de teclado sin Enter y restauración del terminal al salir.
- `helpers.enums`, `helpers.interfaces`, `helpers.os`: enumerados, interfaces y la comprobación del sistema operativo.
- `map`: `Cell` y `TestRoom` (construye la sala de prueba a partir de un plano de texto).

## Librerías y código de terceros

- **JNA 5.19.1** (`lib/jna-5.19.1.jar`), para llamar a funciones del sistema operativo desde Java. Licencia LGPL 2.1 o Apache 2.0.
- **`RawConsoleInput`** (`helpers.terminal`): clase de terceros para leer teclas sin esperar a Enter. Se incluye con su cabecera original de autoría y licencia (LGPL/EPL), que no se ha quitado, y está adaptada a este proyecto.

## Probado en

- Windows 11, Windows Terminal, Temurin JDK 21.0.5.
- Linux (NixOS).
- Eclipse en Windows y en Linux (la consola de Eclipse muestra el aviso de terminal no compatible).
- macOS: **no probado**. La lectura de teclado usa una estructura de `termios` específica de Linux, así que puede no funcionar.
