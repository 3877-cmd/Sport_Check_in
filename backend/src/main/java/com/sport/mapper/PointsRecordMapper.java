package com.sport.mapper;

import com.sport.entity.PointsRecord;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface PointsRecordMapper {
    List<PointsRecord> selectByUserId(@Param("userId") Long userId);
    int insert(PointsRecord record);
}

