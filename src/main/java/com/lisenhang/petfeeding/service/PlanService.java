package com.lisenhang.petfeeding.service;

import com.lisenhang.petfeeding.common.BusinessException;
import com.lisenhang.petfeeding.dto.FedDayStat;
import com.lisenhang.petfeeding.dto.PlanVO;
import com.lisenhang.petfeeding.dto.RouteVO;
import com.lisenhang.petfeeding.dto.StationVO;
import com.lisenhang.petfeeding.mapper.FeedRecordMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 智能调度：
 * 1) 今日优先级推荐（多因子打分，给出可解释的理由）
 * 2) 投喂路线规划（最近邻构造 + 2-opt 优化）
 */
@Service
public class PlanService {

    /** 步行速度 4.5 km/h，用于估算路线耗时 */
    private static final double WALK_KM_PER_HOUR = 4.5;

    private final StationService stationService;
    private final FeedRecordMapper feedRecordMapper;

    public PlanService(StationService stationService, FeedRecordMapper feedRecordMapper) {
        this.stationService = stationService;
        this.feedRecordMapper = feedRecordMapper;
    }

    /** 推荐：未喂完的站台按“紧急度 45% + 就近度 35% + 关注度 20%”排序 */
    public List<PlanVO> recommend(Double lat, Double lng, Integer limit) {
        stationService.refreshDailyState();
        List<StationVO> stations = stationService.withDistance(lat, lng);
        Map<Long, Integer> fedDays = fedDaysLastWeek();

        List<PlanVO> result = new ArrayList<>();
        for (StationVO vo : stations) {
            if (vo.getFedCount() >= 3) {
                continue;
            }
            int unfed = 3 - vo.getFedCount();
            double urgency = unfed / 3.0;
            double proximity = vo.getDistanceKm() == null ? 0.3
                    : Math.max(0, 1 - Math.min(vo.getDistanceKm(), 5.0) / 5.0);
            int days = fedDays.getOrDefault(vo.getId(), 0);
            double neglect = 1 - Math.min(days / 7.0, 1.0);
            double score = Math.round((45 * urgency + 35 * proximity + 20 * neglect) * 10) / 10.0;

            List<String> unfedPeriods = new ArrayList<>();
            if (!Boolean.TRUE.equals(vo.getMorningFed())) {
                unfedPeriods.add("早晨");
            }
            if (!Boolean.TRUE.equals(vo.getNoonFed())) {
                unfedPeriods.add("中午");
            }
            if (!Boolean.TRUE.equals(vo.getEveningFed())) {
                unfedPeriods.add("晚上");
            }

            List<String> reasons = new ArrayList<>();
            reasons.add(String.join("、", unfedPeriods) + "未投喂");
            if (vo.getDistanceKm() != null) {
                reasons.add("距你 " + vo.getDistanceText());
            }
            if (days <= 2) {
                reasons.add("近 7 天仅投喂 " + days + " 天");
            }
            result.add(new PlanVO(vo.getId(), vo.getStationName(), vo.getStationAddress(),
                    vo.getFedCount(), unfedPeriods,
                    vo.getDistanceKm(), vo.getDistanceText(), score, reasons));
        }
        result.sort(Comparator.comparing(PlanVO::getScore).reversed());
        int max = limit == null || limit < 1 ? 6 : Math.min(limit, 20);
        return result.size() > max ? new ArrayList<>(result.subList(0, max)) : result;
    }

    /**
     * 路线规划：从我的位置出发，把今日未喂完且有坐标的站台串成一条尽量短的开放路径。
     * 先最近邻构造初始解，再用 2-opt 反复交换两段以减少总里程。
     */
    public RouteVO route(Double lat, Double lng, Double radiusKm) {
        if (lat == null || lng == null) {
            throw new BusinessException(400, "请先获取当前位置，再规划路线");
        }
        stationService.refreshDailyState();
        List<StationVO> all = stationService.withDistance(lat, lng);

        List<StationVO> candidates = new ArrayList<>();
        int skipped = 0;
        for (StationVO vo : all) {
            if (vo.getFedCount() >= 3) {
                continue;
            }
            if (vo.getDistanceKm() == null) {
                skipped++;
                continue;
            }
            if (radiusKm != null && radiusKm > 0 && vo.getDistanceKm() > radiusKm) {
                continue;
            }
            candidates.add(vo);
        }
        if (candidates.isEmpty()) {
            return new RouteVO(0.0, "0 m", 0, skipped, "最近邻 + 2-opt",
                    new ArrayList<>());
        }

        int n = candidates.size();
        double[][] dist = new double[n + 1][n + 1];
        for (int i = 0; i <= n; i++) {
            for (int j = 0; j <= n; j++) {
                if (i == j) {
                    continue;
                }
                double ax = i == 0 ? lat : candidates.get(i - 1).getLatitude();
                double ay = i == 0 ? lng : candidates.get(i - 1).getLongitude();
                double bx = j == 0 ? lat : candidates.get(j - 1).getLatitude();
                double by = j == 0 ? lng : candidates.get(j - 1).getLongitude();
                dist[i][j] = GeoService.distanceKm(ax, ay, bx, by);
            }
        }

        // 1. 最近邻构造（0 表示起点，节点编号 1..n 对应 candidates 下标 0..n-1）
        boolean[] visited = new boolean[n + 1];
        int[] tour = new int[n + 1];
        tour[0] = 0;
        visited[0] = true;
        int current = 0;
        for (int step = 1; step <= n; step++) {
            int next = -1;
            double best = Double.MAX_VALUE;
            for (int j = 1; j <= n; j++) {
                if (!visited[j] && dist[current][j] < best) {
                    best = dist[current][j];
                    next = j;
                }
            }
            tour[step] = next;
            visited[next] = true;
            current = next;
        }

        // 2. 2-opt 优化：反转区间 [i, j]，若总里程变短则接受
        boolean improved = true;
        int guard = 0;
        while (improved && guard++ < 200) {
            improved = false;
            for (int i = 1; i <= n - 1; i++) {
                for (int j = i + 1; j <= n; j++) {
                    double before = dist[tour[i - 1]][tour[i]] + dist[tour[j]][tour[j == n ? n : j + 1]];
                    double after = dist[tour[i - 1]][tour[j]] + dist[tour[i]][tour[j == n ? n : j + 1]];
                    if (after + 1e-9 < before) {
                        reverse(tour, i, j);
                        improved = true;
                    }
                }
            }
        }

        List<RouteVO.Stop> stops = new ArrayList<>();
        double total = 0;
        for (int k = 1; k <= n; k++) {
            int idx = tour[k];
            StationVO vo = candidates.get(idx - 1);
            double leg = dist[tour[k - 1]][idx];
            total += leg;
            stops.add(new RouteVO.Stop(k, vo.getId(), vo.getStationName(), vo.getStationAddress(),
                    leg, StationVO.format(leg), total));
        }
        int minutes = (int) Math.round(total / WALK_KM_PER_HOUR * 60);
        return new RouteVO(total, StationVO.format(total), minutes, skipped,
                "最近邻构造 + 2-opt 优化", stops);
    }

    private void reverse(int[] arr, int i, int j) {
        while (i < j) {
            int tmp = arr[i];
            arr[i] = arr[j];
            arr[j] = tmp;
            i++;
            j--;
        }
    }

    private Map<Long, Integer> fedDaysLastWeek() {
        List<FedDayStat> stats = feedRecordMapper.fedDaysSince(LocalDate.now().minusDays(6));
        Map<Long, Integer> map = new HashMap<>();
        for (FedDayStat s : stats) {
            map.put(s.getStationId(), s.getFedDays() == null ? 0 : s.getFedDays());
        }
        return map;
    }
}
