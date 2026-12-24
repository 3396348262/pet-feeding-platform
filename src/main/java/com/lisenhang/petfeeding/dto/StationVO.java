package com.lisenhang.petfeeding.dto;

import com.lisenhang.petfeeding.entity.Station;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** 站台返回对象：四属性 + 投喂进度 + 与我当前位置的距离。 */
public class StationVO {

    private static final DateTimeFormatter MINUTE = DateTimeFormatter.ofPattern("MM-dd HH:mm");

    private Long id;
    private String stationName;
    private String stationAddress;
    private Boolean morningFed;
    private Boolean noonFed;
    private Boolean eveningFed;
    private Integer fedCount;
    private Boolean complete;
    private Double latitude;
    private Double longitude;
    private Double distanceKm;
    private String distanceText;
    private Boolean located;
    private String lastFeedTime;
    private String updateTime;

    public static StationVO of(Station s, Double distanceKm) {
        StationVO vo = new StationVO();
        vo.id = s.getId();
        vo.stationName = s.getStationName();
        vo.stationAddress = s.getStationAddress();
        vo.morningFed = Boolean.TRUE.equals(s.getMorningFed());
        vo.noonFed = Boolean.TRUE.equals(s.getNoonFed());
        vo.eveningFed = Boolean.TRUE.equals(s.getEveningFed());
        vo.fedCount = s.fedCount();
        vo.complete = vo.fedCount == 3;
        vo.latitude = s.getLatitude();
        vo.longitude = s.getLongitude();
        vo.located = s.getLatitude() != null && s.getLongitude() != null;
        vo.distanceKm = distanceKm;
        vo.distanceText = distanceKm == null ? "距离未知" : format(distanceKm);
        vo.lastFeedTime = s.getLastFeedTime() == null ? null : s.getLastFeedTime().format(MINUTE);
        vo.updateTime = s.getUpdateTime() == null ? null : s.getUpdateTime().format(MINUTE);
        return vo;
    }

    public static String format(Double km) {
        if (km == null) {
            return "距离未知";
        }
        if (km < 1) {
            return Math.round(km * 1000) + " m";
        }
        return String.format("%.2f km", km);
    }

    /** 未投喂的时段名称，用于展示与推荐理由 */
    public static List<String> unfedPeriods(Station s) {
        List<String> list = new ArrayList<>();
        if (!Boolean.TRUE.equals(s.getMorningFed())) {
            list.add("早晨");
        }
        if (!Boolean.TRUE.equals(s.getNoonFed())) {
            list.add("中午");
        }
        if (!Boolean.TRUE.equals(s.getEveningFed())) {
            list.add("晚上");
        }
        return list;
    }

    public Long getId() {
        return id;
    }

    public String getStationName() {
        return stationName;
    }

    public String getStationAddress() {
        return stationAddress;
    }

    public Boolean getMorningFed() {
        return morningFed;
    }

    public Boolean getNoonFed() {
        return noonFed;
    }

    public Boolean getEveningFed() {
        return eveningFed;
    }

    public Integer getFedCount() {
        return fedCount;
    }

    public Boolean getComplete() {
        return complete;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public Double getDistanceKm() {
        return distanceKm;
    }

    public String getDistanceText() {
        return distanceText;
    }

    public Boolean getLocated() {
        return located;
    }

    public String getLastFeedTime() {
        return lastFeedTime;
    }

    public String getUpdateTime() {
        return updateTime;
    }
}
