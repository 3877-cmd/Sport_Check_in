package com.sport.entity;

import lombok.Data;
import java.util.Date;

@Data
public class Points {
    private Long id;
    private Long userId;
    private String username;
    private String nickname; // 昵称
    private String avatar; // 头像
    private Integer points; // 总积分
    private Integer level; // 等级
    private Integer todayPoints; // 今日积分
    private Integer weekPoints; // 本周积分
    private Integer monthPoints; // 本月积分
    private Date updateTime;
}

