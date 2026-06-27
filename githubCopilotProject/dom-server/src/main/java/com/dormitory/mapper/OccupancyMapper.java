package com.dormitory.mapper;

import com.dormitory.entity.OccupancyHistory;
import com.dormitory.entity.MoveInApplication;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 入退寮 Mapper
 */
public interface OccupancyMapper {

    // ========== 入居申請 ==========

    List<MoveInApplication> selectApplicationPage(@Param("status") String status,
                                                   @Param("offset") Integer offset,
                                                   @Param("size") Integer size);

    Long countApplicationPage(@Param("status") String status);

    MoveInApplication selectApplicationById(@Param("id") Long id);

    int insertApplication(MoveInApplication app);

    int updateApplicationStatus(@Param("id") Long id,
                                 @Param("status") String status,
                                 @Param("reviewerComment") String reviewerComment,
                                 @Param("reviewedBy") Long reviewedBy,
                                 @Param("reviewedAt") String reviewedAt);

    int updateApplication(MoveInApplication app);

    int deleteApplicationById(@Param("id") Long id);

    // ========== 入退履歴 ==========

    List<OccupancyHistory> selectOccupancyPage(@Param("residentId") Long residentId,
                                                @Param("roomId") Long roomId,
                                                @Param("status") String status,
                                                @Param("q") String q,
                                                @Param("offset") Integer offset,
                                                @Param("size") Integer size);

    Long countOccupancyPage(@Param("residentId") Long residentId,
                            @Param("roomId") Long roomId,
                            @Param("status") String status,
                            @Param("q") String q);

    OccupancyHistory selectOccupancyById(@Param("id") Long id);

    int insertOccupancy(OccupancyHistory occ);

    int checkoutOccupancy(@Param("id") Long id,
                          @Param("checkOutDate") String checkOutDate,
                          @Param("checkOutReason") String checkOutReason,
                          @Param("status") String status);

    /** 全履歴を論理削除 */
    int deleteAllOccupancyHistory();

    /** 统计在住者数 */
    Long countActiveOccupancy();

    /** 统计在住者数（按房间） */
    Long countActiveByRoomId(@Param("roomId") Long roomId);

    /** 获取月度统计 */
    List<OccupancyHistory> selectByDateRange(@Param("startDate") String startDate,
                                              @Param("endDate") String endDate);
}
