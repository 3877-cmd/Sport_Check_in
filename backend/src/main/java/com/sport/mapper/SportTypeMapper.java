package com.sport.mapper;

import com.sport.entity.SportType;
import java.util.List;

public interface SportTypeMapper {
    List<SportType> selectAll();
    SportType selectById(Long id);
    int insert(SportType sportType);
    int update(SportType sportType);
    int deleteById(Long id);
}

