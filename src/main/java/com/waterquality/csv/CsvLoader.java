package com.waterquality.csv;

import com.waterquality.model.MonitoringStation;
import com.waterquality.model.WaterQualityRecord;
import com.waterquality.model.WaterUse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CsvLoader implements DataLoader {

    @Override
    public List<MonitoringStation> loadStations(Path file) throws IOException {
        List<String[]> rows = readRows(file);
        List<MonitoringStation> stations = new ArrayList<>();

        for (String[] row : rows) {
            stations.add(new MonitoringStation(
                    row[0],
                    row[1],
                    row[2],
                    row[3],
                    WaterUse.valueOf(row[4])
            ));
        }

        return stations;
    }

    @Override
    public List<WaterQualityRecord> loadRecords(Path file) throws IOException {
        List<String[]> rows = readRows(file);
        List<WaterQualityRecord> records = new ArrayList<>();

        for (String[] row : rows) {
            records.add(new WaterQualityRecord(
                    row[0],
                    row[1],
                    LocalDate.parse(row[2]),
                    Double.parseDouble(row[3]),
                    Double.parseDouble(row[4]),
                    Double.parseDouble(row[5]),
                    Double.parseDouble(row[6])
            ));
        }

        return records;
    }

    @Override
    public List<String[]> loadConnections(Path file) throws IOException {
        return readRows(file);
    }

    private List<String[]> readRows(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file);
        List<String[]> rows = new ArrayList<>();

        // Skip the first line because it contains column names.
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (!line.isEmpty()) {
                rows.add(line.split(",", -1));
            }
        }

        return rows;
    }
}
