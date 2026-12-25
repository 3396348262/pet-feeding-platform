package com.lisenhang.petfeeding.service;

import com.lisenhang.petfeeding.common.BusinessException;
import com.lisenhang.petfeeding.config.UserContext;
import com.lisenhang.petfeeding.dto.AdoptionRequest;
import com.lisenhang.petfeeding.dto.AdoptionVO;
import com.lisenhang.petfeeding.dto.PageVO;
import com.lisenhang.petfeeding.entity.Adoption;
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
 * 领养公告业务。
 * 一条公告对应一只动物档案；状态在“待领养 / 已领养 / 已下架”之间流转，
 * 标记为已领养时会同时把动物档案的“可领养”改为否，避免重复被领养。
 */
@Service
public class AdoptionService {

    private final AdoptionMapper adoptionMapper;
    private final AnimalMapper animalMapper;
    private final StationMapper stationMapper;

    public AdoptionService(AdoptionMapper adoptionMapper, AnimalMapper animalMapper, StationMapper stationMapper) {
        this.adoptionMapper = adoptionMapper;
        this.animalMapper = animalMapper;
        this.stationMapper = stationMapper;
    }

    public PageVO<AdoptionVO> page(String keyword, String status, Integer page, Integer size) {
        String kw = keyword == null || keyword.trim().isEmpty() ? null : keyword.trim();
        String st = status == null || status.trim().isEmpty() ? null : status.trim().toUpperCase();

        int p = page == null || page < 1 ? 1 : page;
        int sz = size == null || size < 1 ? 9 : Math.min(size, 100);

        long total = adoptionMapper.countList(kw, st);
        List<Adoption> rows = adoptionMapper.selectList(kw, st, (p - 1) * sz, sz);
        return new PageVO<>(decorate(rows), total, p, sz);
    }

    public Map<String, Object> stats() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("open", adoptionMapper.countByStatus("OPEN"));
        data.put("done", adoptionMapper.countByStatus("DONE"));
        data.put("closed", adoptionMapper.countByStatus("CLOSED"));
        return data;
    }

    @Transactional
    public AdoptionVO create(AdoptionRequest req) {
        Animal animal = requireAnimal(req.getAnimalId());
        if (hasOpen(animal.getId())) {
            throw new BusinessException(400, "这只动物已经有一条待领养的公告了");
        }
        Adoption adoption = new Adoption();
        fill(adoption, req);
        adoption.setCreateBy(UserContext.id());
        adoption.setPublishTime(LocalDateTime.now());
        adoption.setUpdateTime(LocalDateTime.now());
        adoptionMapper.insert(adoption);

        // 发布公告即视为可领养，省得用户再去档案里改一次
        markAdoptable(animal, "OPEN".equals(adoption.getStatus()));
        return decorateOne(adoption);
    }

    @Transactional
    public AdoptionVO update(Long id, AdoptionRequest req) {
        Adoption adoption = adoptionMapper.selectById(id);
        if (adoption == null) {
            throw new BusinessException(404, "领养公告不存在，可能已被删除");
        }
        Animal animal = requireAnimal(req.getAnimalId());
        fill(adoption, req);
        adoption.setUpdateTime(LocalDateTime.now());
        adoptionMapper.update(adoption);

        markAdoptable(animal, "OPEN".equals(adoption.getStatus()));
        return decorateOne(adoption);
    }

    /** 只改状态：一键标记已领养 / 重新上架 */
    @Transactional
    public AdoptionVO changeStatus(Long id, String status) {
        Adoption adoption = adoptionMapper.selectById(id);
        if (adoption == null) {
            throw new BusinessException(404, "领养公告不存在，可能已被删除");
        }
        String target = status == null ? "" : status.trim().toUpperCase();
        if (!"OPEN".equals(target) && !"DONE".equals(target) && !"CLOSED".equals(target)) {
            throw new BusinessException(400, "状态只能是 OPEN、DONE 或 CLOSED");
        }
        adoptionMapper.updateStatus(id, target);
        adoption.setStatus(target);

        Animal animal = animalMapper.selectById(adoption.getAnimalId());
        if (animal != null) {
            markAdoptable(animal, "OPEN".equals(target));
        }
        return decorateOne(adoption);
    }

    @Transactional
    public void delete(Long id) {
        Adoption adoption = adoptionMapper.selectById(id);
        if (adoption == null) {
            throw new BusinessException(404, "领养公告不存在，可能已被删除");
        }
        adoptionMapper.deleteById(id);
    }

    private boolean hasOpen(Long animalId) {
        for (Adoption a : adoptionMapper.selectList(null, "OPEN", 0, 100)) {
            if (animalId.equals(a.getAnimalId())) {
                return true;
            }
        }
        return false;
    }

    private void markAdoptable(Animal animal, boolean adoptable) {
        boolean current = Boolean.TRUE.equals(animal.getAdoptable());
        if (current == adoptable) {
            return;
        }
        animal.setAdoptable(adoptable);
        animal.setUpdateTime(LocalDateTime.now());
        animalMapper.update(animal);
    }

    private AdoptionVO decorateOne(Adoption adoption) {
        return decorate(java.util.Collections.singletonList(adoption)).get(0);
    }

    /** 公告本身不冗余动物与站台信息，统一在这里补全，前端一次请求就够 */
    private List<AdoptionVO> decorate(List<Adoption> rows) {
        Map<Long, Animal> animals = new HashMap<>();
        for (Animal a : animalMapper.selectAll(null)) {
            animals.put(a.getId(), a);
        }
        Map<Long, String> stationNames = new HashMap<>();
        for (Station s : stationMapper.selectList(null, false)) {
            stationNames.put(s.getId(), s.getStationName());
        }

        List<AdoptionVO> list = new ArrayList<>();
        for (Adoption a : rows) {
            Animal animal = animals.get(a.getAnimalId());
            String animalName = animal == null ? "未知动物" : animal.getAnimalName();
            String species = animal == null ? "" : animal.getSpecies();
            String stationName = animal == null ? "" : stationNames.getOrDefault(animal.getStationId(), "未关联站台");
            list.add(AdoptionVO.of(a, animalName, species, stationName));
        }
        return list;
    }

    private void fill(Adoption adoption, AdoptionRequest req) {
        adoption.setAnimalId(req.getAnimalId());
        adoption.setTitle(req.getTitle().trim());
        adoption.setDescription(req.getDescription() == null ? null : req.getDescription().trim());
        adoption.setContact(req.getContact().trim());
        String status = req.getStatus() == null ? "OPEN" : req.getStatus().trim().toUpperCase();
        adoption.setStatus("DONE".equals(status) || "CLOSED".equals(status) ? status : "OPEN");
    }

    private Animal requireAnimal(Long animalId) {
        Animal animal = animalId == null ? null : animalMapper.selectById(animalId);
        if (animal == null) {
            throw new BusinessException(400, "所选动物档案不存在，请重新选择");
        }
        return animal;
    }
}
