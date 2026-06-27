package com.dormitory.mapper;

import com.dormitory.entity.Resident;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 入居者情報 Mapper
 */
public interface ResidentMapper {

    List<Resident> selectPage(@Param("keyword") String keyword,
                              @Param("gender") String gender,
                              @Param("department") String department,
                              @Param("offset") Integer offset,
                              @Param("size") Integer size);

    Long countPage(@Param("keyword") String keyword,
                   @Param("gender") String gender,
                   @Param("department") String department);

    Resident selectById(@Param("id") Long id);

    Resident selectByEmployeeId(@Param("employeeId") String employeeId);

    int insert(Resident resident);

    int update(Resident resident);

    /** 统计总数 */
    Long countTotal();

    int deleteById(@Param("id") Long id);
}
