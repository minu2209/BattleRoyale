package weapons;

// == Interfaz Modifiable ==============================================
// Define el comportamiento de cualquier objeto que pueda mejorarse.
public interface Modifiable {

    // == Mejoras ======================================================
    // Indica si todavía se puede aplicar otra mejora.
    boolean checkModification();

    // Aplica una mejora: sube el nivel y aumenta el daño base.
    void modify();
}
