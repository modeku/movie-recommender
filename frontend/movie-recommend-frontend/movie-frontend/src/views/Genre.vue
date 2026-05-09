<template>
  <div>
    <NavBar />

    <div class="genre-page">
      <!-- 顶部分类 -->
      <div class="top-genre-tabs">
        <span 
          class="tab-item"
          :class="{ active: currentGenre === item }"
          v-for="item in genreList" 
          :key="item"
          @click="switchGenre(item)"
        >
          {{ item }}
        </span>
      </div>

      <!-- 电影列表 → 直接展示全部 -->
      <div class="section-header">
        <h3 class="section-title">{{ currentGenre }} 影片</h3>
      </div>

      <div class="movie-grid">
        <div 
          class="movie-card"
          v-for="movie in movieList"
          :key="movie.movieId"
          @click="toDetail(movie.movieId)"
        >
          <div class="poster-box">
            <img 
              :src="`/poster/${movie.tmdbId}.jpg`" 
              alt="海报"
              @error="movie.hasPoster = false"
              :class="{ hide: !movie.hasPoster }"
            />
            <div v-if="!movie.hasPoster" class="no-poster">暂无海报</div>
          </div>
          <div class="info">
            <p class="title">{{ movie.title_x || movie.title_y }}</p>
            <div class="star-rating">
              <span class="star full" v-for="i in starInfo(movie.score).full"></span>
              <span class="star half" v-if="starInfo(movie.score).hasHalf"></span>
              <span class="star empty" v-for="i in starInfo(movie.score).empty"></span>
              <span class="score">{{ movie.score }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
defineOptions({ name: 'Genre' })

import { ref, onMounted, watch } from 'vue'
import axios from 'axios'
import { useRouter, useRoute } from 'vue-router'
import NavBar from '../components/NavBar.vue'

const router = useRouter()
const route = useRoute()

const currentGenre = ref('Drama')
const movieList = ref([])

const genreList = ref([
  'Drama','Comedy','Documentary','Horror','Thriller',
  'Crime','Animation','Action','Romance','Science Fiction','Adventure','War'
])

// 星级计算
const starInfo = (score) => {
  const num = Number(score) || 0
  const full = Math.floor(num)
  const hasHalf = num % 1 >= 0.5
  const empty = 5 - full - (hasHalf ? 1 : 0)
  return { full, hasHalf, empty }
}

// 切换分类
const switchGenre = async (genre) => {
  currentGenre.value = genre
  router.replace({ query: { g: genre } })
  try {
    const { data } = await axios.get(`http://localhost:8080/genre/all/${genre}`)
    movieList.value = data.map(m => ({
      ...m, 
      hasPoster: true, 
      score: (Number(m.score) || 3.5).toFixed(1)
    }))
  } catch (e) {
    movieList.value = []
  }
}

// 跳转详情
const toDetail = (id) => {
  router.push(`/detail/${id}`)
}

// 初始化
onMounted(() => {
  const g = route.query.g
  if (g && genreList.value.includes(g)) {
    currentGenre.value = g
  }
  switchGenre(currentGenre.value)
})

watch(() => route.query.g, (newG) => {
  if (newG && newG !== currentGenre.value) {
    switchGenre(newG)
  }
})
</script>

<style scoped>
.genre-page {
  max-width: 1400px;
  margin: 0 auto;
  padding: 30px 20px;
  padding-top: 90px;
}

.top-genre-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 25px;
  padding-bottom: 12px;
  border-bottom: 1px solid #eee;
}
.tab-item {
  padding: 6px 16px;
  border-radius: 20px;
  color: #666;
  font-size: 14px;
  cursor: pointer;
  transition: 0.25s;
}
.tab-item:hover { color: #1677ff; }
.tab-item.active {
  background: #1677ff;
  color: #fff;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
}
.section-title {
  font-size: 20px;
  font-weight: 600;
  margin: 0;
}

.movie-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 16px;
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
  width: 100%;
  height: 220px;
  position: relative;
  background: #f0f2f5;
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
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: #999;
  background: #e8e8e8;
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
  width: 10px;height: 10px;
  background: #faad14;
  clip-path: polygon(50% 0%, 61% 35%, 98% 35%, 68% 57%, 79% 91%, 50% 70%, 21% 91%, 32% 57%, 2% 35%, 39% 35%);
}
.star.half {
  width: 10px;height: 10px;
  background: linear-gradient(90deg, #faad14 50%, #ccc 50%);
  clip-path: polygon(50% 0%, 61% 35%, 98% 35%, 68% 57%, 79% 91%, 50% 70%, 21% 91%, 32% 57%, 2% 35%, 39% 35%);
}
.star.empty {
  width: 10px;height: 10px;
  background: #ccc;
  clip-path: polygon(50% 0%, 61% 35%, 98% 35%, 68% 57%, 79% 91%, 50% 70%, 21% 91%, 32% 57%, 2% 35%, 39% 35%);
}
.score {
  margin-left: 6px;
  color: #666;
  font-size: 12px;
}

@media (max-width: 1200px) {
  .movie-grid {
    grid-template-columns: repeat(6, 1fr);
  }
}
</style>