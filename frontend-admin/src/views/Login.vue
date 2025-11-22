<template>
  <div class="login-container">
    <!-- 动态紫色泡泡 -->
    <div class="bubble bubble-1"></div>
    <div class="bubble bubble-2"></div>
    <div class="bubble bubble-3"></div>
    <div class="bubble bubble-4"></div>
    <div class="bubble bubble-5"></div>
    <div class="bubble bubble-6"></div>
    
    <div class="login-overlay">
      <div class="login-panel">
        <!-- 左侧：欢迎区域 -->
        <div class="welcome-section">
          <div class="welcome-content">
            <div class="logo-container">
              <img src="@/assets/images/logo.png" alt="Logo" class="logo-img" />
            </div>
            <h1 class="welcome-title">运动打卡系统</h1>
            <p class="welcome-subtitle">Sports Check-in System</p>
            <p class="welcome-desc">高效管理，智能统计，让运动更有趣</p>
            <div class="features">
              <div class="feature-item">
                <i class="el-icon-data-line"></i>
                <span>数据可视化</span>
              </div>
              <div class="feature-item">
                <i class="el-icon-trophy"></i>
                <span>积分排行</span>
              </div>
              <div class="feature-item">
                <i class="el-icon-user-solid"></i>
                <span>好友挑战</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 右侧：登录表单 -->
        <div class="login-section">
          <div class="login-content">
            <h2 class="login-title">运动打卡系统后台</h2>
            <p class="login-subtitle">欢迎回来，请登录您的账户</p>
            
            <el-form :model="form" :rules="rules" ref="loginForm" class="login-form">
              <el-form-item prop="username">
                <el-input
                  v-model="form.username"
                  placeholder="用户名"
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
                  placeholder="密码"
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
                    placeholder="验证码"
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
            </el-form>
          </div>
        </div>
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
              localStorage.setItem('token', 'admin-token')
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
  background: linear-gradient(135deg, #e8eaf6 0%, #f3e5f5 50%, #e1bee7 100%);
  background-size: 400% 400%;
  animation: gradientShift 20s ease infinite;
}

@keyframes gradientShift {
  0% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
  100% {
    background-position: 0% 50%;
  }
}

/* 动态紫色泡泡 */
.login-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: 
    radial-gradient(circle at 15% 20%, rgba(186, 104, 200, 0.15) 0%, transparent 40%),
    radial-gradient(circle at 85% 30%, rgba(156, 39, 176, 0.12) 0%, transparent 45%),
    radial-gradient(circle at 50% 70%, rgba(142, 36, 170, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 25% 80%, rgba(171, 71, 188, 0.13) 0%, transparent 35%),
    radial-gradient(circle at 75% 15%, rgba(123, 31, 162, 0.11) 0%, transparent 40%);
  pointer-events: none;
  animation: bubbleFloat 25s ease-in-out infinite;
}

@keyframes bubbleFloat {
  0%, 100% {
    transform: translate(0, 0) scale(1);
    opacity: 0.8;
  }
  33% {
    transform: translate(30px, -30px) scale(1.1);
    opacity: 0.9;
  }
  66% {
    transform: translate(-20px, 20px) scale(0.9);
    opacity: 0.7;
  }
}

/* 额外的动态泡泡元素 */
.login-container::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: 
    radial-gradient(circle at 60% 40%, rgba(171, 71, 188, 0.08) 0%, transparent 60%),
    radial-gradient(circle at 30% 60%, rgba(186, 104, 200, 0.1) 0%, transparent 55%),
    radial-gradient(circle at 90% 80%, rgba(156, 39, 176, 0.09) 0%, transparent 50%);
  pointer-events: none;
  animation: bubbleFloat2 30s ease-in-out infinite reverse;
}

@keyframes bubbleFloat2 {
  0%, 100% {
    transform: translate(0, 0) scale(1);
    opacity: 0.6;
  }
  50% {
    transform: translate(-40px, 40px) scale(1.2);
    opacity: 0.8;
  }
}

/* 独立的动态泡泡元素 */
.bubble {
  position: absolute;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(186, 104, 200, 0.2) 0%, rgba(156, 39, 176, 0.1) 50%, transparent 100%);
  backdrop-filter: blur(2px);
  pointer-events: none;
  z-index: 0;
}

.bubble-1 {
  width: 150px;
  height: 150px;
  top: 10%;
  left: 5%;
  animation: bubble1 20s ease-in-out infinite;
}

.bubble-2 {
  width: 100px;
  height: 100px;
  top: 60%;
  left: 8%;
  animation: bubble2 25s ease-in-out infinite;
  animation-delay: -5s;
}

.bubble-3 {
  width: 120px;
  height: 120px;
  top: 30%;
  right: 10%;
  animation: bubble3 22s ease-in-out infinite;
  animation-delay: -10s;
}

.bubble-4 {
  width: 80px;
  height: 80px;
  bottom: 20%;
  right: 15%;
  animation: bubble4 18s ease-in-out infinite;
  animation-delay: -7s;
}

.bubble-5 {
  width: 200px;
  height: 200px;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation: bubble5 30s ease-in-out infinite;
  animation-delay: -15s;
}

.bubble-6 {
  width: 90px;
  height: 90px;
  bottom: 10%;
  left: 20%;
  animation: bubble6 24s ease-in-out infinite;
  animation-delay: -12s;
}

@keyframes bubble1 {
  0%, 100% {
    transform: translate(0, 0) scale(1);
    opacity: 0.4;
  }
  25% {
    transform: translate(40px, -60px) scale(1.2);
    opacity: 0.6;
  }
  50% {
    transform: translate(-30px, -100px) scale(0.8);
    opacity: 0.5;
  }
  75% {
    transform: translate(60px, -40px) scale(1.1);
    opacity: 0.7;
  }
}

@keyframes bubble2 {
  0%, 100% {
    transform: translate(0, 0) scale(1);
    opacity: 0.3;
  }
  33% {
    transform: translate(-50px, 50px) scale(1.3);
    opacity: 0.5;
  }
  66% {
    transform: translate(30px, -30px) scale(0.9);
    opacity: 0.4;
  }
}

@keyframes bubble3 {
  0%, 100% {
    transform: translate(0, 0) scale(1);
    opacity: 0.35;
  }
  50% {
    transform: translate(-80px, 80px) scale(1.4);
    opacity: 0.6;
  }
}

@keyframes bubble4 {
  0%, 100% {
    transform: translate(0, 0) scale(1);
    opacity: 0.3;
  }
  50% {
    transform: translate(50px, -70px) scale(1.2);
    opacity: 0.5;
  }
}

@keyframes bubble5 {
  0%, 100% {
    transform: translate(-50%, -50%) scale(1) rotate(0deg);
    opacity: 0.2;
  }
  25% {
    transform: translate(-40%, -60%) scale(1.1) rotate(90deg);
    opacity: 0.3;
  }
  50% {
    transform: translate(-60%, -40%) scale(0.9) rotate(180deg);
    opacity: 0.25;
  }
  75% {
    transform: translate(-45%, -55%) scale(1.05) rotate(270deg);
    opacity: 0.3;
  }
}

@keyframes bubble6 {
  0%, 100% {
    transform: translate(0, 0) scale(1);
    opacity: 0.35;
  }
  33% {
    transform: translate(-40px, -50px) scale(1.15);
    opacity: 0.5;
  }
  66% {
    transform: translate(20px, 30px) scale(0.85);
    opacity: 0.4;
  }
}

.login-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  z-index: 1;
}

.login-panel {
  width: 100%;
  max-width: 1000px;
  height: 600px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  display: flex;
  overflow: hidden;
  position: relative;
}

/* 左侧欢迎区域 */
.welcome-section {
  flex: 1;
  background: linear-gradient(135deg, rgba(233, 187, 237, 0.6) 0%, rgba(206, 147, 216, 0.6) 100%);
  backdrop-filter: blur(10px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px 40px;
  position: relative;
  overflow: hidden;
  border-right: 1px solid rgba(255, 255, 255, 0.2);
}

.welcome-section::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.08) 1px, transparent 1px);
  background-size: 30px 30px;
  animation: float 20s linear infinite;
}

.welcome-section::after {
  content: '';
  position: absolute;
  top: 20%;
  left: 10%;
  width: 120px;
  height: 120px;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.15) 0%, transparent 70%);
  border-radius: 50%;
  animation: bubbleMove1 15s ease-in-out infinite;
  pointer-events: none;
}

@keyframes float {
  0% {
    transform: translate(0, 0) rotate(0deg);
  }
  100% {
    transform: translate(-50px, -50px) rotate(360deg);
  }
}

@keyframes bubbleMove1 {
  0%, 100% {
    transform: translate(0, 0) scale(1);
    opacity: 0.6;
  }
  50% {
    transform: translate(50px, -80px) scale(1.3);
    opacity: 0.9;
  }
}

.welcome-content {
  text-align: center;
  color: #4a148c;
  z-index: 1;
  position: relative;
}

.logo-container {
  margin-bottom: 30px;
}

.logo-img {
  width: 100px;
  height: 100px;
  border-radius: 20px;
  box-shadow: 0 10px 30px rgba(106, 27, 154, 0.2);
  background: white;
  padding: 10px;
}

.welcome-title {
  font-size: 36px;
  font-weight: bold;
  margin: 0 0 10px 0;
  color: #6a1b9a;
  text-shadow: 0 2px 8px rgba(255, 255, 255, 0.3);
}

.welcome-subtitle {
  font-size: 18px;
  margin: 0 0 30px 0;
  color: #7b1fa2;
  font-weight: 300;
  letter-spacing: 2px;
}

.welcome-desc {
  font-size: 16px;
  margin: 0 0 40px 0;
  color: #8e24aa;
  line-height: 1.6;
}

.features {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-top: 40px;
}

.feature-item {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 16px;
  padding: 12px 20px;
  background: rgba(255, 255, 255, 0.4);
  color: #6a1b9a;
  border-radius: 25px;
  backdrop-filter: blur(10px);
  transition: all 0.3s;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.feature-item:hover {
  background: rgba(255, 255, 255, 0.5);
  transform: translateX(5px);
  box-shadow: 0 4px 12px rgba(106, 27, 154, 0.2);
}

.feature-item i {
  font-size: 20px;
}

/* 右侧登录区域 */
.login-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px 50px;
  background: rgba(255, 255, 255, 0.98);
}

.login-content {
  width: 100%;
  max-width: 400px;
}

.login-title {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
  margin: 0 0 10px 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.login-subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0 0 40px 0;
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
}

.custom-input >>> .el-input__inner:focus {
  border-color: #667eea;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.1);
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

.login-button span {
  position: relative;
  z-index: 1;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-panel {
    flex-direction: column;
    height: auto;
    max-height: 90vh;
  }

  .welcome-section {
    padding: 40px 20px;
    min-height: 200px;
  }

  .welcome-title {
    font-size: 28px;
  }

  .features {
    flex-direction: row;
    flex-wrap: wrap;
    gap: 10px;
  }

  .feature-item {
    font-size: 14px;
    padding: 8px 15px;
  }

  .login-section {
    padding: 40px 30px;
  }

  .login-title {
    font-size: 24px;
  }
}
</style>
