package com.lisenhang.petfeeding.dto;

import java.util.List;

/**
 * 投喂路线规划结果。
 * 算法：以“我”的位置为起点，对今日仍未喂完的站台做最近邻构造，再用 2-opt 迭代优化，减少折返。
 */
public class RouteVO {

    private Double totalKm;
    private String totalText;
    private Integer totalMinutes;
    private Integer skipped;
    private String algorithm;
    private List<Stop> stops;

    public RouteVO(Double totalKm, String totalText, Integer totalMinutes, Integer skipped,
                   String algorithm, List<Stop> stops) {
        this.totalKm = totalKm;
        this.totalText = totalText;
        this.totalMinutes = totalMinutes;
        this.skipped = skipped;
        this.algorithm = algorithm;
        this.stops = stops;
    }

    public static class Stop {
        private final Integer order;
        private final Long stationId;
        private final String stationName;
        private final String stationAddress;
        private final Double legKm;
        private final String legText;
        private final Double cumulativeKm;

        public Stop(Integer order, Long stationId, String stationName, String stationAddress,
                    Double legKm, String legText, Double cumulativeKm) {
            this.order = order;
            this.stationId = stationId;
            this.stationName = stationName;
            this.stationAddress = stationAddress;
            this.legKm = legKm;
            this.legText = legText;
            this.cumulativeKm = cumulativeKm;
        }

        public Integer getOrder() {
            return order;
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

        public Double getLegKm() {
            return legKm;
        }

        public String getLegText() {
            return legText;
        }

        public Double getCumulativeKm() {
            return cumulativeKm;
        }
    }

    public Double getTotalKm() {
        return totalKm;
    }

    public String getTotalText() {
        return totalText;
    }

    public Integer getTotalMinutes() {
        return totalMinutes;
    }

    public Integer getSkipped() {
        return skipped;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public List<Stop> getStops() {
        return stops;
    }
}
