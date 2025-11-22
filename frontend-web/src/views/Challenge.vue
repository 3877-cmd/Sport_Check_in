<template>
  <div class="challenge-container">
    <el-tabs v-model="activeTab" @tab-click="handleTabClick">
      <el-tab-pane label="我的挑战" name="my">
        <el-button type="primary" icon="el-icon-plus" @click="showCreateDialog = true" style="margin-bottom: 20px">发起挑战</el-button>
        <el-table :data="challengeList" border v-loading="loading">
          <el-table-column prop="sportTypeName" label="运动类型"></el-table-column>
          <el-table-column prop="targetDuration" label="目标时长（分钟）"></el-table-column>
          <el-table-column prop="initiatorName" label="发起人"></el-table-column>
          <el-table-column prop="receiverName" label="接收人"></el-table-column>
          <el-table-column prop="status" label="状态" width="120">
            <template slot-scope="scope">
              <el-tag :type="getStatusType(scope.row.status)">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180">
            <template slot-scope="scope">
              {{ formatDate(scope.row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template slot-scope="scope">
              <el-button
                v-if="scope.row.status === 0 && scope.row.receiverId === currentUserId"
                type="text"
                size="small"
                @click="acceptChallenge(scope.row)"
              >接受</el-button>
              <el-button
                v-if="canCompleteChallenge(scope.row)"
                type="text"
                size="small"
                @click="showCompleteDialog(scope.row)"
              >完成挑战</el-button>
              <span v-if="scope.row.status === 2" class="completed-text">已完成</span>
              <span v-else-if="scope.row.status === 1 && hasCompletedChallenge(scope.row)" class="completed-text">已提交</span>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      
      <el-tab-pane label="待接受的挑战" name="pending">
        <div v-if="pendingChallenges.length === 0" class="empty-state">
          <i class="el-icon-bell"></i>
          <p>暂无待接受的挑战</p>
        </div>
        <div v-else class="pending-challenges">
          <div v-for="challenge in pendingChallenges" :key="challenge.id" class="challenge-card">
            <div class="challenge-header">
              <div class="challenge-info">
                <div class="challenge-title">
                  <i class="el-icon-trophy"></i>
                  <span>{{ challenge.initiatorName }} 向你发起挑战</span>
                </div>
                <div class="challenge-details">
                  <el-tag type="warning" size="small">待接受</el-tag>
                  <span class="challenge-time">{{ formatDate(challenge.createTime) }}</span>
                </div>
              </div>
            </div>
            <div class="challenge-content">
              <div class="challenge-item">
                <i class="el-icon-medal"></i>
                <span>运动类型：{{ challenge.sportTypeName }}</span>
              </div>
              <div class="challenge-item">
                <i class="el-icon-time"></i>
                <span>目标时长：{{ challenge.targetDuration }} 分钟</span>
              </div>
            </div>
            <div class="challenge-actions">
              <el-button type="success" icon="el-icon-check" @click="acceptChallenge(challenge)">接受挑战</el-button>
              <el-button type="danger" icon="el-icon-close" @click="rejectChallenge(challenge)">拒绝</el-button>
            </div>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
    
    <el-dialog title="发起挑战" :visible.sync="showCreateDialog" width="500px" @open="loadFriends">
      <el-form :model="challengeForm" :rules="challengeRules" ref="challengeForm" label-width="100px">
        <el-form-item label="选择好友" prop="receiverId">
          <el-select 
            v-model="challengeForm.receiverId" 
            placeholder="请选择好友" 
            style="width: 100%"
            filterable
            :disabled="friends.length === 0"
          >
            <el-option
              v-for="friend in friends"
              :key="friend.friendId"
              :label="(friend.friendInfo && (friend.friendInfo.nickname || friend.friendInfo.username)) || '未知用户'"
              :value="friend.friendId"
            >
              <div style="display: flex; align-items: center;">
                <img 
                  :src="getImageUrl(friend.friendInfo && friend.friendInfo.avatar) || '/default-avatar.png'" 
                  style="width: 24px; height: 24px; border-radius: 50%; margin-right: 8px;"
                  @error="handleAvatarError"
                >
                <span>{{ (friend.friendInfo && (friend.friendInfo.nickname || friend.friendInfo.username)) || '未知用户' }}</span>
              </div>
            </el-option>
          </el-select>
          <div v-if="friends.length === 0" style="color: #909399; font-size: 12px; margin-top: 5px;">
            <i class="el-icon-warning"></i> 暂无好友，请先添加好友
          </div>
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
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="createChallenge">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="完成挑战" :visible.sync="showCompleteDialogVisible" width="400px">
      <el-form :model="completeForm" label-width="100px">
        <el-form-item label="完成时长">
          <el-input-number v-model="completeForm.duration" :min="1" style="width: 100%"></el-input-number>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="showCompleteDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="completeChallenge">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { formatDate } from '@/utils/dateFormat'

export default {
  name: 'Challenge',
  data() {
    return {
      activeTab: 'my',
      challengeList: [],
      pendingChallenges: [],
      sportTypes: [],
      friends: [],
      loading: false,
      showCreateDialog: false,
      showCompleteDialogVisible: false,
      currentChallenge: null,
      challengeForm: {
        receiverId: null,
        sportTypeId: null,
        targetDuration: 30
      },
      challengeRules: {
        receiverId: [{ required: true, message: '请选择好友', trigger: 'change' }],
        sportTypeId: [{ required: true, message: '请选择运动类型', trigger: 'change' }],
        targetDuration: [{ required: true, message: '请输入目标时长', trigger: 'blur' }]
      },
      completeForm: {
        duration: 30
      },
      currentUserId: null
    }
  },
  mounted() {
    const user = JSON.parse(localStorage.getItem('user'))
    if (user) {
      this.currentUserId = user.id
    }
    this.loadData()
    this.loadPendingChallenges()
    this.loadSportTypes()
  },
  methods: {
    formatDate,
    handleTabClick(tab) {
      if (tab.name === 'pending') {
        this.loadPendingChallenges()
      } else if (tab.name === 'my') {
        this.loadData()
      }
    },
    loadData() {
      if (!this.currentUserId) return
      this.loading = true
      this.$http.get('/challenge/list', {
        params: { userId: this.currentUserId }
      }).then(res => {
        this.challengeList = res.data || []
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    loadPendingChallenges() {
      if (!this.currentUserId) return
      this.$http.get('/challenge/list', {
        params: { userId: this.currentUserId }
      }).then(res => {
        const allChallenges = res.data || []
        // 筛选出待接受的挑战（状态为0且接收人是当前用户）
        this.pendingChallenges = allChallenges.filter(challenge => 
          challenge.status === 0 && challenge.receiverId === this.currentUserId
        )
      })
    },
    loadSportTypes() {
      this.$http.get('/sport-type/list').then(res => {
        this.sportTypes = (res.data || []).filter(item => item.status === 1)
      })
    },
    loadFriends() {
      if (!this.currentUserId) return
      this.$http.get('/friend/list', {
        params: { userId: this.currentUserId, status: 1 }
      }).then(res => {
        this.friends = res.data || []
      }).catch(() => {
        this.friends = []
      })
    },
    createChallenge() {
      this.$refs.challengeForm.validate(valid => {
        if (valid) {
          if (!this.challengeForm.receiverId) {
            this.$message.error('请选择好友')
            return
          }
          this.$http.post('/challenge/create', {
            initiatorId: this.currentUserId,
            receiverId: this.challengeForm.receiverId,
            sportTypeId: this.challengeForm.sportTypeId,
            targetDuration: this.challengeForm.targetDuration
          }).then(res => {
            if (res.code === 200) {
              this.$message.success('挑战发起成功')
              this.showCreateDialog = false
              this.challengeForm = {
                receiverId: null,
                sportTypeId: null,
                targetDuration: 30
              }
              this.loadData()
            } else {
              this.$message.error(res.msg || '发起挑战失败')
            }
          }).catch(() => {
            this.$message.error('发起挑战失败')
          })
        }
      })
    },
    acceptChallenge(challenge) {
      this.$confirm('确定要接受这个挑战吗？', '提示', {
        type: 'info'
      }).then(() => {
        this.$http.post(`/challenge/accept/${challenge.id}`).then(res => {
          if (res.code === 200) {
            this.$message.success('已接受挑战，加油！')
            this.loadData()
            this.loadPendingChallenges()
            // 如果当前在待接受标签页，切换到我的挑战
            if (this.activeTab === 'pending') {
              this.activeTab = 'my'
            }
          } else {
            this.$message.error(res.msg || '接受挑战失败')
          }
        }).catch(() => {
          this.$message.error('接受挑战失败')
        })
      }).catch(() => {})
    },
    rejectChallenge(challenge) {
      this.$confirm('确定要拒绝这个挑战吗？', '提示', {
        type: 'warning'
      }).then(() => {
        // 这里可以调用拒绝接口，如果没有拒绝接口，可以删除挑战
        this.$http.delete(`/challenge/${challenge.id}`).then(res => {
          if (res.code === 200) {
            this.$message.success('已拒绝挑战')
            this.loadPendingChallenges()
          } else {
            this.$message.error(res.msg || '拒绝挑战失败')
          }
        }).catch(() => {
          this.$message.error('拒绝挑战失败')
        })
      }).catch(() => {})
    },
    showCompleteDialog(challenge) {
      this.currentChallenge = challenge
      this.completeForm.duration = 30
      this.showCompleteDialogVisible = true
    },
    completeChallenge() {
      if (!this.currentChallenge) return
      
      // 再次检查是否已经完成
      if (this.hasCompletedChallenge(this.currentChallenge)) {
        this.$message.warning('您已经完成过这个挑战了')
        this.showCompleteDialogVisible = false
        return
      }
      
      this.$http.post('/challenge/complete', null, {
        params: {
          id: this.currentChallenge.id,
          userId: this.currentUserId,
          duration: this.completeForm.duration
        }
      }).then(res => {
        if (res.code === 200) {
          this.$message.success('挑战完成')
          this.showCompleteDialogVisible = false
          // 重新加载数据以获取最新状态
          this.loadData()
        } else {
          this.$message.error(res.msg || '完成挑战失败')
        }
      }).catch(() => {
        this.$message.error('完成挑战失败')
      })
    },
    getStatusText(status) {
      const map = { 0: '待接受', 1: '进行中', 2: '已完成', 3: '已取消' }
      return map[status] || '未知'
    },
    getStatusType(status) {
      const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
      return map[status] || 'info'
    },
    canCompleteChallenge(challenge) {
      // 只有状态为进行中（1）且当前用户还未完成时，才能完成挑战
      if (challenge.status !== 1) {
        return false
      }
      // 检查当前用户是否已经完成
      if (challenge.initiatorId === this.currentUserId) {
        // 当前用户是发起人，检查发起人是否已完成
        return challenge.initiatorDuration == null
      } else if (challenge.receiverId === this.currentUserId) {
        // 当前用户是接收人，检查接收人是否已完成
        return challenge.receiverDuration == null
      }
      return false
    },
    hasCompletedChallenge(challenge) {
      // 检查当前用户是否已经完成了挑战
      if (challenge.initiatorId === this.currentUserId) {
        return challenge.initiatorDuration != null
      } else if (challenge.receiverId === this.currentUserId) {
        return challenge.receiverDuration != null
      }
      return false
    },
    getImageUrl(imagePath) {
      if (!imagePath) {
        return '/default-avatar.png'
      }
      // 如果是绝对路径（http/https），直接返回
      if (imagePath.startsWith('http://') || imagePath.startsWith('https://')) {
        return imagePath
      }
      // 如果是相对路径，添加 /api 前缀
      return '/api' + imagePath
    },
    handleAvatarError(e) {
      e.target.src = '/default-avatar.png'
    }
  }
}
</script>

<style scoped>
.challenge-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: #909399;
}

.empty-state i {
  font-size: 64px;
  margin-bottom: 20px;
  display: block;
  opacity: 0.5;
}

.pending-challenges {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.challenge-card {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 12px;
  padding: 20px;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.challenge-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.challenge-header {
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 2px solid #f5f7fa;
}

.challenge-title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.challenge-title i {
  color: #f56c6c;
  font-size: 20px;
}

.challenge-details {
  display: flex;
  align-items: center;
  gap: 15px;
}

.challenge-time {
  font-size: 13px;
  color: #909399;
}

.challenge-content {
  margin-bottom: 20px;
}

.challenge-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 0;
  color: #606266;
  font-size: 15px;
}

.challenge-item i {
  color: #409EFF;
  font-size: 18px;
}

.challenge-actions {
  display: flex;
  gap: 15px;
  justify-content: flex-end;
  padding-top: 15px;
  border-top: 1px solid #f5f7fa;
}

.completed-text {
  color: #67C23A;
  font-size: 14px;
  font-weight: 500;
}
</style>

