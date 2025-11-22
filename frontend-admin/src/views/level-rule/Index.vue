<template>
  <div class="level-rule-container">
    <div class="toolbar">
      <div class="button-group">
        <el-button type="primary" size="small" @click="handleAdd">新增</el-button>
        <el-button size="small" @click="handleRefresh">刷新</el-button>
      </div>
    </div>
    <el-table :data="tableData" border style="width: 100%; margin-top: 20px">
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="level" label="等级" width="100"></el-table-column>
      <el-table-column prop="levelName" label="等级名称"></el-table-column>
      <el-table-column prop="minPoints" label="最低积分" width="120"></el-table-column>
      <el-table-column prop="maxPoints" label="最高积分" width="120">
        <template slot-scope="scope">
          {{ scope.row.maxPoints || '无上限' }}
        </template>
      </el-table-column>
      <el-table-column prop="icon" label="图标" width="120">
        <template slot-scope="scope">
          <i :class="scope.row.icon" style="font-size: 24px" v-if="scope.row.icon"></i>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述"></el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template slot-scope="scope">
          {{ formatDate(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template slot-scope="scope">
          <el-button type="text" size="small" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button type="text" size="small" style="color: #f56c6c" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="600px">
      <el-form :model="form" :rules="rules" ref="form" label-width="120px">
        <el-form-item label="等级" prop="level">
          <el-input-number v-model="form.level" :min="1" :max="100"></el-input-number>
        </el-form-item>
        <el-form-item label="等级名称" prop="levelName">
          <el-input v-model="form.levelName"></el-input>
        </el-form-item>
        <el-form-item label="最低积分" prop="minPoints">
          <el-input-number v-model="form.minPoints" :min="0"></el-input-number>
        </el-form-item>
        <el-form-item label="最高积分" prop="maxPoints">
          <el-input-number v-model="form.maxPoints" :min="0" :placeholder="'留空表示无上限'"></el-input-number>
          <div style="color: #909399; font-size: 12px; margin-top: 5px">留空或0表示无上限</div>
        </el-form-item>
        <el-form-item label="图标" prop="icon">
          <el-input v-model="form.icon" placeholder="例如: el-icon-star-on"></el-input>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input type="textarea" v-model="form.description" :rows="3"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { formatDate } from '@/utils/dateFormat'

export default {
  name: 'LevelRule',
  data() {
    return {
      tableData: [],
      dialogVisible: false,
      dialogTitle: '新增等级规则',
      form: {
        id: null,
        level: 1,
        levelName: '',
        minPoints: 0,
        maxPoints: null,
        icon: '',
        description: ''
      },
      rules: {
        level: [{ required: true, message: '请输入等级', trigger: 'blur' }],
        levelName: [{ required: true, message: '请输入等级名称', trigger: 'blur' }],
        minPoints: [{ required: true, message: '请输入最低积分', trigger: 'blur' }]
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    formatDate,
    loadData() {
      this.$http.get('/level-rule/list').then(res => {
        if (res.code === 200) {
          this.tableData = res.data || []
        }
      }).catch(() => {
        this.$message.error('加载数据失败')
      })
    },
    handleRefresh() {
      this.loadData()
    },
    handleAdd() {
      this.dialogTitle = '新增等级规则'
      this.form = {
        id: null,
        level: 1,
        levelName: '',
        minPoints: 0,
        maxPoints: null,
        icon: '',
        description: ''
      }
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑等级规则'
      this.form = { ...row }
      this.dialogVisible = true
    },
    handleDelete(row) {
      this.$confirm('确定要删除吗？', '提示', {
        type: 'warning'
      }).then(() => {
        this.$http.delete(`/level-rule/${row.id}`).then(() => {
          this.$message.success('删除成功')
          this.loadData()
        })
      }).catch(() => {
        // 用户取消删除，不做任何操作
      })
    },
    handleSubmit() {
      this.$refs.form.validate(valid => {
        if (valid) {
          const url = '/level-rule'
          const method = this.form.id ? 'put' : 'post'
          const data = { ...this.form }
          // 如果maxPoints为0或空，设置为null
          if (data.maxPoints === 0 || data.maxPoints === '') {
            data.maxPoints = null
          }
          this.$http[method](url, data).then(() => {
            this.$message.success('操作成功')
            this.dialogVisible = false
            this.loadData()
          })
        }
      })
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
</style>

