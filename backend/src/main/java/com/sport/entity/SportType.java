package com.sport.entity;

import lombok.Data;
import java.util.Date;

@Data
public class SportType {
    private Long id;
    private String name;
    private String icon;
    private String description;
    private Integer caloriesPerMinute; // 每分钟消耗卡路里
    private Integer pointsPerMinute; // 每分钟获得积分
    private Date createTime;
    private Date updateTime;
    private Integer status; // 0-禁用 1-启用
}

