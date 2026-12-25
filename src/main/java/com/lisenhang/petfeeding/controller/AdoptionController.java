package com.lisenhang.petfeeding.controller;

import com.lisenhang.petfeeding.common.Result;
import com.lisenhang.petfeeding.dto.AdoptionRequest;
import com.lisenhang.petfeeding.dto.AdoptionVO;
import com.lisenhang.petfeeding.dto.PageVO;
import com.lisenhang.petfeeding.service.AdoptionService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.Map;

/**
 * 领养公告接口。
 * 公告面向校内外爱心人士，状态流转：待领养 → 已领养 / 已下架。
 */
@RestController
@RequestMapping("/api/adoptions")
public class AdoptionController {

    private final AdoptionService adoptionService;

    public AdoptionController(AdoptionService adoptionService) {
        this.adoptionService = adoptionService;
    }

    /** 公告列表：关键词匹配标题与正文，可按状态筛选 */
    @GetMapping
    public Result<PageVO<AdoptionVO>> page(@RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) String status,
                                           @RequestParam(required = false, defaultValue = "1") Integer page,
                                           @RequestParam(required = false, defaultValue = "9") Integer size) {
        return Result.ok(adoptionService.page(keyword, status, page, size));
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.ok(adoptionService.stats());
    }

    @PostMapping
    public Result<AdoptionVO> create(@RequestBody @Valid AdoptionRequest request) {
        return Result.ok("领养公告已发布", adoptionService.create(request));
    }

    @PutMapping("/{id}")
    public Result<AdoptionVO> update(@PathVariable Long id, @RequestBody @Valid AdoptionRequest request) {
        return Result.ok("领养公告已更新", adoptionService.update(id, request));
    }

    /** 只改状态：status = OPEN / DONE / CLOSED */
    @PatchMapping("/{id}/status")
    public Result<AdoptionVO> changeStatus(@PathVariable Long id, @RequestParam String status) {
        return Result.ok("公告状态已更新", adoptionService.changeStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        adoptionService.delete(id);
        return Result.ok("领养公告已删除", true);
    }
}
