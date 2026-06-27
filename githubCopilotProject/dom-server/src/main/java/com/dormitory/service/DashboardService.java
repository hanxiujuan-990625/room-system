package com.dormitory.service;

import com.dormitory.entity.vo.DashboardVO;
import com.dormitory.entity.vo.RoomChartVO;
import com.dormitory.entity.vo.TrendChartVO;

/**
 * ダッシュボード Service
 */
public interface DashboardService {

    /** 統計情報 */
    DashboardVO getStats();

    /** 部屋ステータス分布（ECharts Pie用） */
    RoomChartVO getRoomChart();

    /** 月別入退居推移（ECharts Bar用） */
    TrendChartVO getTrendChart();
}
