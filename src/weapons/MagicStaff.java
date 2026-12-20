package weapons;

// == Clase MagicStaff =================================================
// Arma característica del mago.
public class MagicStaff extends Weapon {

    // == Constantes ===================================================
    private static final int BASE_DAMAGE = 14;
    private static final int MODIFICATION_BONUS = 7;

    // == Constructor ==================================================
    public MagicStaff() {
        super("Magic Staff", BASE_DAMAGE, MODIFICATION_BONUS);
    }
}
