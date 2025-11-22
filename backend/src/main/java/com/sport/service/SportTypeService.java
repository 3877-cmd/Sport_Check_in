package com.sport.service;

import com.sport.entity.SportType;
import java.util.List;

public interface SportTypeService {
    List<SportType> selectAll();
    SportType selectById(Long id);
    int insert(SportType sportType);
    int update(SportType sportType);
    int deleteById(Long id);
    List<SportType> recommend(Long userId);
}

