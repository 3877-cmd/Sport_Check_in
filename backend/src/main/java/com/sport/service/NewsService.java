package com.sport.service;

import com.sport.common.PageResult;
import com.sport.entity.News;
import java.util.List;

public interface NewsService {
    PageResult selectPage(Integer page, Integer size, String title);
    List<News> selectEnabled();
    News selectById(Long id);
    int insert(News news);
    int update(News news);
    int deleteById(Long id);
    int increaseViews(Long id);
}

