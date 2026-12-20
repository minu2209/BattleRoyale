package helpers.logging;

/**
 * Finds which code created an object, by reading the call stack. It is given
 * the class of the object and never a list of class names, so it works for any
 * class. It has no state and is never created: every function is static.
 */
public final class CodeOriginFinder {
    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private CodeOriginFinder() {
    }

    // --- FUNCS ---
    /**
     * Returns the place that created an object of the given class, as class,
     * method, file and line, such as map.Wall.build(Wall.java:20). The class is
     * given and not the object, so it can be asked from inside a constructor
     * without handing out a half-built object. The call stack is read from the
     * newest call to the oldest: everything before the object's own classes (this
     * finder and the logs) is skipped, then the object's own classes are skipped
     * (the given class and its parents, such as Color for a ForegroundColor),
     * and the first call left is the one that asked for the object. When there is
     * no such call, it returns "unknown caller".
     */
    public static String findCreatorOf(Class<?> createdClass) {
        final String UNKNOWN_CREATOR = "unknown caller";

        StackWalker stackWalker = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);

        return stackWalker.walk(frames -> frames
                .dropWhile(frame -> !isPartOfObjectFamily(frame.getDeclaringClass(), createdClass))
                .dropWhile(frame -> isPartOfObjectFamily(frame.getDeclaringClass(), createdClass))
                .findFirst()
                .map(frame -> frame.toStackTraceElement().toString())
                .orElse(UNKNOWN_CREATOR));
    }

    // --- HELPER FUNCS ---
    /**
     * Returns true when the class is the class of the created object or one of
     * its parents. Those classes only build the object, so the code that asked
     * for it is the first call outside them.
     */
    private static boolean isPartOfObjectFamily(Class<?> frameClass, Class<?> createdClass) {
        return frameClass.isAssignableFrom(createdClass);
    }
}
