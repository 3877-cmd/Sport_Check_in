<template>
  <el-container>
    <el-header>
      <div class="header-content">
        <div class="logo">运动打卡系统</div>
        <el-menu
          :default-active="activeMenu"
          mode="horizontal"
          router
          class="header-menu"
        >
          <el-menu-item index="/home">首页</el-menu-item>
          <el-menu-item index="/checkin">运动打卡</el-menu-item>
          <el-menu-item index="/records">打卡记录</el-menu-item>
          <el-menu-item index="/challenge">好友挑战</el-menu-item>
          <el-menu-item index="/ranking">积分排行</el-menu-item>
          <el-menu-item index="/statistics">数据统计</el-menu-item>
          <el-menu-item index="/community">运动社区</el-menu-item>
          <el-menu-item index="/friends">好友管理</el-menu-item>
          <el-menu-item index="/news">新闻中心</el-menu-item>
          <el-menu-item index="/notice">公告中心</el-menu-item>
        </el-menu>
        <div class="user-info">
          <el-dropdown @command="handleCommand">
            <span class="user-dropdown">
              <i class="el-icon-user-solid"></i>
              {{ userInfo.nickname || userInfo.username }}
              <i class="el-icon-arrow-down el-icon--right"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="profile">
                <i class="el-icon-user"></i> 个人中心
              </el-dropdown-item>
              <el-dropdown-item command="logout" divided>
                <i class="el-icon-switch-button"></i> 退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </div>
    </el-header>
    <el-main>
      <router-view/>
    </el-main>
  </el-container>
</template>

<script>
export default {
  name: 'Layout',
  data() {
    return {
      userInfo: {}
    }
  },
  computed: {
    activeMenu() {
      return this.$route.path
    }
  },
  mounted() {
    const user = localStorage.getItem('user')
    if (user) {
      this.userInfo = JSON.parse(user)
    }
  },
  methods: {
    handleCommand(command) {
      if (command === 'logout') {
        this.logout()
      } else if (command === 'profile') {
        // 检查是否已经在个人中心页面，避免重复导航
        if (this.$route.path !== '/profile') {
          this.$router.push('/profile').catch(err => {
            // 忽略重复导航错误
            if (err.name !== 'NavigationDuplicated') {
              console.error(err)
            }
          })
        }
      }
    },
    logout() {
      this.$confirm('确定要退出登录吗？', '提示', {
        type: 'warning'
      }).then(() => {
        localStorage.removeItem('token')
        localStorage.removeItem('user')
        this.$router.push('/login')
        this.$message.success('已退出登录')
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.el-container {
  min-height: 100vh;
}
.el-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  background-color: #409EFF;
  color: #fff;
  padding: 0;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}
.el-main {
  margin-top: 60px;
  padding: 20px;
}
.header-content {
  display: flex;
  align-items: center;
  height: 100%;
  padding: 0 20px;
}
.logo {
  font-size: 20px;
  font-weight: bold;
  margin-right: 40px;
}
.header-menu {
  flex: 1;
  background-color: transparent;
  border-bottom: none;
}
.header-menu .el-menu-item {
  color: #fff;
}
.header-menu .el-menu-item:hover,
.header-menu .el-menu-item.is-active {
  background-color: rgba(255, 255, 255, 0.1);
  color: #fff;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 20px;
}
.user-dropdown {
  cursor: pointer;
  color: #fff;
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 5px 10px;
  border-radius: 4px;
  transition: background-color 0.3s;
}
.user-dropdown:hover {
  background-color: rgba(255, 255, 255, 0.1);
}
</style>

