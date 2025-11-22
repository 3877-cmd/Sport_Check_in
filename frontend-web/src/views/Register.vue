<template>
  <div class="register-container">
    <div class="register-background"></div>
    <div class="register-overlay">
      <div class="register-box">
        <div class="register-header">
          <h1 class="register-title">用户注册</h1>
          <p class="register-subtitle">Join Us Now</p>
        </div>
        
        <el-form :model="form" :rules="rules" ref="registerForm" class="register-form">
          <el-row :gutter="15">
            <el-col :span="12">
              <el-form-item prop="username">
                <el-input
                  v-model="form.username"
                  placeholder="用户名"
                  prefix-icon="el-icon-user"
                  size="large"
                  class="custom-input"
                ></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="nickname">
                <el-input
                  v-model="form.nickname"
                  placeholder="昵称"
                  prefix-icon="el-icon-edit-outline"
                  size="large"
                  class="custom-input"
                ></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item prop="password">
            <el-input
              type="password"
              v-model="form.password"
              placeholder="密码"
              prefix-icon="el-icon-lock"
              size="large"
              class="custom-input"
              show-password
            ></el-input>
          </el-form-item>
          
          <el-form-item prop="confirmPassword">
            <el-input
              type="password"
              v-model="form.confirmPassword"
              placeholder="确认密码"
              prefix-icon="el-icon-lock"
              size="large"
              class="custom-input"
              show-password
            ></el-input>
          </el-form-item>
          
          <el-row :gutter="15">
            <el-col :span="12">
              <el-form-item prop="phone">
                <el-input
                  v-model="form.phone"
                  placeholder="手机号"
                  prefix-icon="el-icon-phone"
                  size="large"
                  class="custom-input"
                ></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="email">
                <el-input
                  v-model="form.email"
                  placeholder="邮箱"
                  prefix-icon="el-icon-message"
                  size="large"
                  class="custom-input"
                ></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item>
            <button type="button" class="register-button" @click="handleRegister" :disabled="loading">
              <span v-if="!loading">注册</span>
              <span v-else>注册中...</span>
            </button>
          </el-form-item>
          
          <el-form-item class="login-link">
            <span>已有账号？</span>
            <el-button type="text" @click="$router.push('/login')" class="link-button">
              立即登录
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Register',
  data() {
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== this.form.password) {
        callback(new Error('两次输入密码不一致'))
      } else {
        callback()
      }
    }
    return {
      form: {
        username: '',
        password: '',
        confirmPassword: '',
        nickname: '',
        phone: '',
        email: ''
      },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
        ],
        confirmPassword: [{ required: true, validator: validateConfirmPassword, trigger: 'blur' }],
        nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
        phone: [
          { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
        ],
        email: [
          { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
        ]
      },
      loading: false
    }
  },
  methods: {
    handleRegister() {
      this.$refs.registerForm.validate(valid => {
        if (valid) {
          this.loading = true
          this.$http.post('/user', this.form).then(() => {
            this.$message.success('注册成功，请登录')
            this.$router.push('/login')
          }).catch(err => {
            this.$message.error(err.response?.data?.message || '注册失败')
          }).finally(() => {
            this.loading = false
          })
        }
      })
    }
  }
}
</script>

<style scoped>
.register-container {
  position: relative;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.register-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: url('@/assets/images/login.png');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  filter: brightness(0.7);
  z-index: 0;
}

.register-background::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.3) 0%, rgba(118, 75, 162, 0.3) 100%);
}

.register-overlay {
  position: relative;
  z-index: 1;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  overflow-y: auto;
}

.register-box {
  width: 100%;
  max-width: 600px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  padding: 50px 40px;
  margin: 20px 0;
  position: relative;
}

.register-header {
  text-align: center;
  margin-bottom: 40px;
}

.register-title {
  font-size: 32px;
  font-weight: bold;
  margin: 0 0 10px 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.register-subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0;
  letter-spacing: 2px;
}

.register-form {
  margin-top: 30px;
}

.custom-input {
  border-radius: 8px;
}

.custom-input >>> .el-input__inner {
  border-radius: 8px;
  border: 1px solid #e4e7ed;
  transition: all 0.3s;
  height: 50px;
  line-height: 50px;
  background: rgba(255, 255, 255, 0.9);
}

.custom-input >>> .el-input__inner:focus {
  border-color: #667eea;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.1);
  background: #fff;
}

.register-button {
  width: 100%;
  height: 50px;
  border: none;
  border-radius: 25px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
  position: relative;
  overflow: hidden;
}

.register-button::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  transform: translate(-50%, -50%);
  transition: width 0.6s, height 0.6s;
}

.register-button:hover::before {
  width: 300px;
  height: 300px;
}

.register-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.5);
}

.register-button:active {
  transform: translateY(0);
}

.register-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

.login-link {
  text-align: center;
  margin-top: 10px;
  margin-bottom: 0;
}

.login-link span {
  color: #909399;
  font-size: 14px;
}

.link-button {
  color: #667eea;
  font-size: 14px;
  font-weight: 500;
  padding: 0;
  margin-left: 5px;
}

.link-button:hover {
  color: #764ba2;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .register-box {
    padding: 40px 30px;
    max-width: 90%;
  }

  .register-title {
    font-size: 28px;
  }

  .register-form >>> .el-col {
    margin-bottom: 0;
  }
}
</style>
