<template>
  <div>
    <NavBar />
    <Banner />

    <div class="container">
      <div class="page-header">
        <h2>高分推荐</h2>
        <button class="refresh-btn" @click="loadRandomMovies">换一批</button>
      </div>

      <div class="movie-grid">
        <div 
          class="movie-card" 
          v-for="item in movieList" 
          :key="item.movieId" 
          @click="goDetail(item)"
        >
          <div class="poster-box">
            <img 
              :src="`/poster/${item.tmdbId}.jpg`" 
              alt="海报" 
              @error="item.noPoster = true"
              :class="{ hide: item.noPoster }"
            />
            <div v-if="item.noPoster" class="no-poster">暂无海报</div>
          </div>

          <div class="info">
            <p class="title">{{ item.title_x || item.title_y }}</p>
            <div class="star-rating">
              <span class="star full" v-for="i in starInfo(item.score).full"></span>
              <span class="star half" v-if="starInfo(item.score).hasHalf"></span>
              <span class="star empty" v-for="i in starInfo(item.score).empty"></span>
              <span class="score">{{ item.score }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
defineOptions({ name: 'Home' })

import { ref, onMounted } from 'vue'
import NavBar from '../components/NavBar.vue'
import Banner from '../components/Banner.vue'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()
const movieList = ref([])

const userId = ref(sessionStorage.getItem("userId"))
const isLoggedIn = ref(!!userId.value)

onMounted(() => {
  loadHomeMovies()
})

const loadHomeMovies = async () => {
  try {
    const res = await axios.get('http://localhost:8080/api/home/movies')
    movieList.value = res.data.map(m => ({
      ...m,
      score: (3.2 + Math.random() * 1.8).toFixed(1)
    }))
  } catch (e) {
    console.error('加载失败', e)
  }
}

const loadRandomMovies = async () => {
  try {
    const res = await axios.get('http://localhost:8080/api/home/random')
    movieList.value = res.data.map(m => ({
      ...m,
      score: (3.2 + Math.random() * 1.8).toFixed(1)
    }))
  } catch (e) {
    console.error('换一批失败', e)
  }
}

const starInfo = (score) => {
  const num = Number(score) || 0
  const full = Math.floor(num)
  const hasHalf = num % 1 >= 0.5
  const empty = 5 - full - (hasHalf ? 1 : 0)
  return { full, hasHalf, empty }
}

const goDetail = (movie) => {
  if (!movie || !movie.movieId) return
  router.push(`/detail/${movie.movieId}`)
}
</script>

<style scoped>
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
  padding-top: 30px; /* 修复间距 */
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
}
.refresh-btn {
  padding: 6px 16px;
  background: #52c41a;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}
.refresh-btn:hover {
  background: #389e0d;
}
.movie-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 20px;
}
.movie-card {
  background: white;
  border-radius: 6px;
  overflow: hidden;
  box-shadow: 0 2px 8px #00000018;
  cursor: pointer;
  transition: 0.2s;
}
.movie-card:hover {
  transform: translateY(-5px);
}

.poster-box {
  position: relative;
  width: 100%;
  height: 220px;
}
.poster-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.poster-box img.hide {
  display: none;
}
.no-poster {
  width: 100%;
  height: 100%;
  background: #e5e7eb;
  color: #999;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
}

.info {
  padding: 8px;
}
.title {
  font-size: 13px;
  margin: 4px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.star-rating {
  display: flex;
  align-items: center;
  font-size: 12px;
  gap: 2px;
}
.star.full {
  width: 10px;
  height: 10px;
  background: #faad14;
  clip-path: polygon(50% 0%, 61% 35%, 98% 35%, 68% 57%, 79% 91%, 50% 70%, 21% 91%, 32% 57%, 2% 35%, 39% 35%);
}
.star.half {
  width: 10px;
  height: 10px;
  background: linear-gradient(90deg, #faad14 50%, #ccc 50%);
  clip-path: polygon(50% 0%, 61% 35%, 98% 35%, 68% 57%, 79% 91%, 50% 70%, 21% 91%, 32% 57%, 2% 35%, 39% 35%);
}
.star.empty {
  width: 10px;
  height: 10px;
  background: #ccc;
  clip-path: polygon(50% 0%, 61% 35%, 98% 35%, 68% 57%, 79% 91%, 50% 70%, 21% 91%, 32% 57%, 2% 35%, 39% 35%);
}
.score {
  margin-left: 6px;
  color: #666;
  font-size: 12px;
}
</style>