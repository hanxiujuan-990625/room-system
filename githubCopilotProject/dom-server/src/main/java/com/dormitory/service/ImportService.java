package com.dormitory.service;

import com.dormitory.entity.vo.ImportJobVO;
import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.ImportMapping;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * データインポート Service
 */
public interface ImportService {

    /** アップロード */
    ImportJobVO upload(MultipartFile file, String importType, Long userId);

    /** プレビュー */
    List<Map<String, Object>> preview(String jobId);

    /** 実行 */
    ImportJobVO execute(String jobId, Long userId);

    /** 結果取得 */
    ImportJobVO getResult(String jobId);

    /** 一覧 */
    PageResult<ImportJobVO> page(String status, Integer page, Integer pageSize);

    /** マッピング取得 */
    List<ImportMapping> getMappings(String importType);

    /** マッピング保存 */
    void saveMappings(String importType, List<ImportMapping> mappings);
}
