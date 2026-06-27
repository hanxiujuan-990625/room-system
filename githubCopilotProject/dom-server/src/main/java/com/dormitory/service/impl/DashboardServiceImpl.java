package com.dormitory.service.impl;

import com.dormitory.entity.OccupancyHistory;
import com.dormitory.entity.vo.DashboardVO;
import com.dormitory.entity.vo.RoomChartVO;
import com.dormitory.entity.vo.TrendChartVO;
import com.dormitory.mapper.DormitoryMapper;
import com.dormitory.mapper.OccupancyMapper;
import com.dormitory.mapper.ResidentMapper;
import com.dormitory.mapper.RoomMapper;
import com.dormitory.service.DashboardService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * ダッシュボード Service 実装
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    private final DormitoryMapper dormitoryMapper;
    private final RoomMapper roomMapper;
    private final ResidentMapper residentMapper;
    private final OccupancyMapper occupancyMapper;

    public DashboardServiceImpl(DormitoryMapper dormitoryMapper, RoomMapper roomMapper,
                                 ResidentMapper residentMapper, OccupancyMapper occupancyMapper) {
        this.dormitoryMapper = dormitoryMapper;
        this.roomMapper = roomMapper;
        this.residentMapper = residentMapper;
        this.occupancyMapper = occupancyMapper;
    }

    @Override
    public DashboardVO getStats() {
        return new DashboardVO(
                dormitoryMapper.countTotal(),
                roomMapper.countTotal(),
                residentMapper.countTotal(),
                occupancyMapper.countActiveOccupancy()
        );
    }

    @Override
    public RoomChartVO getRoomChart() {
        long available = roomMapper.countByStatus("available");
        long occupied = roomMapper.countByStatus("occupied");
        long maintenance = roomMapper.countByStatus("maintenance");

        RoomChartVO vo = new RoomChartVO();
        vo.setSeries(Arrays.asList(
                new RoomChartVO.ChartItem("空室", (int) available),
                new RoomChartVO.ChartItem("入居中", (int) occupied),
                new RoomChartVO.ChartItem("メンテナンス中", (int) maintenance)
        ));
        return vo;
    }

    @Override
    public TrendChartVO getTrendChart() {
        TrendChartVO vo = new TrendChartVO();
        List<String> categories = new ArrayList<>();
        List<Integer> moveInData = new ArrayList<>();
        List<Integer> moveOutData = new ArrayList<>();

        LocalDate now = LocalDate.now();
        for (int i = 5; i >= 0; i--) {
            LocalDate d = now.minusMonths(i);
            String label = d.getYear() + "/" + String.format("%02d", d.getMonthValue());
            categories.add(label);

            String startDate = d.withDayOfMonth(1).toString();
            String endDate = d.withDayOfMonth(d.lengthOfMonth()).toString();

            List<OccupancyHistory> records = occupancyMapper.selectByDateRange(startDate, endDate);
            long moveIn = records.stream()
                    .filter(o -> o.getCheckInDate() != null
                            && o.getCheckInDate().toString().compareTo(startDate) >= 0
                            && o.getCheckInDate().toString().compareTo(endDate) <= 0)
                    .count();
            long moveOut = records.stream()
                    .filter(o -> o.getCheckOutDate() != null
                            && o.getCheckOutDate().toString().compareTo(startDate) >= 0
                            && o.getCheckOutDate().toString().compareTo(endDate) <= 0)
                    .count();
            moveInData.add((int) moveIn);
            moveOutData.add((int) moveOut);
        }

        vo.setCategories(categories);
        vo.setSeries(Arrays.asList(
                new TrendChartVO.SeriesItem("入居", moveInData),
                new TrendChartVO.SeriesItem("退居", moveOutData)
        ));
        return vo;
    }
}
