package com.lisenhang.petfeeding.dto;

import java.util.List;

/**
 * 智能推荐条目：在站台信息之外，给出优先级得分与推荐理由。
 * 得分由三部分构成（0~100）：
 * 紧急度 45%：未投喂餐数 / 3
 * 就近度 35%：1 - min(距离, 5km) / 5
 * 关注度 20%：1 - 近 7 天投喂天数 / 7（长期没人管的站台优先）
 */
public class PlanVO {

    private Long stationId;
    private String stationName;
    private String stationAddress;
    private Integer fedCount;
    private List<String> unfedPeriods;
    private Double distanceKm;
    private String distanceText;
    private Double score;
    private List<String> reasons;

    public PlanVO(Long stationId, String stationName, String stationAddress, Integer fedCount,
                  List<String> unfedPeriods, Double distanceKm, String distanceText,
                  Double score, List<String> reasons) {
        this.stationId = stationId;
        this.stationName = stationName;
        this.stationAddress = stationAddress;
        this.fedCount = fedCount;
        this.unfedPeriods = unfedPeriods;
        this.distanceKm = distanceKm;
        this.distanceText = distanceText;
        this.score = score;
        this.reasons = reasons;
    }

    public Long getStationId() {
        return stationId;
    }

    public String getStationName() {
        return stationName;
    }

    public String getStationAddress() {
        return stationAddress;
    }

    public Integer getFedCount() {
        return fedCount;
    }

    public List<String> getUnfedPeriods() {
        return unfedPeriods;
    }

    public Double getDistanceKm() {
        return distanceKm;
    }

    public String getDistanceText() {
        return distanceText;
    }

    public Double getScore() {
        return score;
    }

    public List<String> getReasons() {
        return reasons;
    }
}
