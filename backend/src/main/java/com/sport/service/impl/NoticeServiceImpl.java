package com.sport.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sport.common.PageResult;
import com.sport.entity.Notice;
import com.sport.mapper.NoticeMapper;
import com.sport.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;

@Service
public class NoticeServiceImpl implements NoticeService {
    @Autowired
    private NoticeMapper noticeMapper;

    @Override
    public PageResult selectPage(Integer page, Integer size, String title) {
        PageHelper.startPage(page, size);
        List<Notice> list = noticeMapper.selectAll(title);
        PageInfo<Notice> pageInfo = new PageInfo<>(list);
        return new PageResult(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public List<Notice> selectEnabled() {
        return noticeMapper.selectEnabled();
    }

    @Override
    public Notice selectById(Long id) {
        return noticeMapper.selectById(id);
    }

    @Override
    public int insert(Notice notice) {
        notice.setCreateTime(new Date());
        notice.setUpdateTime(new Date());
        return noticeMapper.insert(notice);
    }

    @Override
    public int update(Notice notice) {
        notice.setUpdateTime(new Date());
        return noticeMapper.update(notice);
    }

    @Override
    public int deleteById(Long id) {
        return noticeMapper.deleteById(id);
    }
}

