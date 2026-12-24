package view;

import java.nio.file.*;
import persistence.Archive;

/** Invoked in a fresh JVM after Run has written its sample. */
public final class RecoveryCheck {
    public static void main(String[] args) throws Exception {
        var sample = Path.of("docs/sample.txt");
        var saved = Archive.read(sample);
        var m = saved.match();
        if (!Archive.encode(m, saved.language()).equals(Files.readString(sample))
                || m.pile() != 2 || m.turn() != 1 || m.left() != 2 || !m.guided()
                || saved.language() != 3 || m.special().rank() != 13) {
            throw new AssertionError("Invalid restored state");
        }
        System.out.println("Fresh JVM | K and 5 | seat 2 | 2 attempts | German | guided | PASS");
        m.flip(m.turn());
        if (m.turn() != 0 || m.left() != 2 || m.special().rank() != 12)
            throw new AssertionError("Queen did not transfer obligation");
        System.out.println("Next flip | Q | seat 1 | 2 attempts | PASS");
    }
}
