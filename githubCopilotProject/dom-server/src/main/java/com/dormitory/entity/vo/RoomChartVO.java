package com.dormitory.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

/**
 * ダッシュボード - 部屋ステータス分布チャートVO（ECharts Pie用）
 */
@Data
public class RoomChartVO {
    private List<ChartItem> series;

    @Data
    @AllArgsConstructor
    public static class ChartItem {
        private String name;
        private Integer value;
    }
}
