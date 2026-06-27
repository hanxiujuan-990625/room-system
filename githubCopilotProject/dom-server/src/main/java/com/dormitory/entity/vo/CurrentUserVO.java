package com.dormitory.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

/**
 * 現在ユーザー情報VO（permissions + roles 含む）
 */
@Data
@AllArgsConstructor
public class CurrentUserVO {
    private UserVO user;
    private List<String> permissions;
    private List<String> roles;
}
