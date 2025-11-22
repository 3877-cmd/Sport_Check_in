<template>
  <div class="login-container">
    <div class="login-background"></div>
    <div class="login-overlay">
      <div class="login-box">
        <div class="login-header">
          <h1 class="login-title">运动打卡系统</h1>
          <p class="login-subtitle">Sports Check-in System</p>
        </div>
        
        <el-form :model="form" :rules="rules" ref="loginForm" class="login-form">
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              prefix-icon="el-icon-user"
              size="large"
              class="custom-input"
              @keyup.enter.native="handleLogin"
            ></el-input>
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input
              type="password"
              v-model="form.password"
              placeholder="请输入密码"
              prefix-icon="el-icon-lock"
              size="large"
              class="custom-input"
              @keyup.enter.native="handleLogin"
              show-password
            ></el-input>
          </el-form-item>
          
          <el-form-item prop="captchaCode">
            <div class="captcha-wrapper">
              <el-input
                v-model="form.captchaCode"
                placeholder="请输入验证码"
                prefix-icon="el-icon-picture"
                size="large"
                class="custom-input captcha-input"
                @keyup.enter.native="handleLogin"
              ></el-input>
              <div class="captcha-image-wrapper" @click="refreshCaptcha" v-if="captchaImage">
                <img :src="captchaImage" alt="验证码" class="captcha-img" />
                <div class="captcha-mask">
                  <i class="el-icon-refresh"></i>
                </div>
              </div>
            </div>
          </el-form-item>
          
          <el-form-item>
            <button type="button" class="login-button" @click="handleLogin" :disabled="loading">
              <span v-if="!loading">登录</span>
              <span v-else>登录中...</span>
            </button>
          </el-form-item>
          
          <el-form-item class="register-link">
            <span>还没有账号？</span>
            <el-button type="text" @click="$router.push('/register')" class="link-button">
              立即注册
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Login',
  data() {
    return {
      form: {
        username: '',
        password: '',
        captchaId: '',
        captchaCode: ''
      },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
        captchaCode: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
      },
      captchaImage: '',
      loading: false
    }
  },
  mounted() {
    this.loadCaptcha()
  },
  methods: {
    loadCaptcha() {
      this.$http.get('/captcha/generate').then(res => {
        if (res.code === 200 && res.data) {
          this.form.captchaId = res.data.captchaId
          this.captchaImage = res.data.image
        }
      }).catch(() => {
        this.$message.error('获取验证码失败')
      })
    },
    refreshCaptcha() {
      this.form.captchaCode = ''
      this.loadCaptcha()
    },
    handleLogin() {
      this.$refs.loginForm.validate(valid => {
        if (valid) {
          this.loading = true
          this.$http.post('/user/login', null, {
            params: {
              username: this.form.username,
              password: this.form.password,
              captchaId: this.form.captchaId,
              captchaCode: this.form.captchaCode
            }
          }).then(res => {
            if (res.code === 200) {
              localStorage.setItem('token', 'user-token')
              localStorage.setItem('user', JSON.stringify(res.data))
              this.$message.success('登录成功')
              this.$router.push('/')
            } else {
              this.$message.error(res.message || '登录失败')
              this.refreshCaptcha()
            }
          }).catch(err => {
            this.$message.error(err.response?.data?.message || '登录失败，请检查用户名、密码和验证码')
            this.refreshCaptcha()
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
.login-container {
  position: relative;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-background {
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

.login-background::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.3) 0%, rgba(118, 75, 162, 0.3) 100%);
}

.login-overlay {
  position: relative;
  z-index: 1;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.login-box {
  width: 100%;
  max-width: 450px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  padding: 50px 40px;
  position: relative;
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.login-title {
  font-size: 32px;
  font-weight: bold;
  margin: 0 0 10px 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.login-subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0;
  letter-spacing: 2px;
}

.login-form {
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

.captcha-wrapper {
  display: flex;
  gap: 10px;
  align-items: flex-start;
}

.captcha-input {
  flex: 1;
}

.captcha-image-wrapper {
  position: relative;
  width: 120px;
  height: 50px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  cursor: pointer;
  overflow: hidden;
  background: #f5f7fa;
  transition: all 0.3s;
  flex-shrink: 0;
}

.captcha-image-wrapper:hover {
  border-color: #667eea;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.1);
}

.captcha-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.captcha-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}

.captcha-image-wrapper:hover .captcha-mask {
  opacity: 1;
}

.captcha-mask i {
  color: white;
  font-size: 20px;
}

.login-button {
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

.login-button::before {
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

.login-button:hover::before {
  width: 300px;
  height: 300px;
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.5);
}

.login-button:active {
  transform: translateY(0);
}

.login-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

.register-link {
  text-align: center;
  margin-top: 10px;
  margin-bottom: 0;
}

.register-link span {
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
@media (max-width: 480px) {
  .login-box {
    padding: 40px 30px;
    max-width: 90%;
  }

  .login-title {
    font-size: 28px;
  }
}
</style>
