package util;

/** Stable language indices used by saved games and the language selector. */
public final class Languages {
    private static final String[] NAMES = {"Türkçe", "English", "Español", "Deutsch", "Русский"};
    public static final int ENGLISH = 1;
    public static String[] names() { return NAMES.clone(); }
    public static boolean valid(int index) { return index >= 0 && index < NAMES.length; }
    private Languages() {}
}
