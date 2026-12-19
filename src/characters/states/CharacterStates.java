package characters.states;

import characters.Character;

// == Clase CharacterStates =============================================
// Factoría de estados. Los estados no guardan datos, así que se comparte
// una única instancia de cada uno en lugar de crear uno nuevo cada vez.
public class CharacterStates {

    private static final CharacterState ALIVE = new AliveState();
    private static final CharacterState STUNNED = new StunnedState();
    private static final CharacterState DEAD = new DeadState();

    // Constructor privado para evitar instanciacion
    private CharacterStates() {}

    // Devuelve el estado "Alive"
    public static CharacterState alive() {return ALIVE;}

    // Devuelve el estado "Stunned"
    public static CharacterState stunned() {return STUNNED;}

    // Devuelve el estado "Dead"
    public static CharacterState dead() {return DEAD;}
}

// == Estado Alive =======================================================
class AliveState implements CharacterState {
    @Override
    public boolean canAct(Character character) {return true;}

    @Override
    public void stun(Character character) {character.setState(CharacterStates.stunned());}

    @Override
    public String getLabel() {return "Alive";}
}

// == Estado Stunned =====================================================
// Pierde un turno y después vuelve a estar vivo
class StunnedState implements CharacterState {
    @Override
    public boolean canAct(Character character) {
        character.setState(CharacterStates.alive());
        return false;
    }

    @Override
    public void stun(Character character) {}

    @Override
    public String getLabel() {return "Stunned";}
}

// == Estado Dead ========================================================
class DeadState implements CharacterState {
    @Override
    public boolean canAct(Character character) {return false;}

    @Override
    public void stun(Character character) {}

    @Override
    public String getLabel() {return "Dead";}
}
