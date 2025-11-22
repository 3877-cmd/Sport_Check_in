<template>
  <div class="friends-container">
    <el-tabs v-model="activeTab">
      <!-- 我的好友 -->
      <el-tab-pane label="我的好友" name="friends">
        <el-card>
          <div slot="header" class="card-header">
            <span>我的好友</span>
            <el-button type="primary" icon="el-icon-refresh" @click="loadFriends">刷新</el-button>
          </div>
          <div v-loading="loading">
            <div v-if="friends.length === 0" class="empty-state">
              <i class="el-icon-user"></i>
              <p>暂无好友，快去添加好友吧！</p>
            </div>
            <div v-else class="friends-list">
              <div v-for="friend in friends" :key="friend.id" class="friend-item">
                <img :src="getImageUrl(friend.friendInfo && friend.friendInfo.avatar) || '/default-avatar.png'" class="friend-avatar" @error="handleAvatarError">
                <div class="friend-info">
                  <div class="friend-name">{{ (friend.friendInfo && (friend.friendInfo.nickname || friend.friendInfo.username)) || '未知用户' }}</div>
                  <div class="friend-status">
                    <el-tag type="success" size="small">好友</el-tag>
                  </div>
                </div>
                <div class="friend-actions">
                  <el-button
                    type="primary"
                    size="small"
                    icon="el-icon-trophy"
                    @click="showChallengeDialog(friend)"
                  >发起挑战</el-button>
                  <el-button
                    type="danger"
                    size="small"
                    icon="el-icon-delete"
                    @click="handleDeleteFriend(friend)"
                  >删除</el-button>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-tab-pane>

      <!-- 申请管理 -->
      <el-tab-pane label="申请管理" name="requests">
        <el-row :gutter="20">
          <!-- 好友请求 -->
          <el-col :span="12">
            <el-card>
              <div slot="header">
                <span>收到的好友请求</span>
              </div>
              <div v-if="friendRequests.length === 0" class="empty-state">
                <i class="el-icon-message"></i>
                <p>暂无好友请求</p>
              </div>
              <div v-else class="requests-list">
                <div v-for="request in friendRequests" :key="request.id" class="request-item">
                  <img :src="getImageUrl(request.friendInfo && request.friendInfo.avatar) || '/default-avatar.png'" class="request-avatar" @error="handleAvatarError">
                  <div class="request-info">
                    <div class="request-name">{{ (request.friendInfo && (request.friendInfo.nickname || request.friendInfo.username)) || '未知用户' }}</div>
                    <div class="request-actions">
                      <el-button
                        type="success"
                        size="small"
                        @click="handleAcceptRequest(request)"
                      >接受</el-button>
                      <el-button
                        type="danger"
                        size="small"
                        @click="handleRejectRequest(request)"
                      >拒绝</el-button>
                    </div>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>

          <!-- 添加好友 -->
          <el-col :span="12">
            <el-card>
              <div slot="header">
                <span>添加好友</span>
              </div>
              <el-form :model="addFriendForm" label-width="80px">
                <el-form-item label="用户名">
                  <el-input
                    v-model="addFriendForm.username"
                    placeholder="请输入用户名"
                    @keyup.enter.native="handleAddFriend"
                  ></el-input>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleAddFriend" :loading="adding">添加</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>
    </el-tabs>

    <!-- 发起挑战对话框 -->
    <el-dialog title="发起挑战" :visible.sync="showChallengeDialogVisible" width="500px">
      <el-form :model="challengeForm" :rules="challengeRules" ref="challengeForm" label-width="100px">
        <el-form-item label="好友">
          <el-input :value="challengeForm.friendName" disabled></el-input>
        </el-form-item>
        <el-form-item label="运动类型" prop="sportTypeId">
          <el-select v-model="challengeForm.sportTypeId" placeholder="请选择运动类型" style="width: 100%">
            <el-option
              v-for="type in sportTypes"
              :key="type.id"
              :label="type.name"
              :value="type.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="目标时长" prop="targetDuration">
          <el-input-number v-model="challengeForm.targetDuration" :min="1" style="width: 100%"></el-input-number>
          <span style="margin-left: 10px; color: #909399;">分钟</span>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="showChallengeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="createChallenge">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'Friends',
  data() {
    return {
      activeTab: 'friends',
      friends: [],
      friendRequests: [],
      loading: false,
      adding: false,
      addFriendForm: {
        username: ''
      },
      currentUser: null,
      showChallengeDialogVisible: false,
      challengeForm: {
        friendId: null,
        friendName: '',
        sportTypeId: null,
        targetDuration: 30
      },
      challengeRules: {
        sportTypeId: [{ required: true, message: '请选择运动类型', trigger: 'change' }],
        targetDuration: [{ required: true, message: '请输入目标时长', trigger: 'blur' }]
      },
      sportTypes: []
    }
  },
  mounted() {
    const user = JSON.parse(localStorage.getItem('user'))
    if (user) {
      this.currentUser = user
    }
    this.loadFriends()
    this.loadFriendRequests()
    this.loadSportTypes()
  },
  methods: {
    loadSportTypes() {
      this.$http.get('/sport-type/list').then(res => {
        if (res.code === 200 && res.data) {
          this.sportTypes = (res.data || []).filter(item => item.status === 1)
        }
      })
    },
    showChallengeDialog(friend) {
      // 确定好友ID：如果friend.userId是当前用户，则friendId是friend.friendId，否则是friend.userId
      const friendId = friend.userId === this.currentUser.id ? friend.friendId : friend.userId
      const friendName = (friend.friendInfo && (friend.friendInfo.nickname || friend.friendInfo.username)) || '未知用户'
      
      this.challengeForm = {
        friendId: friendId,
        friendName: friendName,
        sportTypeId: null,
        targetDuration: 30
      }
      this.showChallengeDialogVisible = true
    },
    createChallenge() {
      this.$refs.challengeForm.validate(valid => {
        if (valid) {
          this.$http.post('/challenge/create', {
            initiatorId: this.currentUser.id,
            receiverId: this.challengeForm.friendId,
            sportTypeId: this.challengeForm.sportTypeId,
            targetDuration: this.challengeForm.targetDuration
          }).then(res => {
            if (res.code === 200) {
              this.$message.success('挑战发起成功')
              this.showChallengeDialogVisible = false
            } else {
              this.$message.error(res.msg || '发起挑战失败')
            }
          }).catch(() => {
            this.$message.error('发起挑战失败')
          })
        }
      })
    },
    loadFriends() {
      this.loading = true
      const user = JSON.parse(localStorage.getItem('user'))
      if (!user || !user.id) {
        this.loading = false
        return
      }
      
      this.$http.get('/friend/list', {
        params: {
          userId: user.id,
          status: 1 // 1表示已接受的好友
        }
      }).then(res => {
        if (res.code === 200 && res.data) {
          this.friends = res.data
        }
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    loadFriendRequests() {
      const user = JSON.parse(localStorage.getItem('user'))
      if (!user || !user.id) {
        return
      }
      
      this.$http.get('/friend/requests', {
        params: { userId: user.id }
      }).then(res => {
        if (res.code === 200 && res.data) {
          this.friendRequests = res.data
        }
      })
    },
    handleAddFriend() {
      if (!this.addFriendForm.username.trim()) {
        this.$message.warning('请输入用户名')
        return
      }
      
      const user = JSON.parse(localStorage.getItem('user'))
      if (!user || !user.id) {
        this.$message.error('请先登录')
        return
      }
      
      // 先查找用户ID
      this.adding = true
      this.$http.get('/user/page', {
        params: { 
          username: this.addFriendForm.username,
          page: 1,
          size: 1
        }
      }).then(res => {
        if (res.code === 200 && res.data) {
          const users = res.data.records || res.data.list || []
          if (users.length === 0) {
            this.$message.error('用户不存在')
            this.adding = false
            return
          }
          const friendUser = users[0]
          if (friendUser.id === user.id) {
            this.$message.warning('不能添加自己为好友')
            this.adding = false
            return
          }
          
          // 添加好友
          this.$http.post('/friend/add', null, {
            params: {
              userId: user.id,
              friendId: friendUser.id
            }
          }).then(res => {
            if (res.code === 200) {
              this.$message.success('好友请求已发送')
              this.addFriendForm.username = ''
              this.loadFriendRequests()
            } else {
              this.$message.error(res.msg || '添加失败')
            }
            this.adding = false
          }).catch(() => {
            this.adding = false
          }).catch(() => {
            this.adding = false
          })
        } else {
          this.$message.error('用户不存在')
          this.adding = false
        }
      }).catch(() => {
        this.$message.error('查找用户失败')
        this.adding = false
      })
    },
    handleDeleteFriend(friend) {
      this.$confirm('确定要删除这个好友吗？', '提示', {
        type: 'warning'
      }).then(() => {
        const user = JSON.parse(localStorage.getItem('user'))
        // 确定好友ID：如果friend.userId是当前用户，则friendId是friend.friendId，否则是friend.userId
        const friendId = friend.userId === user.id ? friend.friendId : friend.userId
        this.$http.delete('/friend', {
          params: {
            userId: user.id,
            friendId: friendId
          }
        }).then(res => {
          if (res.code === 200) {
            this.$message.success('删除成功')
            this.loadFriends()
          } else {
            this.$message.error(res.msg || '删除失败')
          }
        })
      }).catch(() => {})
    },
    handleAcceptRequest(request) {
      const user = JSON.parse(localStorage.getItem('user'))
      this.$http.post('/friend/accept', null, {
        params: {
          userId: user.id,
          friendId: request.userId
        }
      }).then(res => {
        if (res.code === 200) {
          this.$message.success('已接受好友请求')
          this.loadFriends()
          this.loadFriendRequests()
        } else {
          this.$message.error(res.msg || '接受失败')
        }
      })
    },
    handleRejectRequest(request) {
      const user = JSON.parse(localStorage.getItem('user'))
      this.$http.post('/friend/reject', null, {
        params: {
          userId: user.id,
          friendId: request.userId
        }
      }).then(res => {
        if (res.code === 200) {
          this.$message.success('已拒绝好友请求')
          this.loadFriendRequests()
        } else {
          this.$message.error(res.msg || '拒绝失败')
        }
      })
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
    }
  }
}
</script>

<style scoped>
.friends-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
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

.friends-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.friend-item {
  display: flex;
  align-items: center;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 8px;
  transition: background-color 0.3s;
}

.friend-item:hover {
  background-color: #e9ecef;
}

.friend-avatar {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  margin-right: 15px;
  object-fit: cover;
}

.friend-info {
  flex: 1;
}

.friend-name {
  font-weight: bold;
  font-size: 16px;
  color: #303133;
  margin-bottom: 5px;
}

.friend-status {
  display: flex;
  align-items: center;
}

.friend-actions {
  display: flex;
  gap: 10px;
}

.friend-requests {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #e4e7ed;
}

.section-title {
  font-weight: bold;
  margin-bottom: 15px;
  color: #303133;
}

.requests-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.request-item {
  display: flex;
  align-items: center;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.request-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  margin-right: 12px;
  object-fit: cover;
}

.request-info {
  flex: 1;
}

.request-name {
  font-weight: bold;
  margin-bottom: 8px;
  color: #303133;
}

.request-actions {
  display: flex;
  gap: 10px;
}
</style>
