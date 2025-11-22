<template>
  <div class="points-container">
    <div class="toolbar">
      <div class="button-group">
        <el-button size="small" @click="handleRefresh">刷新</el-button>
      </div>
    </div>
    <el-table :data="tableData" border style="width: 100%; margin-top: 20px">
      <el-table-column type="index" label="排名" width="80">
        <template slot-scope="scope">
          <span v-if="scope.$index < 3" class="top-rank" :class="'rank-' + (scope.$index + 1)">
            {{ scope.$index + 1 }}
          </span>
          <span v-else>{{ scope.$index + 1 }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="username" label="用户名"></el-table-column>
      <el-table-column prop="points" label="总积分" width="120"></el-table-column>
      <el-table-column prop="level" label="等级" width="100">
        <template slot-scope="scope">
          <el-tag>{{ scope.row.level }}级</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="todayPoints" label="今日积分" width="120"></el-table-column>
      <el-table-column prop="weekPoints" label="本周积分" width="120"></el-table-column>
      <el-table-column prop="monthPoints" label="本月积分" width="120"></el-table-column>
      <el-table-column prop="updateTime" label="更新时间" width="180">
        <template slot-scope="scope">
          {{ formatDate(scope.row.updateTime) }}
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="pagination.page"
      :page-sizes="[10, 20, 50, 100]"
      :page-size="pagination.size"
      layout="total, sizes, prev, pager, next, jumper"
      :total="pagination.total"
      style="margin-top: 20px; text-align: right"
    ></el-pagination>
  </div>
</template>

<script>
import { formatDate } from '@/utils/dateFormat'

export default {
  name: 'Points',
  data() {
    return {
      tableData: [],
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
      this.$http.get('/points/ranking', {
        params: { limit: 1000 }
      }).then(res => {
        const allData = res.data || []
        this.pagination.total = allData.length
        // 前端分页处理
        const start = (this.pagination.page - 1) * this.pagination.size
        const end = start + this.pagination.size
        this.tableData = allData.slice(start, end)
      })
    },
    handleRefresh() {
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
    }
  }
}
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.button-group {
  display: flex;
  gap: 10px;
}
.top-rank {
  font-size: 24px;
  font-weight: bold;
}
.rank-1 {
  color: #FFD700;
}
.rank-2 {
  color: #C0C0C0;
}
.rank-3 {
  color: #CD7F32;
}
</style>

