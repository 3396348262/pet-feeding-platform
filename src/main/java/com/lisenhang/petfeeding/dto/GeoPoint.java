package com.lisenhang.petfeeding.dto;

/** 地理坐标点，source 标记来源于高德还是 OpenStreetMap。 */
public class GeoPoint {

    private final Double latitude;
    private final Double longitude;
    private final String source;

    public GeoPoint(Double latitude, Double longitude, String source) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.source = source;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public String getSource() {
        return source;
    }
}
