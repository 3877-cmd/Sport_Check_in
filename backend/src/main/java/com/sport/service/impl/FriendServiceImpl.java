package com.sport.service.impl;

import com.sport.entity.Friend;
import com.sport.entity.User;
import com.sport.mapper.FriendMapper;
import com.sport.mapper.UserMapper;
import com.sport.service.FriendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class FriendServiceImpl implements FriendService {
    
    @Autowired
    private FriendMapper friendMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Override
    public List<Friend> selectByUserId(Long userId, Integer status) {
        List<Friend> friends = friendMapper.selectByUserId(userId, status);
        // 填充好友信息
        for (Friend friend : friends) {
            Long friendId = friend.getUserId().equals(userId) ? friend.getFriendId() : friend.getUserId();
            User friendUser = userMapper.selectById(friendId);
            friend.setFriendInfo(friendUser);
        }
        return friends;
    }
    
    @Override
    public List<Friend> selectFriendRequests(Long userId) {
        List<Friend> requests = friendMapper.selectFriendRequests(userId);
        // 填充申请者信息
        for (Friend request : requests) {
            User requester = userMapper.selectById(request.getUserId());
            request.setFriendInfo(requester);
        }
        return requests;
    }
    
    @Override
    public Friend selectByUserAndFriend(Long userId, Long friendId) {
        return friendMapper.selectByUserAndFriend(userId, friendId);
    }
    
    @Override
    @Transactional
    public int addFriend(Long userId, Long friendId) {
        // 检查是否已经是好友
        Friend existing = friendMapper.selectByUserAndFriend(userId, friendId);
        if (existing != null) {
            return 0; // 已存在
        }
        
        Friend friend = new Friend();
        friend.setUserId(userId);
        friend.setFriendId(friendId);
        friend.setStatus(0); // 待确认
        return friendMapper.insert(friend);
    }
    
    @Override
    @Transactional
    public int acceptFriend(Long userId, Long friendId) {
        Friend friend = friendMapper.selectByUserAndFriend(userId, friendId);
        if (friend != null && friend.getStatus() == 0) {
            friend.setStatus(1); // 已同意
            return friendMapper.update(friend);
        }
        return 0;
    }
    
    @Override
    @Transactional
    public int rejectFriend(Long userId, Long friendId) {
        Friend friend = friendMapper.selectByUserAndFriend(userId, friendId);
        if (friend != null && friend.getStatus() == 0) {
            friend.setStatus(2); // 已拒绝
            return friendMapper.update(friend);
        }
        return 0;
    }
    
    @Override
    @Transactional
    public int deleteFriend(Long userId, Long friendId) {
        return friendMapper.delete(userId, friendId);
    }
}

