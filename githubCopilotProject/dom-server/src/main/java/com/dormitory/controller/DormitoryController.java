package com.dormitory.controller;

import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.common.Result;
import com.dormitory.entity.dto.DormitoryCreateDTO;
import com.dormitory.entity.dto.DormitoryUpdateDTO;
import com.dormitory.entity.vo.DormitoryVO;
import com.dormitory.service.DormitoryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 寮情報管理 Controller
 * 前端API: /api/v1/dormitories
 */
@RestController
@RequestMapping("/api/v1/dormitories")
public class DormitoryController {

    private final DormitoryService dormitoryService;

    public DormitoryController(DormitoryService dormitoryService) {
        this.dormitoryService = dormitoryService;
    }

    /** 分页查询 */
    @GetMapping
    public Result<PageResult<DormitoryVO>> page(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(name = "page_size", defaultValue = "10") Integer pageSize) {
        return Result.success(dormitoryService.page(q, page, pageSize));
    }

    /** 查询详情 */
    @GetMapping("/{id}")
    public Result<DormitoryVO> getById(@PathVariable Long id) {
        return Result.success(dormitoryService.getById(id));
    }

    /** 新增 */
    @PostMapping
    public Result<DormitoryVO> create(@Valid @RequestBody DormitoryCreateDTO dto) {
        return Result.success("作成成功", dormitoryService.create(dto));
    }

    /** 更新 */
    @PutMapping("/{id}")
    public Result<DormitoryVO> update(@PathVariable Long id, @Valid @RequestBody DormitoryUpdateDTO dto) {
        return Result.success("更新成功", dormitoryService.update(id, dto));
    }

    /** 删除 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        dormitoryService.delete(id);
        return Result.success("削除成功", null);
    }
}
