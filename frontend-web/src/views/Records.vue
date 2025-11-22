<template>
  <div class="records-container">
    <el-card>
      <div slot="header" class="card-header">
        <span>打卡记录</span>
        <div>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="margin-right: 10px"
            @change="handleDateChange"
          ></el-date-picker>
          <el-button @click="handleRefresh">刷新</el-button>
        </div>
      </div>
      <el-table :data="tableData" border>
        <el-table-column prop="sportTypeName" label="运动类型"></el-table-column>
        <el-table-column prop="duration" label="时长（分钟）"></el-table-column>
        <el-table-column prop="calories" label="消耗卡路里"></el-table-column>
        <el-table-column prop="points" label="获得积分"></el-table-column>
        <el-table-column prop="checkinTime" label="打卡时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.checkinTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注"></el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button type="text" size="small" style="color: #409EFF" @click="handleShare(scope.row)">分享</el-button>
            <el-button type="text" size="small" style="color: #f56c6c" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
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
  name: 'Records',
  data() {
    return {
      tableData: [],
      dateRange: null,
      pagination: {
        page: 1,
        size: 10,
        total: 0
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    formatDate,
    loadData() {
      const user = JSON.parse(localStorage.getItem('user'))
      if (!user || !user.id) {
        this.$message.error('请先登录')
        return
      }
      const params = {
        userId: user.id
      }
      if (this.dateRange && this.dateRange.length === 2) {
        params.startDate = this.formatDate(this.dateRange[0], 'yyyy-MM-dd')
        params.endDate = this.formatDate(this.dateRange[1], 'yyyy-MM-dd')
      }
      this.$http.get('/sport-record/list', { params }).then(res => {
        this.tableData = res.data || []
        this.pagination.total = this.tableData.length
      })
    },
    handleDateChange() {
      this.pagination.page = 1
      this.loadData()
    },
    handleRefresh() {
      this.dateRange = null
      this.pagination.page = 1
      this.loadData()
    },
    handleShare(row) {
      this.$prompt('分享你的运动成果到社区', '分享到社区', {
        confirmButtonText: '发布',
        cancelButtonText: '取消',
        inputType: 'textarea',
        inputPlaceholder: '写下你的运动心得...',
        inputValidator: (value) => {
          if (!value || !value.trim()) {
            return '请输入分享内容'
          }
          return true
        }
      }).then(({ value }) => {
        const user = JSON.parse(localStorage.getItem('user'))
        if (!user) {
          this.$message.error('请先登录')
          return
        }
        
        // 询问可见性
        this.$confirm('选择可见性', '提示', {
          distinguishCancelAndClose: true,
          confirmButtonText: '社区可见',
          cancelButtonText: '仅好友可见',
          type: 'info'
        }).then(() => {
          // 社区可见
          this.publishPost(row, value, 0)
        }).catch(action => {
          if (action === 'cancel') {
            // 仅好友可见
            this.publishPost(row, value, 1)
          }
        })
      }).catch(() => {})
    },
    publishPost(record, content, visibility) {
      const user = JSON.parse(localStorage.getItem('user'))
      const postData = {
        userId: user.id,
        sportRecordId: record.id,
        content: content,
        visibility: visibility
      }
      
      this.$http.post('/community-post', postData).then(res => {
        if (res.code === 200) {
          this.$message.success('分享成功')
          // 跳转到社区页面
          this.$router.push('/community')
        } else {
          this.$message.error(res.msg || '分享失败')
        }
      })
    },
    handleDelete(row) {
      this.$confirm('确定要删除这条记录吗？', '提示', {
        type: 'warning'
      }).then(() => {
        this.$http.delete(`/sport-record/${row.id}`).then(() => {
          this.$message.success('删除成功')
          this.loadData()
        })
      }).catch(() => {
        // 用户取消删除，不做任何操作
      })
    },
    handleSizeChange(val) {
      this.pagination.size = val
      this.loadData()
    },
    handleCurrentChange(val) {
      this.pagination.page = val
      this.loadData()
    }
  }
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>

