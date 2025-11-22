package com.sport.entity;

import lombok.Data;
import java.util.Date;

@Data
public class User {
    private Long id;
    private String username;
    private String password;
    private String oldPassword; // 用于更新密码时验证
    private String newPassword; // 用于更新密码
    private String nickname;
    private String avatar;
    private String phone;
    private String email;
    private Integer role; // 0-用户 1-管理员
    private Integer points; // 积分
    private Integer level; // 等级
    private Date createTime;
    private Date updateTime;
    private Integer status; // 0-禁用 1-启用
}

