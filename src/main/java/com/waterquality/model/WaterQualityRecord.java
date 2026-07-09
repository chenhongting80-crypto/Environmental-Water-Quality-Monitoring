package com.waterquality.model;

import java.time.LocalDate;

public class WaterQualityRecord {
    private final String recordId;
    private final String stationId;
    private final LocalDate sampleDate;
    private final double ecoli;
    private final double turbidity;
    private final double nitrate;
    private final double ph;

    public WaterQualityRecord(String recordId, String stationId, LocalDate sampleDate, double ecoli,
                              double turbidity, double nitrate, double ph) {
        this.recordId = recordId;
        this.stationId = stationId;
        this.sampleDate = sampleDate;
        this.ecoli = ecoli;
        this.turbidity = turbidity;
        this.nitrate = nitrate;
        this.ph = ph;
    }

    public String getRecordId() {
        return recordId;
    }

    public String getStationId() {
        return stationId;
    }

    public LocalDate getSampleDate() {
        return sampleDate;
    }

    public double getEcoli() {
        return ecoli;
    }

    public double getTurbidity() {
        return turbidity;
    }

    public double getNitrate() {
        return nitrate;
    }

    public double getPh() {
        return ph;
    }

    @Override
    public String toString() {
        return recordId + " | " + stationId + " | " + sampleDate
                + " | E. coli=" + ecoli
                + " | turbidity=" + turbidity
                + " | nitrate=" + nitrate
                + " | pH=" + ph;
    }
}
