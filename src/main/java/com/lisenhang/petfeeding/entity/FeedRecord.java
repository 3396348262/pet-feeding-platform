package com.lisenhang.petfeeding.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 投喂记录，对应 t_feed_record。
 * 一条记录代表“某站台某天某一餐已投喂”，撤销打卡时删除对应记录。
 * 这张表是数据看板、近 7 天趋势与漏喂预警的数据来源。
 */
public class FeedRecord {

    private Long id;
    private Long stationId;
    private LocalDate feedDate;
    private String period;
    private Long operatorId;
    private LocalDateTime feedTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStationId() {
        return stationId;
    }

    public void setStationId(Long stationId) {
        this.stationId = stationId;
    }

    public LocalDate getFeedDate() {
        return feedDate;
    }

    public void setFeedDate(LocalDate feedDate) {
        this.feedDate = feedDate;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public Long getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Long operatorId) {
        this.operatorId = operatorId;
    }

    public LocalDateTime getFeedTime() {
        return feedTime;
    }

    public void setFeedTime(LocalDateTime feedTime) {
        this.feedTime = feedTime;
    }
}
