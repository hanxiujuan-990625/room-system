package com.dormitory.controller;

import com.dormitory.entity.ImportMapping;
import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.common.Result;
import com.dormitory.entity.vo.ImportJobVO;
import com.dormitory.service.ImportService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * データインポート Controller
 * 前端API: /api/v1/imports
 */
@RestController
@RequestMapping("/api/v1/imports")
public class ImportController {

    private final ImportService importService;

    public ImportController(ImportService importService) {
        this.importService = importService;
    }

    /** アップロード */
    @PostMapping("/upload")
    public Result<ImportJobVO> upload(@RequestParam("file") MultipartFile file,
                                       @RequestParam("import_type") String importType,
                                       HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success("アップロード成功", importService.upload(file, importType, userId));
    }

    /** プレビュー */
    @GetMapping("/{jobId}/preview")
    public Result<?> preview(@PathVariable String jobId) {
        return Result.success(importService.preview(jobId));
    }

    /** 実行 */
    @PostMapping("/{jobId}/execute")
    public Result<ImportJobVO> execute(@PathVariable String jobId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success("インポート成功", importService.execute(jobId, userId));
    }

    /** 結果取得 */
    @GetMapping("/{jobId}")
    public Result<ImportJobVO> getResult(@PathVariable String jobId) {
        return Result.success(importService.getResult(jobId));
    }

    /** 一覧 */
    @GetMapping
    public Result<PageResult<ImportJobVO>> page(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(name = "page_size", defaultValue = "10") Integer pageSize) {
        return Result.success(importService.page(status, page, pageSize));
    }

    /** マッピング取得 */
    @GetMapping("/mappings/{type}")
    public Result<List<ImportMapping>> getMappings(@PathVariable String type) {
        return Result.success(importService.getMappings(type));
    }

    /** マッピング保存 */
    @PutMapping("/mappings/{type}")
    public Result<Void> saveMappings(@PathVariable String type, @RequestBody List<ImportMapping> mappings) {
        importService.saveMappings(type, mappings);
        return Result.success("保存成功", null);
    }
}
