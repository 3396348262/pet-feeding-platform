package com.lisenhang.petfeeding.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lisenhang.petfeeding.dto.GeoPoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

/**
 * 地址解析 + 距离计算。
 * 地址解析优先高德（配置 app.map.amap-key），否则 OpenStreetMap Nominatim；
 * 两者都失败返回 null，由调用方降级为“距离未知”，不影响站台保存。
 */
@Service
public class GeoService {

    private static final Logger log = LoggerFactory.getLogger(GeoService.class);

    /** 地球平均半径（km） */
    private static final double EARTH_RADIUS_KM = 6371.0088;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${app.map.amap-key:}")
    private String amapKey;

    public GeoService() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(4000);
        this.restTemplate = new RestTemplate(factory);
    }

    public GeoPoint geocode(String address) {
        if (address == null || address.trim().isEmpty()) {
            return null;
        }
        GeoPoint point = null;
        if (amapKey != null && !amapKey.trim().isEmpty()) {
            point = byAmap(address.trim());
        }
        if (point == null) {
            point = byNominatim(address.trim());
        }
        if (point == null) {
            log.warn("地址解析失败，站台照常保存但距离不可用：{}", address);
        }
        return point;
    }

    private GeoPoint byAmap(String address) {
        try {
            URI uri = UriComponentsBuilder.fromHttpUrl("https://restapi.amap.com/v3/geocode/geo")
                    .queryParam("key", amapKey)
                    .queryParam("address", address)
                    .build()
                    .encode(StandardCharsets.UTF_8)
                    .toUri();
            JsonNode root = objectMapper.readTree(restTemplate.getForObject(uri, String.class));
            JsonNode geocodes = root.path("geocodes");
            if (geocodes.isArray() && geocodes.size() > 0) {
                String[] parts = geocodes.get(0).path("location").asText("").split(",");
                if (parts.length == 2) {
                    return new GeoPoint(Double.parseDouble(parts[1].trim()),
                            Double.parseDouble(parts[0].trim()), "amap");
                }
            }
        } catch (Exception e) {
            log.warn("高德地址解析失败：{}", e.getMessage());
        }
        return null;
    }

    private GeoPoint byNominatim(String address) {
        try {
            URI uri = UriComponentsBuilder.fromHttpUrl("https://nominatim.openstreetmap.org/search")
                    .queryParam("q", address)
                    .queryParam("format", "json")
                    .queryParam("limit", 1)
                    .queryParam("accept-language", "zh-CN")
                    .build()
                    .encode(StandardCharsets.UTF_8)
                    .toUri();
            HttpHeaders headers = new HttpHeaders();
            headers.setAccept(Collections.singletonList(org.springframework.http.MediaType.APPLICATION_JSON));
            headers.set(HttpHeaders.USER_AGENT, "PetFeedingPlatform/1.0 (course project)");
            ResponseEntity<String> resp = restTemplate.exchange(uri, HttpMethod.GET,
                    new HttpEntity<>(headers), String.class);
            JsonNode arr = objectMapper.readTree(resp.getBody());
            if (arr.isArray() && arr.size() > 0) {
                JsonNode first = arr.get(0);
                return new GeoPoint(Double.parseDouble(first.path("lat").asText()),
                        Double.parseDouble(first.path("lon").asText()), "nominatim");
            }
        } catch (Exception e) {
            log.warn("Nominatim 地址解析失败：{}", e.getMessage());
        }
        return null;
    }

    /** Haversine 球面距离，单位 km；任一点缺坐标返回 null */
    public static Double distanceKm(Double lat1, Double lng1, Double lat2, Double lng2) {
        if (lat1 == null || lng1 == null || lat2 == null || lng2 == null) {
            return null;
        }
        double radLat1 = Math.toRadians(lat1);
        double radLat2 = Math.toRadians(lat2);
        double dLat = radLat2 - radLat1;
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(radLat1) * Math.cos(radLat2)
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.asin(Math.min(1, Math.sqrt(a)));
        return EARTH_RADIUS_KM * c;
    }
}
