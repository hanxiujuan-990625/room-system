package com.dormitory.service;

import com.dormitory.entity.vo.RoomVO;
import com.dormitory.entity.vo.VacantRoomVO;
import com.dormitory.entity.vo.RoomItemVO;
import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.dto.*;

/**
 * 部屋情報 Service
 */
public interface RoomService {

    /** 分页查询 */
    PageResult<RoomVO> page(Long dormitoryId, String status, Integer page, Integer pageSize);

    /** 查询详情 */
    RoomVO getById(Long id);

    /** 新增 */
    RoomVO create(RoomCreateDTO dto);

    /** 更新 */
    RoomVO update(Long id, RoomUpdateDTO dto);

    /** 删除 */
    void delete(Long id);

    /** 空室查询 */
    PageResult<VacantRoomVO> vacantPage(Long dormitoryId, String gender, Integer hasAircon, Integer page, Integer pageSize);

    /** 智能推荐空室 */
    java.util.List<VacantRoomVO> recommendRoom(Long residentId, String preferredDormitoryType, Integer preferredFloor);

    /** 部屋備品一覧 */
    java.util.List<RoomItemVO> getRoomItems(Long roomId);

    /** 部屋備品割当 */
    void assignRoomItem(Long roomId, RoomItemAssignDTO dto);

    /** 部屋備品更新 */
    void updateRoomItem(Long roomId, Long itemId, RoomItemUpdateDTO dto);

    /** 部屋備品削除 */
    void removeRoomItem(Long roomId, Long itemId);
}
