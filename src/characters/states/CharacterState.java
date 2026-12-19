package character.states;

import character.Character;

// == Interfaz CharacterState ===========================================
// Define los distintos estados que puede tener un personaje
public interface CharacterState {

    // == Comprobación de acciones ======================================
    boolean canAct(Character character);

    // == Aplicación de aturdimiento ====================================
    void stun(Character character);

    // == Identificación del estado =====================================
    String getLabel();
}
