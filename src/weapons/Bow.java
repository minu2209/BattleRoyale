package weapons;

// == Clase Bow ========================================================
// Arma característica del elfo.
public class Bow extends Weapon {

    // == Constantes ===================================================
    private static final int BASE_DAMAGE = 15;
    private static final int MODIFICATION_BONUS = 5;

    // == Constructor ==================================================
    public Bow() {
        super("Bow", BASE_DAMAGE, MODIFICATION_BONUS);
    }
}
