package ui;

/**
 * Entry-point wrapper used to launch the JavaFX application from a standalone Fat JAR
 * without requiring manual {@code --module-path} JVM arguments.
 */
public final class Launcher {

    private Launcher() {
    }

    /**
     * Delegates application startup to {@link GardenGuardApp#main(String[])}.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        GardenGuardApp.main(args);
    }
}
