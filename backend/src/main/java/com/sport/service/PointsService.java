package com.sport.service;

import com.sport.entity.Points;
import java.util.List;

public interface PointsService {
    List<Points> getRankingList(Integer limit);
    Points getByUserId(Long userId);
}

