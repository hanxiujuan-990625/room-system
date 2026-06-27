package com.dormitory.controller;

import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.common.Result;
import com.dormitory.entity.dto.*;
import com.dormitory.entity.vo.ItemVO;
import com.dormitory.service.ItemService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 備品管理 Controller
 * 前端API: /api/v1/items
 */
@RestController
@RequestMapping("/api/v1/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public Result<PageResult<ItemVO>> page(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(name = "page_size", defaultValue = "10") Integer pageSize) {
        return Result.success(itemService.page(category, q, page, pageSize));
    }

    @GetMapping("/{id}")
    public Result<ItemVO> getById(@PathVariable Long id) {
        return Result.success(itemService.getById(id));
    }

    @PostMapping
    public Result<ItemVO> create(@Valid @RequestBody ItemCreateDTO dto) {
        return Result.success("作成成功", itemService.create(dto));
    }

    @PutMapping("/{id}")
    public Result<ItemVO> update(@PathVariable Long id, @Valid @RequestBody ItemUpdateDTO dto) {
        return Result.success("更新成功", itemService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        itemService.delete(id);
        return Result.success("削除成功", null);
    }

    /** 入庫 */
    @PostMapping("/{id}/stock-in")
    public Result<Void> stockIn(@PathVariable Long id, @Valid @RequestBody StockInDTO dto,
                                 HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        itemService.stockIn(id, dto, userId);
        return Result.success("入庫成功", null);
    }

    /** 出庫 */
    @PostMapping("/{id}/stock-out")
    public Result<Void> stockOut(@PathVariable Long id, @Valid @RequestBody StockOutDTO dto,
                                  HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        itemService.stockOut(id, dto, userId);
        return Result.success("出庫成功", null);
    }

    /** 低在庫一覧 */
    @GetMapping("/low-stock")
    public Result<List<ItemVO>> lowStock(@RequestParam(required = false) Integer threshold) {
        return Result.success(itemService.getLowStockItems(threshold));
    }
}
