package com.lisenhang.petfeeding.controller;

import com.lisenhang.petfeeding.common.Result;
import com.lisenhang.petfeeding.dto.DashboardVO;
import com.lisenhang.petfeeding.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 数据看板。 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public Result<DashboardVO> dashboard(@RequestParam(required = false) Double lat,
                                         @RequestParam(required = false) Double lng) {
        return Result.ok(dashboardService.dashboard(lat, lng));
    }
}
