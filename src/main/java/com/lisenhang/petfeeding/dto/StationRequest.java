package com.lisenhang.petfeeding.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 站台新增/修改请求。
 * 只接收业务字段；id、创建人、更新时间由服务端维护，防止前端篡改。
 */
public class StationRequest {

    @NotBlank(message = "站台名称不能为空")
    @Size(max = 32, message = "站台名称不能超过 32 个字符")
    private String stationName;

    @NotBlank(message = "站台地址不能为空")
    @Size(max = 128, message = "站台地址不能超过 128 个字符")
    private String stationAddress;

    private Boolean morningFed = Boolean.FALSE;
    private Boolean noonFed = Boolean.FALSE;
    private Boolean eveningFed = Boolean.FALSE;
    private Double latitude;
    private Double longitude;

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
}
