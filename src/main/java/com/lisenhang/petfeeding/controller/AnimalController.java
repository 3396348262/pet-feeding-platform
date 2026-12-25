package com.lisenhang.petfeeding.controller;

import com.lisenhang.petfeeding.common.Result;
import com.lisenhang.petfeeding.dto.AnimalRequest;
import com.lisenhang.petfeeding.dto.AnimalVO;
import com.lisenhang.petfeeding.dto.PageVO;
import com.lisenhang.petfeeding.service.AnimalService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 动物档案接口。
 * 每只动物挂在某个投喂站台下，记录昵称、种类、性别、绝育疫苗情况和健康备注。
 */
@RestController
@RequestMapping("/api/animals")
public class AnimalController {

    private final AnimalService animalService;

    public AnimalController(AnimalService animalService) {
        this.animalService = animalService;
    }

    /** 分页列表：关键词匹配昵称或种类，可按站台筛选、只看可领养 */
    @GetMapping
    public Result<PageVO<AnimalVO>> page(@RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) Long stationId,
                                         @RequestParam(required = false) Boolean adoptable,
                                         @RequestParam(required = false, defaultValue = "1") Integer page,
                                         @RequestParam(required = false, defaultValue = "8") Integer size) {
        return Result.ok(animalService.page(keyword, stationId, adoptable, page, size));
    }

    /** 全量（供领养公告选择动物、工作台展示站点动物数） */
    @GetMapping("/all")
    public Result<List<AnimalVO>> all(@RequestParam(required = false) Long stationId) {
        return Result.ok(animalService.listAll(stationId));
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.ok(animalService.stats());
    }

    @PostMapping
    public Result<AnimalVO> create(@RequestBody @Valid AnimalRequest request) {
        return Result.ok("动物档案已添加", animalService.create(request));
    }

    @PutMapping("/{id}")
    public Result<AnimalVO> update(@PathVariable Long id, @RequestBody @Valid AnimalRequest request) {
        return Result.ok("动物档案已更新", animalService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        animalService.delete(id);
        return Result.ok("动物档案已删除", true);
    }
}
