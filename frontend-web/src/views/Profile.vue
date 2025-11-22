<template>
  <div class="profile-container">
    <el-card>
      <div slot="header">
        <span style="font-size: 18px; font-weight: bold">个人中心</span>
      </div>
      <el-form :model="form" :rules="rules" ref="profileForm" label-width="120px" style="max-width: 600px">
        <el-form-item label="用户名">
          <el-input v-model="form.username" disabled></el-input>
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname"></el-input>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone"></el-input>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email"></el-input>
        </el-form-item>
        <el-form-item label="头像" prop="avatar">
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
          <div v-if="form.avatar" style="margin-top: 10px">
            <img :src="getImageUrl(form.avatar)" style="width: 100px; height: 100px; object-fit: cover; border: 1px solid #dcdfe6; border-radius: 4px;">
            <el-button type="text" size="small" style="color: #f56c6c; margin-left: 10px" @click="form.avatar = ''">删除</el-button>
          </div>
        </el-form-item>
        <el-form-item label="原密码">
          <el-input type="password" v-model="form.oldPassword" placeholder="不修改密码请留空"></el-input>
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input type="password" v-model="form.newPassword" placeholder="不修改密码请留空"></el-input>
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input type="password" v-model="form.confirmPassword" placeholder="不修改密码请留空"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">保存修改</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'Profile',
  data() {
    const validatePassword = (rule, value, callback) => {
      if (this.form.oldPassword || this.form.newPassword || this.form.confirmPassword) {
        if (!this.form.oldPassword) {
          callback(new Error('请输入原密码'))
        } else if (!this.form.newPassword) {
          callback(new Error('请输入新密码'))
        } else if (this.form.newPassword.length < 6) {
          callback(new Error('新密码长度不能少于6位'))
        } else if (this.form.newPassword !== this.form.confirmPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      } else {
        callback()
      }
    }
    return {
      form: {
        id: null,
        username: '',
        nickname: '',
        phone: '',
        email: '',
        avatar: '',
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      rules: {
        nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
        phone: [
          { 
            validator: (rule, value, callback) => {
              if (!value || value.trim() === '') {
                callback()
              } else if (!/^1[3-9]\d{9}$/.test(value)) {
                callback(new Error('请输入正确的手机号'))
              } else {
                callback()
              }
            }, 
            trigger: 'blur' 
          }
        ],
        email: [
          { 
            validator: (rule, value, callback) => {
              if (!value || value.trim() === '') {
                callback()
              } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value)) {
                callback(new Error('请输入正确的邮箱地址'))
              } else {
                callback()
              }
            }, 
            trigger: 'blur' 
          }
        ],
        newPassword: [{ validator: validatePassword, trigger: 'blur' }],
        confirmPassword: [{ validator: validatePassword, trigger: 'blur' }]
      },
      loading: false
    }
  },
  mounted() {
    this.loadUserInfo()
  },
  methods: {
    loadUserInfo() {
      const user = localStorage.getItem('user')
      if (user) {
        const userInfo = JSON.parse(user)
        this.form = {
          id: userInfo.id,
          username: userInfo.username || '',
          nickname: userInfo.nickname || '',
          phone: userInfo.phone || '',
          email: userInfo.email || '',
          avatar: userInfo.avatar || '',
          oldPassword: '',
          newPassword: '',
          confirmPassword: ''
        }
      } else {
        // 如果本地没有，尝试从后端获取
        this.$http.get('/user/info').then(res => {
          if (res.data) {
            const userInfo = res.data
            this.form = {
              id: userInfo.id,
              username: userInfo.username || '',
              nickname: userInfo.nickname || '',
              phone: userInfo.phone || '',
              email: userInfo.email || '',
              avatar: userInfo.avatar || '',
              oldPassword: '',
              newPassword: '',
              confirmPassword: ''
            }
            localStorage.setItem('user', JSON.stringify(userInfo))
          }
        }).catch(() => {
          this.$message.error('获取用户信息失败')
        })
      }
    },
    handleUploadSuccess(res) {
      if (res.code === 200) {
        this.form.avatar = res.data
        this.$message.success('头像上传成功')
      } else {
        this.$message.error(res.message || '头像上传失败')
      }
    },
    handleUploadError() {
      this.$message.error('头像上传失败')
    },
    beforeUpload(file) {
      const isImage = file.type.startsWith('image/')
      const isLt10M = file.size / 1024 / 1024 < 10
      if (!isImage) {
        this.$message.error('只能上传图片文件')
      }
      if (!isLt10M) {
        this.$message.error('图片大小不能超过10MB')
      }
      return isImage && isLt10M
    },
    getImageUrl(imagePath) {
      if (!imagePath) return ''
      if (imagePath.startsWith('http://') || imagePath.startsWith('https://')) {
        return imagePath
      }
      return '/api' + imagePath
    },
    handleSubmit() {
      this.$refs.profileForm.validate(valid => {
        if (valid) {
          this.loading = true
          const updateData = {
            id: this.form.id,
            nickname: this.form.nickname,
            phone: this.form.phone,
            email: this.form.email,
            avatar: this.form.avatar
          }
          // 如果修改了密码
          if (this.form.oldPassword && this.form.newPassword) {
            updateData.oldPassword = this.form.oldPassword
            updateData.newPassword = this.form.newPassword
          }
          this.$http.put('/user', updateData).then(res => {
            if (res.code === 200) {
              this.$message.success('修改成功')
              // 更新本地存储的用户信息
              const user = JSON.parse(localStorage.getItem('user') || '{}')
              Object.assign(user, {
                nickname: this.form.nickname,
                phone: this.form.phone,
                email: this.form.email,
                avatar: this.form.avatar
              })
              localStorage.setItem('user', JSON.stringify(user))
              // 清空密码字段
              this.form.oldPassword = ''
              this.form.newPassword = ''
              this.form.confirmPassword = ''
            } else {
              this.$message.error(res.msg || '修改失败')
            }
          }).catch(err => {
            const errorMsg = err.response && err.response.data && err.response.data.msg 
              ? err.response.data.msg 
              : (err.message || '修改失败')
            this.$message.error(errorMsg)
          }).finally(() => {
            this.loading = false
          })
        }
      })
    },
    handleReset() {
      this.loadUserInfo()
    }
  }
}
</script>

<style scoped>
.profile-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}
</style>

