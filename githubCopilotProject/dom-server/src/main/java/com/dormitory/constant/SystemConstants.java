package com.dormitory.constant;

/**
 * 系统常量
 */
public interface SystemConstants {

    /** 逻辑删除-正常 */
    Integer NOT_DELETED = 0;
    /** 逻辑删除-已删 */
    Integer DELETED = 1;

    /** 用户启用 */
    Integer USER_ACTIVE = 1;
    /** 用户禁用 */
    Integer USER_INACTIVE = 0;

    /** Redis Key前缀 */
    String REDIS_KEY_PREFIX = "dormitory:";

    /** Redis过期时间（秒） */
    Long REDIS_EXPIRE_SECONDS = 3600L;

    /** 默认分页大小 */
    Integer DEFAULT_PAGE_SIZE = 10;
    /** 最大分页大小 */
    Integer MAX_PAGE_SIZE = 9999;

    /** 导入类型 */
    interface ImportType {
        String DORMITORY = "dormitory";
        String ROOM = "room";
        String OCCUPANCY = "occupancy";
        String RESIDENT = "resident";
    }

    /** 房间状态 */
    interface RoomStatus {
        String AVAILABLE = "available";
        String OCCUPIED = "occupied";
        String MAINTENANCE = "maintenance";
    }

    /** 入居状态 */
    interface OccupancyStatus {
        String ACTIVE = "active";
        String ENDED = "ended";
    }

    /** 申请状态 */
    interface ApplicationStatus {
        String PENDING = "pending";
        String APPROVED = "approved";
        String REJECTED = "rejected";
    }

    /** 账单状态 */
    interface BillStatus {
        String UNCONFIRMED = "unconfirmed";
        String CONFIRMED = "confirmed";
        String DISPUTED = "disputed";
    }

    /** 库存交易类型 */
    interface TransactionType {
        String IN = "in";
        String OUT = "out";
        String DISCARD = "discard";
    }
}
