package com.sport.service;

import com.sport.entity.Friend;
import java.util.List;

public interface FriendService {
    List<Friend> selectByUserId(Long userId, Integer status);
    List<Friend> selectFriendRequests(Long userId);
    Friend selectByUserAndFriend(Long userId, Long friendId);
    int addFriend(Long userId, Long friendId);
    int acceptFriend(Long userId, Long friendId);
    int rejectFriend(Long userId, Long friendId);
    int deleteFriend(Long userId, Long friendId);
}

