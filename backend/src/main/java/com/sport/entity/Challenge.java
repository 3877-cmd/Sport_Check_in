package com.sport.entity;

import lombok.Data;
import java.util.Date;

@Data
public class Challenge {
    private Long id;
    private Long initiatorId; // 发起人ID
    private String initiatorName; // 发起人名称
    private Long receiverId; // 接收人ID
    private String receiverName; // 接收人名称
    private Long sportTypeId; // 运动类型ID
    private String sportTypeName; // 运动类型名称
    private Integer targetDuration; // 目标时长（分钟）
    private Integer initiatorDuration; // 发起人完成时长
    private Integer receiverDuration; // 接收人完成时长
    private Integer status; // 0-待接受 1-进行中 2-已完成 3-已取消
    private Date startTime;
    private Date endTime;
    private Date createTime;
}

