package com.dormitory.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

/**
 * ダッシュボード - 月別入退居推移チャートVO（ECharts Bar用）
 */
@Data
public class TrendChartVO {
    private List<String> categories;
    private List<SeriesItem> series;

    @Data
    @AllArgsConstructor
    public static class SeriesItem {
        private String name;
        private List<Integer> data;
    }
}
