<template>
  <div class="notice-container">
    <div class="notice-header">
      <h2 class="notice-title">
        <i class="el-icon-bell"></i>
        公告中心
      </h2>
    </div>

    <!-- 搜索栏 -->
    <el-card class="search-card" style="margin-bottom: 20px">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索公告标题..."
        clearable
        @clear="handleSearch"
        @keyup.enter.native="handleSearch"
        style="width: 400px"
      >
        <el-button slot="append" icon="el-icon-search" @click="handleSearch"></el-button>
      </el-input>
    </el-card>

    <!-- 公告列表 -->
    <div class="notice-list">
      <div v-for="item in noticeList" :key="item.id" class="notice-item-card" @click="viewNotice(item)">
        <div class="notice-item-header">
          <div class="notice-item-title-wrapper">
            <el-tag :type="item.type === 0 ? 'info' : 'warning'" size="small" style="margin-right: 10px">
              {{ item.type === 0 ? '系统公告' : '活动通知' }}
            </el-tag>
            <span class="notice-item-title">{{ item.title }}</span>
          </div>
          <div class="notice-item-time">
            <i class="el-icon-time"></i>
            {{ formatDate(item.createTime, 'yyyy-MM-dd HH:mm') }}
          </div>
        </div>
        <div class="notice-item-excerpt" v-if="item.content">
          {{ getExcerpt(item.content) }}
        </div>
      </div>
      <el-empty v-if="noticeList.length === 0 && !loading" description="暂无公告"></el-empty>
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

    <!-- 公告详情对话框 -->
    <el-dialog :title="currentNotice.title" :visible.sync="noticeDialogVisible" width="800px" @close="handleDialogClose">
      <div class="notice-detail-header" style="margin-bottom: 20px; padding-bottom: 15px; border-bottom: 1px solid #ebeef5">
        <el-tag :type="currentNotice.type === 0 ? 'info' : 'warning'" size="small" style="margin-right: 10px">
          {{ currentNotice.type === 0 ? '系统公告' : '活动通知' }}
        </el-tag>
        <span>
          <i class="el-icon-time"></i>
          {{ formatDate(currentNotice.createTime, 'yyyy-MM-dd HH:mm') }}
        </span>
      </div>
      <div v-html="currentNotice.content" class="notice-detail-content"></div>
      <div slot="footer">
        <el-button @click="noticeDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { formatDate } from '@/utils/dateFormat'

export default {
  name: 'Notice',
  data() {
    return {
      noticeList: [],
      searchKeyword: '',
      loading: false,
      pagination: {
        page: 1,
        size: 10,
        total: 0
      },
      currentNotice: {},
      noticeDialogVisible: false
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    formatDate,
    loadData() {
      this.loading = true
      this.$http.get('/notice/page', {
        params: {
          page: this.pagination.page,
          size: this.pagination.size,
          title: this.searchKeyword || null
        }
      }).then(res => {
        this.noticeList = res.data.records || []
        this.pagination.total = res.data.total || 0
      }).catch(() => {
        this.noticeList = []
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
    getExcerpt(content) {
      if (!content) return ''
      // 移除HTML标签
      const text = content.replace(/<[^>]*>/g, '')
      // 截取前150个字符
      return text.length > 150 ? text.substring(0, 150) + '...' : text
    },
    viewNotice(notice) {
      // 调用后端接口获取最新数据
      this.$http.get(`/notice/${notice.id}`).then(res => {
        this.currentNotice = res.data || notice
        this.noticeDialogVisible = true
      }).catch(() => {
        // 如果接口失败，仍然显示公告
        this.currentNotice = notice
        this.noticeDialogVisible = true
      })
    },
    handleDialogClose() {
      this.currentNotice = {}
    }
  }
}
</script>

<style scoped>
.notice-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}
.notice-header {
  margin-bottom: 30px;
}
.notice-title {
  margin: 0;
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 12px;
}
.notice-title i {
  color: #E6A23C;
  font-size: 32px;
}
.search-card {
  border-radius: 8px;
}
.notice-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.notice-item-card {
  background: #fff;
  border-radius: 12px;
  padding: 25px;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border: 1px solid #ebeef5;
  border-left: 4px solid #409EFF;
}
.notice-item-card:hover {
  transform: translateX(5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  border-left-color: #67C23A;
}
.notice-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}
.notice-item-title-wrapper {
  display: flex;
  align-items: center;
  flex: 1;
}
.notice-item-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}
.notice-item-time {
  font-size: 13px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 5px;
  flex-shrink: 0;
  margin-left: 20px;
}
.notice-item-excerpt {
  font-size: 14px;
  color: #606266;
  line-height: 1.8;
  margin-bottom: 15px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}
.notice-item-footer {
  display: flex;
  justify-content: flex-end;
}
.notice-item-meta {
  font-size: 13px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 5px;
}
.notice-detail-content {
  line-height: 1.8;
  color: #303133;
  font-size: 15px;
}
.notice-detail-content >>> img {
  max-width: 100%;
  height: auto;
  border-radius: 8px;
  margin: 10px 0;
}
.notice-detail-content >>> p {
  margin-bottom: 15px;
}
</style>

