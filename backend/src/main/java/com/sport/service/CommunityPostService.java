package com.sport.service;

import com.sport.entity.CommunityPost;
import java.util.Date;
import java.util.List;

public interface CommunityPostService {
    List<CommunityPost> selectAll(Long userId, Integer visibility, Date startDate, Date endDate, Long currentUserId);
    CommunityPost selectById(Long id, Long currentUserId);
    int insert(CommunityPost post);
    int update(CommunityPost post);
    int deleteById(Long id);
    boolean toggleLike(Long postId, Long userId);
}

