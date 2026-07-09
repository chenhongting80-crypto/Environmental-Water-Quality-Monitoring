package com.waterquality.service;

import com.waterquality.model.WaterQualityRecord;

public interface RiskScorer {

    int calculateRiskScore(WaterQualityRecord record);
}
