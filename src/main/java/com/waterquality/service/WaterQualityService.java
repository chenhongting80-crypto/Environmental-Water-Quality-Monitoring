package com.waterquality.service;

import com.waterquality.csv.CsvLoader;
import com.waterquality.csv.DataLoader;
import com.waterquality.graph.StationGraph;
import com.waterquality.model.Alert;
import com.waterquality.model.MonitoringStation;
import com.waterquality.model.WaterQualityRecord;
import com.waterquality.model.WaterUse;
import com.waterquality.tree.RegionTree;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;

public class WaterQualityService {
    private static final int MAX_RECENT_ALERTS = 20;

    private final DataLoader dataLoader = new CsvLoader();

    // RiskScorer keeps the risk score formula separate from the HashMap and Queue code.
    private final RiskScorer riskScorer = new SimpleRiskScorer();

    // Key = station ID, Value = station object.
    private final HashMap<String, MonitoringStation> stationMap = new HashMap<>();

    // Key = station ID, Value = all records for that station.
    private final HashMap<String, List<WaterQualityRecord>> recordsByStation = new HashMap<>();

    // Alerts are added at the back and removed from the front.
    private final Queue<Alert> recentAlerts = new ArrayDeque<>();

    private StationGraph graph = new StationGraph();

    public void loadData(Path stationsFile, Path recordsFile, Path networkFile) throws IOException {
        stationMap.clear();
        recordsByStation.clear();
        recentAlerts.clear();
        graph = new StationGraph();

        loadStations(stationsFile);
        loadRecords(recordsFile);
        loadConnections(networkFile);
    }

    private void loadStations(Path stationsFile) throws IOException {
        List<MonitoringStation> stations = dataLoader.loadStations(stationsFile);

        for (MonitoringStation station : stations) {
            stationMap.put(station.getStationId(), station);
            graph.addStation(station.getStationId());
        }
    }

    private void loadRecords(Path recordsFile) throws IOException {
        List<WaterQualityRecord> records = dataLoader.loadRecords(recordsFile);

        for (WaterQualityRecord record : records) {
            String stationId = record.getStationId();

            if (!recordsByStation.containsKey(stationId)) {
                recordsByStation.put(stationId, new ArrayList<>());
            }

            recordsByStation.get(stationId).add(record);
        }

        // Put newest samples first for each station.
        for (List<WaterQualityRecord> stationRecords : recordsByStation.values()) {
            stationRecords.sort(Comparator.comparing(WaterQualityRecord::getSampleDate).reversed());
        }
    }

    private void loadConnections(Path networkFile) throws IOException {
        List<String[]> connections = dataLoader.loadConnections(networkFile);

        for (String[] connection : connections) {
            graph.addConnection(connection[0], connection[1]);
        }
    }

    public List<MonitoringStation> getAllStationsSorted() {
        List<MonitoringStation> stations = new ArrayList<>(stationMap.values());

        // Sort stations by ID so the output is predictable.
        stations.sort(Comparator.comparing(MonitoringStation::getStationId));
        return stations;
    }

    public MonitoringStation findStation(String stationId) {
        return stationMap.get(stationId);
    }

    public List<WaterQualityRecord> getRecordsForStation(String stationId) {
        return recordsByStation.getOrDefault(stationId, Collections.emptyList());
    }

    public List<Alert> findUnsafeRecords() {
        recentAlerts.clear();
        List<Alert> unsafeAlerts = new ArrayList<>();

        for (String stationId : recordsByStation.keySet()) {
            List<WaterQualityRecord> records = recordsByStation.get(stationId);

            for (WaterQualityRecord record : records) {
                Alert alert = checkRecord(record);
                if (alert != null) {
                    unsafeAlerts.add(alert);
                    addRecentAlert(alert);
                }
            }
        }

        unsafeAlerts.sort(Comparator.comparing(Alert::getStationId));
        return unsafeAlerts;
    }

    private Alert checkRecord(WaterQualityRecord record) {
        MonitoringStation station = stationMap.get(record.getStationId());
        if (station == null) {
            return null;
        }

        List<String> reasons = new ArrayList<>();
        int riskScore = riskScorer.calculateRiskScore(record);

        if (station.getWaterUse() == WaterUse.DRINKING && record.getEcoli() > 0) {
            reasons.add("E. coli found in drinking water");
            riskScore += 3;
        }
        if (record.getEcoli() > 100) {
            reasons.add("E. coli is high risk");
        }
        if (record.getTurbidity() > 5) {
            reasons.add("Turbidity is above 5");
        }
        if (record.getNitrate() > 10) {
            reasons.add("Nitrate is above 10");
        }
        if (record.getPh() < 6.5 || record.getPh() > 8.5) {
            reasons.add("pH is outside 6.5 to 8.5");
        }

        if (reasons.isEmpty()) {
            return null;
        }

        return new Alert(record.getStationId(), record.getRecordId(), reasons, riskScore);
    }

    private void addRecentAlert(Alert alert) {
        if (recentAlerts.size() == MAX_RECENT_ALERTS) {
            recentAlerts.poll();
        }

        recentAlerts.add(alert);
    }

    public List<Alert> getRecentAlerts() {
        return new ArrayList<>(recentAlerts);
    }

    public List<StationRisk> getTopRiskStations(int limit) {

        // The station with the biggest risk score comes out first.
        PriorityQueue<StationRisk> riskQueue = new PriorityQueue<>(
                Comparator.comparingInt(StationRisk::getRiskScore).reversed()
        );

        for (String stationId : stationMap.keySet()) {
            int totalScore = 0;
            int unsafeCount = 0;

            for (WaterQualityRecord record : recordsByStation.getOrDefault(stationId, Collections.emptyList())) {
                Alert alert = checkRecord(record);
                if (alert != null) {
                    totalScore += alert.getRiskScore();
                    unsafeCount++;
                }
            }

            if (totalScore > 0) {
                MonitoringStation station = stationMap.get(stationId);
                riskQueue.add(new StationRisk(stationId, station.getName(), totalScore, unsafeCount));
            }
        }

        List<StationRisk> result = new ArrayList<>();

        while (!riskQueue.isEmpty() && result.size() < limit) {
            result.add(riskQueue.poll());
        }

        return result;
    }

    public List<String> runBfs(String startStationId) {
        return graph.bfs(startStationId);
    }

    public List<String> runDfs(String startStationId) {
        return graph.dfs(startStationId);
    }

    public String makeRegionTreeText() {

        RegionTree tree = new RegionTree();

        for (MonitoringStation station : getAllStationsSorted()) {
            tree.addStation(station);
        }

        return tree.toText();
    }

    public static class StationRisk {
        private final String stationId;
        private final String stationName;
        private final int riskScore;
        private final int unsafeRecordCount;

        public StationRisk(String stationId, String stationName, int riskScore, int unsafeRecordCount) {
            this.stationId = stationId;
            this.stationName = stationName;
            this.riskScore = riskScore;
            this.unsafeRecordCount = unsafeRecordCount;
        }

        public String getStationId() {
            return stationId;
        }

        public int getRiskScore() {
            return riskScore;
        }

        @Override
        public String toString() {
            return stationId + " " + stationName
                    + " | risk score: " + riskScore
                    + " | unsafe records: " + unsafeRecordCount;
        }
    }
}
