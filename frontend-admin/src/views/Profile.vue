<template>
  <div class="profile-container">
    <el-card>
      <div slot="header">
        <span>个人中心</span>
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
          callback(new Error('两次输入密码不一致'))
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
        try {
          const userInfo = JSON.parse(user)
          // 先使用本地数据填充表单，确保立即显示
          this.setFormFromLocal(userInfo)
          
          // 如果本地有用户ID，从后端获取最新信息
          if (userInfo.id) {
            this.$http.get(`/user/${userInfo.id}`).then(res => {
              if (res.code === 200 && res.data) {
                const userData = res.data
                this.form = {
                  id: userData.id,
                  username: userData.username || '',
                  nickname: userData.nickname || '',
                  phone: userData.phone || '',
                  email: userData.email || '',
                  avatar: userData.avatar || '',
                  oldPassword: '',
                  newPassword: '',
                  confirmPassword: ''
                }
                // 更新本地存储
                localStorage.setItem('user', JSON.stringify(userData))
              }
            }).catch(() => {
              // 如果后端获取失败，继续使用本地数据（已经在上面设置了）
            })
          }
        } catch (e) {
          console.error('解析用户信息失败:', e)
          this.$message.error('加载用户信息失败')
        }
      } else {
        this.$message.warning('未找到用户信息，请重新登录')
        this.$router.push('/login')
      }
    },
    setFormFromLocal(userInfo) {
      this.form = {
        id: userInfo.id || null,
        username: userInfo.username || '',
        nickname: userInfo.nickname || '',
        phone: userInfo.phone || '',
        email: userInfo.email || '',
        avatar: userInfo.avatar || '',
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      }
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
          
          // 如果修改了密码，需要验证原密码
          if (this.form.oldPassword || this.form.newPassword) {
            // 这里可以添加密码修改的逻辑
            // 暂时只更新基本信息
          }
          
          this.$http.put('/user', updateData).then(() => {
            this.$message.success('修改成功')
            // 更新本地存储的用户信息
            const user = JSON.parse(localStorage.getItem('user'))
            Object.assign(user, updateData)
            localStorage.setItem('user', JSON.stringify(user))
            this.loadUserInfo()
          }).finally(() => {
            this.loading = false
          })
        }
      })
    },
    handleReset() {
      this.loadUserInfo()
    },
    handleUploadSuccess(response) {
      if (response.code === 200) {
        this.form.avatar = response.data
        this.$message.success('头像上传成功')
      } else {
        this.$message.error(response.message || '上传失败')
      }
    },
    handleUploadError() {
      this.$message.error('头像上传失败')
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
    }
  }
}
</script>

<style scoped>
.profile-container {
  padding: 20px;
}
.upload-demo {
  width: 100%;
}
</style>

