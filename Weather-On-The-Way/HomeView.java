import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Main application view.
 *
 * <p>The screen is deliberately split into two clear areas: a route planner on
 * the left and the forecast preview on the right. The view only calls the
 * Coordinator; all weather rows are supplied by it.</p>
 */
public class HomeView extends StackPane {

    private static final String FONT_FAMILY = "Segoe UI";
    private static final String INK = "#0f172a";
    private static final String MUTED = "#64748b";
    private static final String FAINT = "#94a3b8";
    private static final String ACCENT = "#2563eb";
    private static final String ACCENT_DARK = "#0369a1";
    private static final String BORDER = "#e2e8f0";

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("h:mm a", Locale.US);
    private static final DateTimeFormatter CONTEXT_FORMAT =
            DateTimeFormatter.ofPattern("EEE, MMM d 'at' h:mm a", Locale.US);

    private static final String FIELD_STYLE =
            "-fx-background-color: #f8fafc;"
                    + "-fx-background-radius: 10;"
                    + "-fx-border-color: #e2e8f0;"
                    + "-fx-border-radius: 10;"
                    + "-fx-padding: 9 12 9 12;"
                    + "-fx-font-size: 13px;"
                    + "-fx-text-fill: " + INK + ";"
                    + "-fx-prompt-text-fill: #94a3b8;";

    private static final String PRIMARY_BUTTON_STYLE =
            "-fx-background-color: linear-gradient(to right, #0ea5e9, #2563eb);"
                    + "-fx-background-radius: 10;"
                    + "-fx-text-fill: white;"
                    + "-fx-font-size: 13px;"
                    + "-fx-font-weight: bold;"
                    + "-fx-cursor: hand;"
                    + "-fx-padding: 12 16 12 16;";

    private static final String SECONDARY_BUTTON_STYLE =
            "-fx-background-color: #eef2ff;"
                    + "-fx-background-radius: 10;"
                    + "-fx-text-fill: " + ACCENT + ";"
                    + "-fx-font-size: 12px;"
                    + "-fx-font-weight: bold;"
                    + "-fx-cursor: hand;"
                    + "-fx-padding: 9 14 9 14;";

    private final Coordinator coordinator = new Coordinator();

    private final TextField originField = new TextField();
    private final TextField destinationField = new TextField();
    private final TextField travelHoursField = new TextField();
    private final DatePicker departureDatePicker = new DatePicker();
    private final TextField departureTimeField = new TextField();

    private final TextField stopCityField = new TextField();
    private final TextField stopTravelHoursField = new TextField();
    private final TextField stopMinutesField = new TextField();
    private final List<IntermediateCity> intermediateCities = new ArrayList<>();
    private final VBox stopListBox = new VBox(6);
    private final Label stopEmptyLabel = new Label("No stops added.");
    private final Label stopMessage = createMessageLabel();

    private final Label forecastContextLabel = new Label("Forecast preview");
    private final VBox resultsBox = new VBox(10);
    private final Label routeMessage = createMessageLabel();

    private final TextField tripFileNameField = new TextField();
    private final Label savedTripMessage = createMessageLabel();

    public HomeView() {
        setStyle("-fx-background-color: linear-gradient(to bottom right, "
                + "#f8fbff 0%, #eef5fc 58%, #e8f1fb 100%);");

        BorderPane shell = new BorderPane();
        shell.setPadding(new Insets(24, 32, 16, 32));
        shell.setTop(createHeader());
        shell.setBottom(createFooter());

        ScrollPane scroller = new ScrollPane(createMainPanel());
        scroller.setFitToWidth(true);
        scroller.setFitToHeight(false);
        scroller.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroller.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroller.setPannable(true);
        scroller.setStyle("-fx-background: transparent;"
                + "-fx-background-color: transparent;"
                + "-fx-padding: 0;");

        shell.setCenter(scroller);
        BorderPane.setMargin(scroller, new Insets(20, 0, 12, 0));

        getChildren().add(shell);

        configureStopList();
        showEmptyForecast(
                "Your forecast will appear here",
                "Enter a route and departure details, then choose Get weather forecast.");
    }

    private VBox createHeader() {
        StackPane mark = new StackPane();
        mark.setMinSize(42, 42);
        mark.setPrefSize(42, 42);
        mark.setMaxSize(42, 42);
        mark.setStyle("-fx-background-color: linear-gradient(to bottom right, #0ea5e9, #2563eb);"
                + "-fx-background-radius: 13;"
                + "-fx-effect: dropshadow(gaussian, rgba(37,99,235,0.22), 14, 0.10, 0, 4);");

        Label markLetter = new Label("W");
        markLetter.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 21));
        markLetter.setStyle("-fx-text-fill: white;");
        mark.getChildren().add(markLetter);

        Label appName = new Label("Weather On The Way");
        appName.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 18));
        appName.setStyle("-fx-text-fill: " + INK + ";");

        Label tagline = new Label("Plan the route. See the weather.");
        tagline.setFont(Font.font(FONT_FAMILY, 11));
        tagline.setStyle("-fx-text-fill: " + MUTED + ";");

        VBox brandText = new VBox(1, appName, tagline);
        brandText.setAlignment(Pos.CENTER_LEFT);

        HBox brand = new HBox(11, mark, brandText);
        brand.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button resetButton = new Button("New trip");
        resetButton.setFont(Font.font(FONT_FAMILY, 11));
        resetButton.setStyle("-fx-background-color: transparent;"
                + "-fx-text-fill: " + MUTED + ";"
                + "-fx-cursor: hand;"
                + "-fx-padding: 6 2 6 2;");
        resetButton.setOnAction(event -> resetForm());

        HBox header = new HBox(12, brand, spacer, resetButton);
        header.setAlignment(Pos.CENTER_LEFT);
        return new VBox(header);
    }

    private HBox createMainPanel() {
        VBox planner = createPlannerPanel();

        Region divider = new Region();
        divider.setMinWidth(1);
        divider.setPrefWidth(1);
        divider.setStyle("-fx-background-color: #eef2f7;");

        VBox forecast = createForecastPanel();
        HBox.setHgrow(forecast, Priority.ALWAYS);

        HBox main = new HBox(planner, divider, forecast);
        main.setMinHeight(560);
        main.setStyle("-fx-background-color: white;"
                + "-fx-background-radius: 22;"
                + "-fx-effect: dropshadow(gaussian, rgba(15,23,42,0.10), 36, 0.06, 0, 12);");
        return main;
    }

    private VBox createPlannerPanel() {
        Label title = new Label("Plan your route");
        title.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 23));
        title.setStyle("-fx-text-fill: " + INK + ";");

        Label subtitle = new Label("Add your cities, stops, and departure time.");
        subtitle.setFont(Font.font(FONT_FAMILY, 12));
        subtitle.setStyle("-fx-text-fill: " + MUTED + ";");
        subtitle.setWrapText(true);

        VBox heading = new VBox(3, title, subtitle);

        VBox origin = createField("Starting city", originField, "Saint John");
        VBox destination = createField("Destination", destinationField, "Halifax");
        VBox travel = createField("Travel from previous city (h)", travelHoursField, "2.5");
        travel.setMinWidth(150);
        travel.setPrefWidth(150);
        travel.setMaxWidth(150);

        HBox destinationRow = new HBox(10, destination, travel);
        destination.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(destination, Priority.ALWAYS);

        Label destinationTravelHint = new Label(
                "Destination travel time is measured from the last intermediate city.");
        destinationTravelHint.setFont(Font.font(FONT_FAMILY, 10));
        destinationTravelHint.setStyle("-fx-text-fill: " + FAINT + ";");
        destinationTravelHint.setWrapText(true);

        VBox routeSection = new VBox(6,
                createSectionLabel("ROUTE"),
                origin,
                destinationRow,
                destinationTravelHint);

        VBox departureDate = createDateField("Departure date", departureDatePicker);
        VBox departureTime = createField("Time", departureTimeField, "9:00 AM");
        HBox departureRow = new HBox(10, departureDate, departureTime);
        HBox.setHgrow(departureDate, Priority.ALWAYS);
        HBox.setHgrow(departureTime, Priority.ALWAYS);

        VBox departureSection = new VBox(6,
                createSectionLabel("DEPARTURE"),
                departureRow);

        VBox stopCity = createField("City name", stopCityField, "Moncton");
        VBox stopTravel = createField("Travel from previous city (h)", stopTravelHoursField, "1.5");
        VBox stopDuration = createField("Stop duration (min)", stopMinutesField, "20");

        HBox stopDetails = new HBox(10, stopTravel, stopDuration);
        HBox.setHgrow(stopTravel, Priority.ALWAYS);
        HBox.setHgrow(stopDuration, Priority.ALWAYS);

        Button addStopButton = new Button("Add intermediate city");
        addStopButton.setStyle(SECONDARY_BUTTON_STYLE);
        addStopButton.setPrefHeight(38);
        addStopButton.setMaxWidth(Double.MAX_VALUE);
        addStopButton.setOnAction(event -> handleAddStop());

        VBox stopsSection = new VBox(6,
                createSectionLabel("INTERMEDIATE CITIES"),
                stopCity,
                stopDetails,
                addStopButton,
                stopListBox,
                stopMessage);

        VBox tripFileName = createField("Trip filename", tripFileNameField,
                "halifax_trip.txt");

        Button saveTripButton = new Button("Save trip");
        saveTripButton.setStyle(SECONDARY_BUTTON_STYLE);
        saveTripButton.setPrefHeight(38);
        saveTripButton.setMaxWidth(Double.MAX_VALUE);
        saveTripButton.setOnAction(event -> handleSaveTrip());

        Button loadTripButton = new Button("Load trip");
        loadTripButton.setStyle(SECONDARY_BUTTON_STYLE);
        loadTripButton.setPrefHeight(38);
        loadTripButton.setMaxWidth(Double.MAX_VALUE);
        loadTripButton.setOnAction(event -> handleLoadTrip());

        HBox saveLoadRow = new HBox(10, saveTripButton, loadTripButton);
        HBox.setHgrow(saveTripButton, Priority.ALWAYS);
        HBox.setHgrow(loadTripButton, Priority.ALWAYS);

        VBox savedTripsSection = new VBox(6,
                createSectionLabel("SAVED TRIPS"),
                tripFileName,
                saveLoadRow,
                savedTripMessage);

        VBox panel = new VBox(12,
                heading,
                routeSection,
                departureSection,
                stopsSection,
                savedTripsSection);
        panel.setPadding(new Insets(18, 26, 18, 26));
        panel.setMinWidth(360);
        panel.setPrefWidth(390);
        panel.setMaxWidth(420);
        return panel;
    }

    private VBox createForecastPanel() {
        Label title = new Label("Weather along the way");
        title.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 21));
        title.setStyle("-fx-text-fill: " + INK + ";");

        Label preview = new Label("PREVIEW");
        preview.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 9));
        preview.setStyle("-fx-background-color: #e0f2fe;"
                + "-fx-text-fill: " + ACCENT_DARK + ";"
                + "-fx-background-radius: 999;"
                + "-fx-padding: 4 8 4 8;");

        HBox titleRow = new HBox(9, title, preview);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label subtitle = new Label("City, arrival time, and rain chance for the trip.");
        subtitle.setFont(Font.font(FONT_FAMILY, 12));
        subtitle.setStyle("-fx-text-fill: " + MUTED + ";");
        subtitle.setWrapText(true);

        VBox heading = new VBox(3, titleRow, subtitle);

        forecastContextLabel.setFont(Font.font(FONT_FAMILY, 11));
        forecastContextLabel.setStyle("-fx-text-fill: " + FAINT + ";");
        forecastContextLabel.setWrapText(true);

        VBox.setVgrow(resultsBox, Priority.ALWAYS);

        VBox panel = new VBox(16, heading, forecastContextLabel, resultsBox);
        panel.setPadding(new Insets(26, 28, 24, 28));
        panel.setStyle("-fx-background-color: #f8fafc;"
                + "-fx-background-radius: 0 22 22 0;");
        return panel;
    }

    private VBox createField(String labelText, Control control, String prompt) {
        Label label = new Label(labelText);
        label.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 10));
        label.setStyle("-fx-text-fill: " + FAINT + ";");
        label.setWrapText(true);

        control.setMaxWidth(Double.MAX_VALUE);
        control.setPrefHeight(38);
        control.setStyle(FIELD_STYLE);

        if (control instanceof TextField) {
            ((TextField) control).setPromptText(prompt);
        }

        VBox box = new VBox(5, label, control);
        box.setMinWidth(0);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    private VBox createDateField(String labelText, DatePicker picker) {
        Label label = new Label(labelText);
        label.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 10));
        label.setStyle("-fx-text-fill: " + FAINT + ";");

        picker.setPromptText("Select a date");
        picker.setMaxWidth(Double.MAX_VALUE);
        picker.setPrefHeight(38);
        picker.setStyle(FIELD_STYLE);

        VBox box = new VBox(5, label, picker);
        box.setMinWidth(0);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    private Label createSectionLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 9));
        label.setStyle("-fx-text-fill: " + FAINT + ";");
        return label;
    }

    private static Label createMessageLabel() {
        Label label = new Label();
        label.setFont(Font.font(FONT_FAMILY, 11));
        label.setWrapText(true);
        label.setManaged(false);
        label.setVisible(false);
        return label;
    }

    private void configureStopList() {
        stopEmptyLabel.setFont(Font.font(FONT_FAMILY, 11));
        stopEmptyLabel.setStyle("-fx-text-fill: " + FAINT + ";"
                + "-fx-padding: 8 2 2 2;");
        stopListBox.getChildren().add(stopEmptyLabel);
    }

    private void handleAddStop() {
        String city = readText(stopCityField);
        String travelText = readText(stopTravelHoursField);
        String minutesText = readText(stopMinutesField);

        if (city.isEmpty() || travelText.isEmpty() || minutesText.isEmpty()) {
            showMessage(stopMessage,
                    "Enter a city, travel duration, and stop duration.", true);
            return;
        }

        double travelHours;
        try {
            travelHours = Double.parseDouble(travelText);
        } catch (NumberFormatException ex) {
            showMessage(stopMessage,
                    "Travel duration must be a number, e.g. 1.5.", true);
            return;
        }

        if (!Double.isFinite(travelHours) || travelHours <= 0) {
            showMessage(stopMessage, "Travel duration must be greater than 0.", true);
            return;
        }

        int travelMinutes = (int) Math.round(travelHours * 60);
        if (travelMinutes <= 0) {
            showMessage(stopMessage,
                    "Travel duration must be at least 1 minute.", true);
            return;
        }

        int stopMinutes;
        try {
            stopMinutes = Integer.parseInt(minutesText);
        } catch (NumberFormatException ex) {
            showMessage(stopMessage,
                    "Stop duration must be a whole number of minutes.", true);
            return;
        }

        if (stopMinutes < 0) {
            showMessage(stopMessage, "Stop duration cannot be negative.", true);
            return;
        }

        intermediateCities.add(new IntermediateCity(city, travelMinutes, stopMinutes));
        stopListBox.getChildren().remove(stopEmptyLabel);
        stopListBox.getChildren().add(createStopRow(city, travelMinutes, stopMinutes));

        showMessage(stopMessage, city + " added.", false);
        stopCityField.clear();
        stopTravelHoursField.clear();
        stopMinutesField.clear();
        stopCityField.requestFocus();
    }

    private void handleSaveTrip() {
        String fileName = readText(tripFileNameField);
        if (fileName.isEmpty()) {
            showMessage(savedTripMessage, "Trip filename is required.", true);
            return;
        }

        String origin = readText(originField);
        String destination = readText(destinationField);
        String travelText = readText(travelHoursField);

        if (origin.isEmpty() || destination.isEmpty() || travelText.isEmpty()) {
            showMessage(savedTripMessage,
                    "Fill in the starting city, destination, and travel time before saving.",
                    true);
            return;
        }

        int finalTravelMinutes;
        try {
            double travelHours = Double.parseDouble(travelText);
            if (!Double.isFinite(travelHours) || travelHours <= 0) {
                showMessage(savedTripMessage,
                        "Travel time must be greater than 0.", true);
                return;
            }
            finalTravelMinutes = (int) Math.round(travelHours * 60);
        } catch (NumberFormatException ex) {
            showMessage(savedTripMessage,
                    "Travel time must be a number, e.g. 2.5.", true);
            return;
        }

        if (finalTravelMinutes <= 0) {
            showMessage(savedTripMessage,
                    "Travel time must be at least 1 minute.", true);
            return;
        }

        List<Coordinator.RouteStop> stops = new ArrayList<>();
        for (IntermediateCity intermediate : intermediateCities) {
            stops.add(new Coordinator.RouteStop(
                    intermediate.cityName,
                    intermediate.travelMinutes,
                    intermediate.stopMinutes));
        }

        Coordinator.RouteData route = new Coordinator.RouteData(
                origin, destination, finalTravelMinutes, stops);

        String error = coordinator.saveTrip(fileName, route);
        if (error != null && !error.isEmpty()) {
            showMessage(savedTripMessage, error, true);
            return;
        }

        showMessage(savedTripMessage, "Trip saved as " + fileName + ".", false);
    }

    private void handleLoadTrip() {
        String fileName = readText(tripFileNameField);
        if (fileName.isEmpty()) {
            showMessage(savedTripMessage, "Trip filename is required.", true);
            return;
        }

        Coordinator.RouteData route = coordinator.loadRoute(fileName);
        if (route == null) {
            showMessage(savedTripMessage,
                    "No saved trip named " + fileName + ".", true);
            return;
        }

        originField.setText(route.getOrigin());
        destinationField.setText(route.getDestination());
        travelHoursField.setText(formatTravelHours(route.getFinalTravelMinutes()));

        intermediateCities.clear();
        stopListBox.getChildren().clear();

        for (Coordinator.RouteStop stop : route.getStops()) {
            intermediateCities.add(new IntermediateCity(
                    stop.getCityName(), stop.getTravelMinutes(), stop.getStopMinutes()));
            stopListBox.getChildren().add(createStopRow(
                    stop.getCityName(), stop.getTravelMinutes(), stop.getStopMinutes()));
        }

        if (intermediateCities.isEmpty()) {
            stopListBox.getChildren().add(stopEmptyLabel);
        }

        showMessage(savedTripMessage, "Trip loaded from " + fileName + ".", false);
    }

    private String formatTravelHours(int minutes) {
        double hours = minutes / 60.0;
        if (hours == Math.floor(hours)) {
            return String.valueOf((int) hours);
        }
        return String.valueOf(Math.round(hours * 100.0) / 100.0);
    }

    private void handleCheckWeather() {
        // Remove any previous results immediately; they must not remain visible
        // as if they describe the route currently being checked.
        showEmptyForecast(
                "Forecast preview",
                "Enter a route and departure details, then choose Get weather forecast.");

        String origin = readText(originField);
        String destination = readText(destinationField);
        String travelText = readText(travelHoursField);
        String timeText = readText(departureTimeField);
        LocalDate departureDate = departureDatePicker.getValue();

        if (origin.isEmpty() || destination.isEmpty() || travelText.isEmpty()
                || departureDate == null || timeText.isEmpty()) {
            showMessage(routeMessage,
                    "Fill in both cities, travel time, date, and departure time.", true);
            return;
        }

        double travelHours;
        try {
            travelHours = Double.parseDouble(travelText);
        } catch (NumberFormatException ex) {
            showMessage(routeMessage, "Travel time must be a number, e.g. 2.5.", true);
            return;
        }

        if (!Double.isFinite(travelHours) || travelHours <= 0) {
            showMessage(routeMessage, "Travel time must be greater than 0.", true);
            return;
        }

        LocalTime departureTime;
        try {
            departureTime = LocalTime.parse(
                    timeText.toUpperCase(Locale.US), TIME_FORMAT);
        } catch (DateTimeParseException ex) {
            showMessage(routeMessage, "Departure time must look like 9:00 AM.", true);
            return;
        }

        int finalTravelMinutes = (int) Math.round(travelHours * 60);
        if (finalTravelMinutes <= 0) {
            showMessage(routeMessage, "Travel time must be at least 1 minute.", true);
            return;
        }

        LocalDateTime startTime = LocalDateTime.of(departureDate, departureTime);

        // Initialize before adding any cities, then replay the UI's entered
        // order so a real Coordinator trip object does not lose intermediate
        // cities that were collected before this submit.
        String error = coordinator.initTrip(origin, destination);
        if (showCoordinatorError(error)) {
            return;
        }

        error = coordinator.addOrigin(origin);
        if (showCoordinatorError(error)) {
            return;
        }

        for (IntermediateCity intermediate : intermediateCities) {
            error = coordinator.addCity(intermediate.cityName, intermediate.travelMinutes, 0);
            if (showCoordinatorError(error)) {
                return;
            }
            error = coordinator.addStop(intermediate.cityName, intermediate.stopMinutes);
            if (showCoordinatorError(error)) {
                return;
            }
        }

        error = coordinator.addCity(destination, finalTravelMinutes, 0);
        if (showCoordinatorError(error)) {
            return;
        }

        // Clear the previous preview before asking for new entries so a failed
        // request can never leave old weather rows visible as if current.
        showEmptyForecast(
                "Fetching forecast",
                "Checking the weather for each city on this route.");

        List<Coordinator.WeatherEntry> entries = coordinator.getForecast(startTime);
        String forecastError = coordinator.getLastForecastError();
        if (forecastError != null && !forecastError.isEmpty()) {
            showEmptyForecast("Forecast unavailable", forecastError);
            showMessage(routeMessage, forecastError, true);
            return;
        }

        if (entries == null || entries.isEmpty()) {
            String message = "No forecast is available for this trip.";
            showEmptyForecast("No forecast available", message);
            showMessage(routeMessage, message, true);
            return;
        }

        renderForecast(entries, startTime);
        showMessage(routeMessage, "Forecast ready.", false);
    }

    private boolean showCoordinatorError(String error) {
        if (error == null || error.isEmpty()) {
            return false;
        }
        showMessage(routeMessage, error, true);
        return true;
    }

    private void renderForecast(List<Coordinator.WeatherEntry> entries,
            LocalDateTime startTime) {
        resultsBox.getChildren().clear();

        if (entries == null || entries.isEmpty()) {
            showEmptyForecast("No forecast available",
                    "The Coordinator returned no weather rows for this trip.");
            return;
        }

        for (Coordinator.WeatherEntry entry : entries) {
            resultsBox.getChildren().add(createWeatherRow(entry));
        }

        forecastContextLabel.setText("Departure " + startTime.format(CONTEXT_FORMAT));
    }

    private void showEmptyForecast(String titleText, String bodyText) {
        Label title = new Label(titleText);
        title.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 16));
        title.setStyle("-fx-text-fill: " + INK + ";");
        title.setWrapText(true);
        title.setAlignment(Pos.CENTER);

        Label body = new Label(bodyText);
        body.setFont(Font.font(FONT_FAMILY, 11));
        body.setStyle("-fx-text-fill: " + MUTED + ";");
        body.setWrapText(true);
        body.setMaxWidth(310);
        body.setAlignment(Pos.CENTER);

        VBox empty = new VBox(8, createRouteGlyph(), title, body);
        empty.setAlignment(Pos.CENTER);
        empty.setPadding(new Insets(54, 24, 54, 24));
        VBox.setVgrow(empty, Priority.ALWAYS);

        resultsBox.getChildren().setAll(empty);
        forecastContextLabel.setText("Forecast preview");
    }

    private HBox createRouteGlyph() {
        Region start = createGlyphDot();
        Region middle = createGlyphDot();
        Region end = createGlyphDot();

        HBox glyph = new HBox(0, start, createGlyphLine(), middle,
                createGlyphLine(), end);
        glyph.setAlignment(Pos.CENTER);
        glyph.setPadding(new Insets(0, 0, 6, 0));
        return glyph;
    }

    private Region createGlyphDot() {
        Region dot = new Region();
        dot.setMinSize(9, 9);
        dot.setPrefSize(9, 9);
        dot.setMaxSize(9, 9);
        dot.setStyle("-fx-background-color: #93c5fd; -fx-background-radius: 50%;");
        return dot;
    }

    private Region createGlyphLine() {
        Region line = new Region();
        line.setMinSize(34, 2);
        line.setPrefSize(34, 2);
        line.setMaxSize(34, 2);
        line.setStyle("-fx-background-color: #dbeafe;");
        return line;
    }

    private HBox createWeatherRow(Coordinator.WeatherEntry entry) {
        StackPane marker = new StackPane();
        marker.setMinSize(38, 38);
        marker.setPrefSize(38, 38);
        marker.setMaxSize(38, 38);
        marker.setStyle("-fx-background-color: #e0f2fe; -fx-background-radius: 12;");

        Label markerText = new Label(initialOf(entry.getCityName()));
        markerText.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 14));
        markerText.setStyle("-fx-text-fill: " + ACCENT_DARK + ";");
        marker.getChildren().add(markerText);

        Label city = new Label(entry.getCityName());
        city.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 15));
        city.setStyle("-fx-text-fill: " + INK + ";");

        Label rainCaption = new Label("Chance of rain");
        rainCaption.setFont(Font.font(FONT_FAMILY, 10));
        rainCaption.setStyle("-fx-text-fill: " + MUTED + ";");

        VBox place = new VBox(2, city, rainCaption);
        place.setMinWidth(0);
        HBox.setHgrow(place, Priority.ALWAYS);

        Label arrival = new Label(entry.getArrivalTime());
        arrival.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 14));
        arrival.setStyle("-fx-text-fill: " + INK + ";");

        Label arrivalCaption = new Label("Arrival");
        arrivalCaption.setFont(Font.font(FONT_FAMILY, 10));
        arrivalCaption.setStyle("-fx-text-fill: " + MUTED + ";");

        VBox time = new VBox(2, arrival, arrivalCaption);
        time.setMinWidth(74);

        Label chance = new Label(entry.getRainChanceText());
        chance.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 15));
        chance.setStyle("-fx-background-color: #f0f9ff;"
                + "-fx-text-fill: " + ACCENT_DARK + ";"
                + "-fx-background-radius: 999;"
                + "-fx-padding: 6 10 6 10;");

        VBox rain = new VBox(2, chance);
        rain.setAlignment(Pos.CENTER_RIGHT);

        HBox row = new HBox(13, marker, place, time, rain);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(15));
        row.setStyle("-fx-background-color: white;"
                + "-fx-background-radius: 15;"
                + "-fx-border-color: #e8eef6;"
                + "-fx-border-radius: 15;");
        return row;
    }

    private HBox createStopRow(String city, int travelMinutes, int stopMinutes) {
        Region dot = new Region();
        dot.setMinSize(7, 7);
        dot.setPrefSize(7, 7);
        dot.setMaxSize(7, 7);
        dot.setStyle("-fx-background-color: #38bdf8; -fx-background-radius: 50%;");

        Label cityLabel = new Label(city);
        cityLabel.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 11));
        cityLabel.setStyle("-fx-text-fill: " + INK + ";");

        Label detail = new Label(travelMinutes + " minutes travel  |  "
                + stopMinutes + " minutes stop");
        detail.setFont(Font.font(FONT_FAMILY, 10));
        detail.setStyle("-fx-text-fill: " + MUTED + ";");
        detail.setWrapText(true);

        VBox text = new VBox(2, cityLabel, detail);
        text.setMinWidth(0);
        HBox.setHgrow(text, Priority.ALWAYS);

        HBox row = new HBox(8, dot, text);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 10, 8, 10));
        row.setStyle("-fx-background-color: #f8fafc;"
                + "-fx-background-radius: 10;"
                + "-fx-border-color: #edf2f7;"
                + "-fx-border-radius: 10;");
        return row;
    }

    private String initialOf(String text) {
        if (text == null || text.isEmpty()) {
            return "?";
        }
        return text.substring(0, 1).toUpperCase(Locale.US);
    }

    private String readText(TextField field) {
        String text = field.getText();
        return text == null ? "" : text.trim();
    }

    private void showMessage(Label label, String text, boolean isError) {
        label.setText(text);
        label.setManaged(true);
        label.setVisible(true);
        label.setStyle("-fx-text-fill: " + (isError ? "#b91c1c" : "#0f766e") + ";");
    }

    private void hideMessage(Label label) {
        label.setText("");
        label.setManaged(false);
        label.setVisible(false);
    }

    private void resetForm() {
        originField.clear();
        destinationField.clear();
        travelHoursField.clear();
        departureDatePicker.setValue(null);
        departureTimeField.clear();
        stopCityField.clear();
        stopTravelHoursField.clear();
        stopMinutesField.clear();
        tripFileNameField.clear();

        intermediateCities.clear();
        stopListBox.getChildren().clear();
        stopListBox.getChildren().add(stopEmptyLabel);

        hideMessage(routeMessage);
        hideMessage(stopMessage);
        hideMessage(savedTripMessage);
        showEmptyForecast(
                "Your forecast will appear here",
                "Enter a route and departure details, then choose Get weather forecast.");

        originField.requestFocus();
    }

    private static final class IntermediateCity {
        private final String cityName;
        private final int travelMinutes;
        private final int stopMinutes;

        private IntermediateCity(String cityName, int travelMinutes, int stopMinutes) {
            this.cityName = cityName;
            this.travelMinutes = travelMinutes;
            this.stopMinutes = stopMinutes;
        }
    }

    private VBox createFooter() {
        Label left = new Label("Weather On The Way");
        left.setFont(Font.font(FONT_FAMILY, 10));
        left.setStyle("-fx-text-fill: " + FAINT + ";");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label right = new Label("CS 2043 - Group 4");
        right.setFont(Font.font(FONT_FAMILY, 10));
        right.setStyle("-fx-text-fill: " + FAINT + ";");

        HBox metaRow = new HBox(10, left, spacer, right);
        metaRow.setAlignment(Pos.CENTER_LEFT);

        // Keep the main action outside the scrolling area so it is always
        // reachable, even on small screens or when the route form is tall.
        Button checkWeatherButton = new Button("Get weather forecast");
        checkWeatherButton.setDefaultButton(true);
        checkWeatherButton.setPrefWidth(280);
        checkWeatherButton.setPrefHeight(44);
        checkWeatherButton.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 13));
        checkWeatherButton.setStyle(PRIMARY_BUTTON_STYLE);
        checkWeatherButton.setOnAction(event -> handleCheckWeather());

        routeMessage.setMaxWidth(420);
        VBox action = new VBox(7, checkWeatherButton, routeMessage);
        action.setAlignment(Pos.CENTER_RIGHT);
        action.setMaxWidth(420);

        HBox actionRow = new HBox(action);
        actionRow.setAlignment(Pos.CENTER_RIGHT);

        VBox footer = new VBox(8, actionRow, metaRow);
        footer.setPadding(new Insets(8, 2, 0, 2));
        return footer;
    }
}
