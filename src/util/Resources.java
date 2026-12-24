package util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/** Use packaged resources first, then the workspace when running Main in an IDE. */
public final class Resources {
    private Resources() {}

    public static InputStream open(String name) throws IOException {
        InputStream bundled = Resources.class.getResourceAsStream("/" + name);
        if (bundled != null) return bundled;
        return Files.newInputStream(Path.of("assets", name));
    }
}
