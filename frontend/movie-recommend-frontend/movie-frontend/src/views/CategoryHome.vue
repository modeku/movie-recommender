<template>
  <div>
    <NavBar />
    <div class="container">
      <div class="page-header">
        <h2>电影分类</h2>
        <button class="all-btn" @click="goToAllGenre">全部电影</button>
      </div>

      <div class="section">
        <div class="section-header">
          <h3>肾上腺素拉满 | 动作大片</h3>
          <span class="more" @click="goGenre('Action')">查看全部</span>
        </div>
        <div class="movie-grid">
          <div class="movie-card" v-for="item in actionList" :key="item.movieId" @click="goDetail(item)">
            <div class="poster-box">
              <img 
                :src="`/poster/${item.tmdbId}.jpg`" 
                alt="" 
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

      <div class="section">
        <div class="section-header">
          <h3>奔赴奇幻世界 | 冒险旅程</h3>
          <span class="more" @click="goGenre('Adventure')">查看全部</span>
        </div>
        <div class="movie-grid">
          <div class="movie-card" v-for="item in adventureList" :key="item.movieId" @click="goDetail(item)">
            <div class="poster-box">
              <img 
                :src="`/poster/${item.tmdbId}.jpg`" 
                alt="" 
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

      <div class="section">
        <div class="section-header">
          <h3>治愈所有不开心 | 动画时光</h3>
          <span class="more" @click="goGenre('Animation')">查看全部</span>
        </div>
        <div class="movie-grid">
          <div class="movie-card" v-for="item in animationList" :key="item.movieId" @click="goDetail(item)">
            <div class="poster-box">
              <img 
                :src="`/poster/${item.tmdbId}.jpg`" 
                alt="" 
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

      <div class="section">
        <div class="section-header">
          <h3>快乐无限续杯 | 爆笑喜剧专场</h3>
          <span class="more" @click="goGenre('Comedy')">查看全部</span>
        </div>
        <div class="movie-grid">
          <div class="movie-card" v-for="item in comedyList" :key="item.movieId" @click="goDetail(item)">
            <div class="poster-box">
              <img 
                :src="`/poster/${item.tmdbId}.jpg`" 
                alt="" 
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

      <div class="section">
        <div class="section-header">
          <h3>全程高能反转 | 犯罪悬疑档案</h3>
          <span class="more" @click="goGenre('Crime')">查看全部</span>
        </div>
        <div class="movie-grid">
          <div class="movie-card" v-for="item in crimeList" :key="item.movieId" @click="goDetail(item)">
            <div class="poster-box">
              <img 
                :src="`/poster/${item.tmdbId}.jpg`" 
                alt="" 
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

      <div class="section">
        <div class="section-header">
          <h3>直戳内心深处 | 高分剧情精选</h3>
          <span class="more" @click="goGenre('Drama')">查看全部</span>
        </div>
        <div class="movie-grid">
          <div class="movie-card" v-for="item in dramaList" :key="item.movieId" @click="goDetail(item)">
            <div class="poster-box">
              <img 
                :src="`/poster/${item.tmdbId}.jpg`" 
                alt="" 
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

      <div class="section">
        <div class="section-header">
          <h3>心动信号满格 | 浪漫爱情</h3>
          <span class="more" @click="goGenre('Romance')">查看全部</span>
        </div>
        <div class="movie-grid">
          <div class="movie-card" v-for="item in romanceList" :key="item.movieId" @click="goDetail(item)">
            <div class="poster-box">
              <img 
                :src="`/poster/${item.tmdbId}.jpg`" 
                alt="" 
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

      <div class="section">
        <div class="section-header">
          <h3>星际，硬核科幻</h3>
          <span class="more" @click="goGenre('Sci-Fi')">查看全部</span>
        </div>
        <div class="movie-grid">
          <div class="movie-card" v-for="item in scifiList" :key="item.movieId" @click="goDetail(item)">
            <div class="poster-box">
              <img 
                :src="`/poster/${item.tmdbId}.jpg`" 
                alt="" 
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

      <div class="section">
        <div class="section-header">
          <h3>恐怖 | 深夜惊悚</h3>
          <span class="more" @click="goGenre('Thriller')">查看全部</span>
        </div>
        <div class="movie-grid">
          <div class="movie-card" v-for="item in thrillerList" :key="item.movieId" @click="goDetail(item)">
            <div class="poster-box">
              <img 
                :src="`/poster/${item.tmdbId}.jpg`" 
                alt="" 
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

      <div class="section">
        <div class="section-header">
          <h3>英雄永不落幕 | 战争史诗典藏</h3>
          <span class="more" @click="goGenre('War')">查看全部</span>
        </div>
        <div class="movie-grid">
          <div class="movie-card" v-for="item in warList" :key="item.movieId" @click="goDetail(item)">
            <div class="poster-box">
              <img 
                :src="`/poster/${item.tmdbId}.jpg`" 
                alt="" 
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
  </div>
</template>

<script setup>
defineOptions({ name: 'CategoryHome' })

import { ref, onMounted } from 'vue'
import NavBar from '../components/NavBar.vue'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()

// 分类列表
const actionList = ref([])
const adventureList = ref([])
const animationList = ref([])
const comedyList = ref([])
const crimeList = ref([])
const dramaList = ref([])
const romanceList = ref([])
const scifiList = ref([])
const thrillerList = ref([])
const warList = ref([])

// 全局原始数据缓存
let rawData = {}
const isLogin = !!localStorage.getItem('username')

// 每日随机种子
const getDaySeed = () => new Date().toISOString().slice(0,10)
const seededShuffle = (arr, seedStr) => {
  let seed = 0
  for(let i=0; i<seedStr.length; i++) {
    seed = (seed << 5) - seed + seedStr.charCodeAt(i)
    seed |= 0
  }
  const a = [...arr]
  for (let i = a.length - 1; i > 0; i--) {
    seed = (seed * 9301 + 49297) % 233280
    const r = seed / 233280
    const j = Math.floor(r * (i + 1))
    ;[a[i], a[j]] = [a[j], a[i]]
  }
  return a
}

// 每日固定池 + 登录千人千面
const getDailyList = (origin) => {
  const dayFixed = seededShuffle(origin, getDaySeed())
  if(!isLogin) return dayFixed
  return [...dayFixed].sort(() => Math.random() - 0.5)
}

const unique = arr => [...new Map(arr.map(i => [i.movieId, i])).values()]

// ========== 核心：只首次进入加载一次，和首页完全一致 ==========
const loadAll = async () => {
  if(Object.keys(rawData).length > 0){
    applyData()
    return
  }
  const map = [
    ['action', '/api/special/action'],
    ['adventure', '/api/special/adventure'],
    ['animation', '/api/special/animation'],
    ['comedy', '/api/special/comedy'],
    ['crime', '/api/special/crime'],
    ['drama', '/api/special/drama'],
    ['romance', '/api/special/romance'],
    ['scifi', '/api/special/sci-fi'],
    ['thriller', '/api/special/thriller-horror'],
    ['war', '/api/special/war'],
  ]
  for (const [key, url] of map) {
    try {
      const { data } = await axios.get(url)
      rawData[key] = unique(data || [])
    } catch (e) {
      rawData[key] = []
    }
  }
  applyData()
}

const applyData = () => {
  actionList.value = getDailyList(rawData.action).slice(0,6)
  adventureList.value = getDailyList(rawData.adventure).slice(0,6)
  animationList.value = getDailyList(rawData.animation).slice(0,6)
  comedyList.value = getDailyList(rawData.comedy).slice(0,6)
  crimeList.value = getDailyList(rawData.crime).slice(0,6)
  dramaList.value = getDailyList(rawData.drama).slice(0,6)
  romanceList.value = getDailyList(rawData.romance).slice(0,6)
  scifiList.value = getDailyList(rawData.scifi).slice(0,6)
  thrillerList.value = getDailyList(rawData.thriller).slice(0,6)
  warList.value = getDailyList(rawData.war).slice(0,6)
}

// 只挂载时执行一次
onMounted(() => {
  if (actionList.value.length > 0) return
  loadAll()
})

// 跳转
const goToAllGenre = () => router.push('/genre')
const goGenre = (g) => router.push(`/genre?g=${g}`)

// 详情+浏览记录
const goDetail = (movie) => {
  if (!movie || !movie.movieId) return
  try {
    let history = JSON.parse(localStorage.getItem('viewHistory') || '[]')
    history = history.filter(h => h.movieId !== movie.movieId)
    history.unshift({
      movieId: movie.movieId,
      title: movie.title_x || movie.title_y,
      tmdbId: movie.tmdbId,
      viewTime: new Date().toISOString()
    })
    if (history.length > 50) history = history.slice(0, 50)
    localStorage.setItem('viewHistory', JSON.stringify(history))
  } catch (e) {}
  router.push(`/detail/${movie.movieId}`)
}

// 星级
const starInfo = (score) => {
  const num = Number(score) || 0
  const full = Math.floor(num)
  const hasHalf = num % 1 >= 0.5
  const empty = 5 - full - (hasHalf ? 1 : 0)
  return { full, hasHalf, empty }
}
</script>

<style scoped>
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
  padding-top: 90px;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}
.all-btn {
  padding: 8px 18px;
  background: #1890ff;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}
.all-btn:hover {
  background: #0969c6;
}
.section {
  margin-bottom: 40px;
}
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}
.section-header h3 {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
}
.more {
  color: #1890ff;
  cursor: pointer;
  font-size: 14px;
}
.more:hover {
  color: #0969c6;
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