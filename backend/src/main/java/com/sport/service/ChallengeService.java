package com.sport.service;

import com.sport.entity.Challenge;
import java.util.List;

public interface ChallengeService {
    List<Challenge> selectByUserId(Long userId);
    Challenge selectById(Long id);
    int insert(Challenge challenge);
    int update(Challenge challenge);
    int acceptChallenge(Long id);
    int completeChallenge(Long id, Long userId, Integer duration);
    int deleteById(Long id);
}

