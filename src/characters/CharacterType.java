package characters;

import util.RandomUtils;
import java.util.function.Function;

// == Enumeración CharacterType ========================================
// Tipos de personaje disponibles y creación de cada uno.
public enum CharacterType {

    // == Tipos ========================================================
    HUMAN(Human::new),
    DWARF(Dwarf::new),
    WIZARD(Wizard::new),
    ELF(Elf::new);

    // == Atributos ====================================================
    private final Function<String, Character> factory;

    // == Constructor ==================================================
    CharacterType(Function<String, Character> factory) {
        this.factory = factory;
    }

    // == Creación de personajes =======================================
    public Character create(String name) {
        return factory.apply(name);
    }

    public static CharacterType random() {
        return RandomUtils.pick(values());
    }
}
