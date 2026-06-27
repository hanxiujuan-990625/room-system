package com.dormitory.controller;

import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.common.Result;
import com.dormitory.entity.dto.ResidentSyncDTO;
import com.dormitory.entity.vo.ResidentVO;
import com.dormitory.service.ResidentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 入居者情報 Controller
 * 前端API: /api/v1/residents
 */
@RestController
@RequestMapping("/api/v1/residents")
public class ResidentController {

    private final ResidentService residentService;

    public ResidentController(ResidentService residentService) {
        this.residentService = residentService;
    }

    /** 分页查询 */
    @GetMapping
    public Result<PageResult<ResidentVO>> page(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String department,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(name = "page_size", defaultValue = "10") Integer pageSize) {
        return Result.success(residentService.page(q, gender, department, page, pageSize));
    }

    /** 查询详情 */
    @GetMapping("/{id}")
    public Result<ResidentVO> getById(@PathVariable Long id) {
        return Result.success(residentService.getById(id));
    }

    /** 情報同期 */
    @PostMapping("/sync")
    public Result<ResidentVO> sync(@Valid @RequestBody ResidentSyncDTO dto) {
        return Result.success("同期成功", residentService.sync(dto));
    }

    /** 削除 */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        residentService.delete(id);
        return Result.success("削除しました");
    }
}
