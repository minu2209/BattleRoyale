package weapons;

// == Clase Sword ======================================================
// Arma característica del humano.
public class Sword extends Weapon {

    // == Constantes ===================================================
    private static final int BASE_DAMAGE = 19;
    private static final int MODIFICATION_BONUS = 5;

    // == Constructor ==================================================
    public Sword() {
        super("Sword", BASE_DAMAGE, MODIFICATION_BONUS);
    }
}
