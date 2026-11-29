package bat.cobblemondaycare;

import java.nio.file.Path;

/** Locate source and asset fixtures even when a loader supplies its own working directory. */
public final class TestPaths {
    private static final Path ROOT = Path.of(System.getProperty("daycare.test.root", ".."));
    private TestPaths() {}
    public static Path common(String relativePath) { return ROOT.resolve("common").resolve(relativePath); }
    public static Path root(String relativePath) { return ROOT.resolve(relativePath); }
}
