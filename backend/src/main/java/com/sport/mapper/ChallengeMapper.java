package com.sport.mapper;

import com.sport.entity.Challenge;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface ChallengeMapper {
    List<Challenge> selectByUserId(@Param("userId") Long userId);
    List<Challenge> selectByInitiatorId(@Param("initiatorId") Long initiatorId);
    List<Challenge> selectByReceiverId(@Param("receiverId") Long receiverId);
    Challenge selectById(Long id);
    int insert(Challenge challenge);
    int update(Challenge challenge);
    int deleteById(Long id);
    
    // Dashboard 统计
    Long countActive();
}

