package game;

import characters.Character;
import characters.CharacterType;
import exceptions.FileWriteException;
import exceptions.GameException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

// == Clase MatchConsole ================================================
// Interfaz de consola: configura la partida, ejecuta los turnos y muestra el resultado.
// (Antes se llamaba Main: ahora el único main del proyecto es app.Main, que llama a run().)
public class MatchConsole {

    // == Constantes ===================================================
    private static final int WIDTH = 100;

    // == Atributos ====================================================
    private static final Scanner scanner = new Scanner(System.in);
    private static final GameFacade facade = new GameFacade();

    // == Ejecución de la partida ======================================
    public static void run() {
        printHeader("⚔ BATTLE ROYALE ⚔");
        try {
            setupMatch();
            runBattle();
            endGame();
        } catch (GameException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    // == Configuración inicial ========================================
    private static void setupMatch() throws GameException {
        System.out.print("Number of players: ");
        int userCount = readInt(1, Integer.MAX_VALUE, "Must be greater than 0: ");

        int minBots = Math.max(0, GameFacade.getMinPlayers() - userCount);
        System.out.print("Number of bots" + (minBots > 0 ? " (min " + minBots + ")" : "") + ": ");
        int botCount = readInt(minBots, Integer.MAX_VALUE, "Must be at least " + minBots + ": ");

        System.out.print("Difficulty (" + optionsOf(Difficulty.class) + "): ");
        Difficulty difficulty = readOption(Difficulty.class);

        List<UserSetup> users = new ArrayList<>(userCount);
        Set<String> usedNames = new HashSet<>();
        for (int i = 1; i <= userCount; i++) {
            System.out.print("Name of player " + i + ": ");
            String name = readName(usedNames);
            System.out.print("Type (" + optionsOf(CharacterType.class) + "): ");
            users.add(new UserSetup(name, readOption(CharacterType.class)));
        }
        if (botCount > 0) {
            System.out.println("\nDifficulty bonus applied to bots: +" + difficulty.getDefenseBonus() + " DEF");
        }

        facade.startMatch(users, botCount, difficulty);

        printHeader("PLAYERS");
        facade.getAllPlayers().forEach(p -> System.out.println(p.toString(true)));
    }

    // == Bucle principal de combate ===================================
    private static void runBattle() {
        while (!facade.isMatchFinished()) {
            List<Player> alivePlayers = facade.getAlivePlayers();

            System.out.println("\n===== Turn " + (facade.getTurnNumber() + 1) + " " + "=".repeat(WIDTH - 12));
            System.out.println("Alive players: ");
            alivePlayers.forEach(p -> System.out.println("\t- " + p.getPlayerName() + " -> " + p.getCharacter().toString(false)));
            System.out.println();

            chooseUserTargets(alivePlayers);
            facade.nextTurn().forEach(System.out::println);
        }
    }

    // == Selección de objetivo ========================================
    // Cada usuario con ataque a un único objetivo elige a quién atacar.
    private static void chooseUserTargets(List<Player> alivePlayers) {
        for (Player user : alivePlayers) {
            if (!needsTargetSelection(user)) {
                continue;
            }

            List<Player> enemies = alivePlayers.stream().filter(p -> p != user).toList();
            if (enemies.isEmpty()) {
                continue;
            }

            System.out.println(user.getPlayerName() + ", choose a target:");
            for (int i = 0; i < enemies.size(); i++) {
                System.out.println("\t" + (i + 1) + ". " + enemies.get(i).getCharacter().getName());
            }

            int choice = readIntInRange(1, enemies.size()) - 1;
            facade.setUserTarget(user, enemies.get(choice).getCharacter());
        }
    }

    private static boolean needsTargetSelection(Player player) {
        Character character = player.getCharacter();
        return player.isUserControlled() && character.canAct() && !character.getAttackStrategy().isAreaAttack();
    }

    // == Finalización de partida ======================================
    private static void endGame() throws FileWriteException {
        Player winner = facade.getWinner();

        if (winner != null) {
            printHeader("WINNER");
            System.out.println(winner.getPlayerName().toUpperCase() + " wins the match");
        } else {
            printHeader("DRAW");
        }

        System.out.print("Save match history? (yes/no): ");
        String answer = scanner.nextLine().trim().toLowerCase();
        if (answer.equals("yes") || answer.equals("y")) {
            System.out.print("File path: ");
            String path = scanner.nextLine().trim();
            facade.saveHistoryToFile(path);
            System.out.println("Match history saved to " + path);
        }
    }

    // == Presentación =================================================
    private static void printHeader(String title) {
        System.out.println("\n\n" + "=".repeat(WIDTH));
        System.out.println(center(title));
        System.out.println("=".repeat(WIDTH));
    }

    private static String center(String text) {
        int padding = (WIDTH - text.length()) / 2;
        return " ".repeat(Math.max(0, padding)) + text;
    }

    // == Lectura de datos =============================================
    private static int readIntInRange(int min, int max) {
        return readInt(min, max, "Enter a number between " + min + " and " + max + ": ");
    }

    // Lee un entero entre min y max.
    private static int readInt(int min, int max, String outOfRangeMessage) {
        while (true) {
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.print(outOfRangeMessage);
            } catch (NumberFormatException e) {
                System.out.print("Enter a number: ");
            }
        }
    }

    // Lee un nombre no vacío, que no esté repetido ni coincida con el de un bot.
    private static String readName(Set<String> usedNames) {
        while (true) {
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                System.out.print("Name cannot be empty: ");
            } else if (GameFacade.isBotName(name)) {
                System.out.print("That name is reserved for bots: ");
            } else if (!usedNames.add(name.toLowerCase())) {
                System.out.print("Name already taken: ");
            } else {
                return name;
            }
        }
    }

    // Lee una opción de un enum sin distinguir mayúsculas.
    private static <E extends Enum<E>> E readOption(Class<E> type) {
        while (true) {
            try {
                return Enum.valueOf(type, scanner.nextLine().trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.print("Invalid option. Choose " + optionsOf(type) + ": ");
            }
        }
    }

    // Opciones de un enum en formato "A / B / C".
    private static <E extends Enum<E>> String optionsOf(Class<E> type) {
        return Arrays.stream(type.getEnumConstants()).map(Enum::name).collect(Collectors.joining(" / "));
    }
}
