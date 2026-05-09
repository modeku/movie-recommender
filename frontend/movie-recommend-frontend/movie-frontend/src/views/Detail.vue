<template>
  <div class="detail-page">
    <div v-if="loading" class="loading-box">
      <div class="loading-text">正在加载精彩详情...</div>
    </div>

    <div v-else class="movie-container">
      <div class="bg-overlay"></div>
      <div class="main-card">
        <div class="poster-wrap">
          <img :src="`/poster/${movie.tmdbId}.jpg`" alt="电影海报" class="poster-img">
        </div>

        <div class="info-wrap">
          <h1 class="movie-title">{{ movie.title_y || movie.title_x }}</h1>

          <div class="meta-row">
            <span class="tag-item">{{ movie.release_date }}</span>
            <span class="dot">•</span>
            <span class="tag-item">{{ movie.runtime }} 分钟</span>
          </div>

          <div class="genres-row">
            <span class="genre-tag" v-for="(g,idx) in genreList" :key="idx">{{ g }}</span>
          </div>

          <div class="staff-row">
            <p><strong>导演：</strong>{{ movie.director }}</p>
            <p><strong>主演：</strong>{{ movie.actors }}</p>
          </div>

          <div class="intro-block">
            <h3 class="sub-title">剧情简介</h3>
            <p class="overview-text">{{ movie.overview }}</p>
          </div>

          <div class="btn-group">
            <button class="btn btn-back" @click="$router.back()">返回</button>
            <button class="btn btn-collect" @click="toggleFavorite">
              {{ isFavorited ? '已收藏' : '收藏电影' }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const movie = ref({})
const loading = ref(true)
const isFavorited = ref(false)

const genreList = computed(() => {
  if (!movie.value.genres_y) return []
  return movie.value.genres_y.split('|')
})

// ======================
// 获取电影详情
// ======================
const getMovieDetail = async () => {
  const movieId = route.params.id
  try {
    const res = await axios.get(`http://localhost:8080/movie/detail/${movieId}`)
    movie.value = res.data
  } catch (err) {
    console.error("详情页请求失败", err)
  } finally {
    loading.value = false
    checkFavorite()
  }
}

// ======================
// 本地浏览记录
// ======================
const recordViewHistory = (movieId) => {
  if (!movieId) return
  try {
    let history = JSON.parse(localStorage.getItem('viewHistory') || '[]')
    
    const index = history.findIndex(item => item.movieId == movieId)
    if (index !== -1) history.splice(index, 1)
    
    history.unshift({ movieId: movieId })
    
    if (history.length > 10) history = history.slice(0, 10)
    
    localStorage.setItem('viewHistory', JSON.stringify(history))
    console.log("已记录浏览电影：", movieId)
  } catch (e) {}
}

// ======================
// 上报浏览记录到后端（使用 sessionStorage）
// ======================
const recordBrowseToBackend = async (movieId) => {
  try {
    const userId = sessionStorage.getItem("userId")
    if (!userId) return
    await axios.post(`http://localhost:8080/api/recommend/browse?userId=${userId}&movieId=${movieId}`)
    console.log("已同步浏览记录到后端：电影ID = " + movieId + " 用户ID = " + userId)
  } catch (e) {
    console.error("上报浏览记录失败", e)
  }
}

// ======================
//检查收藏（sessionStorage）
// ======================
const checkFavorite = async () => {
  const userId = sessionStorage.getItem('userId')
  if (!userId || !movie.value.movieId) return
  try {
    const res = await axios.get(`http://localhost:8080/api/favorite/check?userId=${userId}&movieId=${movie.value.movieId}`)
    isFavorited.value = res.data
  } catch (e) {}
}

// ======================
// 收藏/取消收藏（sessionStorage）
// ======================
const toggleFavorite = async () => {
  const userId = sessionStorage.getItem('userId')
  if (!userId) {
    if (confirm("请先登录！是否前往登录页？")) router.push("/login")
    return
  }
  try {
    const res = await axios.post(`http://localhost:8080/api/favorite/add`, {
      userId: Number(userId),
      movieId: movie.value.movieId
    })
    isFavorited.value = res.data
    alert(isFavorited.value ? "收藏成功！" : "已取消收藏")
  } catch (e) {
    alert("操作失败，请重试")
  }
}

onMounted(() => {
  getMovieDetail()
  
  setTimeout(async () => {
    if (movie.value?.movieId) {
      recordViewHistory(movie.value.movieId)
      await recordBrowseToBackend(movie.value.movieId)
    }
  }, 800)
})
</script>

<style scoped>
.detail-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #141e30 0%, #243b55 100%);
  padding: 60px 20px;
  color: #fff;
}

.loading-box {
  text-align: center;
  padding: 120px 0;
}
.loading-text {
  font-size: 18px;
  opacity: 0.8;
}

.bg-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 60vh;
  background: radial-gradient(circle at top, rgba(255,255,255,0.1) 0%, transparent 70%);
  pointer-events: none;
  z-index: 0;
}

.main-card {
  max-width: 1100px;
  margin: 0 auto;
  position: relative;
  z-index: 2;
  display: flex;
  gap: 50px;
  background: rgba(255,255,255,0.06);
  backdrop-filter: blur(12px);
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 8px 32px rgba(0,0,0,0.35);
  border: 1px solid rgba(255,255,255,0.12);
}

.poster-wrap .poster-img {
  width: 320px;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.5);
  transition: transform 0.3s ease;
}
.poster-wrap .poster-img:hover {
  transform: scale(1.03);
}

.info-wrap {
  flex: 1;
  padding-top: 10px;
}
.movie-title {
  font-size: 36px;
  font-weight: 700;
  margin: 0 0 16px;
  letter-spacing: 1px;
}

.meta-row {
  font-size: 16px;
  opacity: 0.8;
  margin-bottom: 20px;
}
.dot {
  margin: 0 10px;
}

.genres-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 24px;
}
.genre-tag {
  padding: 5px 14px;
  background: rgba(82, 196, 26, 0.25);
  color: #52c41a;
  border-radius: 20px;
  font-size: 14px;
  border: 1px solid rgba(82, 196, 26, 0.35);
}

.staff-row p {
  margin: 8px 0;
  font-size: 15px;
  opacity: 0.9;
  line-height: 1.6;
}

.intro-block {
  margin: 30px 0;
}
.sub-title {
  font-size: 20px;
  margin-bottom: 12px;
  font-weight: 600;
}
.overview-text {
  line-height: 1.9;
  opacity: 0.85;
  font-size: 15px;
  text-align: justify;
}

.btn-group {
  display: flex;
  gap: 15px;
  margin-top: 35px;
}
.btn {
  padding: 11px 28px;
  border-radius: 8px;
  border: none;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.25s;
}
.btn-back {
  background: rgba(255,255,255,0.15);
  color: #fff;
}
.btn-back:hover {
  background: rgba(255,255,255,0.25);
}
.btn-collect {
  background: #ff4d4f;
  color: white;
}
.btn-collect:hover {
  background: #cf1322;
  transform: translateY(-2px);
}

@media (max-width: 900px) {
  .main-card {
    flex-direction: column;
    gap: 30px;
    padding: 25px;
  }
  .poster-wrap {
    text-align: center;
  }
  .poster-wrap .poster-img {
    width: 260px;
  }
}
</style>