package characters;

import characters.attacks.AttackStrategy;
import characters.states.CharacterState;
import weapons.Weapon;
import java.util.List;

// == Clase abstracta Character ========================================
// Representa un personaje genérico del juego.
public abstract class Character implements Comparable<Character> {

    // == Atributos ====================================================
    private final String name;
    private final int maxHealth;
    private final int speed;
    private final Weapon weapon;
    private final AttackStrategy attackStrategy;
    private int currentHealth;
    private int defense;
    private CharacterState state = CharacterState.ALIVE;

    // == Constructor ==================================================
    protected Character(String name, int maxHealth, int defense, int speed, Weapon weapon, AttackStrategy attackStrategy) {
        this.name = name;
        this.maxHealth = maxHealth;
        this.currentHealth = maxHealth;
        this.defense = defense;
        this.speed = speed;
        this.weapon = weapon;
        this.attackStrategy = attackStrategy;
    }

    // == Habilidad especial ===========================================
    // Descripción de la habilidad especial de cada personaje.
    public abstract String getSpecialAbilityDescription();

    // Daño extra que el atacante suma a su ataque.
    public int calculateAttackBonus() { return 0; }

    // Efecto del atacante sobre cada objetivo golpeado.
    public String applySpecialEffect(Character target) { return ""; }

    // Reacción del objetivo después de recibir un golpe.
    public String onHitBy(Character attacker) { return ""; }

    // == Sistema de combate ===========================================
    // Aplica el daño restando la defensa y devuelve el daño efectivo.
    public int receiveDamage(int rawDamage) {
        return receivePureDamage(Math.max(0, rawDamage - defense));
    }

    // Aplica el daño ignorando la defensa y devuelve el daño aplicado.
    public int receivePureDamage(int damage) {
        currentHealth = Math.max(0, currentHealth - damage);
        if (currentHealth == 0) {
            state = CharacterState.DEAD;
        }
        return damage;
    }

    public String performAttack(List<Character> targets) {
        return attackStrategy.executeAttack(this, targets);
    }

    public void applyDifficultyBonus(int defenseBonus) {
        defense += defenseBonus;
    }

    // == Estado =======================================================
    public boolean isAlive() { return currentHealth > 0; }

    public boolean canAct() { return state.canAct(); }

    public void stun() { state = state.stun(); }

    // Pierde el turno; si estaba aturdido, se recupera.
    public void loseTurn() { state = state.loseTurn(); }

    // == Getters ======================================================
    public String getName() { return name; }
    public int getMaxHealth() { return maxHealth; }
    public int getCurrentHealth() { return currentHealth; }
    public int getSpeed() { return speed; }
    public Weapon getWeapon() { return weapon; }
    public AttackStrategy getAttackStrategy() { return attackStrategy; }

    // Devuelve el nombre de la clase (Human, Dwarf, Wizard, Elf).
    public String getCharacterType() { return getClass().getSimpleName(); }

    // == Representación textual =======================================
    public String toString(boolean detailed) {
        String base = "TYPE: " + getCharacterType() + " | HP: " + currentHealth + "/" + maxHealth + " | DEF: " + defense + " | SPD: " + speed + " | WEAPON: " + weapon;

        return detailed ? base + "\nAbility -> " + getSpecialAbilityDescription() + "\n" : base;
    }

    @Override
    public String toString() {
        return toString(false);
    }

    // == Ordenación ===================================================
    // Ordena por vida actual (ascendente).
    @Override
    public int compareTo(Character other) {
        return Integer.compare(currentHealth, other.currentHealth);
    }
}
