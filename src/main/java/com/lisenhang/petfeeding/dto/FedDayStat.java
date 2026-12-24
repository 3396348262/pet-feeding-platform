package com.lisenhang.petfeeding.dto;

/** 站台在统计窗口内的投喂天数，用于漏喂预警。 */
public class FedDayStat {

    private Long stationId;
    private String stationName;
    private Integer fedDays;

    public Long getStationId() {
        return stationId;
    }

    public void setStationId(Long stationId) {
        this.stationId = stationId;
    }

    public String getStationName() {
        return stationName;
    }

    public void setStationName(String stationName) {
        this.stationName = stationName;
    }

    public Integer getFedDays() {
        return fedDays;
    }

    public void setFedDays(Integer fedDays) {
        this.fedDays = fedDays;
    }
}
