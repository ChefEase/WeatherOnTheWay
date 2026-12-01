import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

/**
 * BlueJ-friendly launcher for the JavaFX application.
 *
 * <p>The launcher is kept separate from the class that extends
 * {@link Application}. This is the standard non-modular JavaFX setup and lets
 * BlueJ start the project by running {@code MainApp.main(String[])}.</p>
 *
 * <p>BlueJ can be configured to invoke entry points on the JavaFX application
 * thread. {@link Application#launch(Class, String[])} is not allowed on that
 * thread, so the window is opened directly when the toolkit is already
 * running.</p>
 */
public final class MainApp {

    private MainApp() {
        // Utility class: only the static entry point is used.
    }

    public static void main(String[] args) {
        if (Platform.isFxApplicationThread()) {
            openWindow();
        } else {
            Application.launch(WeatherOnTheWayApp.class, args);
        }
    }

    private static void openWindow() {
        try {
            new WeatherOnTheWayApp().start(new Stage());
        } catch (Exception ex) {
            throw new IllegalStateException("Could not open the application window.", ex);
        }
    }
}
