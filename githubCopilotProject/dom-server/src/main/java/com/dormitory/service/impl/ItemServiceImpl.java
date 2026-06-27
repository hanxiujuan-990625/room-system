package com.dormitory.service.impl;

import com.dormitory.entity.InventoryTransaction;
import com.dormitory.entity.Item;
import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.dto.*;
import com.dormitory.entity.vo.ItemVO;
import com.dormitory.exception.BusinessException;
import com.dormitory.mapper.ItemMapper;
import com.dormitory.service.ItemService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 備品管理 Service 実装
 */
@Service
public class ItemServiceImpl implements ItemService {

    private final ItemMapper itemMapper;

    public ItemServiceImpl(ItemMapper itemMapper) {
        this.itemMapper = itemMapper;
    }

    @Override
    public PageResult<ItemVO> page(String category, String keyword, Integer page, Integer pageSize) {
        Integer offset = (page - 1) * pageSize;
        List<Item> list = itemMapper.selectItemPage(category, keyword, offset, pageSize);
        Long total = itemMapper.countItemPage(category, keyword);
        List<ItemVO> voList = list.stream().map(this::toVO).collect(Collectors.toList());
        return PageResult.of(voList, total, page, pageSize);
    }

    @Override
    public ItemVO getById(Long id) {
        Item entity = itemMapper.selectItemById(id);
        if (entity == null) throw new BusinessException("備品が存在しません");
        return toVO(entity);
    }

    @Override
    @Transactional
    public ItemVO create(ItemCreateDTO dto) {
        Item entity = new Item();
        BeanUtils.copyProperties(dto, entity);
        itemMapper.insertItem(entity);
        return toVO(entity);
    }

    @Override
    @Transactional
    public ItemVO update(Long id, ItemUpdateDTO dto) {
        Item entity = itemMapper.selectItemById(id);
        if (entity == null) throw new BusinessException("備品が存在しません");
        BeanUtils.copyProperties(dto, entity);
        entity.setId(id);
        itemMapper.updateItem(entity);
        return toVO(entity);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Item entity = itemMapper.selectItemById(id);
        if (entity == null) throw new BusinessException("備品が存在しません");
        itemMapper.deleteItemById(id);
    }

    @Override
    @Transactional
    public void stockIn(Long id, StockInDTO dto, Long userId) {
        Item item = itemMapper.selectItemById(id);
        if (item == null) throw new BusinessException("備品が存在しません");

        item.setTotalQuantity(item.getTotalQuantity() + dto.getQuantity());
        item.setAvailableQuantity(item.getAvailableQuantity() + dto.getQuantity());
        itemMapper.updateItem(item);

        InventoryTransaction tx = new InventoryTransaction();
        tx.setItemId(id);
        tx.setTransactionType("in");
        tx.setQuantity(dto.getQuantity());
        tx.setRemark(dto.getRemark());
        itemMapper.insertTransaction(tx);
    }

    @Override
    @Transactional
    public void stockOut(Long id, StockOutDTO dto, Long userId) {
        Item item = itemMapper.selectItemById(id);
        if (item == null) throw new BusinessException("備品が存在しません");
        if (item.getAvailableQuantity() < dto.getQuantity()) {
            throw new BusinessException("在庫が不足しています");
        }

        item.setAvailableQuantity(item.getAvailableQuantity() - dto.getQuantity());
        itemMapper.updateItemQuantity(id, item.getAvailableQuantity());

        InventoryTransaction tx = new InventoryTransaction();
        tx.setItemId(id);
        tx.setTransactionType("out");
        tx.setQuantity(dto.getQuantity());
        tx.setRelatedOccupancyId(dto.getOccupancyId());
        tx.setRelatedRoomId(dto.getRoomId());
        tx.setRemark(dto.getRemark());
        itemMapper.insertTransaction(tx);
    }

    @Override
    public List<ItemVO> getLowStockItems(Integer threshold) {
        // thresholdは割合（%）、デフォルト20%
        if (threshold == null) threshold = 20;
        List<Item> list = itemMapper.selectLowStockItems(threshold, threshold);
        return list.stream().map(this::toVO).collect(Collectors.toList());
    }

    private ItemVO toVO(Item entity) {
        if (entity == null) return null;
        ItemVO vo = new ItemVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
