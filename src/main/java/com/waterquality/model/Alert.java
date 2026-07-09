package com.waterquality.model;

import java.util.List;
import java.util.ArrayList;

public class Alert {
    private final String stationId;
    private final String recordId;
    private final List<String> reasons;
    private final int riskScore;

    public Alert(String stationId, String recordId, List<String> reasons, int riskScore) {
        this.stationId = stationId;
        this.recordId = recordId;
        this.reasons = new ArrayList<>(reasons);
        this.riskScore = riskScore;
    }

    public String getStationId() {
        return stationId;
    }

    public String getRecordId() {
        return recordId;
    }

    public List<String> getReasons() {
        return reasons;
    }

    public int getRiskScore() {
        return riskScore;
    }

    @Override
    public String toString() {
        return "station=" + stationId + " | record=" + recordId
                + " | riskScore=" + riskScore + " | " + String.join("; ", reasons);
    }
}
