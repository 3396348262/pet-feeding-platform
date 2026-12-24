package com.lisenhang.petfeeding.service;

import com.lisenhang.petfeeding.dto.DateCount;
import com.lisenhang.petfeeding.dto.DashboardVO;
import com.lisenhang.petfeeding.dto.FedDayStat;
import com.lisenhang.petfeeding.dto.FeedRecordVO;
import com.lisenhang.petfeeding.dto.StationVO;
import com.lisenhang.petfeeding.mapper.FeedRecordMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 数据看板：今日概况、近 7 天趋势、漏喂预警、最近动向。 */
@Service
public class DashboardService {

    private static final DateTimeFormatter MONTH_DAY = DateTimeFormatter.ofPattern("MM-dd");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("MM-dd HH:mm");

    private final StationService stationService;
    private final FeedRecordMapper feedRecordMapper;

    public DashboardService(StationService stationService, FeedRecordMapper feedRecordMapper) {
        this.stationService = stationService;
        this.feedRecordMapper = feedRecordMapper;
    }

    public DashboardVO dashboard(Double lat, Double lng) {
        stationService.refreshDailyState();
        List<StationVO> stations = stationService.withDistance(lat, lng);

        DashboardVO vo = new DashboardVO();
        int total = stations.size();
        int complete = 0;
        StationVO nearest = null;
        for (StationVO s : stations) {
            if (Boolean.TRUE.equals(s.getComplete())) {
                complete++;
            }
            if (s.getDistanceKm() != null && (nearest == null || s.getDistanceKm() < nearest.getDistanceKm())) {
                nearest = s;
            }
        }
        vo.setTotal(total);
        vo.setComplete(complete);
        vo.setPending(total - complete);
        vo.setCoverage(total == 0 ? 0 : (int) Math.round(complete * 100.0 / total));
        vo.setNearestName(nearest == null ? null : nearest.getStationName());
        vo.setNearestText(nearest == null ? null : nearest.getDistanceText());

        // 近 7 天趋势：把没有记录的日期补 0，保证折线连续
        Map<LocalDate, Integer> counts = new HashMap<>();
        for (DateCount dc : feedRecordMapper.countByDateSince(LocalDate.now().minusDays(6))) {
            counts.put(dc.getFeedDate(), dc.getCnt());
        }
        List<DashboardVO.Trend> trend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            trend.add(new DashboardVO.Trend(date.toString(), date.format(MONTH_DAY),
                    counts.getOrDefault(date, 0)));
        }
        vo.setTrend(trend);

        // 漏喂预警：近 7 天投喂天数 ≤ 2 且今天还没喂完
        Map<Long, Integer> fedDays = new HashMap<>();
        for (FedDayStat stat : feedRecordMapper.fedDaysSince(LocalDate.now().minusDays(6))) {
            fedDays.put(stat.getStationId(), stat.getFedDays());
        }
        List<DashboardVO.Alert> alerts = new ArrayList<>();
        for (StationVO s : stations) {
            int days = fedDays.getOrDefault(s.getId(), 0);
            if (days <= 2 && !Boolean.TRUE.equals(s.getComplete())) {
                String reason = days == 0 ? "近 7 天没有投喂记录"
                        : "近 7 天仅投喂 " + days + " 天";
                alerts.add(new DashboardVO.Alert(s.getId(), s.getStationName(), days, reason));
            }
        }
        alerts.sort(Comparator.comparing(DashboardVO.Alert::getFedDays));
        vo.setAlerts(alerts.size() > 5 ? new ArrayList<>(alerts.subList(0, 5)) : alerts);

        // 最近动向
        List<DashboardVO.Recent> recent = new ArrayList<>();
        for (FeedRecordVO r : feedRecordMapper.selectRecent(8)) {
            recent.add(new DashboardVO.Recent(r.getStationName(), periodLabel(r.getPeriod()),
                    r.getOperatorName() == null ? "系统" : r.getOperatorName(),
                    r.getFeedTime() == null ? "" : r.getFeedTime().format(TIME)));
        }
        vo.setRecent(recent);
        return vo;
    }

    private String periodLabel(String period) {
        if ("morning".equals(period)) {
            return "早晨";
        }
        if ("noon".equals(period)) {
            return "中午";
        }
        if ("evening".equals(period)) {
            return "晚上";
        }
        return period;
    }
}
