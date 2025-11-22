<template>
  <div class="statistics-container">
    <!-- 统计卡片 -->
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="6" v-for="stat in stats" :key="stat.label">
        <el-card class="stat-card">
          <div class="stat-icon" :style="{ color: stat.color }">
            <i :class="stat.icon"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 今日运动和我的积分 -->
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="12">
        <el-card>
          <div slot="header">今日运动</div>
          <div class="today-stats">
            <div class="stat-item">
              <span class="label">运动时长：</span>
              <span class="value">{{ todayStats.duration }} 分钟</span>
            </div>
            <div class="stat-item">
              <span class="label">消耗卡路里：</span>
              <span class="value">{{ todayStats.calories }} 卡</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <div slot="header">我的积分</div>
          <div class="points-info">
            <div class="points-value">{{ pointsInfo.points || 0 }}</div>
            <div class="points-level">等级：Lv.{{ pointsInfo.level || 1 }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <div slot="header">周运动趋势</div>
          <div id="weeklyChart" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <div slot="header">月运动趋势</div>
          <div id="monthlyChart" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: 'Statistics',
  data() {
    return {
      userInfo: {},
      pointsInfo: {
        points: 0,
        level: 1
      },
      todayStats: {
        duration: 0,
        calories: 0
      },
      stats: [
        { label: '总打卡次数', value: 0, icon: 'el-icon-check', color: '#409EFF' },
        { label: '总运动时长', value: '0分钟', icon: 'el-icon-time', color: '#67C23A' },
        { label: '总消耗卡路里', value: '0卡', icon: 'el-icon-fire', color: '#E6A23C' },
        { label: '挑战次数', value: 0, icon: 'el-icon-trophy', color: '#F56C6C' }
      ],
      weeklyChart: null,
      monthlyChart: null
    }
  },
  mounted() {
    const user = localStorage.getItem('user')
    if (user) {
      this.userInfo = JSON.parse(user)
      this.loadStatistics()
      this.loadTodayStats()
      this.loadPointsInfo()
    }
    this.initCharts()
    this.loadData()
  },
  methods: {
    loadStatistics() {
      if (!this.userInfo.id) return
      
      // 加载所有打卡记录来计算统计数据
      this.$http.get('/sport-record/list', {
        params: { userId: this.userInfo.id }
      }).then(res => {
        const records = res.data || []
        // 总打卡次数
        this.stats[0].value = records.length
        // 总运动时长和总消耗卡路里
        let totalDuration = 0
        let totalCalories = 0
        records.forEach(record => {
          totalDuration += record.duration || 0
          totalCalories += record.calories || 0
        })
        this.stats[1].value = totalDuration + '分钟'
        this.stats[2].value = totalCalories + '卡'
      }).catch(() => {
        this.stats[0].value = 0
        this.stats[1].value = '0分钟'
        this.stats[2].value = '0卡'
      })
      
      // 加载挑战记录
      this.$http.get('/challenge/list', {
        params: { userId: this.userInfo.id }
      }).then(res => {
        const challenges = res.data || []
        // 统计挑战次数（作为发起人或接收人）
        this.stats[3].value = challenges.length
      }).catch(() => {
        this.stats[3].value = 0
      })
    },
    loadTodayStats() {
      if (this.userInfo.id) {
        this.$http.get('/sport-record/today', {
          params: { userId: this.userInfo.id }
        }).then(res => {
          this.todayStats = res.data || { duration: 0, calories: 0 }
        }).catch(() => {
          this.todayStats = { duration: 0, calories: 0 }
        })
      }
    },
    loadPointsInfo() {
      if (this.userInfo.id) {
        this.$http.get(`/points/user/${this.userInfo.id}`).then(res => {
          if (res.code === 200 && res.data) {
            this.pointsInfo = {
              points: res.data.points || 0,
              level: res.data.level || 1
            }
          } else {
            // 如果接口返回失败，使用localStorage中的数据
            this.pointsInfo = {
              points: this.userInfo.points || 0,
              level: this.userInfo.level || 1
            }
          }
        }).catch(() => {
          // 如果接口调用失败，使用localStorage中的数据
          this.pointsInfo = {
            points: this.userInfo.points || 0,
            level: this.userInfo.level || 1
          }
        })
      }
    },
    initCharts() {
      this.weeklyChart = echarts.init(document.getElementById('weeklyChart'))
      this.monthlyChart = echarts.init(document.getElementById('monthlyChart'))
      
      window.addEventListener('resize', () => {
        this.weeklyChart.resize()
        this.monthlyChart.resize()
      })
    },
    loadData() {
      const user = JSON.parse(localStorage.getItem('user'))
      if (!user || !user.id) {
        this.$message.error('请先登录')
        return
      }
      
      // 加载周数据
      this.$http.get('/sport-record/weekly', {
        params: { userId: user.id }
      }).then(res => {
        const data = res.data || []
        const dates = data.map(item => item.date)
        const durations = data.map(item => item.duration || 0)
        const calories = data.map(item => item.calories || 0)
        
        this.weeklyChart.setOption({
          tooltip: {
            trigger: 'axis'
          },
          legend: {
            data: ['运动时长', '消耗卡路里']
          },
          xAxis: {
            type: 'category',
            data: dates
          },
          yAxis: {
            type: 'value'
          },
          series: [
            {
              name: '运动时长',
              type: 'line',
              data: durations
            },
            {
              name: '消耗卡路里',
              type: 'bar',
              data: calories
            }
          ]
        })
      })
      
      // 加载月数据
      this.$http.get('/sport-record/monthly', {
        params: { userId: user.id }
      }).then(res => {
        const data = res.data || []
        const dates = data.map(item => item.date)
        const durations = data.map(item => item.duration || 0)
        const calories = data.map(item => item.calories || 0)
        
        this.monthlyChart.setOption({
          tooltip: {
            trigger: 'axis'
          },
          legend: {
            data: ['运动时长', '消耗卡路里']
          },
          xAxis: {
            type: 'category',
            data: dates
          },
          yAxis: {
            type: 'value'
          },
          series: [
            {
              name: '运动时长',
              type: 'line',
              data: durations
            },
            {
              name: '消耗卡路里',
              type: 'bar',
              data: calories
            }
          ]
        })
      })
    }
  }
}
</script>

<style scoped>
.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  transition: all 0.3s;
}
.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}
.stat-icon {
  font-size: 48px;
  margin-right: 20px;
}
.stat-content {
  flex: 1;
}
.stat-value {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 5px;
}
.stat-label {
  color: #666;
  font-size: 14px;
}
.today-stats {
  padding: 20px;
}
.stat-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
  font-size: 16px;
}
.stat-item .value {
  font-weight: bold;
  color: #409EFF;
}
.points-info {
  text-align: center;
  padding: 40px;
}
.points-value {
  font-size: 48px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 10px;
}
.points-level {
  font-size: 18px;
  color: #666;
}
</style>

