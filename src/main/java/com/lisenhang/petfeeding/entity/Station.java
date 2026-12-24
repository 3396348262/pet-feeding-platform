package com.lisenhang.petfeeding.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 投喂站台实体，对应 t_station。
 * 四个业务属性：站台名称、站台地址、早晨/中午/晚上是否投喂；
 * 经纬度为距离计算所需的位置信息，state_date 标记三餐状态属于哪一天（隔天自动复位）。
 */
public class Station {

    private Long id;
    private String stationName;
    private String stationAddress;
    private Boolean morningFed;
    private Boolean noonFed;
    private Boolean eveningFed;
    private Double latitude;
    private Double longitude;
    private LocalDate stateDate;
    private LocalDateTime lastFeedTime;
    private Long createBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 已完成投喂的餐数 0~3 */
    public int fedCount() {
        int c = 0;
        if (Boolean.TRUE.equals(morningFed)) {
            c++;
        }
        if (Boolean.TRUE.equals(noonFed)) {
            c++;
        }
        if (Boolean.TRUE.equals(eveningFed)) {
            c++;
        }
        return c;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStationName() {
        return stationName;
    }

    public void setStationName(String stationName) {
        this.stationName = stationName;
    }

    public String getStationAddress() {
        return stationAddress;
    }

    public void setStationAddress(String stationAddress) {
        this.stationAddress = stationAddress;
    }

    public Boolean getMorningFed() {
        return morningFed;
    }

    public void setMorningFed(Boolean morningFed) {
        this.morningFed = morningFed;
    }

    public Boolean getNoonFed() {
        return noonFed;
    }

    public void setNoonFed(Boolean noonFed) {
        this.noonFed = noonFed;
    }

    public Boolean getEveningFed() {
        return eveningFed;
    }

    public void setEveningFed(Boolean eveningFed) {
        this.eveningFed = eveningFed;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public LocalDate getStateDate() {
        return stateDate;
    }

    public void setStateDate(LocalDate stateDate) {
        this.stateDate = stateDate;
    }

    public LocalDateTime getLastFeedTime() {
        return lastFeedTime;
    }

    public void setLastFeedTime(LocalDateTime lastFeedTime) {
        this.lastFeedTime = lastFeedTime;
    }

    public Long getCreateBy() {
        return createBy;
    }

    public void setCreateBy(Long createBy) {
        this.createBy = createBy;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}
