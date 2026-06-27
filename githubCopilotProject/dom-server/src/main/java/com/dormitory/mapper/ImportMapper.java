package com.dormitory.mapper;

import com.dormitory.entity.ImportJob;
import com.dormitory.entity.ImportMapping;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * データインポート Mapper
 */
public interface ImportMapper {

    List<ImportJob> selectJobPage(@Param("status") String status,
                                   @Param("offset") Integer offset,
                                   @Param("size") Integer size);

    Long countJobPage(@Param("status") String status);

    ImportJob selectJobById(@Param("id") Long id);

    ImportJob selectJobByJobId(@Param("jobId") String jobId);

    int insertJob(ImportJob job);

    int updateJobStatus(@Param("id") Long id,
                         @Param("status") String status,
                         @Param("successRows") Integer successRows,
                         @Param("errorRows") Integer errorRows,
                         @Param("errorDetail") String errorDetail);

    // ========== マッピング ==========

    List<ImportMapping> selectMappingsByType(@Param("importType") String importType);

    int deleteMappingsByType(@Param("importType") String importType);

    int insertMapping(ImportMapping mapping);
}
