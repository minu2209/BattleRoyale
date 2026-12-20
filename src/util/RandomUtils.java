package util;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

// == Clase RandomUtils ================================================
// Utilidades para generar valores aleatorios.
public final class RandomUtils {

    // == Constructor ==================================================
    private RandomUtils() {}

    // == Probabilidades ===============================================
    // Devuelve true con la probabilidad indicada (0-100).
    public static boolean roll(int percentChance) {
        return ThreadLocalRandom.current().nextInt(100) < percentChance;
    }

    // == Selección aleatoria ==========================================
    // Devuelve un elemento aleatorio del array.
    public static <T> T pick(T[] values) {
        return values[ThreadLocalRandom.current().nextInt(values.length)];
    }

    // Desordena la lista recibida.
    public static void shuffle(List<?> list) {
        Collections.shuffle(list, ThreadLocalRandom.current());
    }
}
