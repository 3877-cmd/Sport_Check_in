<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card stat-card-1">
          <div class="stat-item">
            <div class="stat-icon">
              <i class="el-icon-user-solid"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ overview.totalUsers || 0 }}</div>
              <div class="stat-label">总用户数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-card-2">
          <div class="stat-item">
            <div class="stat-icon">
              <i class="el-icon-document-checked"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ overview.todayCheckins || 0 }}</div>
              <div class="stat-label">今日打卡</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-card-3">
          <div class="stat-item">
            <div class="stat-icon">
              <i class="el-icon-trophy"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ overview.activeChallenges || 0 }}</div>
              <div class="stat-label">进行中挑战</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-card-4">
          <div class="stat-item">
            <div class="stat-icon">
              <i class="el-icon-star-on"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ overview.totalPoints || 0 }}</div>
              <div class="stat-label">总积分</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="15" class="charts-row">
      <!-- 打卡趋势图 -->
      <el-col :span="12">
        <el-card class="chart-card" :body-style="{ padding: '10px' }">
          <div slot="header" class="card-header">
            <span style="font-size: 14px;">最近7天打卡趋势</span>
            <el-button type="text" size="small" @click="loadCheckinTrend" style="padding: 0;">
              <i class="el-icon-refresh"></i>
            </el-button>
          </div>
          <div ref="checkinTrendChart" class="chart-container"></div>
        </el-card>
      </el-col>
      
      <!-- 运动类型分布 -->
      <el-col :span="12">
        <el-card class="chart-card" :body-style="{ padding: '10px' }">
          <div slot="header" class="card-header">
            <span style="font-size: 14px;">运动类型分布</span>
            <el-button type="text" size="small" @click="loadSportTypeDistribution" style="padding: 0;">
              <i class="el-icon-refresh"></i>
            </el-button>
          </div>
          <div ref="sportTypeChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="15" class="charts-row">
      <!-- 用户增长趋势 -->
      <el-col :span="12">
        <el-card class="chart-card" :body-style="{ padding: '10px' }">
          <div slot="header" class="card-header">
            <span style="font-size: 14px;">最近30天用户增长</span>
            <el-button type="text" size="small" @click="loadUserGrowth" style="padding: 0;">
              <i class="el-icon-refresh"></i>
            </el-button>
          </div>
          <div ref="userGrowthChart" class="chart-container"></div>
        </el-card>
      </el-col>
      
      <!-- 积分排行榜Top10 -->
      <el-col :span="12">
        <el-card class="chart-card" :body-style="{ padding: '10px' }">
          <div slot="header" class="card-header">
            <span style="font-size: 14px;">积分排行榜 Top 10</span>
            <el-button type="text" size="small" @click="loadTopPoints" style="padding: 0;">
              <i class="el-icon-refresh"></i>
            </el-button>
          </div>
          <div ref="topPointsChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: 'Dashboard',
  data() {
    return {
      overview: {
        totalUsers: 0,
        todayCheckins: 0,
        activeChallenges: 0,
        totalPoints: 0
      },
      checkinTrendChart: null,
      sportTypeChart: null,
      userGrowthChart: null,
      topPointsChart: null
    }
  },
  mounted() {
    this.loadOverview()
    this.$nextTick(() => {
      this.initCharts()
      this.loadAllCharts()
    })
  },
  beforeDestroy() {
    // 销毁图表实例
    if (this.checkinTrendChart) this.checkinTrendChart.dispose()
    if (this.sportTypeChart) this.sportTypeChart.dispose()
    if (this.userGrowthChart) this.userGrowthChart.dispose()
    if (this.topPointsChart) this.topPointsChart.dispose()
  },
  methods: {
    loadOverview() {
      this.$http.get('/dashboard/overview').then(res => {
        if (res.code === 200) {
          this.overview = res.data
        }
      }).catch(() => {
        this.$message.error('加载概览数据失败')
      })
    },
    initCharts() {
      // 初始化打卡趋势图
      this.checkinTrendChart = echarts.init(this.$refs.checkinTrendChart)
      
      // 初始化运动类型分布图
      this.sportTypeChart = echarts.init(this.$refs.sportTypeChart)
      
      // 初始化用户增长趋势图
      this.userGrowthChart = echarts.init(this.$refs.userGrowthChart)
      
      // 初始化积分排行榜图
      this.topPointsChart = echarts.init(this.$refs.topPointsChart)
      
      // 窗口大小改变时，重新调整图表大小
      window.addEventListener('resize', () => {
        if (this.checkinTrendChart) this.checkinTrendChart.resize()
        if (this.sportTypeChart) this.sportTypeChart.resize()
        if (this.userGrowthChart) this.userGrowthChart.resize()
        if (this.topPointsChart) this.topPointsChart.resize()
      })
    },
    loadAllCharts() {
      this.loadCheckinTrend()
      this.loadSportTypeDistribution()
      this.loadUserGrowth()
      this.loadTopPoints()
    },
    loadCheckinTrend() {
      this.$http.get('/dashboard/checkin-trend').then(res => {
        if (res.code === 200 && res.data) {
          const data = res.data
          const dates = data.map(item => item.date.substring(5)) // 只显示月-日
          const counts = data.map(item => item.count)
          
          const option = {
            tooltip: {
              trigger: 'axis',
              axisPointer: {
                type: 'cross'
              }
            },
            grid: {
              left: '3%',
              right: '4%',
              bottom: '8%',
              top: '10%',
              containLabel: true
            },
            xAxis: {
              type: 'category',
              data: dates,
              axisLine: {
                lineStyle: {
                  color: '#e0e0e0'
                }
              }
            },
            yAxis: {
              type: 'value',
              axisLine: {
                lineStyle: {
                  color: '#e0e0e0'
                }
              },
              splitLine: {
                lineStyle: {
                  color: '#f0f0f0'
                }
              }
            },
            series: [{
              data: counts,
              type: 'line',
              smooth: true,
              areaStyle: {
                color: {
                  type: 'linear',
                  x: 0,
                  y: 0,
                  x2: 0,
                  y2: 1,
                  colorStops: [{
                    offset: 0,
                    color: 'rgba(102, 126, 234, 0.3)'
                  }, {
                    offset: 1,
                    color: 'rgba(102, 126, 234, 0.05)'
                  }]
                }
              },
              lineStyle: {
                color: '#667eea',
                width: 3
              },
              itemStyle: {
                color: '#667eea'
              }
            }]
          }
          
          this.checkinTrendChart.setOption(option)
        }
      }).catch(() => {
        this.$message.error('加载打卡趋势数据失败')
      })
    },
    loadSportTypeDistribution() {
      this.$http.get('/dashboard/sport-type-distribution').then(res => {
        if (res.code === 200 && res.data) {
          const data = res.data
          const names = data.map(item => item.name || '未知')
          const values = data.map(item => item.count || 0)
          
          const option = {
            tooltip: {
              trigger: 'item',
              formatter: '{a} <br/>{b}: {c} ({d}%)'
            },
            legend: {
              orient: 'vertical',
              left: 'left',
              top: 'middle'
            },
            series: [{
              name: '运动类型',
              type: 'pie',
              radius: ['40%', '70%'],
              avoidLabelOverlap: false,
              itemStyle: {
                borderRadius: 10,
                borderColor: '#fff',
                borderWidth: 2
              },
              label: {
                show: true,
                formatter: '{b}\n{d}%'
              },
              emphasis: {
                label: {
                  show: true,
                  fontSize: 16,
                  fontWeight: 'bold'
                }
              },
              data: names.map((name, index) => ({
                value: values[index],
                name: name
              }))
            }],
            color: ['#667eea', '#764ba2', '#f093fb', '#4facfe', '#43e97b', '#fa709a']
          }
          
          this.sportTypeChart.setOption(option)
        }
      }).catch(() => {
        this.$message.error('加载运动类型分布数据失败')
      })
    },
    loadUserGrowth() {
      this.$http.get('/dashboard/user-growth').then(res => {
        if (res.code === 200 && res.data) {
          const data = res.data
          const dates = data.map(item => item.date.substring(5)) // 只显示月-日
          const counts = data.map(item => item.count)
          
          const option = {
            tooltip: {
              trigger: 'axis',
              axisPointer: {
                type: 'shadow'
              }
            },
            grid: {
              left: '3%',
              right: '4%',
              bottom: '8%',
              top: '10%',
              containLabel: true
            },
            xAxis: {
              type: 'category',
              data: dates,
              axisLine: {
                lineStyle: {
                  color: '#e0e0e0'
                }
              }
            },
            yAxis: {
              type: 'value',
              axisLine: {
                lineStyle: {
                  color: '#e0e0e0'
                }
              },
              splitLine: {
                lineStyle: {
                  color: '#f0f0f0'
                }
              }
            },
            series: [{
              data: counts,
              type: 'bar',
              barWidth: '60%',
              itemStyle: {
                color: {
                  type: 'linear',
                  x: 0,
                  y: 0,
                  x2: 0,
                  y2: 1,
                  colorStops: [{
                    offset: 0,
                    color: '#764ba2'
                  }, {
                    offset: 1,
                    color: '#667eea'
                  }]
                },
                borderRadius: [4, 4, 0, 0]
              }
            }]
          }
          
          this.userGrowthChart.setOption(option)
        }
      }).catch(() => {
        this.$message.error('加载用户增长数据失败')
      })
    },
    loadTopPoints() {
      this.$http.get('/dashboard/top-points').then(res => {
        if (res.code === 200 && res.data) {
          const data = res.data
          const names = data.map(item => item.username || '未知')
          const points = data.map(item => item.points || 0)
          
          const option = {
            tooltip: {
              trigger: 'axis',
              axisPointer: {
                type: 'shadow'
              }
            },
            grid: {
              left: '3%',
              right: '4%',
              bottom: '8%',
              top: '10%',
              containLabel: true
            },
            xAxis: {
              type: 'value',
              axisLine: {
                lineStyle: {
                  color: '#e0e0e0'
                }
              },
              splitLine: {
                lineStyle: {
                  color: '#f0f0f0'
                }
              }
            },
            yAxis: {
              type: 'category',
              data: names,
              axisLine: {
                lineStyle: {
                  color: '#e0e0e0'
                }
              }
            },
            series: [{
              data: points,
              type: 'bar',
              barWidth: '60%',
              itemStyle: {
                color: {
                  type: 'linear',
                  x: 1,
                  y: 0,
                  x2: 0,
                  y2: 0,
                  colorStops: [{
                    offset: 0,
                    color: '#f093fb'
                  }, {
                    offset: 1,
                    color: '#667eea'
                  }]
                },
                borderRadius: [0, 4, 4, 0]
              }
            }]
          }
          
          this.topPointsChart.setOption(option)
        }
      }).catch(() => {
        this.$message.error('加载积分排行榜数据失败')
      })
    }
  }
}
</script>

<style scoped>
.dashboard {
  padding: 15px;
  box-sizing: border-box;
  /* height: calc(100vh - 60px); */
  /* overflow-y: auto; */
}

.page-title {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 15px;
  margin-top: 0;
}

.stats-row {
  margin-bottom: 15px;
}

.stat-card {
  border-radius: 8px;
  transition: all 0.3s;
  cursor: pointer;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}

.stat-card-1 {
  border-left: 4px solid #409EFF;
}

.stat-card-2 {
  border-left: 4px solid #67C23A;
}

.stat-card-3 {
  border-left: 4px solid #E6A23C;
}

.stat-card-4 {
  border-left: 4px solid #F56C6C;
}

.stat-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 15px;
  flex-shrink: 0;
}

.stat-card-1 .stat-icon {
  background: linear-gradient(135deg, #409EFF, #66b1ff);
  color: white;
}

.stat-card-2 .stat-icon {
  background: linear-gradient(135deg, #67C23A, #85ce61);
  color: white;
}

.stat-card-3 .stat-icon {
  background: linear-gradient(135deg, #E6A23C, #ebb563);
  color: white;
}

.stat-card-4 .stat-icon {
  background: linear-gradient(135deg, #F56C6C, #f78989);
  color: white;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
  line-height: 1;
}

.stat-label {
  font-size: 13px;
  color: #909399;
}

.charts-row {
  margin-bottom: 15px;
}

.chart-card {
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.chart-card >>> .el-card__header {
  padding: 12px 15px;
  border-bottom: 1px solid #ebeef5;
}

.chart-card >>> .el-card__body {
  padding: 10px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 500;
  color: #303133;
}

.chart-container {
  width: 100%;
  height: 240px;
}
</style>
