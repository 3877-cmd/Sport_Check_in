package com.sport.mapper;

import com.sport.entity.Friend;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface FriendMapper {
    List<Friend> selectByUserId(@Param("userId") Long userId, @Param("status") Integer status);
    Friend selectByUserAndFriend(@Param("userId") Long userId, @Param("friendId") Long friendId);
    int insert(Friend friend);
    int update(Friend friend);
    int delete(@Param("userId") Long userId, @Param("friendId") Long friendId);
    List<Friend> selectFriendRequests(@Param("userId") Long userId); // 查询好友申请
}

