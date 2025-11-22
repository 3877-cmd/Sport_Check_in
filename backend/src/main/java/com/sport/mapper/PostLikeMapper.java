package com.sport.mapper;

import com.sport.entity.PostLike;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface PostLikeMapper {
    PostLike selectByPostAndUser(@Param("postId") Long postId, @Param("userId") Long userId);
    List<PostLike> selectByPostId(Long postId);
    int insert(PostLike like);
    int delete(@Param("postId") Long postId, @Param("userId") Long userId);
    int deleteByPostId(Long postId); // 删除帖子的所有点赞
}

