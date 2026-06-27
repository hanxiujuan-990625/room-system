package com.dormitory.mapper;

import com.dormitory.entity.Room;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 部屋情報 Mapper
 */
public interface RoomMapper {

    /** 分页查询 */
    List<Room> selectPage(@Param("dormitoryId") Long dormitoryId,
                          @Param("status") String status,
                          @Param("offset") Integer offset,
                          @Param("size") Integer size);

    /** 统计总数 */
    Long countPage(@Param("dormitoryId") Long dormitoryId,
                   @Param("status") String status);

    /** 根据ID查询 */
    Room selectById(@Param("id") Long id);

    /** 新增 */
    int insert(Room room);

    /** 更新 */
    int update(Room room);

    /** 逻辑删除 */
    int deleteById(@Param("id") Long id);

    /** 查询空室 */
    List<Room> selectVacant(@Param("dormitoryId") Long dormitoryId,
                            @Param("gender") String gender,
                            @Param("hasAircon") Integer hasAircon,
                            @Param("offset") Integer offset,
                            @Param("size") Integer size);

    /** 统计空室数 */
    Long countVacant(@Param("dormitoryId") Long dormitoryId,
                     @Param("gender") String gender,
                     @Param("hasAircon") Integer hasAircon);

    /** 统计总部屋数 */
    Long countTotal();

    /** 按状态统计 */
    List<Room> selectByStatus(@Param("status") String status);

    /** 统计指定状态的数量 */
    Long countByStatus(@Param("status") String status);

    /** 更新部屋状态 */
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    /** 全部屋を空室に戻す */
    int updateAllToAvailable();

    /** 根据寮ID列表查询 */
    List<Room> selectByDormitoryId(@Param("dormitoryId") Long dormitoryId);
}
