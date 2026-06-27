package com.dormitory.service;

import com.dormitory.entity.vo.ItemVO;
import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.dto.*;

/**
 * 備品管理 Service
 */
public interface ItemService {

    /** 備品一覧 */
    PageResult<ItemVO> page(String category, String keyword, Integer page, Integer pageSize);

    /** 備品詳細 */
    ItemVO getById(Long id);

    /** 新規 */
    ItemVO create(ItemCreateDTO dto);

    /** 更新 */
    ItemVO update(Long id, ItemUpdateDTO dto);

    /** 削除 */
    void delete(Long id);

    /** 入庫 */
    void stockIn(Long id, StockInDTO dto, Long userId);

    /** 出庫 */
    void stockOut(Long id, StockOutDTO dto, Long userId);

    /** 低在庫一覧 */
    java.util.List<ItemVO> getLowStockItems(Integer threshold);
}
