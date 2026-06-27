package com.dormitory.controller;

import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.common.Result;
import com.dormitory.entity.dto.*;
import com.dormitory.entity.dto.RecommendRoomDTO;
import com.dormitory.entity.vo.RoomItemVO;
import com.dormitory.entity.vo.RoomVO;
import com.dormitory.entity.vo.VacantRoomVO;
import com.dormitory.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 部屋情報管理 Controller
 * 前端API: /api/v1/rooms
 */
@RestController
@RequestMapping("/api/v1/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    /** 分页查询 */
    @GetMapping
    public Result<PageResult<RoomVO>> page(
            @RequestParam(name = "dormitory_id", required = false) Long dormitoryId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(name = "page_size", defaultValue = "10") Integer pageSize) {
        return Result.success(roomService.page(dormitoryId, status, page, pageSize));
    }

    /** 查询详情 */
    @GetMapping("/{id}")
    public Result<RoomVO> getById(@PathVariable Long id) {
        return Result.success(roomService.getById(id));
    }

    /** 新增 */
    @PostMapping
    public Result<RoomVO> create(@Valid @RequestBody RoomCreateDTO dto) {
        return Result.success("作成成功", roomService.create(dto));
    }

    /** 更新 */
    @PutMapping("/{id}")
    public Result<RoomVO> update(@PathVariable Long id, @Valid @RequestBody RoomUpdateDTO dto) {
        return Result.success("更新成功", roomService.update(id, dto));
    }

    /** 删除 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        roomService.delete(id);
        return Result.success("削除成功", null);
    }

    /** 空室查询 */
    @GetMapping("/vacant")
    public Result<PageResult<VacantRoomVO>> vacant(
            @RequestParam(required = false) Long dormitoryId,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) Integer hasAircon,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(name = "page_size", defaultValue = "10") Integer pageSize) {
        return Result.success(roomService.vacantPage(dormitoryId, gender, hasAircon, page, pageSize));
    }

    /** 智能推荐空室 */
    @PostMapping("/recommend")
    public Result<List<VacantRoomVO>> recommend(@Valid @RequestBody RecommendRoomDTO dto) {
        return Result.success(roomService.recommendRoom(dto.getResidentId(), dto.getPreferredDormitoryType(), dto.getPreferredFloor()));
    }

    /** 部屋備品一覧 */
    @GetMapping("/{roomId}/items")
    public Result<List<RoomItemVO>> getRoomItems(@PathVariable Long roomId) {
        return Result.success(roomService.getRoomItems(roomId));
    }

    /** 部屋備品割当 */
    @PostMapping("/{roomId}/items")
    public Result<Void> assignRoomItem(@PathVariable Long roomId, @Valid @RequestBody RoomItemAssignDTO dto) {
        roomService.assignRoomItem(roomId, dto);
        return Result.success("割当成功", null);
    }

    /** 部屋備品更新 */
    @PutMapping("/{roomId}/items/{itemId}")
    public Result<Void> updateRoomItem(@PathVariable Long roomId, @PathVariable Long itemId,
                                        @RequestBody RoomItemUpdateDTO dto) {
        roomService.updateRoomItem(roomId, itemId, dto);
        return Result.success("更新成功", null);
    }

    /** 部屋備品削除 */
    @DeleteMapping("/{roomId}/items/{itemId}")
    public Result<Void> removeRoomItem(@PathVariable Long roomId, @PathVariable Long itemId) {
        roomService.removeRoomItem(roomId, itemId);
        return Result.success("削除成功", null);
    }
}
