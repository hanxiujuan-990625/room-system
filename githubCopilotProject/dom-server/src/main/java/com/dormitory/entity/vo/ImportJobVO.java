package com.dormitory.entity.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * インポートタスクVO
 */
@Data
public class ImportJobVO {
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
    private String createdByName;
    private LocalDateTime createdAt;
}
