import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * JavaFX application shell for Weather On The Way.
 *
 * <p>This class builds the initial window. {@link HomeView} owns the single
 * {@link Coordinator} used for the UI session; the remaining domain classes
 * are still placeholders or owned by other team members.</p>
 */
public class WeatherOnTheWayApp extends Application {

    private static final String APP_TITLE = "Weather On The Way";
    private static final int WINDOW_WIDTH = 1040;
    private static final int WINDOW_HEIGHT = 720;
    private static final int MIN_WIDTH = 800;
    private static final int MIN_HEIGHT = 560;

    @Override
    public void start(Stage stage) {
        HomeView homeView = new HomeView();
        Scene scene = new Scene(homeView, WINDOW_WIDTH, WINDOW_HEIGHT);

        stage.setTitle(APP_TITLE);
        stage.setScene(scene);
        stage.setResizable(true);
        stage.setMinWidth(MIN_WIDTH);
        stage.setMinHeight(MIN_HEIGHT);
        stage.show();
        stage.setMaximized(true);
    }
}
