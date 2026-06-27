package com.dormitory.controller;

import com.dormitory.entity.common.Result;
import com.dormitory.entity.vo.*;
import com.dormitory.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ダッシュボード Controller
 */
@RestController
@RequestMapping("/api/v1")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /** 統計情報 */
    @GetMapping("/dashboard/stats")
    public Result<DashboardVO> stats() {
        return Result.success(dashboardService.getStats());
    }

    /** 部屋ステータス分布（ECharts Pie用） */
    @GetMapping("/dashboard/room-chart")
    public Result<RoomChartVO> roomChart() {
        return Result.success(dashboardService.getRoomChart());
    }

    /** 月別入退居推移（ECharts Bar用） */
    @GetMapping("/dashboard/trend-chart")
    public Result<TrendChartVO> trendChart() {
        return Result.success(dashboardService.getTrendChart());
    }
}
