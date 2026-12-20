package game;

import java.util.ArrayDeque;
import java.util.Deque;

// == Clase MatchHistory ===============================================
// Historial de la partida (patrón Singleton).
public final class MatchHistory {

    // == Constantes ===================================================
    private static final int MAX_CAPACITY = 1000;
    private static final MatchHistory INSTANCE = new MatchHistory();

    // == Atributos ====================================================
    private final Deque<String> entries = new ArrayDeque<>();

    // == Constructor ==================================================
    private MatchHistory() {}

    // == Singleton ====================================================
    public static MatchHistory getInstance() {
        return INSTANCE;
    }

    // == Registro de eventos ==========================================
    // Vacía el historial para empezar una partida nueva.
    public void reset() {
        entries.clear();
    }

    // Añade una entrada; si está lleno, descarta la más antigua.
    public void record(String message) {
        if (entries.size() >= MAX_CAPACITY) {
            entries.pollFirst();
        }
        entries.addLast(message);
    }

    // Añade un título de sección precedido de dos líneas en blanco.
    public void recordTitle(String title) {
        record("\n\n=== " + title.toUpperCase() + " ===");
    }

    // Añade el subtítulo de un turno, separado del turno anterior.
    public void recordTurnHeader(int turn) {
        record((turn > 1 ? "\n" : "") + "--- TURN " + turn + " ---");
    }

    // == Consulta =====================================================
    // Devuelve el historial completo, una entrada por línea.
    public String getFullHistory() {
        StringBuilder sb = new StringBuilder();
        for (String entry : entries) {
            sb.append(entry).append(System.lineSeparator());
        }
        return sb.toString();
    }
}
