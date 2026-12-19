package character;

// == Clase abstracta Character =========================================
public abstract class Character{

    // == Atributos =====================================================
    private final String name;
    private final int maxHealth;
    private int currentHealth;
    private int defense;
    private final int speed;
    private final Weapon weapon;
    private CharacterState state;

    // == Constructor ====================================================
    public Character(String name, int maxHealth, int defense, int speed, Weapon weapon) {
        this.name = name;
        this. maxHealth = maxHealth;
        this.defense = defense;
        this.speed = speed;
        this.weapon = weapon;
        this.state = CharacterStates.alive();
    }

    // == Métodos abstractos ==============================================
    // Cada subclase describe su habilidad esppecial
    public abstract String getSpecialAbilityDescription();

    // Cada subclase devuelve su tipo como texto
    public abstract String getCHaracterType();

    // == Sistema de combate ===============================================
    public void receiveDamage(int rawDamage); {
        int effectiveDamage = Math.max(0, rawDamage - defense);
        currentHealth = Math.max(0, currentHealth - effectiveDamage);

        // Si la vida llega a 0, pasa automaticamente a estado Muerto
        if(currentHealth == 0) {
            state = CharacterState.dead();
        }
    }

    // Indica si el personaje sigue vivo
    public boolean isAlive() {return currentHealth > 0;}

    // Aplica el bonus de defensa dependiendo de la dificultad
    public void applyDifficultyBonus(int defenseBonus) {this.defense += defenseBonus;}

    // Notifica quien ataca
    public void onAttackedBy(Character attacker) {}

    // == Getters ========================================================
    public String getName() {return name;}
    public int getMaxHealth() {return maxHealth;}
    public int getCurrentHealth() {return currentHealth;}
    public int getDefense() {return defense;}
    public int getSpeed() {return speed;}
    public Weapon getWeapon() {return weapon;}
    public CharacterState getState() {return state;}

    // == Setters ========================================================
    public void setState(CharacterState state) {this.state = state;}

    // == Representacion textual =========================================
    public String toString(boolean detailed) {
        String base = "TYPE: " + getCHaracterType()
                + " | HP: " + currentHealth + "/" + maxHealth
                + " | DEF: " + defense
                + " | SPD: " + speed
                + " | WEAPON: " + weapon;

        return detailed ? base + "\nAbility -> " + getSecialAbilityDescription() + "\n" : base;
    }
}
