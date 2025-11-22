<template>
  <div class="banner-container">
    <div class="toolbar">
      <div class="button-group">
        <el-button type="primary" size="small" @click="handleAdd">新增</el-button>
        <el-button size="small" @click="handleRefresh">刷新</el-button>
      </div>
      <div class="search-box">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索标题"
          size="small"
          style="width: 200px; margin-right: 10px"
        ></el-input>
        <el-button type="primary" size="small" @click="handleSearch">搜索</el-button>
      </div>
    </div>
    <el-table :data="tableData" border style="width: 100%; margin-top: 20px">
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="title" label="标题"></el-table-column>
      <el-table-column prop="image" label="图片">
        <template slot-scope="scope">
          <img :src="getImageUrl(scope.row.image)" style="width: 100px; height: 60px; object-fit: cover; cursor: pointer" v-if="scope.row.image" @click="previewImage(scope.row.image)">
        </template>
      </el-table-column>
      <el-table-column prop="link" label="链接"></el-table-column>
      <el-table-column prop="sort" label="排序" width="80"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
            {{ scope.row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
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
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="600px">
      <el-form :model="form" :rules="rules" ref="form" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title"></el-input>
        </el-form-item>
        <el-form-item label="图片" prop="image">
          <el-upload
            class="upload-demo"
            action="/api/file/upload"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :before-upload="beforeUpload"
            :show-file-list="false"
            accept="image/*"
          >
            <el-button size="small" type="primary">点击上传</el-button>
            <div slot="tip" class="el-upload__tip">只能上传jpg/png文件，且不超过10MB</div>
          </el-upload>
          <div v-if="form.image" style="margin-top: 10px">
            <img :src="getImageUrl(form.image)" style="width: 200px; height: 120px; object-fit: cover; border: 1px solid #dcdfe6; border-radius: 4px;">
            <el-button type="text" size="small" style="color: #f56c6c; margin-left: 10px" @click="form.image = ''">删除</el-button>
          </div>
        </el-form-item>
        <el-form-item label="链接" prop="link">
          <el-input v-model="form.link"></el-input>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0"></el-input-number>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>
    <el-dialog :visible.sync="imagePreviewVisible" width="800px">
      <img :src="previewImageUrl" style="width: 100%; height: auto">
    </el-dialog>
  </div>
</template>

<script>
import { formatDate } from '@/utils/dateFormat'

export default {
  name: 'Banner',
  data() {
    return {
      tableData: [],
      searchKeyword: '',
      pagination: {
        page: 1,
        size: 10,
        total: 0
      },
      dialogVisible: false,
      dialogTitle: '新增轮播图',
      form: {
        id: null,
        title: '',
        image: '',
        link: '',
        sort: 0,
        status: 1
      },
      rules: {
        title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
        image: [{ required: true, message: '请上传图片', trigger: 'change' }]
      },
      imagePreviewVisible: false,
      previewImageUrl: ''
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    formatDate,
    loadData() {
      this.$http.get('/banner/page', {
        params: {
          page: this.pagination.page,
          size: this.pagination.size,
          title: this.searchKeyword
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
      this.searchKeyword = ''
      this.pagination.page = 1
      this.loadData()
    },
    handleAdd() {
      this.dialogTitle = '新增轮播图'
      this.form = {
        id: null,
        title: '',
        image: '',
        link: '',
        sort: 0,
        status: 1
      }
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑轮播图'
      this.form = { ...row }
      this.dialogVisible = true
    },
    handleDelete(row) {
      this.$confirm('确定要删除吗？', '提示', {
        type: 'warning'
      }).then(() => {
        this.$http.delete(`/banner/${row.id}`).then(() => {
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
          const url = this.form.id ? '/banner' : '/banner'
          const method = this.form.id ? 'put' : 'post'
          this.$http[method](url, this.form).then(() => {
            this.$message.success('操作成功')
            this.dialogVisible = false
            this.loadData()
          })
        }
      })
    },
    handleSizeChange(val) {
      this.pagination.size = val
      this.loadData()
    },
    handleCurrentChange(val) {
      this.pagination.page = val
      this.loadData()
    },
    handleUploadSuccess(response) {
      if (response.code === 200) {
        this.form.image = response.data
        this.$message.success('图片上传成功')
      } else {
        this.$message.error(response.message || '上传失败')
      }
    },
    handleUploadError() {
      this.$message.error('图片上传失败')
    },
    beforeUpload(file) {
      const isImage = file.type.startsWith('image/')
      const isLt10M = file.size / 1024 / 1024 < 10

      if (!isImage) {
        this.$message.error('只能上传图片文件!')
        return false
      }
      if (!isLt10M) {
        this.$message.error('图片大小不能超过10MB!')
        return false
      }
      return true
    },
    getImageUrl(imagePath) {
      if (!imagePath) return ''
      if (imagePath.startsWith('http://') || imagePath.startsWith('https://')) {
        return imagePath
      }
      return '/api' + imagePath
    },
    previewImage(imagePath) {
      this.previewImageUrl = this.getImageUrl(imagePath)
      this.imagePreviewVisible = true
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
.upload-demo {
  width: 100%;
}
</style>

