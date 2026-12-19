package characters;

import characters.attacks.AttackStrategy;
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
    public Character(String name, int maxHealth, int defense, int speed, Weapon weapon, AttackStrategy attackStrategy) {
        this.name = name;
        this.maxHealth = maxHealth;
        this.currentHealth = maxHealth;
        this.defense = defense;
        this.speed = speed;
        this.weapon = weapon;
        this.state = CharacterStates.alive();
        this.attackStrategy = attackStrategy;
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

    // Aturde al personaje. Es el estado actual quien decide si se puede (un muerto no se aturde)
    public void stun() {state.stun(this);}

    // Ejecuta el ataque usando la estrategia asignada
    public String performAttack(List<Character> targets) {return attackStrategy.executeAttack(this, targets);}

    // Aplica el bonus de defensa dependiendo de la dificultad
    public void applyDifficultyBonus(int defenseBonus) {this.defense += defenseBonus;}

    // == Ganchos para habilidades especiales ============================
    // Por defecto no hacen nada; cada subclase sobrescribe los que necesite.

    // Daño extra que el atacante suma a su ataque (Elfo, Enano)
    public int getSpecialEffectBonus() {return 0;}

    // Efecto que el atacante aplica a cada objetivo golpeado (Mago). Devuelve el texto para el log
    public String applySpecialEffect(Character target) {return "";}

    // Reacción del objetivo después de recibir un golpe (Humano). Devuelve el texto para el log
    public String onHitBy(Character attacker) {return "";}

    // == Getters ========================================================
    public String getName() {return this.name;}
    public int getMaxHealth() {return this.maxHealth;}
    public int getCurrentHealth() {return this.currentHealth;}
    public int getDefense() {return this.defense;}
    public int getSpeed() {return this.speed;}
    public Weapon getWeapon() {return this.weapon;}
    public CharacterState getState() {return this.state;}
    public AttackStrategy getAttackStrategy() {return this.attackStrategy;}

    // == Setters ========================================================
    public void setAttackStrategy(AttackStrategy strategy) {this.attackStrategy = strategy;}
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

    @Override
    public String toString() {return toString(false);}
}
