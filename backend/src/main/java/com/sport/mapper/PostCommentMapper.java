package com.sport.mapper;

import com.sport.entity.PostComment;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface PostCommentMapper {
    List<PostComment> selectByPostId(@Param("postId") Long postId);
    PostComment selectById(Long id);
    int insert(PostComment comment);
    int update(PostComment comment);
    int deleteById(Long id);
}

