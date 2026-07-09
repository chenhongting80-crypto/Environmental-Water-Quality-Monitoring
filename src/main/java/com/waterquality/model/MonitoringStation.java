package com.waterquality.model;

public class MonitoringStation {
    private final String stationId;
    private final String name;
    private final String region;
    private final String watershed;
    private final WaterUse waterUse;

    public MonitoringStation(String stationId, String name, String region, String watershed, WaterUse waterUse) {
        this.stationId = stationId;
        this.name = name;
        this.region = region;
        this.watershed = watershed;
        this.waterUse = waterUse;
    }

    public String getStationId() {
        return stationId;
    }

    public String getName() {
        return name;
    }

    public String getRegion() {
        return region;
    }

    public String getWatershed() {
        return watershed;
    }

    public WaterUse getWaterUse() {
        return waterUse;
    }

    @Override
    public String toString() {
        return stationId + " | " + name + " | region=" + region + " | watershed=" + watershed + " | use=" + waterUse;
    }
}
