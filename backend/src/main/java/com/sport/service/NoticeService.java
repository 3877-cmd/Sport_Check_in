package com.sport.service;

import com.sport.common.PageResult;
import com.sport.entity.Notice;
import java.util.List;

public interface NoticeService {
    PageResult selectPage(Integer page, Integer size, String title);
    List<Notice> selectEnabled();
    Notice selectById(Long id);
    int insert(Notice notice);
    int update(Notice notice);
    int deleteById(Long id);
}

