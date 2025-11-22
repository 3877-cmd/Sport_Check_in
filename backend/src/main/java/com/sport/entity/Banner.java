package com.sport.entity;

import lombok.Data;
import java.util.Date;

@Data
public class Banner {
    private Long id;
    private String title;
    private String image;
    private String link;
    private Integer sort;
    private Integer status; // 0-禁用 1-启用
    private Date createTime;
    private Date updateTime;
}

