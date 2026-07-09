package com.waterquality.csv;

import com.waterquality.model.MonitoringStation;
import com.waterquality.model.WaterQualityRecord;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface DataLoader {

    List<MonitoringStation> loadStations(Path file) throws IOException;

    List<WaterQualityRecord> loadRecords(Path file) throws IOException;

    List<String[]> loadConnections(Path file) throws IOException;
}
