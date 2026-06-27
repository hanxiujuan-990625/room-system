package com.dormitory.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * インポートタスクエンティティ
 */
@Data
public class ImportJob {
    private Long id;
    private String jobId;
    private String fileName;
    private String importType;
    private Integer totalRows;
    private Integer successRows;
    private Integer errorRows;
    private String status;
    private String errorDetail;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
