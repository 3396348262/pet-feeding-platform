package com.lisenhang.petfeeding.service;

import com.lisenhang.petfeeding.dto.SmartQueryVO;
import com.lisenhang.petfeeding.dto.StationVO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 智能检索：把一句中文（如“3公里内晚上还没喂的”）解析成查询条件后执行。
 * 全部为本地规则解析，不依赖外部大模型，离线可用；解析结论会回显给用户，避免“猜错还装作懂”。
 */
@Service
public class SmartQueryService {

    private static final Pattern KM = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*(?:公里|千米|km|KM)");
    private static final Pattern METER = Pattern.compile("(\\d+)\\s*(?:米|m|M)");

    private final StationService stationService;

    public SmartQueryService(StationService stationService) {
        this.stationService = stationService;
    }

    public SmartQueryVO search(String query, Double lat, Double lng) {
        String q = query == null ? "" : query.trim();
        if (q.isEmpty()) {
            return new SmartQueryVO(q, "请输入查询内容，例如“1公里内晚上还没喂的”", false,
                    new ArrayList<>());
        }

        Double radiusKm = null;
        Matcher km = KM.matcher(q);
        if (km.find()) {
            radiusKm = Double.parseDouble(km.group(1));
        } else {
            Matcher m = METER.matcher(q);
            if (m.find()) {
                radiusKm = Integer.parseInt(m.group(1)) / 1000.0;
            }
        }

        boolean onlyUnfed = q.contains("没喂") || q.contains("未喂") || q.contains("待喂")
                || q.contains("没投喂") || q.contains("未投喂");
        boolean onlyComplete = q.contains("喂完") || q.contains("都喂了") || q.contains("已完成");

        List<String> periods = new ArrayList<>();
        if (q.contains("早")) {
            periods.add("早晨");
        }
        if (q.contains("中午") || q.contains("午饭") || q.contains("午间")) {
            periods.add("中午");
        }
        if (q.contains("晚上") || q.contains("傍晚") || q.contains("夜间")) {
            periods.add("晚上");
        }

        String keyword = extractKeyword(q);

        List<String> conditions = new ArrayList<>();
        if (radiusKm != null) {
            conditions.add(StationVO.format(radiusKm) + "范围内");
        }
        if (onlyUnfed) {
            conditions.add("只看未喂完");
        }
        if (onlyComplete) {
            conditions.add("只看已喂完");
        }
        if (!periods.isEmpty()) {
            conditions.add(String.join("、", periods) + "未投喂");
        }
        if (keyword != null) {
            conditions.add("名称或地址包含“" + keyword + "”");
        }
        conditions.add("按距离由近到远");

        List<StationVO> list = stationService.withDistance(lat, lng);
        List<StationVO> filtered = new ArrayList<>();
        for (StationVO vo : list) {
            if (radiusKm != null) {
                if (vo.getDistanceKm() == null || vo.getDistanceKm() > radiusKm) {
                    continue;
                }
            }
            if (onlyUnfed && vo.getFedCount() >= 3) {
                continue;
            }
            if (onlyComplete && vo.getFedCount() < 3) {
                continue;
            }
            boolean periodMatch = true;
            for (String p : periods) {
                if ("早晨".equals(p) && Boolean.TRUE.equals(vo.getMorningFed())) {
                    periodMatch = false;
                }
                if ("中午".equals(p) && Boolean.TRUE.equals(vo.getNoonFed())) {
                    periodMatch = false;
                }
                if ("晚上".equals(p) && Boolean.TRUE.equals(vo.getEveningFed())) {
                    periodMatch = false;
                }
            }
            if (!periodMatch) {
                continue;
            }
            if (keyword != null) {
                String text = vo.getStationName() + vo.getStationAddress();
                if (!text.contains(keyword)) {
                    continue;
                }
            }
            filtered.add(vo);
        }

        if (radiusKm != null && (lat == null || lng == null)) {
            conditions.add(0, "未获取位置，“范围内”条件未生效");
        }
        return new SmartQueryVO(q, "已识别：" + String.join(" · ", conditions), true, filtered);
    }

    /** 把已知指令词从查询里剔掉，剩下的当作名称/地址关键字 */
    private String extractKeyword(String q) {
        String rest = q;
        rest = KM.matcher(rest).replaceAll(" ");
        rest = METER.matcher(rest).replaceAll(" ");
        String[] noise = {"以内", "范围", "内", "的", "站台", "投喂点", "没喂", "未喂", "待喂", "没投喂",
                "未投喂", "喂完", "都喂了", "已完成", "只看", "附近", "最近", "离我", "早", "早晨", "早上",
                "中午", "午饭", "午间", "晚上", "傍晚", "夜间", "按", "距离", "排序", "还有", "哪些", "哪个",
                "帮我", "查", "找", "一下", "附近有没有"};
        for (String n : noise) {
            rest = rest.replace(n, " ");
        }
        rest = rest.replaceAll("[，。、,.!？?：:；;\\s]+", " ").trim();
        return rest.length() >= 2 ? rest : null;
    }
}
