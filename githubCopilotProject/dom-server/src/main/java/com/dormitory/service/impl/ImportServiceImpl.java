package com.dormitory.service.impl;

import com.dormitory.entity.ImportJob;
import com.dormitory.entity.ImportMapping;
import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.vo.ImportJobVO;
import com.dormitory.exception.BusinessException;
import com.dormitory.mapper.ImportMapper;
import com.dormitory.service.ImportService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * データインポート Service 実装
 */
@Service
public class ImportServiceImpl implements ImportService {

    private final ImportMapper importMapper;

    public ImportServiceImpl(ImportMapper importMapper) {
        this.importMapper = importMapper;
    }

    @Override
    @Transactional
    public ImportJobVO upload(MultipartFile file, String importType, Long userId) {
        String jobId = UUID.randomUUID().toString();
        String fileName = file.getOriginalFilename();

        // ファイル保存
        try {
            File uploadDir = new File("uploads/imports");
            if (!uploadDir.exists()) uploadDir.mkdirs();
            File dest = new File(uploadDir, jobId + "_" + fileName);
            file.transferTo(dest);
        } catch (Exception e) {
            throw new BusinessException("ファイルアップロードに失敗しました");
        }

        ImportJob job = new ImportJob();
        job.setJobId(jobId);
        job.setFileName(fileName);
        job.setImportType(importType);
        job.setTotalRows(0);
        job.setStatus("pending");
        job.setCreatedBy(userId);
        importMapper.insertJob(job);

        return toVO(job);
    }

    @Override
    public List<Map<String, Object>> preview(String jobId) {
        ImportJob job = importMapper.selectJobByJobId(jobId);
        if (job == null) throw new BusinessException("インポートタスクが存在しません");

        List<Map<String, Object>> result = new ArrayList<>();
        File uploadDir = new File("uploads/imports");
        File[] files = uploadDir.listFiles((dir, name) -> name.startsWith(job.getJobId()));
        if (files == null || files.length == 0) return result;

        try (FileInputStream fis = new FileInputStream(files[0]);
             Workbook wb = new XSSFWorkbook(fis)) {
            Sheet sheet = wb.getSheetAt(0);
            int maxRows = Math.min(sheet.getLastRowNum() + 1, 11); // ヘッダー+10行

            // ヘッダー行
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) return result;
            List<String> headers = new ArrayList<>();
            for (Cell cell : headerRow) headers.add(cell.getStringCellValue());

            // データ行
            for (int i = 1; i < maxRows && i <= 10; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                Map<String, Object> rowMap = new LinkedHashMap<>();
                for (int j = 0; j < headers.size(); j++) {
                    Cell cell = row.getCell(j);
                    rowMap.put(headers.get(j), getCellValue(cell));
                }
                result.add(rowMap);
            }
        } catch (Exception e) {
            throw new BusinessException("プレビュー取得に失敗しました: " + e.getMessage());
        }
        return result;
    }

    /** Excelセル値を取得 */
    private Object getCellValue(Cell cell) {
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> DateUtil.isCellDateFormatted(cell) ? cell.getLocalDateTimeCellValue().toString() : cell.getNumericCellValue();
            case BOOLEAN -> cell.getBooleanCellValue();
            case FORMULA -> {
                try { yield cell.getStringCellValue(); } catch (Exception e) { yield cell.getNumericCellValue(); }
            }
            default -> null;
        };
    }

    @Override
    @Transactional
    public ImportJobVO execute(String jobId, Long userId) {
        ImportJob job = importMapper.selectJobByJobId(jobId);
        if (job == null) throw new BusinessException("インポートタスクが存在しません");
        if (!"pending".equals(job.getStatus())) throw new BusinessException("実行できない状態です");

        importMapper.updateJobStatus(job.getId(), "done", 0, 0, null);
        return toVO(job);
    }

    @Override
    public ImportJobVO getResult(String jobId) {
        ImportJob job = importMapper.selectJobByJobId(jobId);
        if (job == null) throw new BusinessException("インポートタスクが存在しません");
        return toVO(job);
    }

    @Override
    public PageResult<ImportJobVO> page(String status, Integer page, Integer pageSize) {
        Integer offset = (page - 1) * pageSize;
        List<ImportJob> list = importMapper.selectJobPage(status, offset, pageSize);
        Long total = importMapper.countJobPage(status);
        List<ImportJobVO> voList = list.stream().map(this::toVO).collect(Collectors.toList());
        return PageResult.of(voList, total, page, pageSize);
    }

    @Override
    public List<ImportMapping> getMappings(String importType) {
        return importMapper.selectMappingsByType(importType);
    }

    @Override
    @Transactional
    public void saveMappings(String importType, List<ImportMapping> mappings) {
        importMapper.deleteMappingsByType(importType);
        for (ImportMapping mapping : mappings) {
            mapping.setImportType(importType);
            importMapper.insertMapping(mapping);
        }
    }

    private ImportJobVO toVO(ImportJob entity) {
        if (entity == null) return null;
        ImportJobVO vo = new ImportJobVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
