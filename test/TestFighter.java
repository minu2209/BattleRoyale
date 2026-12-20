import characters.MeleeCharacter;
import characters.attacks.AttackStrategy;
import characters.attacks.SingleAttack;
import weapons.Weapon;

/** A plain melee combatant for the checks, with every number given from outside. */
class TestFighter extends MeleeCharacter {
    // --- CONSTRUCTORS ---
    /**
     * Creates a fighter with a single attack and every number given from outside.
     */
    TestFighter(String name, int health, int defense, int speed, int weaponDamage) {
        this(name, health, defense, speed, weaponDamage, new SingleAttack());
    }

    /**
     * Creates a fighter with the given attack, which may be null to check what
     * happens to a combatant that cannot attack.
     */
    TestFighter(String name, int health, int defense, int speed, int weaponDamage, AttackStrategy attackStrategy) {
        super(name, health, defense, speed, new TestWeapon(weaponDamage), attackStrategy);
    }

    // --- FUNCS ---
    /**
     * Returns a fixed text, the checks do not use it.
     */
    @Override
    public String getSpecialAbilityDescription() {
        return "none";
    }

    /**
     * Returns a fixed text, the checks do not use it.
     */
    @Override
    public String getCharacterType() {
        return "Fighter";
    }

    // --- NESTED CLASSES ---
    private static class TestWeapon extends Weapon {
        /**
         * Creates a weapon with the given damage that gains nothing when modified.
         */
        TestWeapon(int damage) {
            super("Test weapon", damage, 0);
        }
    }
}
