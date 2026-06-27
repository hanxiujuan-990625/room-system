package com.dormitory.service.impl;

import com.dormitory.entity.Dormitory;
import com.dormitory.entity.Room;
import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.dto.DormitoryCreateDTO;
import com.dormitory.entity.dto.DormitoryUpdateDTO;
import com.dormitory.entity.vo.DormitoryVO;
import com.dormitory.exception.BusinessException;
import com.dormitory.mapper.DormitoryMapper;
import com.dormitory.mapper.RoomMapper;
import com.dormitory.service.DormitoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 寮情報 Service 実装
 */
@Service
public class DormitoryServiceImpl implements DormitoryService {

    private final DormitoryMapper dormitoryMapper;
    private final RoomMapper roomMapper;

    public DormitoryServiceImpl(DormitoryMapper dormitoryMapper, RoomMapper roomMapper) {
        this.dormitoryMapper = dormitoryMapper;
        this.roomMapper = roomMapper;
    }

    @Override
    public PageResult<DormitoryVO> page(String keyword, Integer page, Integer pageSize) {
        Integer offset = (page - 1) * pageSize;
        List<Dormitory> list = dormitoryMapper.selectPage(keyword, offset, pageSize);
        Long total = dormitoryMapper.countPage(keyword);
        List<DormitoryVO> voList = list.stream().map(this::toVO).collect(Collectors.toList());
        return PageResult.of(voList, total, page, pageSize);
    }

    @Override
    public DormitoryVO getById(Long id) {
        Dormitory entity = dormitoryMapper.selectById(id);
        if (entity == null) throw new BusinessException("寮情報が存在しません");
        return toVO(entity);
    }

    @Override
    public DormitoryVO create(DormitoryCreateDTO dto) {
        Dormitory entity = new Dormitory();
        BeanUtils.copyProperties(dto, entity);
        dormitoryMapper.insert(entity);
        return toVO(entity);
    }

    @Override
    public DormitoryVO update(Long id, DormitoryUpdateDTO dto) {
        Dormitory entity = dormitoryMapper.selectById(id);
        if (entity == null) throw new BusinessException("寮情報が存在しません");
        BeanUtils.copyProperties(dto, entity);
        entity.setId(id);
        dormitoryMapper.update(entity);
        return toVO(entity);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Dormitory entity = dormitoryMapper.selectById(id);
        if (entity == null) throw new BusinessException("寮情報が存在しません");

        // 入居記録がある寮は削除不可
        List<Room> rooms = roomMapper.selectByDormitoryId(id);
        if (rooms.stream().anyMatch(r -> "occupied".equals(r.getStatus()))) {
            throw new BusinessException("入居記録がある寮は削除できません");
        }

        dormitoryMapper.deleteById(id);
    }

    private DormitoryVO toVO(Dormitory entity) {
        if (entity == null) return null;
        DormitoryVO vo = new DormitoryVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
