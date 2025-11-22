package com.sport.mapper;

import com.sport.entity.CommunityPost;
import org.apache.ibatis.annotations.Param;
import java.util.Date;
import java.util.List;

public interface CommunityPostMapper {
    List<CommunityPost> selectAll(@Param("userId") Long userId, 
                                   @Param("visibility") Integer visibility,
                                   @Param("startDate") Date startDate,
                                   @Param("endDate") Date endDate);
    CommunityPost selectById(Long id);
    int insert(CommunityPost post);
    int update(CommunityPost post);
    int deleteById(Long id);
    int increaseLikeCount(Long id);
    int decreaseLikeCount(Long id);
    int increaseCommentCount(Long id);
    int decreaseCommentCount(Long id);
}

