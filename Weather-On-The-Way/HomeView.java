import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Initial window of the application.
 *
 * <p>The trip-creation area collects a starting city, a final destination city,
 * and the travel time to that destination. Both cities are passed to
 * {@link Coordinator#initTrip(String, String)}. The Add Destination button
 * mirrors the approved ADD CITY sequence (without the time-zone parameter,
 * which is out of scope) and passes the entered city and travel time to
 * {@link Coordinator#addCity(String, double)}. The stops area collects a stop
 * city, travel time, and stop time. The stop time is passed to
 * {@link Coordinator#addStop(String, int)}, which mirrors the ADD STOP
 * sequence. The weather-plan area collects a departure date and time, sends
 * them to {@link Coordinator#getForecast(LocalDateTime)}, and displays the
 * returned city, arrival time, and rain chance in a results table. No trip data
 * or forecasts are stored yet.</p>
 */
public class HomeView extends StackPane {

    private static final String FONT_FAMILY = "Segoe UI";
    private static final String COLOR_INK = "#102a43";
    private static final String COLOR_MUTED = "#627d98";
    private static final String COLOR_ACCENT = "#2563eb";
    private static final String COLOR_FAINT = "#8aa0b4";

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("h:mm a", Locale.US);

    private static final String CARD_STYLE =
            "-fx-background-color: rgba(255,255,255,0.94);"
                    + "-fx-background-radius: 20;"
                    + "-fx-border-color: rgba(148,163,184,0.28);"
                    + "-fx-border-radius: 20;"
                    + "-fx-effect: dropshadow(gaussian, rgba(15,42,71,0.12), 30, 0.08, 0, 12);";

    private static final String INPUT_STYLE =
            "-fx-background-color: #f7fafd;"
                    + "-fx-background-radius: 10;"
                    + "-fx-border-color: #d7e5f2;"
                    + "-fx-border-radius: 10;"
                    + "-fx-padding: 9 12 9 12;"
                    + "-fx-text-fill: " + COLOR_INK + ";"
                    + "-fx-prompt-text-fill: #9fb3c8;";

    private static final String PRIMARY_BUTTON_STYLE =
            "-fx-background-color: linear-gradient(to right, #0ea5e9, #2563eb);"
                    + "-fx-background-radius: 10;"
                    + "-fx-text-fill: white;"
                    + "-fx-cursor: hand;"
                    + "-fx-effect: dropshadow(gaussian, rgba(37,99,235,0.25), 12, 0.08, 0, 4);";

    private final Coordinator coordinator = new Coordinator();
    private final TextField startingCityField = new TextField();
    private final Label tripCreationMessage = new Label();

    private final TextField stopCityField = new TextField();
    private final TextField travelDurationField = new TextField();
    private final TextField stopDurationField = new TextField();
    private final Label stopMessage = new Label();
    private final ObservableList<String> stopEntries = FXCollections.observableArrayList();

    private final TextField finalDestinationCityField = new TextField();
    private final TextField finalTravelDurationField = new TextField();
    private final Label finalDestinationMessage = new Label();

    private final DatePicker departureDatePicker = new DatePicker();
    private final TextField departureTimeField = new TextField();
    private final Label weatherPlanMessage = new Label();
    private final ObservableList<Coordinator.WeatherEntry> weatherPlanEntries =
            FXCollections.observableArrayList();

    public HomeView() {
        setStyle("-fx-background-color: linear-gradient(to bottom right, "
                + "#f9fcff 0%, #eef5fc 55%, #e6f0fb 100%);");

        Region topGlow = createGlow(440, "rgba(56,189,248,0.24)");
        StackPane.setAlignment(topGlow, Pos.TOP_RIGHT);
        topGlow.setTranslateX(175);
        topGlow.setTranslateY(-210);

        Region bottomGlow = createGlow(360, "rgba(37,99,235,0.14)");
        StackPane.setAlignment(bottomGlow, Pos.BOTTOM_LEFT);
        bottomGlow.setTranslateX(-150);
        bottomGlow.setTranslateY(170);

        BorderPane shell = new BorderPane();
        shell.setPadding(new Insets(26, 36, 20, 36));

        VBox header = createHeader();
        VBox content = createContent();
        HBox footer = createFooter();

        ScrollPane pageScroller = new ScrollPane(content);
        pageScroller.setFitToWidth(true);
        pageScroller.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        pageScroller.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        pageScroller.setPannable(true);
        pageScroller.setStyle("-fx-background: transparent;"
                + "-fx-background-color: transparent;"
                + "-fx-padding: 0;");

        shell.setTop(header);
        shell.setCenter(pageScroller);
        shell.setBottom(footer);

        BorderPane.setMargin(pageScroller, new Insets(22, 0, 18, 0));
        BorderPane.setMargin(footer, new Insets(14, 2, 0, 2));

        getChildren().addAll(topGlow, bottomGlow, shell);
    }

    private Region createGlow(double size, String color) {
        Region glow = new Region();
        glow.setPrefSize(size, size);
        glow.setMinSize(size, size);
        glow.setMaxSize(size, size);
        glow.setMouseTransparent(true);
        glow.setStyle("-fx-background-radius: 50%;"
                + "-fx-background-color: radial-gradient(center 50% 50%, radius 50%, "
                + color + ", rgba(255,255,255,0));");
        return glow;
    }

    private VBox createHeader() {
        StackPane mark = new StackPane();
        mark.setMinSize(46, 46);
        mark.setPrefSize(46, 46);
        mark.setMaxSize(46, 46);
        mark.setStyle("-fx-background-color: linear-gradient(to bottom right, #0ea5e9, #2563eb);"
                + "-fx-background-radius: 14;"
                + "-fx-effect: dropshadow(gaussian, rgba(37,99,235,0.30), 16, 0.10, 0, 5);");

        Label markLetter = new Label("W");
        markLetter.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 24));
        markLetter.setStyle("-fx-text-fill: white;");
        mark.getChildren().add(markLetter);

        Label appName = new Label("Weather On The Way");
        appName.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 19));
        appName.setStyle("-fx-text-fill: " + COLOR_INK + ";");

        Label tagline = new Label("Route-aware weather planning");
        tagline.setFont(Font.font(FONT_FAMILY, 12));
        tagline.setStyle("-fx-text-fill: " + COLOR_MUTED + ";");

        VBox brandText = new VBox(1, appName, tagline);
        brandText.setAlignment(Pos.CENTER_LEFT);

        HBox brand = new HBox(12, mark, brandText);
        brand.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox status = createStatusBadge();

        HBox headerRow = new HBox(16, brand, spacer, status);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Region divider = new Region();
        divider.setPrefHeight(1);
        divider.setStyle("-fx-background-color: rgba(16,42,67,0.08);");

        VBox header = new VBox(18, headerRow, divider);
        return header;
    }

    private HBox createStatusBadge() {
        Region dot = new Region();
        dot.setMinSize(6, 6);
        dot.setPrefSize(6, 6);
        dot.setMaxSize(6, 6);
        dot.setStyle("-fx-background-color: #38bdf8; -fx-background-radius: 50%;");

        Label text = new Label("EARLY PREVIEW");
        text.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 10));
        text.setStyle("-fx-text-fill: " + COLOR_ACCENT + ";");

        HBox badge = new HBox(7, dot, text);
        badge.setAlignment(Pos.CENTER);
        badge.setPadding(new Insets(6, 12, 6, 12));
        badge.setStyle("-fx-background-color: rgba(37,99,235,0.08);"
                + "-fx-background-radius: 999;"
                + "-fx-border-color: rgba(37,99,235,0.14);"
                + "-fx-border-radius: 999;");
        return badge;
    }

    private VBox createContent() {
        VBox hero = createHero();
        GridPane workspace = createWorkspace();
        VBox weatherPlanCard = createWeatherPlanCard();

        VBox content = new VBox(22, hero, workspace, weatherPlanCard);
        VBox.setVgrow(workspace, Priority.ALWAYS);
        return content;
    }

    private VBox createHero() {
        Region accentLine = new Region();
        accentLine.setMinSize(24, 3);
        accentLine.setPrefSize(24, 3);
        accentLine.setMaxSize(24, 3);
        accentLine.setStyle("-fx-background-color: linear-gradient(to right, #0ea5e9, #2563eb);"
                + "-fx-background-radius: 2;");

        Label eyebrow = new Label("TRIP PLANNING WORKSPACE");
        eyebrow.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 10));
        eyebrow.setStyle("-fx-text-fill: " + COLOR_ACCENT + ";");

        HBox eyebrowRow = new HBox(9, accentLine, eyebrow);
        eyebrowRow.setAlignment(Pos.CENTER_LEFT);

        Label headline = new Label("Plan the route. Know the weather.");
        headline.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 34));
        headline.setStyle("-fx-text-fill: " + COLOR_INK + ";");
        headline.setWrapText(true);
        headline.setMaxWidth(780);

        Label supporting = new Label(
                "Set up a trip, arrange intermediate stops, and see the forecast "
                        + "for every leg of the journey.");
        supporting.setFont(Font.font(FONT_FAMILY, 14));
        supporting.setStyle("-fx-text-fill: " + COLOR_MUTED + ";");
        supporting.setWrapText(true);
        supporting.setMaxWidth(680);

        HBox chips = new HBox(8,
                createChip("Route planning"),
                createChip("Intermediate stops"),
                createChip("Weather outlook"));

        VBox hero = new VBox(10, eyebrowRow, headline, supporting, chips);
        hero.setAlignment(Pos.TOP_LEFT);
        return hero;
    }

    private Label createChip(String text) {
        Label chip = new Label(text);
        chip.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 10));
        chip.setPadding(new Insets(5, 10, 5, 10));
        chip.setStyle("-fx-background-color: rgba(255,255,255,0.70);"
                + "-fx-background-radius: 999;"
                + "-fx-border-color: rgba(37,99,235,0.14);"
                + "-fx-border-radius: 999;"
                + "-fx-text-fill: #3f6f96;");
        return chip;
    }

    private GridPane createWorkspace() {
        VBox tripCard = createTripCard();
        VBox stopsCard = createStopsCard();

        ColumnConstraints tripColumn = new ColumnConstraints();
        tripColumn.setPercentWidth(54);
        tripColumn.setHgrow(Priority.ALWAYS);

        ColumnConstraints stopsColumn = new ColumnConstraints();
        stopsColumn.setPercentWidth(46);
        stopsColumn.setHgrow(Priority.ALWAYS);

        GridPane workspace = new GridPane();
        workspace.setHgap(18);
        workspace.getColumnConstraints().addAll(tripColumn, stopsColumn);
        workspace.add(tripCard, 0, 0);
        workspace.add(stopsCard, 1, 0);
        workspace.setMaxWidth(Double.MAX_VALUE);
        workspace.setMinWidth(0);

        tripCard.setMinWidth(0);
        stopsCard.setMinWidth(0);

        GridPane.setHgrow(tripCard, Priority.ALWAYS);
        GridPane.setVgrow(tripCard, Priority.ALWAYS);
        GridPane.setHgrow(stopsCard, Priority.ALWAYS);
        GridPane.setVgrow(stopsCard, Priority.ALWAYS);
        return workspace;
    }

    private VBox createTripCard() {
        VBox card = createCard();
        HBox header = createCardHeader(
                "01",
                "Trip Creation",
                "Enter the starting city, then add the final destination and travel time.");

        Label startingCityLabel = new Label("Starting city");
        startingCityLabel.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 12));
        startingCityLabel.setStyle("-fx-text-fill: " + COLOR_INK + ";");

        startingCityField.setPromptText("e.g. Saint John");
        startingCityField.setPrefHeight(40);
        startingCityField.setMaxWidth(Double.MAX_VALUE);
        startingCityField.setFont(Font.font(FONT_FAMILY, 14));
        startingCityField.setStyle(INPUT_STYLE);

        Label hint = new Label("This is where the route will start.");
        hint.setFont(Font.font(FONT_FAMILY, 10));
        hint.setStyle("-fx-text-fill: " + COLOR_MUTED + ";");

        GridPane destinationInputs = new GridPane();
        destinationInputs.setHgap(8);
        destinationInputs.setMinWidth(0);

        ColumnConstraints destinationColumn = new ColumnConstraints();
        destinationColumn.setPercentWidth(58);
        destinationColumn.setHgrow(Priority.ALWAYS);

        ColumnConstraints travelColumn = new ColumnConstraints();
        travelColumn.setPercentWidth(42);
        travelColumn.setHgrow(Priority.ALWAYS);

        destinationInputs.getColumnConstraints().addAll(destinationColumn, travelColumn);

        VBox destinationInput = createStopField(
                "Destination city", finalDestinationCityField, "e.g. Halifax");
        Label destinationHint = new Label("This is where the route will end.");
        destinationHint.setFont(Font.font(FONT_FAMILY, 10));
        destinationHint.setStyle("-fx-text-fill: " + COLOR_MUTED + ";");
        destinationHint.setWrapText(true);
        destinationHint.setMaxWidth(Double.MAX_VALUE);
        destinationInput.getChildren().add(destinationHint);

        destinationInputs.add(destinationInput, 0, 0);
        destinationInputs.add(createStopField(
                "Travel (h)", finalTravelDurationField, "2.5"), 1, 0);

        Button addDestinationButton = new Button("Add Destination");
        addDestinationButton.setPrefHeight(38);
        addDestinationButton.setMaxWidth(Double.MAX_VALUE);
        addDestinationButton.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 12));
        addDestinationButton.setStyle(PRIMARY_BUTTON_STYLE);
        addDestinationButton.setOnAction(event -> handleAddDestination());

        finalDestinationMessage.setWrapText(true);
        finalDestinationMessage.setFont(Font.font(FONT_FAMILY, 10));
        finalDestinationMessage.setManaged(false);
        finalDestinationMessage.setVisible(false);

        Button createTripButton = new Button("Create Trip");
        createTripButton.setDefaultButton(true);
        createTripButton.setPrefHeight(40);
        createTripButton.setMaxWidth(Double.MAX_VALUE);
        createTripButton.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 12));
        createTripButton.setStyle(PRIMARY_BUTTON_STYLE);
        createTripButton.setOnAction(event -> handleCreateTrip());

        tripCreationMessage.setWrapText(true);
        tripCreationMessage.setFont(Font.font(FONT_FAMILY, 10));
        tripCreationMessage.setManaged(false);
        tripCreationMessage.setVisible(false);

        VBox form = new VBox(9,
                startingCityLabel, startingCityField, hint,
                destinationInputs,
                addDestinationButton,
                finalDestinationMessage,
                createTripButton,
                tripCreationMessage);
        VBox.setVgrow(form, Priority.ALWAYS);

        card.getChildren().addAll(header, form);
        return card;
    }

    /**
     * Passes the entered starting city and final destination city to the
     * Coordinator. The travel time remains UI-only for now.
     */
    private void handleCreateTrip() {
        String startingCity = startingCityField.getText() == null
                ? ""
                : startingCityField.getText().trim();
        String destinationCity = finalDestinationCityField.getText() == null
                ? ""
                : finalDestinationCityField.getText().trim();

        if (startingCity.isEmpty() || destinationCity.isEmpty()) {
            showTripCreationMessage(
                    "Enter both a starting city and a destination.", true);
            if (startingCity.isEmpty()) {
                startingCityField.requestFocus();
            } else {
                finalDestinationCityField.requestFocus();
            }
            return;
        }

        String coordinatorResponse = coordinator.initTrip(startingCity, destinationCity);
        showTripCreationMessage(coordinatorResponse, false);
    }

    private void showTripCreationMessage(String text, boolean isError) {
        tripCreationMessage.setText(text);
        tripCreationMessage.setManaged(true);
        tripCreationMessage.setVisible(true);
        tripCreationMessage.setStyle("-fx-text-fill: " + (isError ? "#b42318" : COLOR_ACCENT) + ";");
    }

    private VBox createStopsCard() {
        VBox card = createCard();
        HBox header = createCardHeader(
                "02",
                "Stops",
                "Add a city with travel time, then record its stop duration.");

        GridPane inputs = new GridPane();
        inputs.setHgap(8);
        inputs.setMinWidth(0);

        ColumnConstraints cityColumn = new ColumnConstraints();
        cityColumn.setPercentWidth(40);
        cityColumn.setHgrow(Priority.ALWAYS);

        ColumnConstraints travelColumn = new ColumnConstraints();
        travelColumn.setPercentWidth(30);
        travelColumn.setHgrow(Priority.ALWAYS);

        ColumnConstraints stopColumn = new ColumnConstraints();
        stopColumn.setPercentWidth(30);
        stopColumn.setHgrow(Priority.ALWAYS);

        inputs.getColumnConstraints().addAll(cityColumn, travelColumn, stopColumn);
        inputs.add(createStopField("City", stopCityField, "Moncton"), 0, 0);
        inputs.add(createStopField("Travel (h)", travelDurationField, "1.5"), 1, 0);
        inputs.add(createStopField("Stop (min)", stopDurationField, "20"), 2, 0);

        Button addStopButton = new Button("Add Stop");
        addStopButton.setPrefHeight(38);
        addStopButton.setMaxWidth(Double.MAX_VALUE);
        addStopButton.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 12));
        addStopButton.setStyle(PRIMARY_BUTTON_STYLE);
        addStopButton.setOnAction(event -> handleAddStop());

        stopMessage.setWrapText(true);
        stopMessage.setFont(Font.font(FONT_FAMILY, 10));
        stopMessage.setManaged(false);
        stopMessage.setVisible(false);

        ListView<String> stopList = new ListView<>(stopEntries);
        stopList.setPrefHeight(100);
        stopList.setMaxWidth(Double.MAX_VALUE);
        stopList.setPlaceholder(new Label("No stops added yet."));
        stopList.setStyle("-fx-background-color: #f7fafd;"
                + "-fx-background-radius: 10;"
                + "-fx-border-color: #d7e5f2;"
                + "-fx-border-radius: 10;"
                + "-fx-padding: 4;"
                + "-fx-control-inner-background: #f7fafd;");
        VBox.setVgrow(stopList, Priority.ALWAYS);

        VBox form = new VBox(8, inputs, addStopButton, stopMessage);

        card.getChildren().addAll(
                header,
                form,
                stopList,
                createCardNote("Travel duration is UI-only - no approved Coordinator method exists for it."));
        return card;
    }

    private VBox createWeatherPlanCard() {
        VBox card = createCard();
        HBox header = createCardHeader(
                "03",
                "Weather Plan",
                "Choose the departure date and time, then generate the weather plan.");

        GridPane inputs = new GridPane();
        inputs.setHgap(8);
        inputs.setMinWidth(0);

        ColumnConstraints dateColumn = new ColumnConstraints();
        dateColumn.setPercentWidth(50);
        dateColumn.setHgrow(Priority.ALWAYS);

        ColumnConstraints timeColumn = new ColumnConstraints();
        timeColumn.setPercentWidth(50);
        timeColumn.setHgrow(Priority.ALWAYS);

        inputs.getColumnConstraints().addAll(dateColumn, timeColumn);
        inputs.add(createDateField("Departure date", departureDatePicker), 0, 0);
        inputs.add(createStopField(
                "Departure time", departureTimeField, "e.g. 9:00 AM"), 1, 0);

        Button generateButton = new Button("Generate Weather Plan");
        generateButton.setPrefHeight(38);
        generateButton.setMaxWidth(Double.MAX_VALUE);
        generateButton.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 12));
        generateButton.setStyle(PRIMARY_BUTTON_STYLE);
        generateButton.setOnAction(event -> handleGenerateWeatherPlan());

        weatherPlanMessage.setWrapText(true);
        weatherPlanMessage.setFont(Font.font(FONT_FAMILY, 10));
        weatherPlanMessage.setManaged(false);
        weatherPlanMessage.setVisible(false);

        Label resultsLabel = new Label("Weather plan results");
        resultsLabel.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 12));
        resultsLabel.setStyle("-fx-text-fill: " + COLOR_INK + ";");

        TableView<Coordinator.WeatherEntry> resultsTable =
                createWeatherResultsTable();

        VBox form = new VBox(9,
                inputs,
                generateButton,
                weatherPlanMessage,
                resultsLabel,
                resultsTable);

        card.getChildren().addAll(
                header,
                form,
                createCardNote("Weather results come from the Coordinator dummy response - no forecast, arrival-time, or time-zone logic yet."));
        return card;
    }

    private TableView<Coordinator.WeatherEntry> createWeatherResultsTable() {
        TableView<Coordinator.WeatherEntry> table =
                new TableView<>(weatherPlanEntries);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(150);
        table.setMinHeight(120);
        table.setMaxWidth(Double.MAX_VALUE);
        table.setPlaceholder(new Label("Generate a weather plan to see results."));
        table.setStyle("-fx-background-color: #f7fafd;"
                + "-fx-background-radius: 10;"
                + "-fx-border-color: #d7e5f2;"
                + "-fx-border-radius: 10;"
                + "-fx-padding: 4;"
                + "-fx-control-inner-background: #f7fafd;"
                + "-fx-text-background-color: " + COLOR_INK + ";");

        URL tableStylesheet = getClass().getResource("weather-table.css");
        if (tableStylesheet != null) {
            table.getStylesheets().add(tableStylesheet.toExternalForm());
        }

        TableColumn<Coordinator.WeatherEntry, String> cityColumn =
                new TableColumn<>("City");
        cityColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getCityName()));
        cityColumn.setPrefWidth(220);

        TableColumn<Coordinator.WeatherEntry, String> arrivalColumn =
                new TableColumn<>("Arrival time");
        arrivalColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getArrivalTime()));
        arrivalColumn.setPrefWidth(180);

        TableColumn<Coordinator.WeatherEntry, Number> rainColumn =
                new TableColumn<>("Rain chance");
        rainColumn.setCellValueFactory(data ->
                new ReadOnlyIntegerWrapper(data.getValue().getRainChancePercent()));
        rainColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Number value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty || value == null ? null : value.intValue() + "%");
            }
        });
        rainColumn.setPrefWidth(140);

        table.getColumns().add(cityColumn);
        table.getColumns().add(arrivalColumn);
        table.getColumns().add(rainColumn);
        return table;
    }

    private VBox createDateField(String labelText, DatePicker picker) {
        Label label = new Label(labelText);
        label.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 10));
        label.setStyle("-fx-text-fill: " + COLOR_MUTED + ";");

        picker.setPromptText("e.g. 2026-12-15");
        picker.setPrefHeight(34);
        picker.setMinWidth(0);
        picker.setMaxWidth(Double.MAX_VALUE);
        picker.setStyle(INPUT_STYLE);

        VBox box = new VBox(5, label, picker);
        box.setMinWidth(0);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    /**
     * Reads the selected departure date and entered time and sends them to the
     * Coordinator as one start time.
     */
    private void handleGenerateWeatherPlan() {
        LocalDate departureDate = departureDatePicker.getValue();
        String timeText = departureTimeField.getText() == null
                ? ""
                : departureTimeField.getText().trim();

        if (departureDate == null || timeText.isEmpty()) {
            showWeatherPlanMessage(
                    "Choose a departure date and enter a time, e.g. 9:00 AM.", true);
            return;
        }

        LocalTime departureTime;
        try {
            departureTime = LocalTime.parse(
                    timeText.toUpperCase(Locale.US), TIME_FORMAT);
        } catch (DateTimeParseException ex) {
            showWeatherPlanMessage(
                    "Departure time must look like 9:00 AM.", true);
            return;
        }

        LocalDateTime startTime = LocalDateTime.of(departureDate, departureTime);
        List<Coordinator.WeatherEntry> results = coordinator.getForecast(startTime);
        weatherPlanEntries.setAll(results);

        if (results.isEmpty()) {
            showWeatherPlanMessage("No weather results were returned.", true);
        } else {
            showWeatherPlanMessage("Weather plan generated.", false);
        }
    }

    private void showWeatherPlanMessage(String text, boolean isError) {
        weatherPlanMessage.setText(text);
        weatherPlanMessage.setManaged(true);
        weatherPlanMessage.setVisible(true);
        weatherPlanMessage.setStyle(
                "-fx-text-fill: " + (isError ? "#b42318" : COLOR_ACCENT) + ";");
    }

    private VBox createStopField(String labelText, TextField field, String prompt) {
        Label label = new Label(labelText);
        label.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 10));
        label.setStyle("-fx-text-fill: " + COLOR_MUTED + ";");

        field.setPromptText(prompt);
        field.setPrefHeight(34);
        field.setMinWidth(0);
        field.setMaxWidth(Double.MAX_VALUE);
        field.setFont(Font.font(FONT_FAMILY, 12));
        field.setStyle(INPUT_STYLE);

        VBox box = new VBox(5, label, field);
        box.setMinWidth(0);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    /**
     * Reads the entered stop city, travel duration, and stop duration.
     *
     * <p>Only the stop city and stop duration are sent to the Coordinator,
     * matching the ADD STOP sequence. The travel duration is validated and
     * kept in the UI-only stop list because the approved design has no
     * Coordinator method for it.</p>
     */
    private void handleAddStop() {
        String stopCity = stopCityField.getText() == null
                ? ""
                : stopCityField.getText().trim();
        String travelText = travelDurationField.getText() == null
                ? ""
                : travelDurationField.getText().trim();
        String stopText = stopDurationField.getText() == null
                ? ""
                : stopDurationField.getText().trim();

        if (stopCity.isEmpty() || travelText.isEmpty() || stopText.isEmpty()) {
            showStopMessage("Enter a city, travel duration, and stop duration.", true);
            return;
        }

        double travelHours;
        try {
            travelHours = Double.parseDouble(travelText);
        } catch (NumberFormatException ex) {
            showStopMessage("Travel duration must be a number, e.g. 1.5.", true);
            return;
        }

        int stopMinutes;
        try {
            stopMinutes = Integer.parseInt(stopText);
        } catch (NumberFormatException ex) {
            showStopMessage("Stop duration must be a whole number of minutes.", true);
            return;
        }

        if (!Double.isFinite(travelHours) || travelHours <= 0 || stopMinutes < 0) {
            showStopMessage("Travel must be greater than 0 and stop duration cannot be negative.", true);
            return;
        }

        String coordinatorResponse = coordinator.addStop(stopCity, stopMinutes);
        stopEntries.add(stopCity + " | " + travelHours + " h travel | " + stopMinutes + " min stop");
        showStopMessage(coordinatorResponse, false);

        stopCityField.clear();
        travelDurationField.clear();
        stopDurationField.clear();
        stopCityField.requestFocus();
    }

    private void showStopMessage(String text, boolean isError) {
        stopMessage.setText(text);
        stopMessage.setManaged(true);
        stopMessage.setVisible(true);
        stopMessage.setStyle("-fx-text-fill: " + (isError ? "#b42318" : COLOR_ACCENT) + ";");
    }

    /**
     * Validates the final destination city and travel time, then passes both to
     * {@link Coordinator#addCity(String, double)}.
     *
     * <p>The approved ADD CITY sequence includes a time-zone parameter, but time
     * zones are out of scope for this submission, so the time-zone argument is
     * omitted.</p>
     */
    private void handleAddDestination() {
        String destinationCity = finalDestinationCityField.getText() == null
                ? ""
                : finalDestinationCityField.getText().trim();
        String travelText = finalTravelDurationField.getText() == null
                ? ""
                : finalTravelDurationField.getText().trim();

        if (destinationCity.isEmpty() || travelText.isEmpty()) {
            showFinalDestinationMessage(
                    "Enter a destination city and travel duration.", true);
            return;
        }

        double travelHours;
        try {
            travelHours = Double.parseDouble(travelText);
        } catch (NumberFormatException ex) {
            showFinalDestinationMessage(
                    "Travel duration must be a number, e.g. 2.5.", true);
            return;
        }

        if (!Double.isFinite(travelHours) || travelHours <= 0) {
            showFinalDestinationMessage(
                    "Travel duration must be greater than 0.", true);
            return;
        }

        String coordinatorResponse = coordinator.addCity(destinationCity, travelHours);
        showFinalDestinationMessage(coordinatorResponse, false);
    }

    private void showFinalDestinationMessage(String text, boolean isError) {
        finalDestinationMessage.setText(text);
        finalDestinationMessage.setManaged(true);
        finalDestinationMessage.setVisible(true);
        finalDestinationMessage.setStyle(
                "-fx-text-fill: " + (isError ? "#b42318" : COLOR_ACCENT) + ";");
    }

    private VBox createCard() {
        VBox card = new VBox(18);
        card.setPadding(new Insets(22));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMaxHeight(Double.MAX_VALUE);
        card.setStyle(CARD_STYLE);
        return card;
    }

    private HBox createCardHeader(String step, String title, String description) {
        StackPane stepBadge = new StackPane();
        stepBadge.setMinSize(32, 32);
        stepBadge.setPrefSize(32, 32);
        stepBadge.setMaxSize(32, 32);
        stepBadge.setStyle("-fx-background-color: linear-gradient(to bottom right, #e0f2fe, #dbeafe);"
                + "-fx-background-radius: 10;"
                + "-fx-border-color: rgba(37,99,235,0.10);"
                + "-fx-border-radius: 10;");

        Label stepText = new Label(step);
        stepText.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 11));
        stepText.setStyle("-fx-text-fill: " + COLOR_ACCENT + ";");
        stepBadge.getChildren().add(stepText);

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 17));
        titleLabel.setStyle("-fx-text-fill: " + COLOR_INK + ";");

        Label descriptionLabel = new Label(description);
        descriptionLabel.setFont(Font.font(FONT_FAMILY, 11));
        descriptionLabel.setStyle("-fx-text-fill: " + COLOR_MUTED + ";");
        descriptionLabel.setWrapText(true);

        VBox text = new VBox(2, titleLabel, descriptionLabel);
        HBox header = new HBox(11, stepBadge, text);
        header.setAlignment(Pos.TOP_LEFT);
        return header;
    }

    private Label createCardNote(String text) {
        Label note = new Label(text);
        note.setFont(Font.font(FONT_FAMILY, 10));
        note.setStyle("-fx-text-fill: " + COLOR_FAINT + ";");
        note.setWrapText(true);
        note.setMaxWidth(Double.MAX_VALUE);
        return note;
    }

    private HBox createFooter() {
        Label left = new Label("Weather On The Way - CS 2043 Group 4");
        left.setFont(Font.font(FONT_FAMILY, 10));
        left.setStyle("-fx-text-fill: " + COLOR_FAINT + ";");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label right = new Label("JavaFX - BlueJ compatible");
        right.setFont(Font.font(FONT_FAMILY, 10));
        right.setStyle("-fx-text-fill: " + COLOR_FAINT + ";");

        HBox footer = new HBox(10, left, spacer, right);
        footer.setAlignment(Pos.CENTER_LEFT);
        return footer;
    }
}
