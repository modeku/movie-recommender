<template>
  <div class="nav">
    <!-- 左侧：Logo + 菜单 -->
    <div class="nav-left">
      <div class="logo" @click="$router.push('/')">电影推荐系统</div>

      <div class="menu">
        <div class="item" @click="$router.push('/')">首页</div>
        <div class="item" @click="$router.push('/category')">电影分类</div>
        <div class="item" @click="$router.push('/airecommend')">AI个性化推荐</div>
      </div>
    </div>

    <div class="nav-right">
      <div class="search-box">
        <input type="text" placeholder="搜索电影..." v-model="keyword" @keyup.enter="doSearch" />
      </div>

      <div class="menu">
        <div v-if="!username" class="item" @click="$router.push('/login')">登录</div>
        <div v-if="!username" class="item" @click="$router.push('/register')">注册</div>

        <div v-if="username" class="user-info">
          <img class="nav-avatar" :src="avatar" alt="头像" @click="$router.push('/user')" />
          <span class="user-name" @click="$router.push('/user')">欢迎，{{ username }}</span>
        </div>
        <div v-if="username" class="item logout" @click="logout">退出登录</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const username = ref('')
const avatar = ref('https://picsum.photos/id/64/120/120')
const keyword = ref('')

// 初始化读取登录状态 
const updateLoginState = () => {
  username.value = sessionStorage.getItem('username') || ''
  const localAvatar = sessionStorage.getItem('userAvatar')
  avatar.value = localAvatar || 'https://picsum.photos/id/64/120/120'
}

onMounted(() => {
  updateLoginState()
})

// 监听路由变化（修复：接收停止函数）
const stopWatch = watch(() => router.currentRoute.value.path, () => {
  updateLoginState()
})

// 组件卸载时停止监听（关键修复）
onUnmounted(() => {
  stopWatch()
})

// 搜索
const doSearch = () => {
  if (!keyword.value.trim()) return
  router.push({
    path: '/search',
    query: { kw: keyword.value.trim() }
  })
  keyword.value = ''
}

// 退出登录 → 清空 sessionStorage
const logout = () => {
  sessionStorage.removeItem('userId')
  sessionStorage.removeItem('username')
  sessionStorage.removeItem('userAvatar')
  
  updateLoginState()
  alert('退出成功')
  router.push('/')
}
</script>

<style scoped>
.nav {
  height: 60px;
  background: #141e30;
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 30px;

  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 9999;
}

.nav-left {
  display: flex;
  align-items: center;
  gap: 40px;
}

.nav-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.search-box input {
  height: 34px;
  width: 220px;
  padding: 0 14px;
  border-radius: 17px;
  border: none;
  outline: none;
  font-size: 14px;
  background: #ffffff15;
  color: #fff;
}
.search-box input::placeholder {
  color: #aaa;
}

.logo {
  font-size: 20px;
  font-weight: bold;
  cursor: pointer;
}
.menu {
  display: flex;
  align-items: center;
  gap: 25px;
}
.item {
  cursor: pointer;
  font-size: 15px;
}
.item:hover {
  color: #52c41a;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
}
.nav-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid rgba(82, 196, 26, 0.4);
}
.user-name {
  color: #52c41a;
  font-weight: 500;
  font-size: 14px;
}
.logout {
  color: #ff4d4f;
}
</style>