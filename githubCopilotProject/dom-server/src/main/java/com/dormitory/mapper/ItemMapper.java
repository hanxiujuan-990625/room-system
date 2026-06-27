package com.dormitory.mapper;

import com.dormitory.entity.Item;
import com.dormitory.entity.InventoryTransaction;
import com.dormitory.entity.RoomItem;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 備品管理 Mapper
 */
public interface ItemMapper {

    // ========== 備品主数据 ==========

    List<Item> selectItemPage(@Param("category") String category,
                               @Param("keyword") String keyword,
                               @Param("offset") Integer offset,
                               @Param("size") Integer size);

    Long countItemPage(@Param("category") String category,
                       @Param("keyword") String keyword);

    Item selectItemById(@Param("id") Long id);

    int insertItem(Item item);

    int updateItem(Item item);

    int deleteItemById(@Param("id") Long id);

    /** 在庫警告: available_quantity < total_quantity * threshold% */
    List<Item> selectLowStockItems(@Param("threshold") Integer threshold,
                                    @Param("totalThreshold") Integer totalThreshold);

    int updateItemQuantity(@Param("id") Long id,
                            @Param("availableQuantity") Integer availableQuantity);

    Long countTotal();

    // ========== 入出庫記録 ==========

    int insertTransaction(InventoryTransaction tx);

    List<InventoryTransaction> selectTransactionsByItemId(@Param("itemId") Long itemId);

    // ========== 部屋備品 ==========

    List<RoomItem> selectRoomItemsByRoomId(@Param("roomId") Long roomId);

    RoomItem selectRoomItem(@Param("roomId") Long roomId, @Param("itemId") Long itemId);

    int insertRoomItem(RoomItem roomItem);

    int updateRoomItem(RoomItem roomItem);

    int deleteRoomItem(@Param("id") Long id);
}
