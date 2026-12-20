package weapons;

// == Clase Axe ========================================================
// Arma característica del enano.
public class Axe extends Weapon {

    // == Constantes ===================================================
    private static final int BASE_DAMAGE = 16;
    private static final int MODIFICATION_BONUS = 6;

    // == Constructor ==================================================
    public Axe() {
        super("Axe", BASE_DAMAGE, MODIFICATION_BONUS);
    }
}
