<template>
  <div class="sport-record-container">
    <div class="toolbar">
      <div class="button-group">
        <el-button size="small" @click="handleRefresh">刷新</el-button>
      </div>
      <div class="search-box">
        <el-input
          v-model="searchForm.userId"
          placeholder="用户ID"
          size="small"
          style="width: 150px; margin-right: 10px"
          type="number"
        ></el-input>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          size="small"
          style="margin-right: 10px"
          @change="handleDateChange"
        ></el-date-picker>
        <el-button type="primary" size="small" @click="handleSearch">搜索</el-button>
      </div>
    </div>
    <el-table :data="tableData" border style="width: 100%; margin-top: 20px">
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="userId" label="用户ID" width="100"></el-table-column>
      <el-table-column prop="sportTypeName" label="运动类型"></el-table-column>
      <el-table-column prop="duration" label="时长（分钟）" width="120"></el-table-column>
      <el-table-column prop="calories" label="消耗卡路里" width="120"></el-table-column>
      <el-table-column prop="points" label="获得积分" width="100"></el-table-column>
      <el-table-column prop="checkinTime" label="打卡时间" width="180">
        <template slot-scope="scope">
          {{ formatDate(scope.row.checkinTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注"></el-table-column>
      <el-table-column label="操作" width="100" fixed="right">
        <template slot-scope="scope">
          <el-button type="text" size="small" style="color: #f56c6c" @click="handleDelete(scope.row)">删除</el-button>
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
  name: 'SportRecord',
  data() {
    return {
      tableData: [],
      searchForm: {
        userId: null
      },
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
      this.$http.get('/sport-record/page', {
        params: {
          page: this.pagination.page,
          size: this.pagination.size,
          userId: this.searchForm.userId || null,
          startDate: this.dateRange && this.dateRange.length === 2 ? this.formatDate(this.dateRange[0], 'yyyy-MM-dd') : null,
          endDate: this.dateRange && this.dateRange.length === 2 ? this.formatDate(this.dateRange[1], 'yyyy-MM-dd') : null
        }
      }).then(res => {
        if (res.code === 200 && res.data) {
          this.tableData = res.data.records || []
          this.pagination.total = res.data.total || 0
        } else {
          this.tableData = []
          this.pagination.total = 0
        }
      }).catch(() => {
        this.tableData = []
        this.pagination.total = 0
      })
    },
    handleSearch() {
      this.pagination.page = 1
      this.loadData()
    },
    handleRefresh() {
      this.searchForm = { userId: null }
      this.dateRange = null
      this.pagination.page = 1
      this.loadData()
    },
    handleDateChange() {
      this.pagination.page = 1
      this.loadData()
    },
    handleDelete(row) {
      this.$confirm('确定要删除吗？', '提示', {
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
.search-box {
  display: flex;
  align-items: center;
}
</style>

