package com.sport.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sport.common.PageResult;
import com.sport.entity.Banner;
import com.sport.mapper.BannerMapper;
import com.sport.service.BannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;

@Service
public class BannerServiceImpl implements BannerService {
    @Autowired
    private BannerMapper bannerMapper;

    @Override
    public List<Banner> selectAll(String title) {
        return bannerMapper.selectAll(title);
    }

    @Override
    public PageResult selectPage(Integer page, Integer size, String title) {
        PageHelper.startPage(page, size);
        List<Banner> list = bannerMapper.selectAll(title);
        PageInfo<Banner> pageInfo = new PageInfo<>(list);
        return new PageResult(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public List<Banner> selectEnabled() {
        return bannerMapper.selectEnabled();
    }

    @Override
    public Banner selectById(Long id) {
        return bannerMapper.selectById(id);
    }

    @Override
    public int insert(Banner banner) {
        banner.setCreateTime(new Date());
        banner.setUpdateTime(new Date());
        return bannerMapper.insert(banner);
    }

    @Override
    public int update(Banner banner) {
        banner.setUpdateTime(new Date());
        return bannerMapper.update(banner);
    }

    @Override
    public int deleteById(Long id) {
        return bannerMapper.deleteById(id);
    }
}

