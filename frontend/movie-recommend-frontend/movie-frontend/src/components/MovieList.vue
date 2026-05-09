<template>
  <div class="section" v-if="list.length > 0">
    <h3 class="section-title">{{ title }}</h3>
    <div class="grid">
      <div 
        class="card" 
        v-for="(item, idx) in list" 
        :key="idx" 
        @click="$emit('clickMovie', item)"
      >
        <div class="poster-box">
          <img 
            :src="`/poster/${item.tmdbId}.jpg`"
            @error="handlePosterError(item)"
            :class="{ hidden: item.noPoster }"
          />
          <div v-if="item.noPoster" class="placeholder">暂无海报</div>
        </div>

        <p class="title">{{ item.title_x || item.title_y }}</p>

        <p class="overview" v-if="item.overview">
          {{ item.overview.substring(0, 38) }}...
        </p>

        <p class="match-score" v-if="showMatchScore && item.matchScore != null">
          {{ (item.matchScore * 100).toFixed(2) }}% 匹配你的兴趣
        </p>

        <!-- 每部电影自己的推荐理由 -->
        <p class="reason" v-if="item.reason">
          {{ item.reason }}
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  title: {
    type: String,
    default: "电影推荐"
  },
  list: {
    type: Array,
    default: () => []
  },
  showMatchScore: {
    type: Boolean,
    default: false
  }
})

defineEmits(['clickMovie'])

const handlePosterError = (item) => {
  item.noPoster = true
}
</script>

<style scoped>
.section {
  margin-bottom: 44px;
}
.section-title {
  margin-bottom: 16px;
  font-size: 18px;
  font-weight: 600;
}

.grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 16px;
}

.card {
  cursor: pointer;
  min-width: 0;
}

.poster-box {
  position: relative;
  width: 100%;
  padding-top: 150%; /* 2:3 海报比例 */
  border-radius: 8px;
  overflow: hidden;
  background: #f0f0f0;
}

.poster-box img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center;
}

.poster-box img.hidden {
  display: none;
}

.placeholder {
  position: absolute;
  top: 0;
  left: 0;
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
  margin-top: 6px;
  font-size: 13px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.overview {
  font-size: 12px;
  color: #666;
  margin: 2px 0;
  line-height: 1.3;
}
.match-score {
  font-size: 11px;
  color: #42b983;
  font-weight: 500;
  margin: 2px 0;
}
.reason {
  font-size: 11px;
  color: #f59e0b;
  font-weight: 500;
  margin: 3px 0 0;
}
</style>