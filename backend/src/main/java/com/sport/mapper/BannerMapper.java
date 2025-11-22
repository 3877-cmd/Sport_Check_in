package com.sport.mapper;

import com.sport.entity.Banner;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface BannerMapper {
    List<Banner> selectAll(@Param("title") String title);
    List<Banner> selectEnabled();
    Banner selectById(Long id);
    int insert(Banner banner);
    int update(Banner banner);
    int deleteById(Long id);
}

