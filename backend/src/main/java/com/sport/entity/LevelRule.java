package com.sport.entity;

import lombok.Data;
import java.util.Date;

@Data
public class LevelRule {
    private Long id;
    private Integer level; // 等级
    private String levelName; // 等级名称
    private Integer minPoints; // 最低积分
    private Integer maxPoints; // 最高积分（NULL表示无上限）
    private String icon; // 等级图标
    private String description; // 等级描述
    private Date createTime;
    private Date updateTime;
}

