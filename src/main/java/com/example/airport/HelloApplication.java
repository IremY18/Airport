package com.example.airport;

import com.example.airport.model.*;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class HelloApplication extends Application {

    private final AirportSystem airport = new AirportSystem();

    private final VBox passengerBox = new VBox(8);
    private final VBox queueBox = new VBox(8);
    private final VBox stackBox = new VBox(8);
    private final Label passengerTitle = new Label();
    private final Label queueTitle = new Label();
    private final Label stackTitle = new Label();
    private final Label statusLabel = new Label("Welcome!");
    private final Set<String> seenCards = new HashSet<>();

    // Seat map
    private final VBox seatMapBox = new VBox(10);
    private final ComboBox<String> flightBox = new ComboBox<>();
    private final Label seatInfo = new Label();
    private boolean updatingFlights = false;
    private static final int ROWS = 10;
    private static final String COLS = "ABCDEF";

    private VBox controls;

    @Override
    public void start(Stage stage) {
        loadSampleData();

        // ---- Header ----
        Label title = new Label("✈  Airport Management System");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label subtitle = new Label("Passengers (Linked List)  •  Boarding Queue (FIFO)  •  Boarding Records (LIFO)");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #ffd6da;");
        HBox header = new HBox(new VBox(2, title, subtitle));
        header.setPadding(new Insets(18, 20, 18, 20));
        header.setStyle("-fx-background-color: linear-gradient(to right, #8e0e1a, #c8102e);");

        // ---- Three main panels ----
        VBox queuePanel = makePanel(queueTitle, queueBox);
        VBox passengerPanel = makePanel(passengerTitle, passengerBox);
        VBox stackPanel = makePanel(stackTitle, stackBox);
        HBox center = new HBox(15, queuePanel, passengerPanel, stackPanel);
        center.setPadding(new Insets(15));

        // ---- Add passenger row ----
        TextField idField = new TextField();
        idField.setPromptText("ID");
        idField.setPrefWidth(70);
        TextField nameField = new TextField();
        nameField.setPromptText("Full name");
        TextField flightField = new TextField();
        flightField.setPromptText("Flight (TK90)");
        flightField.setPrefWidth(110);
        ComboBox<String> classBox = new ComboBox<>();
        classBox.getItems().addAll("First", "Business", "Economy");
        classBox.setValue("Economy");
        Button addPassengerBtn = new Button("Add Passenger");
        HBox row1 = new HBox(8, new Label("Passenger:"), idField, nameField, flightField, classBox, addPassengerBtn);
        row1.setAlignment(Pos.CENTER_LEFT);

        // ---- Boarding request row ----
        TextField reqIdField = new TextField();
        reqIdField.setPromptText("Passenger ID");
        reqIdField.setPrefWidth(100);
        TextField reqFlightField = new TextField();
        reqFlightField.setPromptText("Flight");
        reqFlightField.setPrefWidth(110);
        Button addRequestBtn = new Button("Add Request");
        HBox row2 = new HBox(8, new Label("Boarding request:"), reqIdField, reqFlightField, addRequestBtn);
        row2.setAlignment(Pos.CENTER_LEFT);

        // ---- Action buttons ----
        Button sortBtn = new Button("Sort by Ticket Class (animated)");
        Button processBtn = new Button("Process Next Request");
        Button undoBtn = new Button("Undo Last Boarding (pop)");
        HBox row3 = new HBox(8, sortBtn, processBtn, undoBtn);

        styleButton(addPassengerBtn, true);
        styleButton(addRequestBtn, true);
        styleButton(sortBtn, true);
        styleButton(processBtn, true);
        styleButton(undoBtn, false);

        controls = new VBox(10, row1, row2, row3);
        controls.setPadding(new Insets(14));
        controls.setStyle("-fx-background-color: white; -fx-background-radius: 12;");
        VBox.setMargin(controls, new Insets(0, 15, 15, 15));

        statusLabel.setMaxWidth(Double.MAX_VALUE);
        statusLabel.setStyle("-fx-background-color: #c8102e; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 20 10 20;");

        // ---- Button actions ----
        addPassengerBtn.setOnAction(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                String name = nameField.getText().trim();
                String flight = flightField.getText().trim();
                String cls = classBox.getValue();
                if (name.isEmpty() || flight.isEmpty()) {
                    statusLabel.setText("Name and flight fields cannot be empty.");
                    return;
                }
                if (airport.findPassenger(id) != null) {
                    statusLabel.setText("A passenger with this ID already exists.");
                    return;
                }
                int group = switch (cls) {
                    case "First" -> 1;
                    case "Business" -> 2;
                    default -> 3;
                };
                airport.addPassenger(new Passenger(id, name, flight, cls, group));
                statusLabel.setText(name + " was added to the list.");
                idField.clear();
                nameField.clear();
                flightField.clear();
                refresh();
            } catch (NumberFormatException ex) {
                statusLabel.setText("ID must be a number.");
            }
        });

        addRequestBtn.setOnAction(e -> {
            try {
                int id = Integer.parseInt(reqIdField.getText().trim());
                String flight = reqFlightField.getText().trim();
                if (flight.isEmpty()) {
                    statusLabel.setText("Flight field cannot be empty.");
                    return;
                }
                airport.addBoardingRequest(new BoardingRequest(id, flight, System.currentTimeMillis()));
                statusLabel.setText("Boarding request added to the queue.");
                reqIdField.clear();
                reqFlightField.clear();
                refresh();
            } catch (NumberFormatException ex) {
                statusLabel.setText("Passenger ID must be a number.");
            }
        });

        processBtn.setOnAction(e -> {
            statusLabel.setText(airport.processNextRequest());
            refresh();
        });

        undoBtn.setOnAction(e -> {
            statusLabel.setText(airport.undoLastBoarding());
            refresh();
        });

        sortBtn.setOnAction(e -> animateSort());

        // ---- View switching (Management / Seat Map) ----
        VBox seatView = buildSeatView();
        StackPane content = new StackPane(center, seatView);
        VBox.setVgrow(content, Priority.ALWAYS);

        Button manageNavBtn = new Button("Management");
        Button seatNavBtn = new Button("✈  Seat Map");
        manageNavBtn.setOnAction(e -> switchView(false, center, seatView, manageNavBtn, seatNavBtn));
        seatNavBtn.setOnAction(e -> switchView(true, center, seatView, manageNavBtn, seatNavBtn));
        HBox nav = new HBox(8, manageNavBtn, seatNavBtn);
        nav.setPadding(new Insets(12, 15, 0, 15));
        switchView(false, center, seatView, manageNavBtn, seatNavBtn);

        // ---- Scene ----
        VBox root = new VBox(header, nav, content, controls, statusLabel);
        root.setStyle("-fx-background-color: #f4f4f6;");
        refresh();

        stage.setTitle("Airport Management System");
        stage.setScene(new Scene(root, 1150, 780));
        stage.show();
    }

    // ================== Refreshing the screen ==================

    private void refresh() {
        showPassengers(airport.getPassengers(), -1, -1);
        showQueue();
        showStack();
        refreshFlights();
        showSeatMap();
    }

    private void showPassengers(Passenger[] list, int hi1, int hi2) {
        passengerTitle.setText("Passenger List (" + list.length + ")");
        passengerBox.getChildren().clear();
        if (list.length == 0) {
            passengerBox.getChildren().add(new Label("(list is empty)"));
        }
        for (int i = 0; i < list.length; i++) {
            Passenger p = list[i];
            VBox c = card(
                    p.getName() + "  (" + p.getTicketClass() + ")",
                    "ID: " + p.getPassengerID() + "  |  Flight: " + p.getFlightNumber() + "  |  Group: " + p.getBoardingGroup(),
                    classColor(p.getTicketClass()),
                    i == hi1 || i == hi2);
            fadeInIfNew(c, "P" + p.getPassengerID());
            passengerBox.getChildren().add(c);
        }
    }

    private void showQueue() {
        BoardingRequest[] reqs = airport.getRequests();
        queueTitle.setText("Boarding Queue (" + reqs.length + ")");
        queueBox.getChildren().clear();
        if (reqs.length == 0) {
            queueBox.getChildren().add(new Label("(queue is empty)"));
        }
        for (int i = 0; i < reqs.length; i++) {
            BoardingRequest r = reqs[i];
            String head = (i == 0 ? "▶ NEXT  " : "") + "Passenger ID: " + r.getPassengerID();
            VBox c = card(head, "Flight: " + r.getFlightNumber(), "#c8102e", i == 0);
            fadeInIfNew(c, "Q" + System.identityHashCode(r));
            queueBox.getChildren().add(c);
        }
    }

    private void showStack() {
        BoardingRecord[] recs = airport.getRecords();
        stackTitle.setText("Boarding Records (" + recs.length + ")");
        stackBox.getChildren().clear();
        if (recs.length == 0) {
            stackBox.getChildren().add(new Label("(stack is empty)"));
        }
        for (int i = 0; i < recs.length; i++) {
            BoardingRecord r = recs[i];
            String head = (i == 0 ? "▲ TOP  " : "") + "Passenger ID: " + r.getPassengerID();
            VBox c = card(head, "Flight: " + r.getFlightNumber(), "#8e0e1a", i == 0);
            fadeInIfNew(c, "S" + System.identityHashCode(r));
            stackBox.getChildren().add(c);
        }
    }

    // ================== Sorting animation ==================

    private void animateSort() {
        Passenger[] arr = airport.getPassengers();
        List<Passenger[]> frames = new ArrayList<>();
        List<int[]> marks = new ArrayList<>();

        // Same bubble sort logic, but every swap is recorded as a "frame"
        boolean swapped;
        do {
            swapped = false;
            for (int i = 0; i < arr.length - 1; i++) {
                if (priority(arr[i].getTicketClass()) > priority(arr[i + 1].getTicketClass())) {
                    Passenger temp = arr[i];
                    arr[i] = arr[i + 1];
                    arr[i + 1] = temp;
                    swapped = true;
                    frames.add(arr.clone());
                    marks.add(new int[]{i, i + 1});
                }
            }
        } while (swapped);

        if (frames.isEmpty()) {
            statusLabel.setText("The list is already sorted.");
            return;
        }

        controls.setDisable(true);
        statusLabel.setText("Sorting...");

        Timeline timeline = new Timeline();
        for (int f = 0; f < frames.size(); f++) {
            final int idx = f;
            timeline.getKeyFrames().add(new KeyFrame(Duration.millis(500.0 * (f + 1)),
                    e -> showPassengers(frames.get(idx), marks.get(idx)[0], marks.get(idx)[1])));
        }
        timeline.setOnFinished(e -> {
            airport.sortPassengersByTicketClass(); // sort the real list with your own method
            controls.setDisable(false);
            refresh();
            statusLabel.setText("Sorting complete (" + frames.size() + " swaps).");
        });
        timeline.play();
    }

    // ================== Seat map ==================

    private void switchView(boolean showSeats, Region manageView, Region seatView, Button manageBtn, Button seatBtn) {
        manageView.setVisible(!showSeats);
        manageView.setManaged(!showSeats);
        seatView.setVisible(showSeats);
        seatView.setManaged(showSeats);
        styleButton(manageBtn, !showSeats);
        styleButton(seatBtn, showSeats);
    }

    private VBox buildSeatView() {
        Label title = new Label("Aircraft Seats");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #c8102e;");
        flightBox.setPromptText("Select flight");
        flightBox.setOnAction(e -> {
            if (!updatingFlights) showSeatMap();
        });
        seatInfo.setStyle("-fx-font-weight: bold; -fx-text-fill: #444;");
        HBox top = new HBox(10, title, new Label("Flight:"), flightBox, seatInfo);
        top.setAlignment(Pos.CENTER_LEFT);

        HBox legend = new HBox(14,
                legendItem("First", "#8e0e1a"),
                legendItem("Business", "#e63946"),
                legendItem("Economy", "#f2a1a8"),
                legendItem("Empty seat", "white"));
        legend.setAlignment(Pos.CENTER_LEFT);

        seatMapBox.setAlignment(Pos.TOP_CENTER);
        seatMapBox.setFillWidth(false);
        seatMapBox.setPadding(new Insets(10));
        ScrollPane scroll = new ScrollPane(seatMapBox);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox panel = new VBox(12, top, legend, scroll);
        panel.setPadding(new Insets(14));
        panel.setStyle("-fx-background-color: white; -fx-background-radius: 12; "
                + "-fx-border-color: #c8102e transparent transparent transparent; -fx-border-width: 5 0 0 0; "
                + "-fx-border-radius: 12 12 0 0; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 12, 0, 0, 3);");
        VBox.setVgrow(panel, Priority.ALWAYS);

        VBox wrapper = new VBox(panel);
        wrapper.setPadding(new Insets(15));
        return wrapper;
    }

    private HBox legendItem(String text, String color) {
        Region box = new Region();
        box.setPrefSize(16, 16);
        box.setMinSize(16, 16);
        box.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 4; "
                + "-fx-border-color: #cfcfd6; -fx-border-radius: 4;");
        HBox item = new HBox(6, box, new Label(text));
        item.setAlignment(Pos.CENTER_LEFT);
        return item;
    }

    // Collects the flight list from passengers, requests and records
    private void refreshFlights() {
        Set<String> flights = new TreeSet<>();
        for (Passenger p : airport.getPassengers()) flights.add(p.getFlightNumber().trim());
        for (BoardingRequest r : airport.getRequests()) flights.add(r.getFlightNumber().trim());
        for (BoardingRecord r : airport.getRecords()) flights.add(r.getFlightNumber().trim());

        String current = flightBox.getValue();
        updatingFlights = true;
        flightBox.getItems().setAll(flights);
        if (current != null && flights.contains(current)) {
            flightBox.setValue(current);
        } else if (!flights.isEmpty()) {
            flightBox.setValue(flights.iterator().next());
        } else {
            flightBox.setValue(null);
        }
        updatingFlights = false;
    }

    private void showSeatMap() {
        seatMapBox.getChildren().clear();
        String flight = flightBox.getValue();
        if (flight == null) {
            seatInfo.setText("");
            seatMapBox.getChildren().add(new Label("Select a flight to see its seats."));
            return;
        }

        int[] stats = new int[2]; // [0] = boarded passengers, [1] = passengers who got a seat
        Passenger[][] seats = buildSeats(flight, stats);

        GridPane grid = new GridPane();
        grid.setHgap(6);
        grid.setVgap(6);
        grid.setAlignment(Pos.CENTER);
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < 6; col++) {
                int gridCol = col < 3 ? col : col + 1; // column 3 is the aisle
                String code = (row + 1) + "" + COLS.charAt(col);
                grid.add(seatNode(seats[row][col], code, row), gridCol, row);
            }
            Label rowNo = new Label(String.valueOf(row + 1));
            rowNo.setPrefWidth(30);
            rowNo.setMinWidth(30);
            rowNo.setAlignment(Pos.CENTER);
            rowNo.setStyle("-fx-text-fill: #999; -fx-font-size: 11px;");
            grid.add(rowNo, 3, row);
        }

        Label cockpit = new Label("✈  COCKPIT");
        cockpit.setStyle("-fx-text-fill: #c8102e; -fx-font-weight: bold; -fx-font-size: 12px;");
        VBox fuselage = new VBox(14, cockpit, grid);
        fuselage.setAlignment(Pos.TOP_CENTER);
        fuselage.setPadding(new Insets(25, 35, 20, 35));
        fuselage.setStyle("-fx-background-color: #fff5f5; -fx-background-radius: 120 120 30 30; "
                + "-fx-border-color: #c8102e; -fx-border-width: 2; -fx-border-radius: 120 120 30 30;");
        seatMapBox.getChildren().add(fuselage);

        String info = "Occupied: " + stats[1] + " / " + (ROWS * 6);
        if (stats[0] > stats[1]) {
            info += "   ⚠ " + (stats[0] - stats[1]) + " passenger(s) could not get a seat";
        }
        seatInfo.setText(info);
    }

    // Seats are calculated from the stack records (the oldest record sits first)
    private Passenger[][] buildSeats(String flight, int[] stats) {
        Passenger[][] seats = new Passenger[ROWS][6];
        BoardingRecord[] recs = airport.getRecords(); // index 0 = top of the stack
        Set<Integer> done = new HashSet<>();

        for (int i = recs.length - 1; i >= 0; i--) {
            BoardingRecord r = recs[i];
            if (!r.getFlightNumber().trim().equalsIgnoreCase(flight)) continue;
            if (!done.add(r.getPassengerID())) continue; // the same passenger must not sit twice
            Passenger p = airport.findPassenger(r.getPassengerID());
            if (p == null) continue;

            stats[0]++;
            int[] zone = zoneRows(p.getTicketClass());
            boolean placed = false;
            for (int row = zone[0]; row <= zone[1] && !placed; row++) {
                for (int col = 0; col < 6 && !placed; col++) {
                    if (seats[row][col] == null) {
                        seats[row][col] = p;
                        placed = true;
                        stats[1]++;
                    }
                }
            }
        }
        return seats;
    }

    private int[] zoneRows(String ticketClass) {
        if (ticketClass.equalsIgnoreCase("First")) return new int[]{0, 1};
        if (ticketClass.equalsIgnoreCase("Business")) return new int[]{2, 4};
        return new int[]{5, 9};
    }

    private String zoneColor(int row) {
        if (row <= 1) return classColor("First");
        if (row <= 4) return classColor("Business");
        return classColor("Economy");
    }

    private Label seatNode(Passenger p, String code, int row) {
        String base = "-fx-background-radius: 6; -fx-border-radius: 6; -fx-alignment: center;";
        Label l;
        if (p == null) {
            l = new Label(code);
            l.setStyle("-fx-background-color: white; -fx-border-color: " + zoneColor(row)
                    + "; -fx-border-width: 2; -fx-text-fill: #999; -fx-font-size: 11px; " + base);
            Tooltip.install(l, new Tooltip(code + " - empty"));
        } else {
            l = new Label(initials(p.getName()));
            boolean dark = p.getTicketClass().equalsIgnoreCase("First")
                    || p.getTicketClass().equalsIgnoreCase("Business");
            l.setStyle("-fx-background-color: " + classColor(p.getTicketClass())
                    + "; -fx-text-fill: " + (dark ? "white" : "#5a1a20")
                    + "; -fx-font-weight: bold; "
                    + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 4, 0, 0, 1); " + base);
            Tooltip.install(l, new Tooltip(code + " - " + p.getName() + " (" + p.getTicketClass() + ")"));
        }
        l.setPrefSize(44, 40);
        l.setMinSize(44, 40);
        return l;
    }

    private String initials(String name) {
        String[] parts = name.trim().split("\\s+");
        String s = parts[0].substring(0, 1);
        if (parts.length > 1) s += parts[parts.length - 1].substring(0, 1);
        return s.toUpperCase(java.util.Locale.forLanguageTag("tr"));
    }

    // ================== Helper methods ==================

    private int priority(String ticketClass) {
        if (ticketClass.equalsIgnoreCase("First")) return 1;
        if (ticketClass.equalsIgnoreCase("Business")) return 2;
        if (ticketClass.equalsIgnoreCase("Economy")) return 3;
        return 999;
    }

    private String classColor(String ticketClass) {
        if (ticketClass.equalsIgnoreCase("First")) return "#8e0e1a";
        if (ticketClass.equalsIgnoreCase("Business")) return "#e63946";
        return "#f2a1a8";
    }

    private VBox card(String line1, String line2, String stripe, boolean highlight) {
        Label a = new Label(line1);
        a.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #222;");
        Label b = new Label(line2);
        b.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");
        VBox box = new VBox(3, a, b);
        box.setPadding(new Insets(10, 12, 10, 12));
        String bg = highlight ? "#ffecee" : "white";
        String edge = highlight ? "#c8102e" : "#e3e3e8";
        box.setStyle("-fx-background-color: " + bg + "; -fx-background-radius: 8; -fx-border-radius: 8; "
                + "-fx-border-width: 1 1 1 6; -fx-border-color: " + edge + " " + edge + " " + edge + " " + stripe + "; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 6, 0, 0, 2);");
        return box;
    }

    // Only cards that appear for the first time fade in
    private void fadeInIfNew(VBox box, String key) {
        if (seenCards.add(key)) {
            box.setOpacity(0);
            FadeTransition ft = new FadeTransition(Duration.millis(500), box);
            ft.setFromValue(0);
            ft.setToValue(1);
            ft.play();
        }
    }

    private VBox makePanel(Label titleLabel, VBox content) {
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #c8102e;");
        content.setPadding(new Insets(5));
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        VBox panel = new VBox(10, titleLabel, scroll);
        panel.setPadding(new Insets(14));
        panel.setPrefWidth(340);
        panel.setStyle("-fx-background-color: white; -fx-background-radius: 12; "
                + "-fx-border-color: #c8102e transparent transparent transparent; -fx-border-width: 5 0 0 0; "
                + "-fx-border-radius: 12 12 0 0; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 12, 0, 0, 3);");
        HBox.setHgrow(panel, Priority.ALWAYS);
        return panel;
    }

    private void styleButton(Button b, boolean filled) {
        String common = "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 8 14 8 14;";
        String normal = filled
                ? "-fx-background-color: #c8102e; -fx-text-fill: white;"
                : "-fx-background-color: white; -fx-text-fill: #c8102e; -fx-border-color: #c8102e; -fx-border-radius: 6;";
        String hover = filled
                ? "-fx-background-color: #8e0e1a; -fx-text-fill: white;"
                : "-fx-background-color: #ffecee; -fx-text-fill: #c8102e; -fx-border-color: #c8102e; -fx-border-radius: 6;";
        b.setStyle(normal + common);
        b.setOnMouseEntered(e -> b.setStyle(hover + common));
        b.setOnMouseExited(e -> b.setStyle(normal + common));
    }

    private void loadSampleData() {
        airport.addPassenger(new Passenger(101, "Gülay Yılmaz", "TK90", "First", 1));
        airport.addPassenger(new Passenger(102, "Koray Yılmaz", "TK90", "First", 1));
        airport.addPassenger(new Passenger(103, "Jensen Ackles", "TK90", "Economy", 3));
        airport.addPassenger(new Passenger(104, "John Smith", "TK90", "Business", 2));
        airport.addPassenger(new Passenger(105, "Maria Garcia", "TK90", "Economy", 3));
        airport.addPassenger(new Passenger(106, "Lucas Müller", "TK90", "Economy", 3));
        airport.addPassenger(new Passenger(107, "Sophie Martin", "TK90", "Business", 2));
        airport.addPassenger(new Passenger(108, "Zeynep Arslan", "TK78", "First", 1));

        // Two passengers have already boarded
        airport.addBoardingRecord(new BoardingRecord(101, "TK90", System.currentTimeMillis()));
        airport.addBoardingRecord(new BoardingRecord(104, "TK90", System.currentTimeMillis()));

        // Waiting in the queue
        airport.addBoardingRequest(new BoardingRequest(103, "TK90", System.currentTimeMillis()));
        airport.addBoardingRequest(new BoardingRequest(105, "TK90", System.currentTimeMillis()));
        airport.addBoardingRequest(new BoardingRequest(102, "TK90", System.currentTimeMillis()));
        airport.addBoardingRequest(new BoardingRequest(107, "TK90", System.currentTimeMillis()));
    }

    public static void main(String[] args) {
        launch();
    }
}
