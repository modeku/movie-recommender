<template>
  <div class="banner-container" @click="nextSlide">
    <!-- 轮播内容 -->
    <div class="banner" :class="`banner${currentIndex + 1}`">
      <div class="text-content">
        <h1>{{ banners[currentIndex].title }}</h1>
        <p>{{ banners[currentIndex].desc }}</p>
      </div>
    </div>

    <!-- 底部指示器 -->
    <div class="dots">
      <span 
        v-for="(_, i) in banners.length" 
        :key="i" 
        :class="{ active: i === currentIndex }"
        @click.stop="goToSlide(i)"
      ></span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const banners = [
  { title: "4万＋电影库随心看", desc: "用AI找到最对你胃口的好电影" },
  { title: "热门高分榜单", desc: "全网口碑好片一网打尽" },
  { title: "专属AI个性化推荐", desc: "记录观影偏好，越用越懂你" }
]

const currentIndex = ref(0)
let timer = null

// 自动播放
const autoPlay = () => {
  timer = setInterval(() => {
    nextSlide()
  }, 3000)
}

// 点击切换下一张
const nextSlide = () => {
  currentIndex.value = (currentIndex.value + 1) % banners.length
  clearInterval(timer)
  autoPlay()
}

// 点击圆点跳转
const goToSlide = (i) => {
  currentIndex.value = i
  clearInterval(timer)
  autoPlay()
}

onMounted(() => autoPlay())
onUnmounted(() => clearInterval(timer))
</script>

<style scoped>
.banner-container {
  position: relative;
  height: 300px;
  cursor: pointer;
  width: 100%;
  max-width: 100%;
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.banner {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  text-align: center;
}

.banner1{
  background: linear-gradient(120deg,#1a2980,#26d0ce);
}
.banner2{
  background: linear-gradient(120deg,#ff6b6b,#feca57);
}
/* AI智能专属 深空科技渐变 高级冷色调 完美适配AI推荐 */
.banner3{
  background: linear-gradient(120deg,#1e293b,#475569);
}

.text-content h1 {
  font-size: 32px;
  margin-bottom: 10px;
}
.text-content p {
  font-size: 16px;
  opacity: 0.95;
}

.dots {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 8px;
}
.dots span {
  width: 40px;
  height: 3px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 2px;
}
.dots span.active {
  background: white;
}
</style>