package weapons;

// == Clase abstracta Weapon ===========================================
// Representa un arma genérica que puede mejorarse.
public abstract class Weapon implements Modifiable {

    // == Constantes ===================================================
    private static final int MAX_MODIFICATION_LEVEL = 3;

    // == Atributos ====================================================
    private final String name;
    private final int modificationBonus;
    private int baseDamage;
    private int modificationLevel;

    // == Constructor ==================================================
    protected Weapon(String name, int baseDamage, int modificationBonus) {
        this.name = name;
        this.baseDamage = baseDamage;
        this.modificationBonus = modificationBonus;
    }

    // == Modifiable ===================================================
    @Override
    public boolean checkModification() {
        return modificationLevel < MAX_MODIFICATION_LEVEL;
    }

    @Override
    public void modify() {
        if (checkModification()) {
            modificationLevel++;
            baseDamage += modificationBonus;
        }
    }

    // == Cálculo de daño ==============================================
    public int calculateDamage() {
        return baseDamage;
    }

    // == Getters ======================================================
    public String getName() { return name; }
    public int getBaseDamage() { return baseDamage; }
    public int getModificationLevel() { return modificationLevel; }

    // == Representación textual =======================================
    @Override
    public String toString() {
        return name + " [dmg: " + baseDamage + ", modLvl: " + modificationLevel + "]";
    }
}
