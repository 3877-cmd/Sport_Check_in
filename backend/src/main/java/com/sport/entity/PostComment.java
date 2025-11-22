package com.sport.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
public class PostComment {
    private Long id;
    private Long postId;
    private Long userId;
    private String username;
    private String nickname;
    private String avatar;
    private String content;
    private Long parentId; // 父评论ID（用于回复）
    private Date createTime;
    
    // 关联数据（不存储在数据库）
    private List<PostComment> replies; // 回复列表
}

