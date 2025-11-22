package com.sport.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sport.common.PageResult;
import com.sport.entity.News;
import com.sport.mapper.NewsMapper;
import com.sport.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;

@Service
public class NewsServiceImpl implements NewsService {
    @Autowired
    private NewsMapper newsMapper;

    @Override
    public PageResult selectPage(Integer page, Integer size, String title) {
        PageHelper.startPage(page, size);
        List<News> list = newsMapper.selectAll(title);
        PageInfo<News> pageInfo = new PageInfo<>(list);
        return new PageResult(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public List<News> selectEnabled() {
        return newsMapper.selectEnabled();
    }

    @Override
    public News selectById(Long id) {
        return newsMapper.selectById(id);
    }

    @Override
    public int insert(News news) {
        news.setViews(0);
        news.setCreateTime(new Date());
        news.setUpdateTime(new Date());
        return newsMapper.insert(news);
    }

    @Override
    public int update(News news) {
        news.setUpdateTime(new Date());
        return newsMapper.update(news);
    }

    @Override
    public int deleteById(Long id) {
        return newsMapper.deleteById(id);
    }

    @Override
    public int increaseViews(Long id) {
        return newsMapper.increaseViews(id);
    }
}

