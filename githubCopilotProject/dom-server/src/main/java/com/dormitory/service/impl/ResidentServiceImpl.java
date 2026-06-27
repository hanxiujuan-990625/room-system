package com.dormitory.service.impl;

import com.dormitory.entity.Room;
import com.dormitory.entity.Resident;
import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.dto.ResidentSyncDTO;
import com.dormitory.entity.vo.ResidentVO;
import com.dormitory.exception.BusinessException;
import com.dormitory.mapper.ResidentMapper;
import com.dormitory.mapper.RoomMapper;
import com.dormitory.service.ResidentService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 入居者情報 Service 実装
 */
@Service
public class ResidentServiceImpl implements ResidentService {

    private final ResidentMapper residentMapper;
    private final RoomMapper roomMapper;

    public ResidentServiceImpl(ResidentMapper residentMapper, RoomMapper roomMapper) {
        this.residentMapper = residentMapper;
        this.roomMapper = roomMapper;
    }

    @Override
    public PageResult<ResidentVO> page(String keyword, String gender, String department, Integer page, Integer pageSize) {
        Integer offset = (page - 1) * pageSize;
        List<Resident> list = residentMapper.selectPage(keyword, gender, department, offset, pageSize);
        Long total = residentMapper.countPage(keyword, gender, department);
        List<ResidentVO> voList = list.stream().map(this::toVO).collect(Collectors.toList());
        return PageResult.of(voList, total, page, pageSize);
    }

    @Override
    public ResidentVO getById(Long id) {
        Resident entity = residentMapper.selectById(id);
        return toVO(entity);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        residentMapper.deleteById(id);
    }

    @Override
    @Transactional
    public ResidentVO sync(ResidentSyncDTO dto) {
        // 部屋詳細を部屋テーブルに保存
        if (dto.getRoomId() != null && dto.getRoomType() != null) {
            Room room = roomMapper.selectById(dto.getRoomId());
            if (room != null && !dto.getRoomType().equals(room.getRoomType())) {
                room.setRoomType(dto.getRoomType());
                roomMapper.update(room);
            }
        }

        Resident existing = residentMapper.selectByEmployeeId(dto.getEmployeeId());
        if (existing != null) {
            BeanUtils.copyProperties(dto, existing);
            existing.setIsActive(1);
            residentMapper.update(existing);
            return toVO(existing);
        } else {
            Resident entity = new Resident();
            BeanUtils.copyProperties(dto, entity);
            entity.setIsActive(1);
            residentMapper.insert(entity);
            return toVO(entity);
        }
    }

    private ResidentVO toVO(Resident entity) {
        if (entity == null) return null;
        ResidentVO vo = new ResidentVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
