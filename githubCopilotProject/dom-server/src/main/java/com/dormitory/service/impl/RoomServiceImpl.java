package com.dormitory.service.impl;

import com.dormitory.entity.*;
import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.dto.*;
import com.dormitory.entity.vo.RoomItemVO;
import com.dormitory.entity.vo.RoomVO;
import com.dormitory.entity.vo.VacantRoomVO;
import com.dormitory.exception.BusinessException;
import com.dormitory.mapper.DormitoryMapper;
import com.dormitory.mapper.ItemMapper;
import com.dormitory.mapper.RoomMapper;
import com.dormitory.service.RoomService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 部屋情報 Service 実装
 */
@Service
public class RoomServiceImpl implements RoomService {

    private final RoomMapper roomMapper;
    private final DormitoryMapper dormitoryMapper;
    private final ItemMapper itemMapper;

    public RoomServiceImpl(RoomMapper roomMapper, DormitoryMapper dormitoryMapper, ItemMapper itemMapper) {
        this.roomMapper = roomMapper;
        this.dormitoryMapper = dormitoryMapper;
        this.itemMapper = itemMapper;
    }

    @Override
    public PageResult<RoomVO> page(Long dormitoryId, String status, Integer page, Integer pageSize) {
        Integer offset = (page - 1) * pageSize;
        List<Room> list = roomMapper.selectPage(dormitoryId, status, offset, pageSize);
        Long total = roomMapper.countPage(dormitoryId, status);
        List<RoomVO> voList = list.stream().map(this::toVO).collect(Collectors.toList());
        return PageResult.of(voList, total, page, pageSize);
    }

    @Override
    public RoomVO getById(Long id) {
        Room entity = roomMapper.selectById(id);
        if (entity == null) throw new BusinessException("部屋情報が存在しません");
        return toVO(entity);
    }

    @Override
    @Transactional
    public RoomVO create(RoomCreateDTO dto) {
        Dormitory dorm = dormitoryMapper.selectById(dto.getDormitoryId());
        if (dorm == null) throw new BusinessException("所属寮が存在しません");

        Room entity = new Room();
        BeanUtils.copyProperties(dto, entity);
        if (entity.getStatus() == null) entity.setStatus("available");
        roomMapper.insert(entity);

        // 更新寮の総部屋数
        dorm.setTotalRooms(dorm.getTotalRooms() != null ? dorm.getTotalRooms() + 1 : 1);
        dormitoryMapper.update(dorm);

        return toVO(entity);
    }

    @Override
    @Transactional
    public RoomVO update(Long id, RoomUpdateDTO dto) {
        Room entity = roomMapper.selectById(id);
        if (entity == null) throw new BusinessException("部屋情報が存在しません");

        Long oldDormitoryId = entity.getDormitoryId();
        BeanUtils.copyProperties(dto, entity);
        entity.setId(id);
        roomMapper.update(entity);

        // 所属寮が変更された場合、新旧寮の総部屋数を更新
        if (dto.getDormitoryId() != null && !dto.getDormitoryId().equals(oldDormitoryId)) {
            Dormitory oldDorm = dormitoryMapper.selectById(oldDormitoryId);
            if (oldDorm != null) {
                oldDorm.setTotalRooms(Math.max(0, oldDorm.getTotalRooms() - 1));
                dormitoryMapper.update(oldDorm);
            }
            Dormitory newDorm = dormitoryMapper.selectById(dto.getDormitoryId());
            if (newDorm != null) {
                newDorm.setTotalRooms(newDorm.getTotalRooms() != null ? newDorm.getTotalRooms() + 1 : 1);
                dormitoryMapper.update(newDorm);
            }
        }

        return toVO(entity);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Room entity = roomMapper.selectById(id);
        if (entity == null) throw new BusinessException("部屋情報が存在しません");

        // available状态のみ削除可
        if (!"available".equals(entity.getStatus())) {
            throw new BusinessException("空室状態の部屋のみ削除できます");
        }

        roomMapper.deleteById(id);

        // 更新寮の総部屋数
        Dormitory dorm = dormitoryMapper.selectById(entity.getDormitoryId());
        if (dorm != null) {
            dorm.setTotalRooms(Math.max(0, dorm.getTotalRooms() - 1));
            dormitoryMapper.update(dorm);
        }
    }

    @Override
    public PageResult<VacantRoomVO> vacantPage(Long dormitoryId, String gender, Integer hasAircon, Integer page, Integer pageSize) {
        Integer offset = (page - 1) * pageSize;
        List<Room> list = roomMapper.selectVacant(dormitoryId, gender, hasAircon, offset, pageSize);
        Long total = roomMapper.countVacant(dormitoryId, gender, hasAircon);

        List<VacantRoomVO> voList = list.stream().map(room -> {
            VacantRoomVO vo = new VacantRoomVO();
            BeanUtils.copyProperties(room, vo);
            int capacity = room.getCapacity() != null ? room.getCapacity() : 0;
            vo.setCurrentOccupied(0);
            vo.setAvailableBeds(capacity);
            vo.setEstimatedMonthlyCost(BigDecimal.valueOf(capacity).multiply(BigDecimal.valueOf(5000)));

            Dormitory dorm = dormitoryMapper.selectById(room.getDormitoryId());
            if (dorm != null) {
                vo.setDormitoryName(dorm.getName());
                vo.setDormitoryType(dorm.getDormitoryType());
            }
            return vo;
        }).collect(Collectors.toList());

        return PageResult.of(voList, total, page, pageSize);
    }

    @Override
    public List<VacantRoomVO> recommendRoom(Long residentId, String preferredDormitoryType, Integer preferredFloor) {
        // 空室を全件取得し条件でフィルタ
        List<Room> vacantRooms = roomMapper.selectVacant(null, null, null, 0, 99999);
        List<VacantRoomVO> result = new ArrayList<>();

        // 寮種別でフィルタ
        if (preferredDormitoryType != null) {
            vacantRooms.removeIf(r -> {
                Dormitory d = dormitoryMapper.selectById(r.getDormitoryId());
                return d == null || !preferredDormitoryType.equals(d.getDormitoryType());
            });
        }

        // 優先フロアでフィルタ
        if (preferredFloor != null) {
            vacantRooms.removeIf(r -> r.getFloor() == null || !preferredFloor.equals(r.getFloor()));
        }

        // VO変換
        for (Room room : vacantRooms) {
            VacantRoomVO vo = new VacantRoomVO();
            BeanUtils.copyProperties(room, vo);
            int capacity = room.getCapacity() != null ? room.getCapacity() : 0;
            vo.setCurrentOccupied(0);
            vo.setAvailableBeds(capacity);
            vo.setEstimatedMonthlyCost(BigDecimal.valueOf(capacity).multiply(BigDecimal.valueOf(5000)));
            Dormitory dorm = dormitoryMapper.selectById(room.getDormitoryId());
            if (dorm != null) {
                vo.setDormitoryName(dorm.getName());
                vo.setDormitoryType(dorm.getDormitoryType());
            }
            result.add(vo);
        }

        // 寮名でソート
        result.sort(Comparator.comparing(VacantRoomVO::getDormitoryName));
        return result;
    }

    @Override
    public List<RoomItemVO> getRoomItems(Long roomId) {
        List<RoomItem> roomItems = itemMapper.selectRoomItemsByRoomId(roomId);
        return roomItems.stream().map(ri -> {
            RoomItemVO vo = new RoomItemVO();
            BeanUtils.copyProperties(ri, vo);
            Item item = itemMapper.selectItemById(ri.getItemId());
            if (item != null) {
                vo.setItemName(item.getName());
                vo.setItemCategory(item.getCategory());
                vo.setItemUnit(item.getUnit());
            }
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void assignRoomItem(Long roomId, RoomItemAssignDTO dto) {
        Item item = itemMapper.selectItemById(dto.getItemId());
        if (item == null) throw new BusinessException("備品が存在しません");
        if (item.getAvailableQuantity() < dto.getQuantity()) {
            throw new BusinessException("備品の在庫が不足しています");
        }

        RoomItem roomItem = new RoomItem();
        roomItem.setRoomId(roomId);
        roomItem.setItemId(dto.getItemId());
        roomItem.setQuantity(dto.getQuantity());
        itemMapper.insertRoomItem(roomItem);

        // 在庫更新
        item.setAvailableQuantity(item.getAvailableQuantity() - dto.getQuantity());
        itemMapper.updateItemQuantity(item.getId(), item.getAvailableQuantity());

        // 入出庫記録
        InventoryTransaction tx = new InventoryTransaction();
        tx.setItemId(dto.getItemId());
        tx.setTransactionType("out");
        tx.setQuantity(dto.getQuantity());
        tx.setRelatedRoomId(roomId);
        tx.setRemark("部屋割当");
        itemMapper.insertTransaction(tx);
    }

    @Override
    @Transactional
    public void updateRoomItem(Long roomId, Long itemId, RoomItemUpdateDTO dto) {
        RoomItem roomItem = itemMapper.selectRoomItem(roomId, itemId);
        if (roomItem == null) throw new BusinessException("部屋備品が存在しません");
        roomItem.setStatus(dto.getStatus());
        itemMapper.updateRoomItem(roomItem);
    }

    @Override
    @Transactional
    public void removeRoomItem(Long roomId, Long itemId) {
        RoomItem roomItem = itemMapper.selectRoomItem(roomId, itemId);
        if (roomItem == null) throw new BusinessException("部屋備品が存在しません");

        itemMapper.deleteRoomItem(roomItem.getId());

        // 在庫戻し
        Item item = itemMapper.selectItemById(itemId);
        if (item != null) {
            item.setAvailableQuantity(item.getAvailableQuantity() + roomItem.getQuantity());
            itemMapper.updateItemQuantity(item.getId(), item.getAvailableQuantity());
        }
    }

    private RoomVO toVO(Room entity) {
        if (entity == null) return null;
        RoomVO vo = new RoomVO();
        BeanUtils.copyProperties(entity, vo);
        Dormitory dorm = dormitoryMapper.selectById(entity.getDormitoryId());
        if (dorm != null) vo.setDormitoryName(dorm.getName());
        return vo;
    }
}
