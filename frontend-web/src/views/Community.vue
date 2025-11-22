<template>
  <div class="community-container">
    <el-card class="community-card">
      <div slot="header" class="card-header">
        <span class="title">运动社区</span>
        <el-button type="primary" icon="el-icon-refresh" @click="loadPosts">刷新</el-button>
      </div>
      
      <!-- 发布帖子区域 -->
      <div class="post-form" v-if="showPostForm">
        <el-form :model="postForm" label-width="100px">
          <el-form-item label="分享内容">
            <el-input
              type="textarea"
              :rows="4"
              v-model="postForm.content"
              placeholder="分享你的运动心得..."
              maxlength="500"
              show-word-limit
            ></el-input>
          </el-form-item>
          <el-form-item label="可见性">
            <el-radio-group v-model="postForm.visibility">
              <el-radio :label="0">社区可见</el-radio>
              <el-radio :label="1">仅好友可见</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handlePublish">发布</el-button>
            <el-button @click="cancelPost">取消</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 帖子列表 -->
      <div class="posts-list" v-loading="loading">
        <div v-if="posts.length === 0" class="empty-state">
          <i class="el-icon-document"></i>
          <p>暂无帖子，快来分享你的运动成果吧！</p>
        </div>
        
        <div v-for="post in posts" :key="post.id" class="post-item">
          <div class="post-header">
            <div class="user-info">
              <img 
                :src="getImageUrl(post.avatar) || '/default-avatar.png'" 
                class="avatar" 
                @error="handleAvatarError"
              >
              <div class="user-details">
                <div class="username">{{ post.nickname || post.username }}</div>
                <div class="post-time">{{ formatDate(post.createTime) }}</div>
              </div>
            </div>
            <div class="post-header-actions">
              <div class="visibility-tag">
                <el-tag :type="post.visibility === 0 ? 'success' : 'warning'" size="small">
                  {{ post.visibility === 0 ? '社区可见' : '仅好友可见' }}
                </el-tag>
              </div>
              <!-- 添加好友按钮 -->
              <div v-if="currentUser && post.userId !== currentUser.id" class="friend-action">
                <el-button
                  v-if="isFriend(post.userId)"
                  type="success"
                  size="mini"
                  icon="el-icon-check"
                  disabled
                >已是好友</el-button>
                <el-button
                  v-else-if="hasPendingRequest(post.userId)"
                  type="info"
                  size="mini"
                  icon="el-icon-time"
                  disabled
                >已发送</el-button>
                <el-button
                  v-else
                  type="primary"
                  size="mini"
                  icon="el-icon-user-solid"
                  @click="addFriend(post.userId)"
                >添加好友</el-button>
              </div>
            </div>
          </div>
          
          <div class="post-content">
            <p>{{ post.content }}</p>
            <div v-if="post.sportRecord" class="sport-record">
              <el-card shadow="never" class="record-card">
                <div class="record-info">
                  <div class="record-item">
                    <i class="el-icon-medal"></i>
                    <span>运动类型：{{ post.sportRecord.sportTypeName }}</span>
                  </div>
                  <div class="record-item">
                    <i class="el-icon-time"></i>
                    <span>时长：{{ post.sportRecord.duration }} 分钟</span>
                  </div>
                  <div class="record-item">
                    <i class="el-icon-fire"></i>
                    <span>卡路里：{{ post.sportRecord.calories }} 卡</span>
                  </div>
                  <div class="record-item">
                    <i class="el-icon-star-on"></i>
                    <span>积分：{{ post.sportRecord.points }} 分</span>
                  </div>
                </div>
              </el-card>
            </div>
          </div>
          
          <div class="post-actions">
            <div 
              class="action-item like-action"
              :class="{ 'is-liked': post.isLiked }"
              @click="handleLike(post)"
            >
              <i :class="post.isLiked ? 'el-icon-like' : 'el-icon-like'"></i>
              <span class="action-text">{{ post.isLiked ? '已赞' : '点赞' }}</span>
              <span class="action-count">{{ post.likeCount || 0 }}</span>
            </div>
            <div 
              class="action-item comment-action"
              :class="{ 'is-active': post.showComments }"
              @click="toggleComments(post)"
            >
              <i class="el-icon-chat-line-round"></i>
              <span class="action-text">评论</span>
              <span class="action-count">{{ post.commentCount || 0 }}</span>
            </div>
          </div>
          
          <!-- 评论区域 -->
          <div v-if="post.showComments" class="comments-section">
            <div class="comment-form">
              <el-input
                v-model="commentTexts[post.id]"
                placeholder="写下你的评论..."
                @keyup.enter.native="handleComment(post)"
              >
                <el-button slot="append" @click="handleComment(post)">发送</el-button>
              </el-input>
            </div>
            <div class="comments-list" v-loading="post.loadingComments">
              <div v-if="post.comments && post.comments.length > 0">
                <div v-for="comment in post.comments" :key="comment.id" class="comment-item">
                  <img :src="getImageUrl(comment.avatar) || '/default-avatar.png'" class="comment-avatar" @error="handleAvatarError">
                  <div class="comment-content">
                    <div class="comment-header">
                      <span class="comment-username">{{ comment.nickname || comment.username }}</span>
                      <span class="comment-time">{{ formatDate(comment.createTime) }}</span>
                    </div>
                    <div class="comment-text">{{ comment.content }}</div>
                  </div>
                </div>
              </div>
              <div v-else class="no-comments">暂无评论</div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 分页 -->
      <el-pagination
        v-if="pagination.total > 0"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pagination.page"
        :page-sizes="[10, 20, 50]"
        :page-size="pagination.size"
        layout="total, sizes, prev, pager, next"
        :total="pagination.total"
        style="margin-top: 20px; text-align: right"
      ></el-pagination>
    </el-card>
  </div>
</template>

<script>
import { formatDate } from '@/utils/dateFormat'

export default {
  name: 'Community',
  data() {
    return {
      posts: [],
      loading: false,
      showPostForm: false,
      postForm: {
        content: '',
        visibility: 0,
        sportRecordId: null
      },
      commentTexts: {},
      pagination: {
        page: 1,
        size: 10,
        total: 0
      },
      currentUser: null,
      friends: [], // 存储好友列表
      friendRequests: [] // 存储已发送的好友请求
    }
  },
  mounted() {
    const user = JSON.parse(localStorage.getItem('user'))
    if (user) {
      this.currentUser = user
    }
    this.loadFriends()
    this.loadPosts()
  },
  methods: {
    formatDate,
    loadFriends() {
      const user = JSON.parse(localStorage.getItem('user'))
      if (!user || !user.id) return
      
      // 加载好友列表
      this.$http.get('/friend/list', {
        params: {
          userId: user.id,
          status: 1 // 已接受的好友
        }
      }).then(res => {
        if (res.code === 200 && res.data) {
          this.friends = res.data.map(f => {
            // 确定好友ID：如果friend.userId是当前用户，则friendId是friend.friendId，否则是friend.userId
            return f.userId === user.id ? f.friendId : f.userId
          })
        }
      })
      
      // 加载已发送的好友请求（待确认状态）
      this.$http.get('/friend/list', {
        params: {
          userId: user.id,
          status: 0 // 待确认的好友请求
        }
      }).then(res => {
        if (res.code === 200 && res.data) {
          this.friendRequests = res.data.map(f => {
            // 确定请求的好友ID：如果friend.userId是当前用户，则friendId是friend.friendId，否则是friend.userId
            return f.userId === user.id ? f.friendId : f.userId
          })
        }
      })
    },
    isFriend(userId) {
      return this.friends.includes(userId)
    },
    hasPendingRequest(userId) {
      return this.friendRequests.includes(userId)
    },
    handleAvatarCommand(friendId) {
      if (friendId) {
        this.addFriend(friendId)
      }
    },
    addFriend(friendId) {
      const user = JSON.parse(localStorage.getItem('user'))
      if (!user || !user.id) {
        this.$message.error('请先登录')
        return
      }
      
      if (friendId == user.id) {
        this.$message.warning('不能添加自己为好友')
        return
      }
      
      if (this.isFriend(friendId)) {
        this.$message.warning('已经是好友了')
        return
      }
      
      if (this.hasPendingRequest(friendId)) {
        this.$message.warning('好友请求已发送，请等待对方确认')
        return
      }
      
      this.$http.post('/friend/add', null, {
        params: {
          userId: user.id,
          friendId: friendId
        }
      }).then(res => {
        if (res.code === 200) {
          this.$message.success('好友请求已发送，等待对方确认')
          // 重新加载好友请求列表
          this.loadFriends()
        } else {
          this.$message.error(res.msg || '添加失败')
        }
      }).catch(() => {
        this.$message.error('添加失败')
      })
    },
    loadPosts() {
      this.loading = true
      const user = JSON.parse(localStorage.getItem('user'))
      const params = {
        page: this.pagination.page,
        size: this.pagination.size,
        currentUserId: user ? user.id : null
      }
      
      this.$http.get('/community-post/page', { params }).then(res => {
        if (res.code === 200 && res.data) {
          this.posts = res.data.records || res.data.list || []
          this.pagination.total = parseInt(res.data.total) || 0
          this.posts.forEach(post => {
            this.$set(this.commentTexts, post.id, '')
            this.$set(post, 'showComments', false)
            this.$set(post, 'loadingComments', false)
          })
        }
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    handlePublish() {
      if (!this.postForm.content.trim()) {
        this.$message.warning('请输入分享内容')
        return
      }
      
      const user = JSON.parse(localStorage.getItem('user'))
      if (!user) {
        this.$message.error('请先登录')
        return
      }
      
      const postData = {
        userId: user.id,
        content: this.postForm.content,
        visibility: this.postForm.visibility,
        sportRecordId: this.postForm.sportRecordId
      }
      
      this.$http.post('/community-post', postData).then(res => {
        if (res.code === 200) {
          this.$message.success('发布成功')
          this.cancelPost()
          this.loadPosts()
        } else {
          this.$message.error(res.msg || '发布失败')
        }
      })
    },
    cancelPost() {
      this.showPostForm = false
      this.postForm = {
        content: '',
        visibility: 0,
        sportRecordId: null
      }
    },
    handleLike(post) {
      const user = JSON.parse(localStorage.getItem('user'))
      if (!user) {
        this.$message.error('请先登录')
        return
      }
      
      // 添加点击动画效果 - 先更新UI状态
      const wasLiked = post.isLiked
      const oldCount = post.likeCount || 0
      
      // 乐观更新UI
      post.isLiked = !wasLiked
      post.likeCount = post.isLiked ? oldCount + 1 : Math.max(0, oldCount - 1)
      
      this.$http.post(`/community-post/${post.id}/like`, null, {
        params: { userId: user.id }
      }).then(res => {
        if (res.code === 200) {
          // 使用后端返回的真实状态
          post.isLiked = res.data
          // 根据后端返回的状态更新点赞数
          if (post.isLiked && !wasLiked) {
            post.likeCount = oldCount + 1
          } else if (!post.isLiked && wasLiked) {
            post.likeCount = Math.max(0, oldCount - 1)
          }
        } else {
          // 如果失败，恢复原状态
          post.isLiked = wasLiked
          post.likeCount = oldCount
        }
      }).catch(() => {
        // 如果失败，恢复原状态
        post.isLiked = wasLiked
        post.likeCount = oldCount
      })
    },
    toggleComments(post) {
      if (!post.showComments) {
        this.loadComments(post)
      }
      post.showComments = !post.showComments
    },
    loadComments(post) {
      post.loadingComments = true
      this.$http.get(`/post-comment/post/${post.id}`).then(res => {
        if (res.code === 200 && res.data) {
          this.$set(post, 'comments', res.data)
        }
        post.loadingComments = false
      }).catch(() => {
        post.loadingComments = false
      })
    },
    handleComment(post) {
      const commentText = this.commentTexts[post.id]
      if (!commentText || !commentText.trim()) {
        this.$message.warning('请输入评论内容')
        return
      }
      
      const user = JSON.parse(localStorage.getItem('user'))
      if (!user) {
        this.$message.error('请先登录')
        return
      }
      
      const commentData = {
        postId: post.id,
        userId: user.id,
        content: commentText
      }
      
      this.$http.post('/post-comment', commentData).then(res => {
        if (res.code === 200) {
          this.$message.success('评论成功')
          this.commentTexts[post.id] = ''
          this.loadComments(post)
          post.commentCount = (post.commentCount || 0) + 1
        } else {
          this.$message.error(res.msg || '评论失败')
        }
      })
    },
    handleSizeChange(val) {
      this.pagination.size = val
      this.pagination.page = 1
      this.loadPosts()
    },
    handleCurrentChange(val) {
      this.pagination.page = val
      this.loadPosts()
    },
    getImageUrl(imagePath) {
      if (!imagePath) return ''
      if (imagePath.startsWith('http://') || imagePath.startsWith('https://')) {
        return imagePath
      }
      return '/api' + imagePath
    },
    handleAvatarError(e) {
      e.target.src = '/default-avatar.png'
    },
    shareRecord(record) {
      this.postForm.sportRecordId = record.id
      this.showPostForm = true
    }
  }
}
</script>

<style scoped>
.community-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.community-card {
  min-height: 500px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 20px;
  font-weight: bold;
}

.post-form {
  margin-bottom: 30px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.posts-list {
  min-height: 300px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #909399;
}

.empty-state i {
  font-size: 64px;
  margin-bottom: 20px;
  display: block;
}

.post-item {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  transition: box-shadow 0.3s;
}

.post-item:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.post-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.post-header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.friend-action {
  margin-left: 10px;
}

.user-info {
  display: flex;
  align-items: center;
}

.avatar {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  margin-right: 12px;
  object-fit: cover;
  cursor: pointer;
}

.user-details {
  display: flex;
  flex-direction: column;
}

.username {
  font-weight: bold;
  font-size: 16px;
  color: #303133;
}

.post-time {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.post-content {
  margin-bottom: 15px;
}

.post-content p {
  line-height: 1.6;
  color: #606266;
  margin-bottom: 10px;
}

.sport-record {
  margin-top: 15px;
}

.record-card {
  background-color: #f5f7fa;
}

.record-info {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.record-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
}

.record-item i {
  color: #409EFF;
  font-size: 18px;
}

.post-actions {
  display: flex;
  gap: 30px;
  padding-top: 15px;
  border-top: 1px solid #e4e7ed;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  user-select: none;
  background: #f5f7fa;
  border: 1px solid transparent;
}

.action-item:hover {
  background: #e9ecef;
  transform: translateY(-2px);
}

.action-item i {
  font-size: 18px;
  transition: all 0.3s ease;
}

.action-text {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.action-count {
  font-size: 13px;
  color: #909399;
  font-weight: 500;
  min-width: 20px;
  text-align: center;
}

/* 点赞按钮样式 */
.like-action {
  color: #606266;
}

.like-action:hover {
  background: #fff0f0;
  border-color: #f56c6c;
}

.like-action:hover i {
  color: #f56c6c;
  transform: scale(1.2);
}

.like-action.is-liked {
  background: linear-gradient(135deg, #ff6b9d 0%, #f56c6c 100%);
  border-color: #f56c6c;
  color: #fff;
}

.like-action.is-liked i {
  color: #fff;
  animation: likePulse 0.5s ease;
}

.like-action.is-liked .action-text {
  color: #fff;
}

.like-action.is-liked .action-count {
  color: #fff;
}

.like-action.is-liked:hover {
  background: linear-gradient(135deg, #ff5a8a 0%, #e55a5a 100%);
  transform: translateY(-2px) scale(1.05);
}

/* 评论按钮样式 */
.comment-action {
  color: #606266;
}

.comment-action:hover {
  background: #e8f4fd;
  border-color: #409EFF;
}

.comment-action:hover i {
  color: #409EFF;
  transform: scale(1.2);
}

.comment-action.is-active {
  background: linear-gradient(135deg, #66b1ff 0%, #409EFF 100%);
  border-color: #409EFF;
  color: #fff;
}

.comment-action.is-active i {
  color: #fff;
}

.comment-action.is-active .action-text {
  color: #fff;
}

.comment-action.is-active .action-count {
  color: #fff;
}

.comment-action.is-active:hover {
  background: linear-gradient(135deg, #4fa3ff 0%, #2d8cef 100%);
  transform: translateY(-2px) scale(1.05);
}

/* 点赞动画 */
@keyframes likePulse {
  0% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.3) rotate(-10deg);
  }
  100% {
    transform: scale(1);
  }
}

.comments-section {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #e4e7ed;
}

.comment-form {
  margin-bottom: 15px;
}

.comments-list {
  max-height: 400px;
  overflow-y: auto;
}

.comment-item {
  display: flex;
  margin-bottom: 15px;
}

.comment-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  margin-right: 10px;
  object-fit: cover;
}

.comment-content {
  flex: 1;
  background-color: #f5f7fa;
  padding: 10px 15px;
  border-radius: 8px;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 5px;
}

.comment-username {
  font-weight: bold;
  color: #303133;
  font-size: 14px;
}

.comment-time {
  font-size: 12px;
  color: #909399;
}

.comment-text {
  color: #606266;
  line-height: 1.5;
}

.no-comments {
  text-align: center;
  color: #909399;
  padding: 20px;
}
</style>
