<template>
  <div>
    <NavBar />
    <div class="container">

      <!-- 用户画像 -->
      <div class="user-profile">
        <h2>你的观影偏好</h2>

        <div class="tag-row" v-if="profile.genres.length > 0">
          <span class="label">类型</span>
          <span class="tag genre" v-for="g in profile.genres" :key="g">{{ g }}</span>
        </div>

        <div class="tag-row" v-if="profile.actors.length > 0">
          <span class="label">演员</span>
          <span class="tag actor" v-for="a in profile.actors" :key="a">{{ a }}</span>
        </div>

        <div class="tag-row" v-if="profile.directors.length > 0">
          <span class="label">导演</span>
          <span class="tag director" v-for="d in profile.directors" :key="d">{{ d }}</span>
        </div>

        <div class="tag-row" v-if="profile.searchKeywords.length > 0">
          <span class="label">你搜过</span>
          <span class="tag search" v-for="s in profile.searchKeywords" :key="s">{{ s }}</span>
        </div>

        <div class="empty-hint" v-if="!profile.genres.length && !profile.actors.length && !profile.directors.length && !profile.searchKeywords.length">
          还没有观影数据，多看几部电影，生成你的专属画像吧～
        </div>
      </div>

      <!-- 推荐列表：每个板块绑定不同的点击处理，传递推荐类型 -->
      <MovieList 
        title="个性推荐"
        :list="recommend"
        showMatchScore
        @clickMovie="(movie) => goDetailWithFeedback(movie, 'for_you')"
      />

      <MovieList 
        v-if="similar.length > 0"
        :title="`相似推荐《${lastMovieName}》`"
        :list="similar"
        showMatchScore
        @clickMovie="(movie) => goDetailWithFeedback(movie, 'similar')"
      />

      <MovieList 
        v-if="favoriteRec.length > 0"
        title="收藏推荐"
        :list="favoriteRec"
        showMatchScore
        @clickMovie="(movie) => goDetailWithFeedback(movie, 'favorite')"
      />

      <MovieList 
        title="高分热门"
        :list="hot"
        @clickMovie="(movie) => goDetailWithFeedback(movie, 'hot')"
      />

    </div>
  </div>
</template>

<script setup>
defineOptions({ name: 'AiRecommend' })

import { ref, onMounted, onActivated, nextTick } from 'vue'
import NavBar from '../components/NavBar.vue'
import MovieList from '../components/MovieList.vue'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()

const profile = ref({
  genres: [],
  actors: [],
  directors: [],
  searchKeywords: []
})

const recommend = ref([])
const similar = ref([])
const favoriteRec = ref([])
const hot = ref([])
const lastMovieName = ref('')

// 记录上次加载时使用的 userId，用于检测账号切换
const lastUserId = ref(null)

// ========== 数据加载函数 ==========
const loadRecommendData = async () => {
  try {
    const userId = sessionStorage.getItem("userId")
    if (!userId) {
      console.error("用户未登录")
      return
    }

    // 更新已加载的用户 ID
    lastUserId.value = userId

    console.log("===== 推荐页调试开始 =====")
    console.log("当前登录用户ID：", userId)
    console.log("当前登录用户名：", sessionStorage.getItem("username"))

    const res = await axios.get(`http://localhost:8080/api/recommend/user?userId=${userId}`)
    const data = res.data

    recommend.value = data.movies || []
    similar.value = data.similar || []
    hot.value = data.hot || []
    favoriteRec.value = data.favorite || []
    lastMovieName.value = data.lastMovieName || '热门电影'

    profile.value = {
      genres: data.profile || [],
      actors: data.actors || [],
      directors: data.directors || [],
      searchKeywords: data.searchKeywords || []
    }

    console.log("【为你推荐】真实匹配度：", recommend.value.map(m => ({
      电影名: m.title_x,
      匹配度: m.matchScore
    })))
  } catch (e) {
    console.error("加载推荐失败", e)
  }
}

// ========== 生命周期 ==========
onMounted(() => {
  loadRecommendData()
})

// keep-alive 激活时：检测用户是否切换
onActivated(() => {
  const currentUserId = sessionStorage.getItem("userId")
  if (currentUserId && currentUserId !== lastUserId.value) {
    // 用户已切换，重新加载数据
    loadRecommendData()
    // 滚动到顶部（新用户理应从头浏览）
    nextTick(() => window.scrollTo(0, 0))
  }
  // 如果是同一用户，不做任何操作，保留原界面和滚动位置
})

// ========== 点击电影跳转，并上报推荐点击反馈 ==========
const goDetailWithFeedback = (movie, recommendType) => {
  if (!movie || !movie.movieId) return

  const userId = sessionStorage.getItem('userId')
  if (userId && movie.matchScore != null) {
    // 发送点击反馈（静默发送，不阻塞跳转）
    axios.post('/api/recommend/feedback', null, {
      params: {
        userId: userId,
        movieId: movie.movieId,
        action: 'click',
        type: recommendType,   // for_you / similar / favorite / hot
        matchScore: movie.matchScore
      }
    }).catch(err => {
      // 失败时仅打印日志，不影响用户体验
      console.warn('反馈上报失败', err)
    })
  }

  router.push(`/detail/${movie.movieId}`)
}
</script>

<style scoped>
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 100px 20px 40px;
}

.user-profile {
  background: #fff;
  padding: 22px 26px;
  border-radius: 14px;
  margin-bottom: 32px;
  box-shadow: 0 3px 10px rgba(0,0,0,0.05);
}

.tag-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 12px;
  flex-wrap: wrap;
}

.label {
  font-size: 14px;
  font-weight: 500;
  color: #444;
  width: 50px;
}

.tag {
  padding: 5px 11px;
  border-radius: 15px;
  font-size: 13px;
  color: #fff;
  font-weight: 500;
}

.genre { background: #42b983; }
.actor { background: #3b82f6; }
.director { background: #8b5cf6; }
.search { background: #ef4444; }

.empty-hint {
  margin-top: 16px;
  font-size: 14px;
  color: #999;
}
</style>