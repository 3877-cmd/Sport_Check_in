package com.sport.mapper;

import com.sport.entity.News;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface NewsMapper {
    List<News> selectAll(@Param("title") String title);
    List<News> selectEnabled();
    News selectById(Long id);
    int insert(News news);
    int update(News news);
    int deleteById(Long id);
    int increaseViews(Long id);
}

