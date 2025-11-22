package com.sport.entity;

import lombok.Data;
import java.util.Date;

@Data
public class SportRecord {
    private Long id;
    private Long userId;
    private Long sportTypeId;
    private String sportTypeName;
    private Integer duration; // 运动时长（分钟）
    private Integer calories; // 消耗卡路里
    private Integer points; // 获得积分
    private Date checkinTime; // 打卡时间
    private String remark; // 备注
    private Date createTime;
}

