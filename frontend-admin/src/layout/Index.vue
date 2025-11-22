<template>
  <el-container>
    <el-aside width="200px">
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/dashboard">
          <i class="el-icon-s-home"></i>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item index="/banner">
          <i class="el-icon-picture"></i>
          <span>轮播图管理</span>
        </el-menu-item>
        <el-menu-item index="/news">
          <i class="el-icon-document"></i>
          <span>新闻管理</span>
        </el-menu-item>
        <el-menu-item index="/notice">
          <i class="el-icon-bell"></i>
          <span>公告管理</span>
        </el-menu-item>
        <el-menu-item index="/user">
          <i class="el-icon-user"></i>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/sport-type">
          <i class="el-icon-basketball"></i>
          <span>运动类型管理</span>
        </el-menu-item>
        <el-menu-item index="/sport-record">
          <i class="el-icon-document-checked"></i>
          <span>打卡记录管理</span>
        </el-menu-item>
        <el-menu-item index="/points">
          <i class="el-icon-trophy"></i>
          <span>积分排行管理</span>
        </el-menu-item>
        <el-menu-item index="/level-rule">
          <i class="el-icon-star-on"></i>
          <span>等级管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header>
        <div class="header-content">
          <div class="header-title">
            <h2>运动打卡系统 - 管理后台</h2>
          </div>
          <div class="header-right">
            <el-button type="text" @click="goToProfile">个人中心</el-button>
            <span>{{ userInfo.nickname || userInfo.username || '管理员' }}</span>
            <el-button type="text" @click="logout">退出</el-button>
          </div>
        </div>
      </el-header>
      <el-main>
        <router-view/>
      </el-main>
    </el-container>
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
    goToProfile() {
      if (this.$route.path !== '/profile') {
        this.$router.push('/profile').catch(err => {
          // 忽略重复导航错误
          if (err.name !== 'NavigationDuplicated') {
            console.error(err)
          }
        })
      }
    },
    logout() {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
.el-container {
  height: 100vh;
}
.el-aside {
  background-color: #304156;
}
.el-header {
  background-color: #fff;
  display: flex;
  align-items: center;
  border-bottom: 1px solid #e6e6e6;
  padding: 0 20px;
}
.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}
.header-title {
  flex: 1;
}
.header-title h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 500;
  color: #303133;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}
</style>

