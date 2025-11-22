package com.sport.entity;

import lombok.Data;
import java.util.Date;

@Data
public class Notice {
    private Long id;
    private String title;
    private String content;
    private Integer type; // 0-系统公告 1-活动通知
    private Date createTime;
    private Date updateTime;
    private Integer status; // 0-禁用 1-启用
}

