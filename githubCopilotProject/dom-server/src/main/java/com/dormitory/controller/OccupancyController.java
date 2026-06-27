package com.dormitory.controller;

import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.common.Result;
import com.dormitory.entity.dto.*;
import com.dormitory.entity.vo.ApplicationVO;
import com.dormitory.entity.vo.OccupancyVO;
import com.dormitory.service.OccupancyService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 入退寮管理 Controller
 * 前端API: /api/v1/move-in, /api/v1/occupancy
 */
@RestController
@RequestMapping("/api/v1")
public class OccupancyController {

    private final OccupancyService occupancyService;

    public OccupancyController(OccupancyService occupancyService) {
        this.occupancyService = occupancyService;
    }

    // ========== 入居申請 ==========

    /** 申請一覧 */
    @GetMapping("/move-in/applications")
    public Result<PageResult<ApplicationVO>> applications(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(name = "page_size", defaultValue = "10") Integer pageSize) {
        return Result.success(occupancyService.applicationPage(status, page, pageSize));
    }

    /** 申請詳細 */
    @GetMapping("/move-in/applications/{id}")
    public Result<ApplicationVO> getApplication(@PathVariable Long id) {
        return Result.success(occupancyService.getApplicationById(id));
    }

    /** 新規申請 */
    @PostMapping("/move-in/applications")
    public Result<ApplicationVO> createApplication(@Valid @RequestBody ApplicationCreateDTO dto,
                                                    HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success("申請成功", occupancyService.createApplication(dto, userId));
    }

    /** 承認 */
    @PutMapping("/move-in/applications/{id}/approve")
    public Result<Void> approve(@PathVariable Long id, @RequestBody ReviewApplicationDTO dto,
                                 HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        occupancyService.approveApplication(id, dto, userId);
        return Result.success("承認成功", null);
    }

    /** 却下 */
    @PutMapping("/move-in/applications/{id}/reject")
    public Result<Void> reject(@PathVariable Long id, @RequestBody ReviewApplicationDTO dto,
                                HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        occupancyService.rejectApplication(id, dto, userId);
        return Result.success("却下成功", null);
    }

    /** 申請更新 */
    @PutMapping("/move-in/applications/{id}")
    public Result<ApplicationVO> updateApplication(@PathVariable Long id,
                                                    @RequestBody ApplicationCreateDTO dto) {
        return Result.success("更新成功", occupancyService.updateApplication(id, dto));
    }

    /** 申請削除 */
    @DeleteMapping("/move-in/applications/{id}")
    public Result<Void> deleteApplication(@PathVariable Long id) {
        occupancyService.deleteApplication(id);
        return Result.success("削除しました", null);
    }

    // ========== 入退履歴 ==========

    /** 部屋割当 */
    @PostMapping("/occupancy/assign")
    public Result<Void> assignRoom(@Valid @RequestBody AssignRoomDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        occupancyService.assignRoom(dto, userId);
        return Result.success("入居処理成功", null);
    }

    /** 入退履歴一覧 */
    @GetMapping("/occupancy/history")
    public Result<PageResult<OccupancyVO>> history(
            @RequestParam(required = false) Long residentId,
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(name = "page_size", defaultValue = "10") Integer pageSize) {
        return Result.success(occupancyService.occupancyPage(residentId, roomId, status, q, page, pageSize));
    }

    /** 入退履歴詳細 */
    @GetMapping("/occupancy/history/{id}")
    public Result<OccupancyVO> getOccupancy(@PathVariable Long id) {
        return Result.success(occupancyService.getOccupancyById(id));
    }

    /** 入居者の現在の在住情報取得 */
    @GetMapping("/occupancy/active/{residentId}")
    public Result<OccupancyVO> getActiveOccupancy(@PathVariable Long residentId) {
        OccupancyVO vo = occupancyService.getActiveOccupancyByResident(residentId);
        return Result.success(vo);
    }

    /** 全入退履歴削除 */
    @DeleteMapping("/occupancy/history/all")
    public Result<Void> deleteAllHistory() {
        occupancyService.deleteAllHistory();
        return Result.success("全ての入退履歴を削除しました", null);
    }

    /** 退居処理 */
    @PutMapping("/occupancy/{id}/checkout")
    public Result<Void> checkout(@PathVariable Long id, @Valid @RequestBody CheckoutDTO dto,
                                  HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        occupancyService.checkout(id, dto, userId);
        return Result.success("退居処理成功", null);
    }
}
