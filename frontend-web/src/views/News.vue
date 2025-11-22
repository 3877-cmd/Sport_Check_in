<template>
  <div class="news-container">
    <div class="news-header">
      <h2 class="news-title">
        <i class="el-icon-news"></i>
        新闻中心
      </h2>
    </div>

    <!-- 搜索栏 -->
    <el-card class="search-card" style="margin-bottom: 20px">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索新闻标题..."
        clearable
        @clear="handleSearch"
        @keyup.enter.native="handleSearch"
        style="width: 400px"
      >
        <el-button slot="append" icon="el-icon-search" @click="handleSearch"></el-button>
      </el-input>
    </el-card>

    <!-- 新闻列表 -->
    <div class="news-list">
      <div v-for="item in newsList" :key="item.id" class="news-item-card" @click="viewNews(item)">
        <div class="news-item-cover" v-if="item.cover">
          <img :src="getImageUrl(item.cover)" alt="">
        </div>
        <div class="news-item-content">
          <div class="news-item-title">{{ item.title }}</div>
          <div class="news-item-excerpt" v-if="item.content">
            {{ getExcerpt(item.content) }}
          </div>
          <div class="news-item-meta">
            <span class="meta-item">
              <i class="el-icon-time"></i>
              {{ formatDate(item.createTime, 'yyyy-MM-dd HH:mm') }}
            </span>
            <span class="meta-item">
              <i class="el-icon-view"></i>
              {{ item.views || 0 }} 次浏览
            </span>
          </div>
        </div>
      </div>
      <el-empty v-if="newsList.length === 0 && !loading" description="暂无新闻"></el-empty>
    </div>

    <!-- 分页 -->
    <el-pagination
      v-if="pagination.total > 0"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="pagination.page"
      :page-sizes="[10, 20, 50, 100]"
      :page-size="pagination.size"
      layout="total, sizes, prev, pager, next, jumper"
      :total="pagination.total"
      style="margin-top: 30px; text-align: center"
    ></el-pagination>

    <!-- 新闻详情对话框 -->
    <el-dialog :title="currentNews.title" :visible.sync="newsDialogVisible" width="800px" @close="handleDialogClose">
      <div v-if="currentNews.cover" style="margin-bottom: 20px">
        <img :src="getImageUrl(currentNews.cover)" style="width: 100%; max-height: 400px; object-fit: cover; border-radius: 8px">
      </div>
      <div class="news-detail-meta" style="margin-bottom: 20px; padding-bottom: 15px; border-bottom: 1px solid #ebeef5">
        <span style="margin-right: 20px">
          <i class="el-icon-time"></i>
          {{ formatDate(currentNews.createTime, 'yyyy-MM-dd HH:mm') }}
        </span>
        <span>
          <i class="el-icon-view"></i>
          {{ currentNews.views || 0 }} 次浏览
        </span>
      </div>
      <div v-html="currentNews.content" class="news-detail-content"></div>
      <div slot="footer">
        <el-button @click="newsDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { formatDate } from '@/utils/dateFormat'

export default {
  name: 'News',
  data() {
    return {
      newsList: [],
      searchKeyword: '',
      loading: false,
      pagination: {
        page: 1,
        size: 10,
        total: 0
      },
      currentNews: {},
      newsDialogVisible: false
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    formatDate,
    loadData() {
      this.loading = true
      this.$http.get('/news/page', {
        params: {
          page: this.pagination.page,
          size: this.pagination.size,
          title: this.searchKeyword || null
        }
      }).then(res => {
        this.newsList = res.data.records || []
        this.pagination.total = res.data.total || 0
      }).catch(() => {
        this.newsList = []
        this.pagination.total = 0
      }).finally(() => {
        this.loading = false
      })
    },
    handleSearch() {
      this.pagination.page = 1
      this.loadData()
    },
    handleSizeChange(val) {
      this.pagination.size = val
      this.pagination.page = 1
      this.loadData()
    },
    handleCurrentChange(val) {
      this.pagination.page = val
      this.loadData()
      // 滚动到顶部
      window.scrollTo({ top: 0, behavior: 'smooth' })
    },
    getImageUrl(imagePath) {
      if (!imagePath) return ''
      if (imagePath.startsWith('http://') || imagePath.startsWith('https://')) {
        return imagePath
      }
      return '/api' + imagePath
    },
    getExcerpt(content) {
      if (!content) return ''
      // 移除HTML标签
      const text = content.replace(/<[^>]*>/g, '')
      // 截取前100个字符
      return text.length > 100 ? text.substring(0, 100) + '...' : text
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
      }).catch(() => {
        // 如果接口失败，仍然显示新闻
        this.currentNews = news
        this.newsDialogVisible = true
      })
    },
    handleDialogClose() {
      this.currentNews = {}
    }
  }
}
</script>

<style scoped>
.news-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}
.news-header {
  margin-bottom: 30px;
}
.news-title {
  margin: 0;
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 12px;
}
.news-title i {
  color: #409EFF;
  font-size: 32px;
}
.search-card {
  border-radius: 8px;
}
.news-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.news-item-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border: 1px solid #ebeef5;
  display: flex;
}
.news-item-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}
.news-item-cover {
  width: 300px;
  height: 200px;
  flex-shrink: 0;
  overflow: hidden;
  background: #f5f7fa;
}
.news-item-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}
.news-item-card:hover .news-item-cover img {
  transform: scale(1.1);
}
.news-item-content {
  flex: 1;
  padding: 25px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}
.news-item-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.news-item-excerpt {
  font-size: 14px;
  color: #606266;
  line-height: 1.8;
  margin-bottom: 15px;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}
.news-item-meta {
  display: flex;
  gap: 20px;
  font-size: 13px;
  color: #909399;
}
.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
}
.meta-item i {
  font-size: 14px;
}
.news-detail-content {
  line-height: 1.8;
  color: #303133;
  font-size: 15px;
}
.news-detail-content >>> img {
  max-width: 100%;
  height: auto;
  border-radius: 8px;
  margin: 10px 0;
}
.news-detail-content >>> p {
  margin-bottom: 15px;
}
</style>

