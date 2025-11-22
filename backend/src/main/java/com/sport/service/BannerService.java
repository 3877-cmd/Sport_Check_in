package com.sport.service;

import com.sport.common.PageResult;
import com.sport.entity.Banner;
import java.util.List;

public interface BannerService {
    List<Banner> selectAll(String title);
    PageResult selectPage(Integer page, Integer size, String title);
    List<Banner> selectEnabled();
    Banner selectById(Long id);
    int insert(Banner banner);
    int update(Banner banner);
    int deleteById(Long id);
}

