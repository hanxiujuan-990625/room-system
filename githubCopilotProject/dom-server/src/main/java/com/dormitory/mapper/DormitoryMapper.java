package com.dormitory.mapper;

import com.dormitory.entity.Dormitory;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 寮情報 Mapper
 */
public interface DormitoryMapper {

    /** 分页查询 */
    List<Dormitory> selectPage(@Param("keyword") String keyword,
                               @Param("offset") Integer offset,
                               @Param("size") Integer size);

    /** 统计总数 */
    Long countPage(@Param("keyword") String keyword);

    /** 查询所有未删除 */
    List<Dormitory> selectAll();

    /** 根据ID查询 */
    Dormitory selectById(@Param("id") Long id);

    /** 新增 */
    int insert(Dormitory dormitory);

    /** 更新 */
    int update(Dormitory dormitory);

    /** 逻辑删除 */
    int deleteById(@Param("id") Long id);

    /** 统计总寮数 */
    Long countTotal();
}
