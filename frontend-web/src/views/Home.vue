<template>
  <div class="home-container">
    <!-- 轮播图 -->
    <el-carousel :interval="4000" type="card" height="450px" style="margin-bottom: 30px" v-if="banners.length > 0">
      <el-carousel-item v-for="banner in banners" :key="banner.id">
        <div class="banner-item">
          <img :src="getImageUrl(banner.image)" style="width: 100%; height: 100%; object-fit: cover; cursor: pointer" @click="handleBannerClick(banner)">
          <div class="banner-title">{{ banner.title }}</div>
        </div>
      </el-carousel-item>
    </el-carousel>

    <!-- 推荐运动类型 -->
    <el-card class="recommend-section" style="margin-bottom: 30px" v-if="recommendedSports.length > 0">
      <div slot="header" class="section-header">
        <span class="section-title">
          <i class="el-icon-star-on"></i>
          为您推荐
        </span>
      </div>
      <div class="recommend-grid">
        <div 
          v-for="sport in recommendedSports" 
          :key="sport.id" 
          class="recommend-card" 
          @click="goToCheckin(sport.id)"
        >
          <div class="recommend-icon">
            <i :class="sport.icon || 'el-icon-medal'"></i>
          </div>
          <div class="recommend-name">{{ sport.name }}</div>
          <div class="recommend-desc" v-if="sport.description">{{ sport.description }}</div>
        </div>
      </div>
    </el-card>

    <!-- 最新新闻 -->
    <el-card class="news-section" style="margin-bottom: 30px">
      <div slot="header" class="section-header">
        <span class="section-title">
          <i class="el-icon-news"></i>
          最新新闻
        </span>
        <el-button type="text" @click="$router.push('/news')" style="color: #409EFF">
          查看更多 <i class="el-icon-arrow-right"></i>
        </el-button>
      </div>
      <div class="news-grid">
        <div v-for="item in newsList" :key="item.id" class="news-card" @click="viewNews(item)">
          <div class="news-card-cover" v-if="item.cover">
            <img :src="getImageUrl(item.cover)" alt="">
            <div class="news-card-overlay"></div>
          </div>
          <div class="news-card-content">
            <div class="news-card-title">{{ item.title }}</div>
            <div class="news-card-meta">
              <span><i class="el-icon-time"></i> {{ formatDate(item.createTime, 'yyyy-MM-dd') }}</span>
              <span><i class="el-icon-view"></i> {{ item.views || 0 }}</span>
            </div>
          </div>
        </div>
        <el-empty v-if="newsList.length === 0" description="暂无新闻" style="grid-column: 1 / -1;"></el-empty>
      </div>
    </el-card>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card>
          <div slot="header" class="section-header">
            <span class="section-title">
              <i class="el-icon-bell"></i>
              系统公告
            </span>
            <el-button type="text" @click="$router.push('/notice')" style="color: #409EFF">
              查看更多 <i class="el-icon-arrow-right"></i>
            </el-button>
          </div>
          <div class="notice-list">
            <div v-for="item in noticeList" :key="item.id" class="notice-item" @click="viewNotice(item)">
              <div class="notice-title">
                <el-tag :type="item.type === 0 ? 'info' : 'warning'" size="small" style="margin-right: 10px">
                  {{ item.type === 0 ? '系统公告' : '活动通知' }}
                </el-tag>
                {{ item.title }}
              </div>
              <div class="notice-time">{{ formatDate(item.createTime, 'yyyy-MM-dd HH:mm') }}</div>
            </div>
            <el-empty v-if="noticeList.length === 0" description="暂无公告"></el-empty>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 新闻详情对话框 -->
    <el-dialog :title="currentNews.title" :visible.sync="newsDialogVisible" width="800px">
      <div v-if="currentNews.cover" style="margin-bottom: 20px">
        <img :src="getImageUrl(currentNews.cover)" style="width: 100%; max-height: 300px; object-fit: cover">
      </div>
      <div v-html="currentNews.content" style="line-height: 1.8"></div>
      <div slot="footer">
        <el-button @click="newsDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>

    <!-- 公告详情对话框 -->
    <el-dialog :title="currentNotice.title" :visible.sync="noticeDialogVisible" width="800px">
      <div v-html="currentNotice.content" style="line-height: 1.8"></div>
      <div slot="footer">
        <el-button @click="noticeDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { formatDate } from '@/utils/dateFormat'

export default {
  name: 'Home',
  data() {
    return {
      userInfo: {},
      banners: [],
      newsList: [],
      noticeList: [],
      recommendedSports: [],
      currentNews: {},
      currentNotice: {},
      newsDialogVisible: false,
      noticeDialogVisible: false
    }
  },
  mounted() {
    const user = localStorage.getItem('user')
    if (user) {
      this.userInfo = JSON.parse(user)
      this.loadRecommendedSports()
    }
    this.loadBanners()
    this.loadNews()
    this.loadNotices()
  },
  methods: {
    formatDate,
    loadBanners() {
      this.$http.get('/banner/enabled').then(res => {
        this.banners = res.data || []
      })
    },
    loadNews() {
      this.$http.get('/news/enabled').then(res => {
        // 首页显示最新10条（一行5个，显示2行）
        this.newsList = (res.data || []).slice(0, 5)
      })
    },
    loadNotices() {
      this.$http.get('/notice/enabled').then(res => {
        this.noticeList = (res.data || []).slice(0, 5) // 只显示最新5条
      })
    },
    getImageUrl(imagePath) {
      if (!imagePath) return ''
      if (imagePath.startsWith('http://') || imagePath.startsWith('https://')) {
        return imagePath
      }
      return '/api' + imagePath
    },
    handleBannerClick(banner) {
      if (banner.link) {
        window.open(banner.link, '_blank')
      }
    },
    viewNews(news) {
      // 调用后端接口获取最新数据并增加浏览量
      this.$http.get(`/news/${news.id}`).then(res => {
        this.currentNews = res.data || news
        this.newsDialogVisible = true
        // 更新列表中的浏览量
        const index = this.newsList.findIndex(item => item.id === news.id)
        if (index !== -1) {
          this.$set(this.newsList[index], 'views', this.currentNews.views || 0)
        }
        // 同时更新全部列表中的浏览量
        const allIndex = this.allNewsList.findIndex(item => item.id === news.id)
        if (allIndex !== -1) {
          this.$set(this.allNewsList[allIndex], 'views', this.currentNews.views || 0)
        }
      }).catch(() => {
        // 如果接口失败，仍然显示新闻
        this.currentNews = news
        this.newsDialogVisible = true
      })
    },
    viewNotice(notice) {
      this.currentNotice = notice
      this.noticeDialogVisible = true
    },
    loadRecommendedSports() {
      if (!this.userInfo || !this.userInfo.id) return
      this.$http.get('/sport-type/recommend', {
        params: { userId: this.userInfo.id }
      }).then(res => {
        this.recommendedSports = res.data || []
      }).catch(() => {
        this.recommendedSports = []
      })
    },
    goToCheckin(sportTypeId) {
      // 跳转到运动打卡页面，并传递运动类型ID
      this.$router.push({
        path: '/checkin',
        query: { sportTypeId: sportTypeId }
      })
    }
  }
}
</script>

<style scoped>
.banner-item {
  position: relative;
  width: 100%;
  height: 100%;
}
.banner-title {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.7));
  color: #fff;
  padding: 20px;
  font-size: 18px;
  font-weight: bold;
  z-index: 1;
}
.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.section-title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
}
.section-title i {
  font-size: 20px;
  color: #409EFF;
}
.news-section {
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
.news-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 20px;
}
@media (max-width: 1600px) {
  .news-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}
@media (max-width: 1200px) {
  .news-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}
@media (max-width: 768px) {
  .news-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
@media (max-width: 480px) {
  .news-grid {
    grid-template-columns: 1fr;
  }
}
.news-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  border: 1px solid #ebeef5;
}
.news-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}
.news-card-cover {
  position: relative;
  width: 100%;
  height: 180px;
  overflow: hidden;
}
.news-card-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}
.news-card:hover .news-card-cover img {
  transform: scale(1.1);
}
.news-card-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(to bottom, transparent, rgba(0, 0, 0, 0.3));
  opacity: 0;
  transition: opacity 0.3s;
}
.news-card:hover .news-card-overlay {
  opacity: 1;
}
.news-card-content {
  padding: 15px;
}
.news-card-title {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  line-height: 1.5;
  min-height: 48px;
}
.news-card-meta {
  font-size: 12px;
  color: #909399;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.news-card-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}
.news-card-meta i {
  font-size: 14px;
}
.news-footer {
  text-align: center;
  margin-top: 30px;
  padding-top: 20px;
}
.notice-list {
  max-height: 400px;
  overflow-y: auto;
}
.notice-item {
  padding: 15px;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
  transition: background-color 0.3s;
}
.notice-item:hover {
  background-color: #f5f7fa;
}
.notice-item:last-child {
  border-bottom: none;
}
.notice-title {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
}
.notice-time {
  font-size: 12px;
  color: #909399;
}
.recommend-section {
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
.recommend-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}
.recommend-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 30px 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
  color: #fff;
}
.recommend-card:nth-child(2) {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  box-shadow: 0 4px 15px rgba(245, 87, 108, 0.3);
}
.recommend-card:nth-child(3) {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  box-shadow: 0 4px 15px rgba(79, 172, 254, 0.3);
}
.recommend-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.2);
}
.recommend-icon {
  font-size: 48px;
  margin-bottom: 15px;
}
.recommend-name {
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 8px;
}
.recommend-desc {
  font-size: 14px;
  opacity: 0.9;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
</style>

