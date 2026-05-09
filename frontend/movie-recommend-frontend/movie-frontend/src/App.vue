<template>
  <div id="app">
    <router-view v-slot="{ Component }">
      <keep-alive :include="cachedViews">
        <component :is="Component" />
      </keep-alive>
    </router-view>
  </div>
</template>

<script setup>
import { ref } from 'vue'

// 需要缓存的页面组件 name（必须和组件内定义的 name 完全一致）
const cachedViews = ref(['Home', 'CategoryHome', 'Genre', 'Search', 'AiRecommend'])
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
html,
body,
#app {
  width: 100%;
  margin: 0;
  padding: 0;
}
</style>