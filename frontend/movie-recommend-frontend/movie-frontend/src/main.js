import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import axios from 'axios'

// 全局配置后端地址
axios.defaults.baseURL = 'http://localhost:8080/'
axios.defaults.withCredentials = true

const app = createApp(App)

// 全局挂载 axios
app.config.globalProperties.$axios = axios
app.use(router)

app.mount('#app')