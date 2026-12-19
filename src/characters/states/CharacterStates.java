package characters.states;

import characters.Character;

import java.rmi.StubNotFoundException;

// == Clase CharacterState ==============================================
// Gestiona el estado de los personajes en cada turno
public class CharacterStates {

    // Constructor privado para evitar instanciacion
    private CharacterStates() {}

    // Devuelve un estado "Alive"
    public static CharacterState alive() {return new AliveState();}

    // Devuelve un estado "Stunned"
    public static CharacterState stunned() {return new StunnedState();}

    // Devuelve un estado "Dead"
    public static CharacterState dead() {return new DeadState();}
}

// == Estado Alive =======================================================
class AliveState implements CharacterState {
    @Override
    public boolean canAct(Character character) {return true;}

    @Override
    public void stun(Character character) {character.setState(new StunnedState());}

    @Override
    public String getLabel(){return "Alive";}
}

// == Estado Stunned =====================================================
class StunnedState implements CharacterState {
    @Override
    public boolean canAct(Character character) {
        character.setState(new AliveState());
        return false;
    }

    @Override
    public void stun(Character character) {character.setState(new StunnedState());}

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