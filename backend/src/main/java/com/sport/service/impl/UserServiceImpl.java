package com.sport.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sport.common.PageResult;
import com.sport.entity.User;
import com.sport.mapper.UserMapper;
import com.sport.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;

    @Override
    public PageResult selectPage(Integer page, Integer size, String username, String nickname) {
        PageHelper.startPage(page, size);
        List<User> list = userMapper.selectAll(username, nickname);
        PageInfo<User> pageInfo = new PageInfo<>(list);
        return new PageResult(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public User selectById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public User selectByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    @Override
    public User login(String username, String password) {
        User user = userMapper.selectByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    @Override
    public int insert(User user) {
        return userMapper.insert(user);
    }

    @Override
    public int update(User user) {
        // 如果需要更新密码，先验证旧密码
        if (user.getOldPassword() != null && user.getNewPassword() != null) {
            User existingUser = userMapper.selectById(user.getId());
            if (existingUser == null) {
                throw new RuntimeException("用户不存在");
            }
            // 验证旧密码
            if (!existingUser.getPassword().equals(user.getOldPassword())) {
                throw new RuntimeException("原密码错误");
            }
            // 设置新密码
            user.setPassword(user.getNewPassword());
        }
        return userMapper.update(user);
    }

    @Override
    public int deleteById(Long id) {
        return userMapper.deleteById(id);
    }
}

