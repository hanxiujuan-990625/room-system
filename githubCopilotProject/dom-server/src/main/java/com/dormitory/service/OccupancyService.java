package com.dormitory.service;

import com.dormitory.entity.vo.ApplicationVO;
import com.dormitory.entity.vo.OccupancyVO;
import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.dto.*;

/**
 * 入退寮管理 Service
 */
public interface OccupancyService {

    /** 申請一覧 */
    PageResult<ApplicationVO> applicationPage(String status, Integer page, Integer pageSize);

    /** 申請詳細 */
    ApplicationVO getApplicationById(Long id);

    /** 新規申請 */
    ApplicationVO createApplication(ApplicationCreateDTO dto, Long userId);

    /** 承認 */
    void approveApplication(Long id, ReviewApplicationDTO dto, Long userId);

    /** 却下 */
    void rejectApplication(Long id, ReviewApplicationDTO dto, Long userId);

    /** 申請更新 */
    ApplicationVO updateApplication(Long id, ApplicationCreateDTO dto);

    /** 申請削除 */
    void deleteApplication(Long id);

    /** 部屋割当（入居実行） */
    void assignRoom(AssignRoomDTO dto, Long userId);

    /** 入退履歴一覧 */
    PageResult<OccupancyVO> occupancyPage(Long residentId, Long roomId, String status, String q, Integer page, Integer pageSize);

    /** 入退履歴詳細 */
    OccupancyVO getOccupancyById(Long id);

    /** 退居処理 */
    void checkout(Long id, CheckoutDTO dto, Long userId);

    /** 入居者の現在の在住情報を取得 */
    OccupancyVO getActiveOccupancyByResident(Long residentId);

    /** 全入退履歴を削除 */
    void deleteAllHistory();
}
