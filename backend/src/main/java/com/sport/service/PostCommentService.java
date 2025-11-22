package com.sport.service;

import com.sport.entity.PostComment;
import java.util.List;

public interface PostCommentService {
    List<PostComment> selectByPostId(Long postId);
    PostComment selectById(Long id);
    int insert(PostComment comment);
    int update(PostComment comment);
    int deleteById(Long id);
}

