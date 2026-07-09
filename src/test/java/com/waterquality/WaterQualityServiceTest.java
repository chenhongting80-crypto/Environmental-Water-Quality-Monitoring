package com.waterquality;

import com.waterquality.service.WaterQualityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WaterQualityServiceTest {
    private WaterQualityService service;

    @BeforeEach
    void setUp() throws Exception {
        service = new WaterQualityService();
        service.loadData(Path.of("data", "stations.csv"), Path.of("data", "records.csv"), Path.of("data", "network.csv"));
    }

    @Test
    void loadsStationsAndSearchesById() {
        assertEquals(6, service.getAllStationsSorted().size());
        assertTrue(service.findStation("ST-001") != null);
        assertTrue(service.findStation("UNKNOWN") == null);
    }

    @Test
    void storesRecordsByStationInRecentDateOrder() {
        var records = service.getRecordsForStation("ST-006");
        assertEquals(2, records.size());
        assertEquals("R-1008", records.get(0).getRecordId());
    }

    @Test
    void detectsUnsafeRecordsAndQueuesRecentAlerts() {
        var alerts = service.findUnsafeRecords();
        assertFalse(alerts.isEmpty());
        assertEquals(alerts.size(), service.getRecentAlerts().size());
        assertTrue(alerts.stream().anyMatch(alert -> alert.getStationId().equals("ST-006")));
    }

    @Test
    void ranksHighestRiskStationsWithPriorityQueue() {
        var ranking = service.getTopRiskStations(3);
        assertEquals("ST-006", ranking.get(0).getStationId());
        assertTrue(ranking.get(0).getRiskScore() > ranking.get(1).getRiskScore());
    }

    @Test
    void runsBfsAndDfsFromStartStation() {
        List<String> bfs = service.runBfs("ST-001");
        List<String> dfs = service.runDfs("ST-001");

        assertEquals(List.of("ST-001", "ST-002", "ST-003", "ST-006", "ST-004", "ST-005"), bfs);
        assertEquals("ST-001", dfs.get(0));
        assertEquals(6, dfs.size());
    }

    @Test
    void buildsRegionWatershedTree() {
        String tree = service.makeRegionTreeText();
        assertTrue(tree.contains("North"));
        assertTrue(tree.contains("Clear Creek"));
        assertTrue(tree.contains("ST-001 North Intake"));
    }
}
