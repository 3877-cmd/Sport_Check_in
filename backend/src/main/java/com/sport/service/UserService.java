package com.sport.service;

import com.sport.common.PageResult;
import com.sport.entity.User;

public interface UserService {
    PageResult selectPage(Integer page, Integer size, String username, String nickname);
    User selectById(Long id);
    User selectByUsername(String username);
    User login(String username, String password);
    int insert(User user);
    int update(User user);
    int deleteById(Long id);
}

