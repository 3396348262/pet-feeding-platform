package com.lisenhang.petfeeding.dto;

import java.util.List;

/** 数据看板：今日概况、近 7 天趋势、漏喂预警、最近动向。 */
public class DashboardVO {

    private Integer total;
    private Integer complete;
    private Integer pending;
    private Integer coverage;
    private String nearestName;
    private String nearestText;
    private List<Trend> trend;
    private List<Alert> alerts;
    private List<Recent> recent;

    public static class Trend {
        private final String date;
        private final String label;
        private final Integer count;

        public Trend(String date, String label, Integer count) {
            this.date = date;
            this.label = label;
            this.count = count;
        }

        public String getDate() {
            return date;
        }

        public String getLabel() {
            return label;
        }

        public Integer getCount() {
            return count;
        }
    }

    public static class Alert {
        private final Long stationId;
        private final String stationName;
        private final Integer fedDays;
        private final String reason;

        public Alert(Long stationId, String stationName, Integer fedDays, String reason) {
            this.stationId = stationId;
            this.stationName = stationName;
            this.fedDays = fedDays;
            this.reason = reason;
        }

        public Long getStationId() {
            return stationId;
        }

        public String getStationName() {
            return stationName;
        }

        public Integer getFedDays() {
            return fedDays;
        }

        public String getReason() {
            return reason;
        }
    }

    public static class Recent {
        private final String stationName;
        private final String periodLabel;
        private final String operator;
        private final String feedTime;

        public Recent(String stationName, String periodLabel, String operator, String feedTime) {
            this.stationName = stationName;
            this.periodLabel = periodLabel;
            this.operator = operator;
            this.feedTime = feedTime;
        }

        public String getStationName() {
            return stationName;
        }

        public String getPeriodLabel() {
            return periodLabel;
        }

        public String getOperator() {
            return operator;
        }

        public String getFeedTime() {
            return feedTime;
        }
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public Integer getComplete() {
        return complete;
    }

    public void setComplete(Integer complete) {
        this.complete = complete;
    }

    public Integer getPending() {
        return pending;
    }

    public void setPending(Integer pending) {
        this.pending = pending;
    }

    public Integer getCoverage() {
        return coverage;
    }

    public void setCoverage(Integer coverage) {
        this.coverage = coverage;
    }

    public String getNearestName() {
        return nearestName;
    }

    public void setNearestName(String nearestName) {
        this.nearestName = nearestName;
    }

    public String getNearestText() {
        return nearestText;
    }

    public void setNearestText(String nearestText) {
        this.nearestText = nearestText;
    }

    public List<Trend> getTrend() {
        return trend;
    }

    public void setTrend(List<Trend> trend) {
        this.trend = trend;
    }

    public List<Alert> getAlerts() {
        return alerts;
    }

    public void setAlerts(List<Alert> alerts) {
        this.alerts = alerts;
    }

    public List<Recent> getRecent() {
        return recent;
    }

    public void setRecent(List<Recent> recent) {
        this.recent = recent;
    }
}
