package com.sport.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
public class CommunityPost {
    private Long id;
    private Long userId;
    private String username;
    private String nickname;
    private String avatar;
    private Long sportRecordId; // 关联的运动记录ID
    private String content; // 帖子内容
    private String images; // 图片列表（JSON格式）
    private Integer visibility; // 可见性：0-社区可见 1-仅好友可见
    private Integer likeCount; // 点赞数
    private Integer commentCount; // 评论数
    private Date createTime;
    private Date updateTime;
    
    // 关联数据（不存储在数据库）
    private SportRecord sportRecord; // 关联的运动记录
    private Boolean isLiked; // 当前用户是否已点赞
    private List<PostComment> comments; // 评论列表
}

