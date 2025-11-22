package com.sport.service.impl;

import com.sport.entity.PostComment;
import com.sport.mapper.PostCommentMapper;
import com.sport.mapper.CommunityPostMapper;
import com.sport.mapper.UserMapper;
import com.sport.service.PostCommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;

@Service
public class PostCommentServiceImpl implements PostCommentService {
    
    @Autowired
    private PostCommentMapper postCommentMapper;
    
    @Autowired
    private CommunityPostMapper communityPostMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Override
    public List<PostComment> selectByPostId(Long postId) {
        return postCommentMapper.selectByPostId(postId);
    }
    
    @Override
    public PostComment selectById(Long id) {
        return postCommentMapper.selectById(id);
    }
    
    @Override
    @Transactional
    public int insert(PostComment comment) {
        // 填充用户信息
        if (comment.getUserId() != null) {
            com.sport.entity.User user = userMapper.selectById(comment.getUserId());
            if (user != null) {
                comment.setUsername(user.getUsername());
                comment.setNickname(user.getNickname());
                comment.setAvatar(user.getAvatar());
            }
        }
        comment.setCreateTime(new Date());
        int result = postCommentMapper.insert(comment);
        if (result > 0) {
            communityPostMapper.increaseCommentCount(comment.getPostId());
        }
        return result;
    }
    
    @Override
    public int update(PostComment comment) {
        return postCommentMapper.update(comment);
    }
    
    @Override
    @Transactional
    public int deleteById(Long id) {
        PostComment comment = postCommentMapper.selectById(id);
        if (comment != null) {
            int result = postCommentMapper.deleteById(id);
            if (result > 0) {
                communityPostMapper.decreaseCommentCount(comment.getPostId());
            }
            return result;
        }
        return 0;
    }
}

