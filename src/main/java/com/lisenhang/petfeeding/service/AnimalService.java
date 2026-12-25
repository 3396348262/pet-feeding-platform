package com.lisenhang.petfeeding.service;

import com.lisenhang.petfeeding.common.BusinessException;
import com.lisenhang.petfeeding.config.UserContext;
import com.lisenhang.petfeeding.dto.AnimalRequest;
import com.lisenhang.petfeeding.dto.AnimalVO;
import com.lisenhang.petfeeding.dto.PageVO;
import com.lisenhang.petfeeding.entity.Animal;
import com.lisenhang.petfeeding.entity.Station;
import com.lisenhang.petfeeding.mapper.AdoptionMapper;
import com.lisenhang.petfeeding.mapper.AnimalMapper;
import com.lisenhang.petfeeding.mapper.StationMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 动物档案业务：分页查询、按站台列出、增删改。
 * 一个站台可以登记多只动物，档案里的“可领养”标记决定能否发布领养公告。
 */
@Service
public class AnimalService {

    private final AnimalMapper animalMapper;
    private final StationMapper stationMapper;
    private final AdoptionMapper adoptionMapper;

    public AnimalService(AnimalMapper animalMapper, StationMapper stationMapper, AdoptionMapper adoptionMapper) {
        this.animalMapper = animalMapper;
        this.stationMapper = stationMapper;
        this.adoptionMapper = adoptionMapper;
    }

    public PageVO<AnimalVO> page(String keyword, Long stationId, Boolean adoptable, Integer page, Integer size) {
        String kw = keyword == null || keyword.trim().isEmpty() ? null : keyword.trim();
        boolean onlyAdoptable = Boolean.TRUE.equals(adoptable);

        int p = page == null || page < 1 ? 1 : page;
        int sz = size == null || size < 1 ? 8 : Math.min(size, 100);

        long total = animalMapper.countList(kw, stationId, onlyAdoptable);
        List<Animal> animals = animalMapper.selectList(kw, stationId, onlyAdoptable, (p - 1) * sz, sz);

        Map<Long, String> stationNames = stationNameMap();
        List<AnimalVO> list = new ArrayList<>();
        for (Animal a : animals) {
            list.add(AnimalVO.of(a, stationNames.get(a.getStationId())));
        }
        return new PageVO<>(list, total, p, sz);
    }

    /** 不分页，供领养公告的动物下拉、站台详情展开使用 */
    public List<AnimalVO> listAll(Long stationId) {
        List<Animal> animals = animalMapper.selectAll(stationId);
        Map<Long, String> stationNames = stationNameMap();
        List<AnimalVO> list = new ArrayList<>();
        for (Animal a : animals) {
            list.add(AnimalVO.of(a, stationNames.get(a.getStationId())));
        }
        return list;
    }

    /** 档案概览：总数、可领养数、按种类分布 */
    public Map<String, Object> stats() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", animalMapper.countAll());
        data.put("adoptable", animalMapper.countAdoptable());

        Map<String, Integer> bySpecies = new LinkedHashMap<>();
        for (Animal a : animalMapper.selectAll(null)) {
            bySpecies.merge(a.getSpecies(), 1, Integer::sum);
        }
        data.put("bySpecies", bySpecies);
        return data;
    }

    @Transactional
    public AnimalVO create(AnimalRequest req) {
        Station station = requireStation(req.getStationId());
        Animal animal = new Animal();
        fill(animal, req);
        animal.setCreateBy(UserContext.id());
        animal.setCreateTime(LocalDateTime.now());
        animal.setUpdateTime(LocalDateTime.now());
        animalMapper.insert(animal);
        return AnimalVO.of(animal, station.getStationName());
    }

    @Transactional
    public AnimalVO update(Long id, AnimalRequest req) {
        Animal animal = animalMapper.selectById(id);
        if (animal == null) {
            throw new BusinessException(404, "动物档案不存在，可能已被删除");
        }
        Station station = requireStation(req.getStationId());
        fill(animal, req);
        animal.setUpdateTime(LocalDateTime.now());
        animalMapper.update(animal);
        return AnimalVO.of(animal, station.getStationName());
    }

    @Transactional
    public void delete(Long id) {
        Animal animal = animalMapper.selectById(id);
        if (animal == null) {
            throw new BusinessException(404, "动物档案不存在，可能已被删除");
        }
        long publishing = adoptionMapper.countByAnimal(id);
        if (publishing > 0) {
            throw new BusinessException(400, "该动物还有 " + publishing + " 条领养公告，请先删除公告再删除档案");
        }
        animalMapper.deleteById(id);
    }

    private void fill(Animal animal, AnimalRequest req) {
        animal.setStationId(req.getStationId());
        animal.setAnimalName(req.getAnimalName().trim());
        animal.setSpecies(req.getSpecies().trim());
        animal.setGender(req.getGender() == null || req.getGender().trim().isEmpty() ? "未知" : req.getGender().trim());
        animal.setSterilized(Boolean.TRUE.equals(req.getSterilized()));
        animal.setVaccinated(Boolean.TRUE.equals(req.getVaccinated()));
        animal.setHealthNote(req.getHealthNote() == null ? null : req.getHealthNote().trim());
        animal.setAdoptable(Boolean.TRUE.equals(req.getAdoptable()));
    }

    private Station requireStation(Long stationId) {
        Station station = stationId == null ? null : stationMapper.selectById(stationId);
        if (station == null) {
            throw new BusinessException(400, "所属站台不存在，请重新选择");
        }
        return station;
    }

    /** 一次性取出全部站台做 id→名称 映射，避免逐条查询 */
    private Map<Long, String> stationNameMap() {
        Map<Long, String> map = new HashMap<>();
        for (Station s : stationMapper.selectList(null, false)) {
            map.put(s.getId(), s.getStationName());
        }
        return map;
    }
}
