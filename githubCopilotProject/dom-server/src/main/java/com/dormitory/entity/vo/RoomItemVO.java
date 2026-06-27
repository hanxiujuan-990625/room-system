package com.dormitory.entity.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 部屋備品VO
 */
@Data
public class RoomItemVO {
    private Long id;
    private Long roomId;
    private Long itemId;
    private String itemName;
    private String itemCategory;
    private String itemUnit;
    private Integer quantity;
    private String status;
    private LocalDateTime createdAt;
}
