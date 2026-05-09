<template>
  <div class="search-page">
    <NavBar />
    <div class="container">
      <h2>搜索结果：{{ keyword }}</h2>

      <div class="sort-bar" v-if="movies.length > 0">
        <button @click="sortBy = 'default'">默认</button>
        <button @click="sortBy = 'year'">按年份</button>
      </div>

      <div v-if="loading" class="loading">加载中...</div>
      <div v-if="!loading && showMovies.length === 0" class="empty">暂无相关电影</div>

      <div class="movie-list">
        <div class="movie-item" v-for="m in showMovies" :key="m.movieId" @click="goDetail(m)">
          <div class="poster-wrap">
            <img 
              :src="`/poster/${m.tmdbId}.jpg`" 
              @error="m.noPoster = true"
              :class="{ hide: m.noPoster }"
            >
            <div v-if="m.noPoster" class="no-poster">暂无海报</div>
          </div>

          <div class="title">{{ m.title_x || m.title_y }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
defineOptions({ name: 'Search' })

import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import NavBar from '../components/NavBar.vue'

const route = useRoute()
const router = useRouter()

const keyword = ref('')
const movies = ref([])
const loading = ref(false)
const sortBy = ref('default')

watch(() => route.query.kw, () => {
  search()
})

const search = async () => {
  const kw = route.query.kw
  if (!kw) return
  
  keyword.value = kw
  loading.value = true

  try {
    const res = await axios.get('http://localhost:8080/search', {
      params: { kw }
    })
    movies.value = res.data
  } catch (err) {
    console.error('搜索失败', err)
  } finally {
    loading.value = false
  }
}

const showMovies = ref([])

watch([movies, sortBy], () => {
  let arr = [...movies.value]

  if (sortBy.value === 'year') {
    arr.sort((a, b) => {
      const dA = a.release_date || ''
      const dB = b.release_date || ''
      return new Date(dB) - new Date(dA)
    })
  }

  showMovies.value = arr
})

onMounted(() => {
  search()
})

const goDetail = (m) => {
  router.push(`/detail/${m.movieId}`)
}
</script>

<style scoped>
.search-page {
  padding-top: 80px;
  background: #0b1220;
  min-height: 100vh;
  color: white;
}
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}
.sort-bar {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
}
.sort-bar button {
  padding: 6px 12px;
  border: none;
  border-radius: 6px;
  background: #1b2a47;
  color: white;
  cursor: pointer;
}
.movie-list {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 15px;
}
.movie-item {
  cursor: pointer;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.poster-wrap {
  position: relative;
  width: 100%;
  height: 220px;
  border-radius: 8px;
  overflow: hidden;
}
.poster-wrap img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center;
}
.poster-wrap img.hide {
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

.title {
  margin-top: 8px;
  text-align: center;
  font-size: 14px;
}
.loading, .empty {
  text-align: center;
  padding: 30px;
  font-size: 16px;
}
</style>