package characters;

import characters.attacks.AtackStrategy;
import characters.states.CharacterState;
import characters.states.CharacterStates;
import weapons.Weapon;
import java.util.List;

// == Clase abstracta Character =========================================
public abstract class Character {

    // == Atributos =====================================================
    private final String name;
    private final int maxHealth;
    private int currentHealth;
    private int defense;
    private final int speed;
    private final Weapon weapon;
    private CharacterState state;
    private AttackStrategy attackStrategy;

    // == Constructor ====================================================
    public Character(String name, int maxHealth, int defense, int speed, Weapon weapon) {
        this.name = name;
        this. maxHealth = maxHealth;
        this.currentHealth = maxHealth;
        this.defense = defense;
        this.speed = speed;
        this.weapon = weapon;
        this.state = CharacterStates.alive();
    }

    // == Métodos abstractos ==============================================
    // Cada subclase describe su habilidad especial
    public abstract String getSpecialAbilityDescription();

    // Cada subclase devuelve su tipo como texto
    public abstract String getCharacterType();

    // == Sistema de combate ===============================================
    // Aplica el daño restando la defensa y devuelve el daño que se ha aplicado realmente
    public int receiveDamage(int rawDamage) {
        int effectiveDamage = Math.max(0, rawDamage - defense);
        return receivePureDamage(effectiveDamage);
    }

    // Aplica el daño directamente, ignorando la defensa, y devuelve el daño aplicado
    public int receivePureDamage(int damage) {
        currentHealth = Math.max(0, currentHealth - damage);

        // Si la vida llega a 0, pasa automaticamente a estado Muerto
        if (currentHealth == 0) {
            state = CharacterStates.dead();
        }

        return damage;
    }

    // Indica si el personaje sigue vivo
    public boolean isAlive() {return currentHealth > 0;}

    // Comprueba si el personaje puede actuar segun su estado
    public boolean canAct() {return state.canAct(this);}

    // Ejectua el ataque usando la estrategia asignada
    public String performAttacl(List<Character> targets) {return attackStrategy.executeAttack(this, targets);}

    // Aplica el bonus de defensa dependiendo de la dificultad
    public void applyDifficultyBonus(int defenseBonus) {this.defense += defenseBonus;}

    // Notifica quien ataca
    public void onAttackedBy(Character attacker) {}

    // == Getters ========================================================
    public String getName() {return this.name;}
    public int getMaxHealth() {return this.maxHealth;}
    public int getCurrentHealth() {return this.currentHealth;}
    public int getDefense() {return this.defense;}
    public int getSpeed() {return this.speed;}
    public Weapon getWeapon() {return this.weapon;}
    public CharacterState getState() {return this.state;}

    // == Setters ========================================================
    public void setState(CharacterState state) {this.state = state;}

    // == Representacion textual =========================================
    public String toString(boolean detailed) {
        String base = "TYPE: " + getCharacterType()
                + " | HP: " + currentHealth + "/" + maxHealth
                + " | DEF: " + defense
                + " | SPD: " + speed
                + " | WEAPON: " + weapon;

        return detailed ? base + "\nAbility -> " + getSpecialAbilityDescription() + "\n" : base;
    }

    public String toString() {return toString(false);}
}
