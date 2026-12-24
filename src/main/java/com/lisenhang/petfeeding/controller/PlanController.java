package com.lisenhang.petfeeding.controller;

import com.lisenhang.petfeeding.common.Result;
import com.lisenhang.petfeeding.dto.PlanVO;
import com.lisenhang.petfeeding.dto.RouteVO;
import com.lisenhang.petfeeding.service.PlanService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 智能调度：今日推荐与路线规划。 */
@RestController
@RequestMapping("/api/plan")
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @GetMapping("/recommend")
    public Result<List<PlanVO>> recommend(@RequestParam(required = false) Double lat,
                                          @RequestParam(required = false) Double lng,
                                          @RequestParam(required = false, defaultValue = "6") Integer limit) {
        return Result.ok(planService.recommend(lat, lng, limit));
    }

    @GetMapping("/route")
    public Result<RouteVO> route(@RequestParam Double lat,
                                 @RequestParam Double lng,
                                 @RequestParam(required = false) Double radiusKm) {
        return Result.ok(planService.route(lat, lng, radiusKm));
    }
}
