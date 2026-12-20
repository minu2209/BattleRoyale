package characters.states;

// == Enumeración CharacterState =======================================
// Estados posibles de un personaje (patrón State).
public enum CharacterState {

    // == Estados ======================================================
    ALIVE {
        @Override
        public boolean canAct() { return true; }

        @Override
        public CharacterState stun() { return STUNNED; }
    },

    // Pierde su próximo turno y después vuelve a estar vivo.
    STUNNED {
        @Override
        public CharacterState loseTurn() { return ALIVE; }
    },

    DEAD;

    // == Comportamiento por defecto ===================================
    // Indica si el personaje puede actuar en su turno.
    public boolean canAct() { return false; }

    // Estado resultante al ser aturdido.
    public CharacterState stun() { return this; }

    // Estado resultante tras perder un turno.
    public CharacterState loseTurn() { return this; }
}
