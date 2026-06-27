package com.dormitory.service;

import com.dormitory.entity.vo.DormitoryVO;
import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.dto.DormitoryCreateDTO;
import com.dormitory.entity.dto.DormitoryUpdateDTO;

/**
 * 寮情報 Service
 */
public interface DormitoryService {

    /** 分页查询 */
    PageResult<DormitoryVO> page(String keyword, Integer page, Integer pageSize);

    /** 查询详情 */
    DormitoryVO getById(Long id);

    /** 新增 */
    DormitoryVO create(DormitoryCreateDTO dto);

    /** 更新 */
    DormitoryVO update(Long id, DormitoryUpdateDTO dto);

    /** 删除 */
    void delete(Long id);
}
