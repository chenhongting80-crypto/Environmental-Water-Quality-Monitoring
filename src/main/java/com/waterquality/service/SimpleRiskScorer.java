package com.waterquality.service;

import com.waterquality.model.WaterQualityRecord;

public class SimpleRiskScorer implements RiskScorer {
    // This class keeps the basic threshold score in one easy place.

    @Override
    public int calculateRiskScore(WaterQualityRecord record) {
        int score = 0;

        if (record.getEcoli() > 100) {
            score += 5;
        }
        if (record.getTurbidity() > 5) {
            score += 2;
        }
        if (record.getNitrate() > 10) {
            score += 2;
        }
        if (record.getPh() < 6.5 || record.getPh() > 8.5) {
            score += 2;
        }

        return score;
    }
}
