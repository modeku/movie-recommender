<template>
  <div class="user-page">
    <div class="nav-wrap">
      <div class="nav-content">
        <div class="logo">电影推荐系统</div>
        <div class="nav-menu">
          <span @click="$router.push('/')">首页</span>
          <span class="active">个人中心</span>
        </div>
      </div>
    </div>

    <div class="main-container">
      <div class="user-info-block">
        <div class="avatar-box" @click="clickAvatar">
          <img :src="avatarSrc || defaultAvatar" class="avatar" />
          <div class="edit-tip">点击更换头像</div>
          <input
            ref="fileRef"
            type="file"
            accept="image/*"
            style="display: none"
            @change="onFileSelect"
          />
        </div>

        <div class="user-text">
          <h2>{{ username }}</h2>
          <p>欢迎来到个人中心，管理你的电影收藏</p>
        </div>
        <div class="btn-group">
          <button class="logout" @click="logout">退出登录</button>
        </div>
      </div>

      <div class="collect-block">
        <h2 class="block-title">我的收藏</h2>
        <div v-if="favoriteList.length === 0" class="empty-tip">
          暂无收藏影片，快去首页发现好电影吧
        </div>
        <div class="favorite-list" v-else>
          <div class="favorite-item" v-for="item in favoriteList" :key="item.movieId">
            <div class="item-main">
              <div class="movie-title">{{ item.title_x }}</div>
              <div class="movie-info">类型：{{ item.genres_x || '未分类' }}</div>
              <!-- 👇 我帮你加了格式化 -->
              <div class="collect-time">收藏时间：{{ formatTime(item.collectTime) }}</div>
            </div>
            <button class="detail-btn" @click="$router.push('/detail/' + item.movieId)">
              查看详细内容
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()
const username = ref('')
const userId = ref('')
const avatarSrc = ref('')
const favoriteList = ref([])
const fileRef = ref(null)
const defaultAvatar = 'https://picsum.photos/id/64/120/120'

// 👇 我帮你加的：格式化时间，去掉 T
const formatTime = (time) => {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 19)
}

// 点击头像
const clickAvatar = () => {
  fileRef.value.click()
}

// 上传头像
const onFileSelect = async (e) => {
  const file = e.target.files[0]
  if (!file) return

  avatarSrc.value = URL.createObjectURL(file)

  const formData = new FormData()
  formData.append('userId', userId.value)
  formData.append('avatarFile', file)

  try {
    const res = await axios.post('/api/user/uploadAvatar', formData)
    if (res.data) {
      avatarSrc.value = res.data
      sessionStorage.setItem('userAvatar', res.data)
      alert('✅ 头像上传成功！')
    }
  } catch (err) {
    alert('❌ 上传失败')
  }
}

// 页面加载
onMounted(async () => {
  username.value = sessionStorage.getItem('username') || ''
  userId.value = sessionStorage.getItem('userId') || ''

  if (userId.value) {
    try {
      const res = await axios.get('/api/user/getAvatar', {
        params: { userId: userId.value }
      })
      if (res.data) {
        avatarSrc.value = res.data
        sessionStorage.setItem('userAvatar', res.data)
      } else {
        avatarSrc.value = sessionStorage.getItem('userAvatar') || ''
      }
    } catch (e) {
      avatarSrc.value = sessionStorage.getItem('userAvatar') || ''
    }
  }

  await loadMyFavorites()
})

// 加载收藏列表
const loadMyFavorites = async () => {
  if (!userId.value) return
  const res = await axios.get('/api/favorite/myList', {
    params: { userId: userId.value }
  })
  favoriteList.value = res.data
}

// 退出登录
const logout = () => {
  sessionStorage.clear()
  alert('退出成功')
  router.push('/')
}
</script>

<style scoped>
.user-page {
  background-color: #0f1722;
  min-height: 100vh;
  color: #fff;
}
.nav-wrap {
  background-color: #182233;
  padding: 0 40px;
}
.nav-content {
  max-width: 1200px;
  margin: 0 auto;
  height: 70px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.logo {
  font-size: 20px;
  font-weight: bold;
  color: #fff;
}
.nav-menu {
  display: flex;
  gap: 35px;
}
.nav-menu span {
  color: #ccc;
  cursor: pointer;
  font-size: 15px;
}
.nav-menu span.active {
  color: #409eff;
}
.main-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
}
.user-info-block {
  background: #182233;
  border-radius: 12px;
  padding: 35px;
  display: flex;
  align-items: center;
  gap: 30px;
  margin-bottom: 40px;
}
.avatar-box .avatar {
  width: 110px;
  height: 110px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #409eff;
  cursor: pointer;
}
.edit-tip {
  font-size: 12px;
  color: #888;
  text-align: center;
  margin-top: 6px;
}
.user-text h2 {
  margin: 0;
  font-size: 24px;
}
.user-text p {
  color: #aaa;
  margin-top: 8px;
}
.btn-group {
  margin-left: auto;
}
.logout {
  width: 120px;
  height: 38px;
  border: none;
  border-radius: 6px;
  background: #f53f3f;
  color: #fff;
  cursor: pointer;
}
.collect-block .block-title {
  font-size: 22px;
  margin-bottom: 25px;
  border-left: 4px solid #409eff;
  padding-left: 12px;
}
.favorite-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.favorite-item {
  background: #182233;
  border-radius: 10px;
  padding: 20px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.movie-title {
  font-size: 18px;
  font-weight: bold;
  color: #fff;
}
.movie-info {
  font-size: 14px;
  color: #aaa;
}
.collect-time {
  font-size: 12px;
  color: #666;
}
.detail-btn {
  padding: 10px 18px;
  background: #409eff;
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}
.empty-tip {
  text-align: center;
  color: #666;
  padding: 80px 0;
}
</style>