package com.sport.entity;

import lombok.Data;
import java.util.Date;

@Data
public class Friend {
    private Long id;
    private Long userId; // 用户ID
    private Long friendId; // 好友ID
    private Integer status; // 状态：0-待确认 1-已同意 2-已拒绝
    private Date createTime;
    private Date updateTime;
    
    // 关联数据（不存储在数据库）
    private User friendInfo; // 好友信息
}

