package com.lisenhang.petfeeding.service;

import com.lisenhang.petfeeding.common.BusinessException;
import com.lisenhang.petfeeding.dto.GeoPoint;
import com.lisenhang.petfeeding.dto.PageVO;
import com.lisenhang.petfeeding.dto.StationRequest;
import com.lisenhang.petfeeding.dto.StationVO;
import com.lisenhang.petfeeding.entity.FeedRecord;
import com.lisenhang.petfeeding.entity.Station;
import com.lisenhang.petfeeding.mapper.FeedRecordMapper;
import com.lisenhang.petfeeding.mapper.StationMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 站台业务：查询（含距离排序、分页）、新增、修改、删除、投喂打卡、统计。
 */
@Service
public class StationService {

    private final StationMapper stationMapper;
    private final FeedRecordMapper feedRecordMapper;
    private final GeoService geoService;

    public StationService(StationMapper stationMapper, FeedRecordMapper feedRecordMapper, GeoService geoService) {
        this.stationMapper = stationMapper;
        this.feedRecordMapper = feedRecordMapper;
        this.geoService = geoService;
    }

    /** 每次读取前把昨天的三餐状态复位，保证“今天是否投喂”语义正确 */
    public void refreshDailyState() {
        stationMapper.resetStateBefore(LocalDate.now());
    }

    public PageVO<StationVO> page(String keyword, Double lat, Double lng, String sort,
                                  Boolean unfedOnly, Integer page, Integer size) {
        refreshDailyState();
        List<Station> stations = stationMapper.selectList(
                keyword == null || keyword.trim().isEmpty() ? null : keyword.trim(),
                Boolean.TRUE.equals(unfedOnly));

        List<StationVO> all = new ArrayList<>();
        for (Station s : stations) {
            all.add(StationVO.of(s, GeoService.distanceKm(lat, lng, s.getLatitude(), s.getLongitude())));
        }
        all.sort(comparator(sort));

        int p = page == null || page < 1 ? 1 : page;
        int sz = size == null || size < 1 ? 12 : Math.min(size, 100);
        int from = Math.min((p - 1) * sz, all.size());
        int to = Math.min(from + sz, all.size());
        List<StationVO> slice = new ArrayList<>(all.subList(from, to));
        return new PageVO<>(slice, all.size(), p, sz);
    }

    public List<StationVO> listAll(Double lat, Double lng) {
        refreshDailyState();
        List<Station> stations = stationMapper.selectList(null, false);
        List<StationVO> list = new ArrayList<>();
        for (Station s : stations) {
            list.add(StationVO.of(s, GeoService.distanceKm(lat, lng, s.getLatitude(), s.getLongitude())));
        }
        list.sort(comparator("distance"));
        return list;
    }

    private Comparator<StationVO> comparator(String sort) {
        String key = sort == null ? "distance" : sort.trim().toLowerCase();
        switch (key) {
            case "name":
                return Comparator.comparing(StationVO::getStationName, String.CASE_INSENSITIVE_ORDER);
            case "id":
                return Comparator.comparing(StationVO::getId).reversed();
            case "fed":
                return Comparator.comparing(StationVO::getFedCount);
            case "distance":
            default:
                return Comparator.comparing(StationVO::getDistanceKm,
                        Comparator.nullsLast(Comparator.naturalOrder()));
        }
    }

    public StationVO detail(Long id) {
        refreshDailyState();
        return StationVO.of(mustGet(id), null);
    }

    @Transactional
    public StationVO create(StationRequest req, Long userId) {
        String name = req.getStationName().trim();
        String address = req.getStationAddress().trim();
        if (stationMapper.selectByName(name) != null) {
            throw new BusinessException(409, "站台名称“" + name + "”已存在");
        }

        Station s = new Station();
        s.setStationName(name);
        s.setStationAddress(address);
        s.setMorningFed(Boolean.TRUE.equals(req.getMorningFed()));
        s.setNoonFed(Boolean.TRUE.equals(req.getNoonFed()));
        s.setEveningFed(Boolean.TRUE.equals(req.getEveningFed()));
        s.setStateDate(LocalDate.now());
        s.setCreateBy(userId);
        s.setCreateTime(LocalDateTime.now());
        s.setUpdateTime(LocalDateTime.now());
        applyCoordinate(s, req, null);
        stationMapper.insert(s);

        // 新增时如果直接勾了三餐，同步补投喂记录，保证历史统计一致
        LocalDate today = LocalDate.now();
        insertRecordIfNeeded(s, "morning", Boolean.TRUE.equals(s.getMorningFed()), userId, today);
        insertRecordIfNeeded(s, "noon", Boolean.TRUE.equals(s.getNoonFed()), userId, today);
        insertRecordIfNeeded(s, "evening", Boolean.TRUE.equals(s.getEveningFed()), userId, today);
        if (s.fedCount() > 0) {
            s.setLastFeedTime(LocalDateTime.now());
            stationMapper.updateFeedState(s);
        }
        return StationVO.of(s, null);
    }

    @Transactional
    public StationVO update(Long id, StationRequest req) {
        Station s = mustGet(id);
        String name = req.getStationName().trim();
        String address = req.getStationAddress().trim();

        Station sameName = stationMapper.selectByName(name);
        if (sameName != null && !Objects.equals(sameName.getId(), id)) {
            throw new BusinessException(409, "站台名称“" + name + "”已被其他站台使用");
        }

        boolean addressChanged = !s.getStationAddress().equals(address);
        s.setStationName(name);
        s.setStationAddress(address);
        s.setMorningFed(Boolean.TRUE.equals(req.getMorningFed()));
        s.setNoonFed(Boolean.TRUE.equals(req.getNoonFed()));
        s.setEveningFed(Boolean.TRUE.equals(req.getEveningFed()));
        s.setUpdateTime(LocalDateTime.now());
        applyCoordinate(s, req, addressChanged ? null : s);
        stationMapper.update(s);

        syncRecord(s, "morning", Boolean.TRUE.equals(s.getMorningFed()));
        syncRecord(s, "noon", Boolean.TRUE.equals(s.getNoonFed()));
        syncRecord(s, "evening", Boolean.TRUE.equals(s.getEveningFed()));
        return StationVO.of(s, null);
    }

    @Transactional
    public void delete(Long id) {
        mustGet(id);
        feedRecordMapper.deleteByStation(id);
        stationMapper.deleteById(id);
    }

    /** 投喂打卡：切换某餐状态，并同步 t_feed_record */
    @Transactional
    public StationVO feed(Long id, String period, Long userId) {
        Station s = mustGet(id);
        if (period == null) {
            throw new BusinessException(400, "缺少投喂时段 period");
        }
        LocalDate today = LocalDate.now();
        String p = period.trim().toLowerCase();
        switch (p) {
            case "morning":
                s.setMorningFed(!Boolean.TRUE.equals(s.getMorningFed()));
                break;
            case "noon":
                s.setNoonFed(!Boolean.TRUE.equals(s.getNoonFed()));
                break;
            case "evening":
                s.setEveningFed(!Boolean.TRUE.equals(s.getEveningFed()));
                break;
            default:
                throw new BusinessException(400, "投喂时段只能是 morning、noon 或 evening");
        }
        boolean nowFed = "morning".equals(p) ? Boolean.TRUE.equals(s.getMorningFed())
                : "noon".equals(p) ? Boolean.TRUE.equals(s.getNoonFed())
                : Boolean.TRUE.equals(s.getEveningFed());

        if (nowFed) {
            FeedRecord record = new FeedRecord();
            record.setStationId(id);
            record.setFeedDate(today);
            record.setPeriod(p);
            record.setOperatorId(userId);
            record.setFeedTime(LocalDateTime.now());
            feedRecordMapper.insert(record);
            s.setLastFeedTime(LocalDateTime.now());
        } else {
            feedRecordMapper.deleteOne(id, today, p);
        }
        s.setStateDate(today);
        s.setUpdateTime(LocalDateTime.now());
        stationMapper.updateFeedState(s);
        return StationVO.of(s, null);
    }

    public Map<String, Object> stats(Double lat, Double lng) {
        refreshDailyState();
        List<Station> all = stationMapper.selectList(null, false);
        int total = all.size();
        int complete = (int) all.stream().filter(x -> x.fedCount() == 3).count();

        StationVO nearest = null;
        double min = Double.MAX_VALUE;
        int noCoordinate = 0;
        for (Station s : all) {
            Double d = GeoService.distanceKm(lat, lng, s.getLatitude(), s.getLongitude());
            if (d == null) {
                noCoordinate++;
            } else if (d < min) {
                min = d;
                nearest = StationVO.of(s, d);
            }
        }

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("total", total);
        map.put("complete", complete);
        map.put("pending", total - complete);
        map.put("noCoordinate", noCoordinate);
        map.put("coverage", total == 0 ? 0 : (int) Math.round(complete * 100.0 / total));
        map.put("nearestName", nearest == null ? null : nearest.getStationName());
        map.put("nearestText", nearest == null ? null : nearest.getDistanceText());
        return map;
    }

    public GeoPoint resolveAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            throw new BusinessException(400, "地址不能为空");
        }
        GeoPoint point = geoService.geocode(address.trim());
        if (point == null) {
            throw new BusinessException(422, "该地址暂时解析不到坐标，可手动填写经纬度");
        }
        return point;
    }

    /** 给推荐、路线、看板复用：取全部站台（含距离） */
    public List<StationVO> withDistance(Double lat, Double lng) {
        return listAll(lat, lng);
    }

    public List<Station> rawAll() {
        refreshDailyState();
        return stationMapper.selectList(null, false);
    }

    public Station mustGet(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException(400, "站台编号不合法");
        }
        Station s = stationMapper.selectById(id);
        if (s == null) {
            throw new BusinessException(404, "站台不存在，编号：" + id);
        }
        return s;
    }

    // ------------------------------------------------------------------

    private void applyCoordinate(Station target, StationRequest req, Station previous) {
        if (req.getLatitude() != null && req.getLongitude() != null) {
            validateCoordinate(req.getLatitude(), req.getLongitude());
            target.setLatitude(req.getLatitude());
            target.setLongitude(req.getLongitude());
            return;
        }
        if (previous != null && previous.getLatitude() != null && previous.getLongitude() != null) {
            target.setLatitude(previous.getLatitude());
            target.setLongitude(previous.getLongitude());
            return;
        }
        GeoPoint point = geoService.geocode(target.getStationAddress());
        if (point != null) {
            target.setLatitude(point.getLatitude());
            target.setLongitude(point.getLongitude());
        } else {
            target.setLatitude(null);
            target.setLongitude(null);
        }
    }

    private void validateCoordinate(Double lat, Double lng) {
        if (lat < -90 || lat > 90) {
            throw new BusinessException(400, "纬度必须在 -90 ~ 90 之间");
        }
        if (lng < -180 || lng > 180) {
            throw new BusinessException(400, "经度必须在 -180 ~ 180 之间");
        }
    }

    private void insertRecordIfNeeded(Station s, String period, boolean fed, Long userId, LocalDate date) {
        if (!fed) {
            return;
        }
        FeedRecord record = new FeedRecord();
        record.setStationId(s.getId());
        record.setFeedDate(date);
        record.setPeriod(period);
        record.setOperatorId(userId);
        record.setFeedTime(LocalDateTime.now());
        feedRecordMapper.insert(record);
    }

    /** 修改站台时让记录与三餐状态保持一致 */
    private void syncRecord(Station s, String period, boolean fed) {
        LocalDate today = LocalDate.now();
        if (fed) {
            // 已有记录就不重复插入；这里用删除再插入保证唯一
            feedRecordMapper.deleteOne(s.getId(), today, period);
            FeedRecord record = new FeedRecord();
            record.setStationId(s.getId());
            record.setFeedDate(today);
            record.setPeriod(period);
            record.setOperatorId(s.getCreateBy());
            record.setFeedTime(LocalDateTime.now());
            feedRecordMapper.insert(record);
        } else {
            feedRecordMapper.deleteOne(s.getId(), today, period);
        }
    }

    /** 供看板复用：把站台状态按 ID 索引 */
    public Map<Long, Station> mapById(List<Station> stations) {
        return stations.stream().collect(Collectors.toMap(Station::getId, x -> x));
    }
}
