package com.sport.entity;

import lombok.Data;
import java.util.Date;

@Data
public class PostLike {
    private Long id;
    private Long postId;
    private Long userId;
    private Date createTime;
}

