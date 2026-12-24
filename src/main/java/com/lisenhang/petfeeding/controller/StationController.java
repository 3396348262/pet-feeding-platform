package com.lisenhang.petfeeding.controller;

import com.lisenhang.petfeeding.common.BusinessException;
import com.lisenhang.petfeeding.common.Result;
import com.lisenhang.petfeeding.config.UserContext;
import com.lisenhang.petfeeding.dto.GeoPoint;
import com.lisenhang.petfeeding.dto.PageVO;
import com.lisenhang.petfeeding.dto.SmartQueryVO;
import com.lisenhang.petfeeding.dto.StationRequest;
import com.lisenhang.petfeeding.dto.StationVO;
import com.lisenhang.petfeeding.service.SmartQueryService;
import com.lisenhang.petfeeding.service.StationService;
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
import java.util.List;
import java.util.Map;

/**
 * 站台接口。
 * 参数来源按语义区分：查询条件 @RequestParam、资源编号 @PathVariable、新增修改 @RequestBody。
 */
@RestController
@RequestMapping("/api/stations")
public class StationController {

    private final StationService stationService;
    private final SmartQueryService smartQueryService;

    public StationController(StationService stationService, SmartQueryService smartQueryService) {
        this.stationService = stationService;
        this.smartQueryService = smartQueryService;
    }

    /** 列表：关键字、我的位置、排序、只看未喂完、分页 */
    @GetMapping
    public Result<PageVO<StationVO>> page(@RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) Double lat,
                                          @RequestParam(required = false) Double lng,
                                          @RequestParam(required = false, defaultValue = "distance") String sort,
                                          @RequestParam(required = false) Boolean unfedOnly,
                                          @RequestParam(required = false, defaultValue = "1") Integer page,
                                          @RequestParam(required = false, defaultValue = "12") Integer size) {
        return Result.ok(stationService.page(keyword, lat, lng, sort, unfedOnly, page, size));
    }

    /** 全量（供路线、看板等一次取完） */
    @GetMapping("/all")
    public Result<List<StationVO>> all(@RequestParam(required = false) Double lat,
                                       @RequestParam(required = false) Double lng) {
        return Result.ok(stationService.listAll(lat, lng));
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats(@RequestParam(required = false) Double lat,
                                             @RequestParam(required = false) Double lng) {
        return Result.ok(stationService.stats(lat, lng));
    }

    /** 智能检索：中文条件解析 */
    @GetMapping("/smart-search")
    public Result<SmartQueryVO> smartSearch(@RequestParam String q,
                                            @RequestParam(required = false) Double lat,
                                            @RequestParam(required = false) Double lng) {
        return Result.ok(smartQueryService.search(q, lat, lng));
    }

    /** 地址解析预览 */
    @GetMapping("/geocode")
    public Result<GeoPoint> geocode(@RequestParam String address) {
        return Result.ok(stationService.resolveAddress(address));
    }

    @GetMapping("/{id}")
    public Result<StationVO> detail(@PathVariable Long id) {
        return Result.ok(stationService.detail(id));
    }

    @PostMapping
    public Result<StationVO> create(@RequestBody @Valid StationRequest request) {
        return Result.ok("站台添加成功", stationService.create(request, UserContext.id()));
    }

    @PutMapping("/{id}")
    public Result<StationVO> update(@PathVariable Long id, @RequestBody @Valid StationRequest request) {
        return Result.ok("站台修改成功", stationService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        stationService.delete(id);
        return Result.ok("站台已删除", true);
    }

    /** 投喂打卡：period = morning / noon / evening */
    @PatchMapping("/{id}/feed")
    public Result<StationVO> feed(@PathVariable Long id, @RequestParam String period) {
        if (UserContext.get() == null) {
            throw new BusinessException(401, "请先登录");
        }
        return Result.ok("投喂状态已更新", stationService.feed(id, period, UserContext.id()));
    }
}
