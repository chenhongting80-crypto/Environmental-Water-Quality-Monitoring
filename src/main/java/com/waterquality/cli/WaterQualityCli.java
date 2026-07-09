package com.waterquality.cli;

import com.waterquality.model.Alert;
import com.waterquality.service.WaterQualityService;

import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class WaterQualityCli {
    private static final Path DEFAULT_STATIONS = Path.of("data", "stations.csv");
    private static final Path DEFAULT_RECORDS = Path.of("data", "records.csv");
    private static final Path DEFAULT_NETWORK = Path.of("data", "network.csv");

    private final WaterQualityService service = new WaterQualityService();
    private final Scanner scanner;

    public WaterQualityCli(Scanner scanner) {
        this.scanner = scanner;
    }

    public static void main(String[] args) {
        new WaterQualityCli(new Scanner(System.in)).run();
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                running = handleChoice(choice);
            } catch (Exception exception) {
                System.out.println("Error: " + exception.getMessage());
            }
            System.out.println();
        }
    }

    private boolean handleChoice(String choice) throws Exception {
        switch (choice) {
            case "1" -> loadDefaultData();
            case "2" -> loadCustomData();
            case "3" -> showAllStations();
            case "4" -> searchStation();
            case "5" -> showRecordsForStation();
            case "6" -> showUnsafeRecords();
            case "7" -> showRecentAlerts();
            case "8" -> showTopHighRiskStations();
            case "9" -> runBfs();
            case "10" -> runDfs();
            case "11" -> showRegionTree();
            case "12" -> {
                System.out.println("Goodbye.");
                return false;
            }
            default -> System.out.println("Choose a number from 1 to 12.");
        }
        return true;
    }

    private void loadDefaultData() throws Exception {
        printOptionHeader(
                "Option 1: Load Default Data",
                "Loading sample station, record, and network files from the data folder."
        );
        service.loadData(DEFAULT_STATIONS, DEFAULT_RECORDS, DEFAULT_NETWORK);
        System.out.println("Result: Default data loaded from /data.");
    }

    private void loadCustomData() throws Exception {
        printOptionHeader(
                "Option 2: Load Custom CSV Files",
                "Enter custom CSV paths for stations, records, and network connections."
        );

        System.out.print("Stations CSV path: ");
        Path stations = Path.of(scanner.nextLine().trim());

        System.out.print("Records CSV path: ");
        Path records = Path.of(scanner.nextLine().trim());

        System.out.print("Network CSV path: ");
        Path network = Path.of(scanner.nextLine().trim());

        service.loadData(stations, records, network);
        System.out.println("Result: Custom CSV files loaded.");
    }

    private void showAllStations() {
        printOptionHeader(
                "Option 3: Show All Stations",
                "Showing all monitoring stations currently loaded."
        );

        System.out.println("Result:");
        service.getAllStationsSorted().forEach(System.out::println);
    }

    private void searchStation() {
        printOptionHeader(
                "Option 4: Search Station by ID",
                "Searching for one monitoring station by station ID."
        );

        System.out.print("Station ID: ");
        String stationId = scanner.nextLine().trim();

        System.out.println("Searching for: " + stationId);
        if (service.findStation(stationId) == null) {
            System.out.println("Result: Station not found.");
        } else {
            System.out.println("Result: " + service.findStation(stationId));
        }
    }

    private void showRecordsForStation() {
        printOptionHeader(
                "Option 5: Show Records for a Station",
                "Showing water quality records for the selected station."
        );

        System.out.print("Station ID: ");
        String stationId = scanner.nextLine().trim();

        System.out.println("Station: " + stationId);
        System.out.println("Result:");
        service.getRecordsForStation(stationId).forEach(System.out::println);
    }

    private void showUnsafeRecords() {
        printOptionHeader(
                "Option 6: Detect Unsafe Records",
                "Checking water quality records against the safety thresholds."
        );

        List<Alert> alerts = service.findUnsafeRecords();

        if (alerts.isEmpty()) {
            System.out.println("Result: No unsafe records found.");
        } else {
            System.out.println("Result:");
            alerts.forEach(System.out::println);
        }
    }

    private void showRecentAlerts() {
        printOptionHeader(
                "Option 7: Show Recent Alerts",
                "Showing alerts saved from the latest unsafe record check."
        );

        List<Alert> alerts = service.getRecentAlerts();

        if (alerts.isEmpty()) {
            System.out.println("Result: No recent alerts. Run option 6 first.");
        } else {
            System.out.println("Result:");
            alerts.forEach(System.out::println);
        }
    }

    private void showTopHighRiskStations() {
        printOptionHeader(
                "Option 8: Show Top High-Risk Stations",
                "Ranking stations by total risk score."
        );

        System.out.print("How many stations? ");
        int limit = Integer.parseInt(scanner.nextLine().trim());

        System.out.println("Number requested: " + limit);
        System.out.println("Result:");
        service.getTopRiskStations(limit).forEach(System.out::println);
    }

    private void runBfs() {
        printOptionHeader(
                "Option 9: BFS Contamination Spread",
                "Showing a possible spread order through connected stations."
        );

        System.out.print("Start station ID: ");
        String stationId = scanner.nextLine().trim();

        System.out.println("Starting station: " + stationId);
        System.out.println("Result: " + service.runBfs(stationId));
    }

    private void runDfs() {
        printOptionHeader(
                "Option 10: DFS Network Traversal",
                "Showing one traversal path through connected stations."
        );

        System.out.print("Start station ID: ");
        String stationId = scanner.nextLine().trim();

        System.out.println("Starting station: " + stationId);
        System.out.println("Result: " + service.runDfs(stationId));
    }

    private void showRegionTree() {
        printOptionHeader(
                "Option 11: Show Region/Watershed Tree",
                "Showing stations grouped by region and watershed."
        );

        System.out.println("Result:");
        System.out.print(service.makeRegionTreeText());
    }

    private void printOptionHeader(String title, String description) {
        System.out.println(title);
        System.out.println(description);
    }

    private void printMenu() {
        System.out.println("Environmental Water Quality Monitoring and Contamination Alert System");
        System.out.println("1. Load default data");
        System.out.println("2. Load custom CSV files");
        System.out.println("3. Show all stations");
        System.out.println("4. Search station by ID");
        System.out.println("5. Show records for a station");
        System.out.println("6. Detect unsafe records");
        System.out.println("7. Show recent alerts");
        System.out.println("8. Show top high-risk stations");
        System.out.println("9. Run BFS contamination spread");
        System.out.println("10. Run DFS network traversal");
        System.out.println("11. Show region/watershed tree");
        System.out.println("12. Exit");
        System.out.print("Select an option: ");
    }
}