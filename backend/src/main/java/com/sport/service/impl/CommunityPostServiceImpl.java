package com.sport.service.impl;

import com.sport.entity.CommunityPost;
import com.sport.entity.PostLike;
import com.sport.entity.PostComment;
import com.sport.entity.SportRecord;
import com.sport.entity.Friend;
import com.sport.mapper.CommunityPostMapper;
import com.sport.mapper.PostLikeMapper;
import com.sport.mapper.PostCommentMapper;
import com.sport.mapper.SportRecordMapper;
import com.sport.mapper.FriendMapper;
import com.sport.service.CommunityPostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.alibaba.fastjson.JSON;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommunityPostServiceImpl implements CommunityPostService {
    
    @Autowired
    private CommunityPostMapper communityPostMapper;
    
    @Autowired
    private PostLikeMapper postLikeMapper;
    
    @Autowired
    private PostCommentMapper postCommentMapper;
    
    @Autowired
    private SportRecordMapper sportRecordMapper;
    
    @Autowired
    private FriendMapper friendMapper;
    
    @Autowired
    private com.sport.mapper.UserMapper userMapper;
    
    @Override
    public List<CommunityPost> selectAll(Long userId, Integer visibility, Date startDate, Date endDate, Long currentUserId) {
        List<CommunityPost> posts = communityPostMapper.selectAll(userId, visibility, startDate, endDate);
        
        // 过滤可见性
        if (currentUserId != null) {
            posts = posts.stream().filter(post -> {
                // 如果是社区可见，所有人都能看到
                if (post.getVisibility() == 0) {
                    return true;
                }
                // 如果是仅好友可见，需要检查是否是好友
                if (post.getVisibility() == 1) {
                    // 自己的帖子自己能看到
                    if (post.getUserId().equals(currentUserId)) {
                        return true;
                    }
                    // 检查是否是好友
                    Friend friend = friendMapper.selectByUserAndFriend(currentUserId, post.getUserId());
                    return friend != null && friend.getStatus() == 1;
                }
                return false;
            }).collect(Collectors.toList());
        }
        
        // 填充关联数据
        for (CommunityPost post : posts) {
            // 从用户表获取最新的用户信息（包括头像）
            if (post.getUserId() != null) {
                com.sport.entity.User user = userMapper.selectById(post.getUserId());
                if (user != null) {
                    post.setUsername(user.getUsername());
                    post.setNickname(user.getNickname());
                    post.setAvatar(user.getAvatar()); // 使用最新的头像
                }
            }
            
            // 填充运动记录
            if (post.getSportRecordId() != null) {
                SportRecord record = sportRecordMapper.selectById(post.getSportRecordId());
                post.setSportRecord(record);
            }
            
            // 检查当前用户是否已点赞
            if (currentUserId != null) {
                PostLike like = postLikeMapper.selectByPostAndUser(post.getId(), currentUserId);
                post.setIsLiked(like != null);
            }
            
            // 填充评论（只填充顶级评论，回复在评论中处理）
            List<PostComment> allComments = postCommentMapper.selectByPostId(post.getId());
            // 更新评论中的用户信息（包括头像）
            for (PostComment comment : allComments) {
                if (comment.getUserId() != null) {
                    com.sport.entity.User user = userMapper.selectById(comment.getUserId());
                    if (user != null) {
                        comment.setUsername(user.getUsername());
                        comment.setNickname(user.getNickname());
                        comment.setAvatar(user.getAvatar()); // 使用最新的头像
                    }
                }
            }
            List<PostComment> topComments = allComments.stream()
                .filter(comment -> comment.getParentId() == null)
                .collect(Collectors.toList());
            
            // 为每个顶级评论填充回复
            for (PostComment comment : topComments) {
                List<PostComment> replies = allComments.stream()
                    .filter(c -> comment.getId().equals(c.getParentId()))
                    .collect(Collectors.toList());
                comment.setReplies(replies);
            }
            
            post.setComments(topComments);
        }
        
        return posts;
    }
    
    @Override
    public CommunityPost selectById(Long id, Long currentUserId) {
        CommunityPost post = communityPostMapper.selectById(id);
        if (post == null) {
            return null;
        }
        
        // 检查可见性
        if (currentUserId != null && post.getVisibility() == 1) {
            if (!post.getUserId().equals(currentUserId)) {
                Friend friend = friendMapper.selectByUserAndFriend(currentUserId, post.getUserId());
                if (friend == null || friend.getStatus() != 1) {
                    return null; // 无权限查看
                }
            }
        }
        
        // 从用户表获取最新的用户信息（包括头像）
        if (post.getUserId() != null) {
            com.sport.entity.User user = userMapper.selectById(post.getUserId());
            if (user != null) {
                post.setUsername(user.getUsername());
                post.setNickname(user.getNickname());
                post.setAvatar(user.getAvatar()); // 使用最新的头像
            }
        }
        
        // 填充关联数据
        if (post.getSportRecordId() != null) {
            SportRecord record = sportRecordMapper.selectById(post.getSportRecordId());
            post.setSportRecord(record);
        }
        
        if (currentUserId != null) {
            PostLike like = postLikeMapper.selectByPostAndUser(post.getId(), currentUserId);
            post.setIsLiked(like != null);
        }
        
        List<PostComment> allComments = postCommentMapper.selectByPostId(post.getId());
        // 更新评论中的用户信息（包括头像）
        for (PostComment comment : allComments) {
            if (comment.getUserId() != null) {
                com.sport.entity.User user = userMapper.selectById(comment.getUserId());
                if (user != null) {
                    comment.setUsername(user.getUsername());
                    comment.setNickname(user.getNickname());
                    comment.setAvatar(user.getAvatar()); // 使用最新的头像
                }
            }
        }
        List<PostComment> topComments = allComments.stream()
            .filter(comment -> comment.getParentId() == null)
            .collect(Collectors.toList());
        
        for (PostComment comment : topComments) {
            List<PostComment> replies = allComments.stream()
                .filter(c -> comment.getId().equals(c.getParentId()))
                .collect(Collectors.toList());
            comment.setReplies(replies);
        }
        
        post.setComments(topComments);
        
        return post;
    }
    
    @Override
    @Transactional
    public int insert(CommunityPost post) {
        // 填充用户信息
        if (post.getUserId() != null) {
            com.sport.entity.User user = userMapper.selectById(post.getUserId());
            if (user != null) {
                post.setUsername(user.getUsername());
                post.setNickname(user.getNickname());
                post.setAvatar(user.getAvatar());
            }
        }
        post.setCreateTime(new Date());
        post.setLikeCount(0);
        post.setCommentCount(0);
        return communityPostMapper.insert(post);
    }
    
    @Override
    public int update(CommunityPost post) {
        return communityPostMapper.update(post);
    }
    
    @Override
    @Transactional
    public int deleteById(Long id) {
        // 删除关联的点赞和评论
        List<PostComment> comments = postCommentMapper.selectByPostId(id);
        for (PostComment comment : comments) {
            postCommentMapper.deleteById(comment.getId());
        }
        // 删除点赞
        postLikeMapper.delete(id, null);
        return communityPostMapper.deleteById(id);
    }
    
    @Override
    @Transactional
    public boolean toggleLike(Long postId, Long userId) {
        PostLike like = postLikeMapper.selectByPostAndUser(postId, userId);
        if (like != null) {
            // 取消点赞
            postLikeMapper.delete(postId, userId);
            communityPostMapper.decreaseLikeCount(postId);
            return false;
        } else {
            // 添加点赞
            PostLike newLike = new PostLike();
            newLike.setPostId(postId);
            newLike.setUserId(userId);
            newLike.setCreateTime(new Date());
            postLikeMapper.insert(newLike);
            communityPostMapper.increaseLikeCount(postId);
            return true;
        }
    }
}

