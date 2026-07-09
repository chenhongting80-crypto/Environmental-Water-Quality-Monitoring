# Environmental Water Quality Monitoring and Contamination Alert System

This is a Java Maven command-line project that uses object-oriented programming and common data structures with a simple environmental engineering theme.

The program reads water monitoring data from CSV files. It can search stations, show records, detect unsafe water quality, show recent alerts, rank risky stations, and explore a station network with BFS and DFS.

It does not use a database or a frontend. The project keeps the design small and readable.

## CSV Files

The sample files are in the `data` folder:

- `data/stations.csv`
- `data/records.csv`
- `data/network.csv`

The data is not hardcoded in Java. The CLI can load these default files or custom CSV paths.

## Project Structure

```text
src/main/java/com/waterquality
  model    data classes like MonitoringStation and WaterQualityRecord
  csv      reads CSV files with a small DataLoader interface
  service  stores data and runs most data structure examples
  graph    adjacency list, BFS, and DFS
  tree     region/watershed/station tree
  cli      menu shown in the terminal
```

## Interfaces

The project uses two interfaces:

- `DataLoader`
  - Location: `src/main/java/com/waterquality/csv/DataLoader.java`
  - Implementation: `CsvLoader`
  - Why it exists: it makes the CSV loading job clear without adding extra layers.
- `RiskScorer`
  - Location: `src/main/java/com/waterquality/service/RiskScorer.java`
  - Implementation: `SimpleRiskScorer`
  - Why it exists: it keeps the risk score formula separate from the ranking code.

There are no factories, managers, abstract classes, or framework-style patterns.

## Data Structures Used

Most examples are in:

`src/main/java/com/waterquality/service/WaterQualityService.java`

- `HashMap<String, MonitoringStation> stationMap`
  - Used to search for a station by station ID.
  - CLI option 4.
- `HashMap<String, List<WaterQualityRecord>> recordsByStation`
  - Used to group many records under one station.
  - CLI option 5.
- `Queue<Alert> recentAlerts`
  - Used to remember recent alerts in order.
  - CLI options 6 and 7.
- `PriorityQueue<StationRisk>`
  - Used to print the highest risk stations first.
  - CLI option 8.
- Sorting
  - Used to sort stations by ID.
  - Used to sort records by newest date first.
  - CLI option 3 shows station sorting.

Graph code is in:

`src/main/java/com/waterquality/graph/StationGraph.java`

- `HashMap<String, List<String>> adjacencyList`
  - This is the graph.
- BFS
  - Uses a `Queue`.
  - Shows a possible contamination spread order.
  - CLI option 9.
- DFS
  - Uses recursion.
  - Shows a connected network traversal.
  - CLI option 10.

Tree code is in:

`src/main/java/com/waterquality/tree/RegionTree.java`

- Region/watershed/station tree
  - Shows `Root -> Region -> Watershed -> Station`.
  - CLI option 11.

## Water Quality Rules

The program creates an alert when:

- E. coli is greater than `0` for drinking water.
- E. coli is greater than `100`.
- Turbidity is greater than `5`.
- Nitrate is greater than `10`.
- pH is below `6.5` or above `8.5`.

## Limitations

- Data is stored in CSV files only.
- There is no database.
- There is no graphical user interface.
- The water-quality thresholds are simplified.

## How to Run

```bash
mvn clean compile
mvn exec:java
```

## How to Run Tests

```bash
mvn test
```

## CLI Example

A typical run is to load data first, then view stations or records, detect unsafe readings, check recent alerts or high-risk stations, and explore the station network or region/watershed tree.

```text
1. Load default data
3. Show all stations
4. Search station by ID
   ST-001
6. Detect unsafe records
7. Show recent alerts
8. Show top high-risk stations
   3
9. Run BFS contamination spread
   ST-001
10. Run DFS network traversal
   ST-001
11. Show region/watershed tree
12. Exit
```

## Design Summary

The project keeps the data flow straightforward:

CSV files provide the input data. A `HashMap` finds stations by ID, another `HashMap` groups records by station, a `Queue` stores recent alerts, and a `PriorityQueue` ranks higher-risk stations. The station network is stored as an adjacency-list graph, with BFS for contamination spread order and DFS for network traversal. A small tree organizes stations by region and watershed.

The code stays focused on Java classes, file input, collections, and basic algorithms.
