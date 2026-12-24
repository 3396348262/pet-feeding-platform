package com.lisenhang.petfeeding.dto;

import java.time.LocalDateTime;

/** 最近投喂动向：记录 + 站台名 + 操作人。 */
public class FeedRecordVO {

    private Long stationId;
    private String stationName;
    private String period;
    private String operatorName;
    private LocalDateTime feedTime;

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

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public String getOperatorName() {
        return operatorName;
    }

    public void setOperatorName(String operatorName) {
        this.operatorName = operatorName;
    }

    public LocalDateTime getFeedTime() {
        return feedTime;
    }

    public void setFeedTime(LocalDateTime feedTime) {
        this.feedTime = feedTime;
    }
}
