package com.sport.mapper;

import com.sport.entity.Notice;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface NoticeMapper {
    List<Notice> selectAll(@Param("title") String title);
    List<Notice> selectEnabled();
    Notice selectById(Long id);
    int insert(Notice notice);
    int update(Notice notice);
    int deleteById(Long id);
}

