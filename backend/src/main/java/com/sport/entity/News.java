package com.sport.entity;

import lombok.Data;
import java.util.Date;

@Data
public class News {
    private Long id;
    private String title;
    private String content;
    private String cover;
    private Integer views;
    private Date createTime;
    private Date updateTime;
    private Integer status; // 0-禁用 1-启用
}

