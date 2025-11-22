package com.sport.entity;

import lombok.Data;
import java.util.Date;

@Data
public class PointsRecord {
    private Long id;
    private Long userId;
    private Integer points; // 积分变化（正数为增加，负数为减少）
    private String type; // 类型：sport-运动获得, challenge-挑战获得, exchange-兑换消耗
    private String description;
    private Date createTime;
}

