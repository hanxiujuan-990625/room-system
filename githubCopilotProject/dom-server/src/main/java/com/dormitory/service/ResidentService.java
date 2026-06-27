package com.dormitory.service;

import com.dormitory.entity.vo.ResidentVO;
import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.dto.ResidentSyncDTO;

/**
 * 入居者情報 Service
 */
public interface ResidentService {

    /** 分页查询 */
    PageResult<ResidentVO> page(String keyword, String gender, String department, Integer page, Integer pageSize);

    /** 查询详情 */
    ResidentVO getById(Long id);

    /** 同期（新規/更新） */
    ResidentVO sync(ResidentSyncDTO dto);

    /** 削除 */
    void delete(Long id);
}
