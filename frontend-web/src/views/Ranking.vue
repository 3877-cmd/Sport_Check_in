<template>
  <div class="ranking-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <div class="title-section">
          <h1 class="main-title">
            <span class="trophy-icon">🏆</span>
            <span>积分排行榜</span>
          </h1>
          <p class="subtitle">看看谁是最强的运动达人</p>
        </div>
        <el-button 
          type="primary" 
          icon="el-icon-refresh" 
          circle
          @click="loadData"
          class="refresh-btn"
        ></el-button>
      </div>
    </div>

    <!-- 前三名领奖台 -->
    <div class="podium-section" v-if="topThree.length > 0">
      <div class="podium-container">
        <!-- 第二名 -->
        <div class="podium-card second-place" v-if="topThree[1]">
          <div class="medal-badge silver">
            <span class="medal-number">2</span>
          </div>
          <div class="avatar-wrapper">
            <img 
              :src="getAvatarUrl(topThree[1])" 
              :alt="topThree[1].username"
              class="user-avatar"
              @error="handleAvatarError"
            >
            <div class="avatar-border"></div>
          </div>
          <div class="user-info">
            <div class="username">{{ topThree[1].nickname || topThree[1].username }}</div>
            <div class="user-level">Lv.{{ topThree[1].level || 1 }}</div>
          </div>
          <div class="points-display">
            <div class="points-value">{{ formatNumber(topThree[1].points) }}</div>
            <div class="points-label">积分</div>
          </div>
        </div>

        <!-- 第一名 -->
        <div class="podium-card first-place" v-if="topThree[0]">
          <div class="crown-icon">👑</div>
          <div class="medal-badge gold">
            <span class="medal-number">1</span>
          </div>
          <div class="avatar-wrapper">
            <img 
              :src="getAvatarUrl(topThree[0])" 
              :alt="topThree[0].username"
              class="user-avatar"
              @error="handleAvatarError"
            >
            <div class="avatar-border gold-border"></div>
            <div class="sparkle sparkle-1">✨</div>
            <div class="sparkle sparkle-2">✨</div>
            <div class="sparkle sparkle-3">✨</div>
          </div>
          <div class="user-info">
            <div class="username">{{ topThree[0].nickname || topThree[0].username }}</div>
            <div class="user-level">Lv.{{ topThree[0].level || 1 }}</div>
          </div>
          <div class="points-display">
            <div class="points-value">{{ formatNumber(topThree[0].points) }}</div>
            <div class="points-label">积分</div>
          </div>
        </div>

        <!-- 第三名 -->
        <div class="podium-card third-place" v-if="topThree[2]">
          <div class="medal-badge bronze">
            <span class="medal-number">3</span>
          </div>
          <div class="avatar-wrapper">
            <img 
              :src="getAvatarUrl(topThree[2])" 
              :alt="topThree[2].username"
              class="user-avatar"
              @error="handleAvatarError"
            >
            <div class="avatar-border"></div>
          </div>
          <div class="user-info">
            <div class="username">{{ topThree[2].nickname || topThree[2].username }}</div>
            <div class="user-level">Lv.{{ topThree[2].level || 1 }}</div>
          </div>
          <div class="points-display">
            <div class="points-value">{{ formatNumber(topThree[2].points) }}</div>
            <div class="points-label">积分</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 完整排行榜 -->
    <div class="ranking-list-section">
      <el-card class="ranking-card" shadow="hover">
        <div slot="header" class="card-header">
          <div class="header-left">
            <i class="el-icon-s-data"></i>
            <span class="header-title">完整排行榜</span>
          </div>
          <div class="header-right">
            <span class="total-users">共 {{ rankingList.length }} 位用户</span>
          </div>
        </div>
        
        <div class="ranking-list" v-loading="loading">
          <div 
            v-for="(item, index) in otherRanking" 
            :key="item.id" 
            class="ranking-item"
            :class="{ 
              'is-current-user': isCurrentUser(item.userId),
              'top-item': index < 3
            }"
          >
            <div class="rank-badge" :class="getRankBadgeClass(index + 4)">
              <span class="rank-number">{{ index + 4 }}</span>
            </div>
            
            <div class="user-section">
              <div class="avatar-container">
                <img 
                  :src="getAvatarUrl(item)" 
                  :alt="item.username"
                  class="list-avatar"
                  @error="handleAvatarError"
                >
                <div v-if="isCurrentUser(item.userId)" class="current-user-badge">我</div>
              </div>
              <div class="user-details">
                <div class="name-row">
                  <span class="user-name">{{ item.nickname || item.username || '匿名用户' }}</span>
                  <el-tag 
                    v-if="isCurrentUser(item.userId)" 
                    type="success" 
                    size="mini"
                    effect="dark"
                  >当前用户</el-tag>
                </div>
                <div class="level-row">
                  <span class="level-badge">等级 {{ item.level || 1 }}</span>
                </div>
              </div>
            </div>
            
            <div class="stats-section">
              <div class="stat-card">
                <div class="stat-value main-points">{{ formatNumber(item.points) }}</div>
                <div class="stat-label">总积分</div>
              </div>
              <div class="stat-group">
                <div class="stat-item">
                  <span class="stat-icon">📅</span>
                  <span class="stat-text">{{ item.todayPoints || 0 }}</span>
                </div>
                <div class="stat-item">
                  <span class="stat-icon">📊</span>
                  <span class="stat-text">{{ item.weekPoints || 0 }}</span>
                </div>
                <div class="stat-item">
                  <span class="stat-icon">📈</span>
                  <span class="stat-text">{{ item.monthPoints || 0 }}</span>
                </div>
              </div>
            </div>
          </div>
          
          <el-empty v-if="otherRanking.length === 0 && !loading" description="暂无更多排名"></el-empty>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Ranking',
  data() {
    return {
      rankingList: [],
      userInfo: {},
      loading: false
    }
  },
  computed: {
    topThree() {
      return this.rankingList.slice(0, 3)
    },
    otherRanking() {
      return this.rankingList.slice(3)
    }
  },
  mounted() {
    const user = localStorage.getItem('user')
    if (user) {
      this.userInfo = JSON.parse(user)
    }
    this.loadData()
  },
  methods: {
    loadData() {
      this.loading = true
      this.$http.get('/points/ranking', {
        params: { limit: 100 }
      }).then(res => {
        if (res.code === 200) {
          this.rankingList = res.data || []
        }
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    isCurrentUser(userId) {
      return this.userInfo.id && userId && this.userInfo.id === userId
    },
    getRankBadgeClass(rank) {
      if (rank <= 10) return 'rank-top10'
      if (rank <= 20) return 'rank-top20'
      return 'rank-normal'
    },
    getAvatarUrl(user) {
      if (!user || !user.avatar) {
        return '/default-avatar.png'
      }
      const avatar = user.avatar
      // 如果是绝对路径（http/https），直接返回
      if (avatar.startsWith('http://') || avatar.startsWith('https://')) {
        return avatar
      }
      // 如果是相对路径，添加 /api 前缀
      return '/api' + avatar
    },
    handleAvatarError(e) {
      e.target.src = '/default-avatar.png'
    },
    formatNumber(num) {
      if (!num) return '0'
      return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')
    }
  }
}
</script>

<style scoped>
.ranking-container {
  min-height: calc(100vh - 60px);
  background: #f5f7fa;
  padding: 30px 20px;
}

/* 页面标题 */
.page-header {
  margin-bottom: 20px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  max-width: 1200px;
  margin: 0 auto;
}

.title-section {
  color: #303133;
}

.main-title {
  font-size: 28px;
  font-weight: bold;
  margin: 0 0 8px 0;
  display: flex;
  align-items: center;
  gap: 12px;
  color: #303133;
}

.trophy-icon {
  font-size: 32px;
  animation: bounce 2s infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.subtitle {
  font-size: 16px;
  color: #606266;
  margin: 0;
}

.refresh-btn {
  background: #409EFF;
  border: none;
}

.refresh-btn:hover {
  background: #66b1ff;
}

/* 前三名领奖台 */
.podium-section {
  margin-bottom: 20px;
}

.podium-container {
  display: flex;
  justify-content: center;
  align-items: flex-end;
  gap: 20px;
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.podium-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 20px 15px;
  text-align: center;
  position: relative;
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
  min-width: 160px;
}

.podium-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 15px 50px rgba(0, 0, 0, 0.3);
}

.first-place {
  order: 2;
  min-width: 180px;
  padding: 25px 20px;
  background: linear-gradient(135deg, #f6d365 0%, #fda085 100%);
  z-index: 10;
}

.second-place {
  order: 1;
  background: linear-gradient(135deg, #e0e0e0 0%, #bdbdbd 100%);
}

.third-place {
  order: 3;
  background: linear-gradient(135deg, #d4a574 0%, #c17a4a 100%);
}

.crown-icon {
  position: absolute;
  top: -30px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 50px;
  animation: rotate 3s linear infinite;
  filter: drop-shadow(0 4px 8px rgba(0, 0, 0, 0.3));
}

@keyframes rotate {
  0%, 100% { transform: translateX(-50%) rotate(-5deg); }
  50% { transform: translateX(-50%) rotate(5deg); }
}

.medal-badge {
  width: 45px;
  height: 45px;
  border-radius: 50%;
  margin: 0 auto 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.2);
}

.medal-badge.gold {
  background: linear-gradient(135deg, #f6d365 0%, #fda085 100%);
  border: 3px solid #ffd700;
}

.medal-badge.silver {
  background: linear-gradient(135deg, #e0e0e0 0%, #bdbdbd 100%);
  border: 3px solid #c0c0c0;
}

.medal-badge.bronze {
  background: linear-gradient(135deg, #d4a574 0%, #c17a4a 100%);
  border: 3px solid #cd7f32;
}

.first-place .medal-badge {
  width: 55px;
  height: 55px;
}

.medal-number {
  font-size: 20px;
  font-weight: bold;
  color: #fff;
  text-shadow: 0 2px 5px rgba(0, 0, 0, 0.3);
}

.first-place .medal-number {
  font-size: 24px;
}

.avatar-wrapper {
  position: relative;
  margin: 0 auto 15px;
  width: 70px;
  height: 70px;
}

.first-place .avatar-wrapper {
  width: 80px;
  height: 80px;
}

.user-avatar {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
  border: 4px solid rgba(255, 255, 255, 0.8);
}

.first-place .user-avatar {
  border: 5px solid #ffd700;
  box-shadow: 0 0 20px rgba(255, 215, 0, 0.5);
}

.avatar-border {
  position: absolute;
  top: -5px;
  left: -5px;
  right: -5px;
  bottom: -5px;
  border-radius: 50%;
  border: 3px solid rgba(255, 255, 255, 0.5);
  animation: pulse 2s infinite;
}

.gold-border {
  border-color: #ffd700;
  box-shadow: 0 0 20px rgba(255, 215, 0, 0.5);
}

@keyframes pulse {
  0%, 100% { transform: scale(1); opacity: 1; }
  50% { transform: scale(1.1); opacity: 0.7; }
}

.sparkle {
  position: absolute;
  font-size: 20px;
  animation: sparkle 2s infinite;
}

.sparkle-1 {
  top: -10px;
  left: 20px;
  animation-delay: 0s;
}

.sparkle-2 {
  top: 20px;
  right: -10px;
  animation-delay: 0.5s;
}

.sparkle-3 {
  bottom: -10px;
  left: -10px;
  animation-delay: 1s;
}

@keyframes sparkle {
  0%, 100% { opacity: 0; transform: scale(0); }
  50% { opacity: 1; transform: scale(1); }
}

.user-info {
  margin-bottom: 15px;
}

.username {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.first-place .username {
  font-size: 18px;
  color: #fff;
  text-shadow: 0 2px 5px rgba(0, 0, 0, 0.2);
}

.user-level {
  font-size: 14px;
  color: #909399;
  font-weight: 500;
}

.first-place .user-level {
  color: rgba(255, 255, 255, 0.9);
}

.points-display {
  padding-top: 15px;
  border-top: 2px solid rgba(0, 0, 0, 0.1);
}

.first-place .points-display {
  border-top-color: rgba(255, 255, 255, 0.3);
}

.points-value {
  font-size: 22px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 4px;
}

.first-place .points-value {
  font-size: 24px;
  color: #fff;
  text-shadow: 0 2px 5px rgba(0, 0, 0, 0.2);
}

.points-label {
  font-size: 12px;
  color: #909399;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.first-place .points-label {
  color: rgba(255, 255, 255, 0.8);
}

/* 排行榜列表 */
.ranking-list-section {
  max-width: 1200px;
  margin: 0 auto;
}

.ranking-card {
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-left i {
  font-size: 24px;
}

.header-title {
  font-size: 20px;
  font-weight: bold;
}

.header-right {
  font-size: 14px;
  opacity: 0.9;
}

.ranking-list {
  padding: 15px;
  max-height: calc(100vh - 450px);
  min-height: 300px;
  overflow-y: auto;
}

.ranking-item {
  display: flex;
  align-items: center;
  padding: 12px 15px;
  margin-bottom: 10px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.ranking-item:hover {
  transform: translateX(5px);
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.1);
  border-color: #409EFF;
}

.ranking-item.is-current-user {
  background: linear-gradient(135deg, #e6f7ff 0%, #fff 100%);
  border-color: #409EFF;
  box-shadow: 0 5px 25px rgba(64, 158, 255, 0.2);
}

.rank-badge {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
  font-weight: bold;
  font-size: 18px;
  background: #f5f7fa;
  color: #909399;
}

.rank-badge.rank-top10 {
  background: linear-gradient(135deg, #409EFF 0%, #67C23A 100%);
  color: #fff;
  box-shadow: 0 4px 15px rgba(64, 158, 255, 0.3);
}

.rank-badge.rank-top20 {
  background: linear-gradient(135deg, #67C23A 0%, #E6A23C 100%);
  color: #fff;
}

.user-section {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 15px;
}

.avatar-container {
  position: relative;
}

.list-avatar {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #e4e7ed;
  transition: all 0.3s;
}

.ranking-item:hover .list-avatar {
  border-color: #409EFF;
  transform: scale(1.1);
}

.current-user-badge {
  position: absolute;
  top: -5px;
  right: -5px;
  background: #67C23A;
  color: #fff;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
  box-shadow: 0 2px 8px rgba(103, 194, 58, 0.4);
}

.user-details {
  flex: 1;
}

.name-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.user-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.level-row {
  display: flex;
  align-items: center;
}

.level-badge {
  display: inline-block;
  padding: 4px 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.stats-section {
  display: flex;
  align-items: center;
  gap: 30px;
}

.stat-card {
  text-align: center;
  padding: 15px 25px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e9ecef 100%);
  border-radius: 12px;
  min-width: 120px;
}

.stat-value.main-points {
  font-size: 28px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 12px;
  color: #909399;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.stat-group {
  display: flex;
  gap: 20px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
  min-width: 50px;
}

.stat-icon {
  font-size: 18px;
}

.stat-text {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

/* 滚动条样式 */
.ranking-list::-webkit-scrollbar {
  width: 8px;
}

.ranking-list::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 10px;
}

.ranking-list::-webkit-scrollbar-thumb {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 10px;
}

.ranking-list::-webkit-scrollbar-thumb:hover {
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .podium-container {
    flex-direction: column;
    align-items: center;
  }
  
  .first-place {
    order: 1;
  }
  
  .second-place {
    order: 2;
  }
  
  .third-place {
    order: 3;
  }
  
  .stats-section {
    flex-direction: column;
    gap: 15px;
  }
  
  .stat-group {
    width: 100%;
    justify-content: space-around;
  }
}
</style>
