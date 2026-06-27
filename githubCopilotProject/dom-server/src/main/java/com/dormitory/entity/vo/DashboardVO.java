package com.dormitory.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * ダッシュボード統計VO
 */
@Data
@AllArgsConstructor
public class DashboardVO {
    private long dormitoryCount;
    private long roomCount;
    private long residentCount;
    private long activeOccupancyCount;
}
