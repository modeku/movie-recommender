<template>
  <div class="login-wrap">
    <div class="login-box">
      <div class="avatar-box">
        <img :src="defaultAvatar" alt="avatar" class="avatar" />
      </div>

      <h2>账号登录</h2>
      <div class="input-item">
        <input v-model="username" placeholder="请输入用户名" />
      </div>
      <div class="input-item">
        <input v-model="password" type="password" placeholder="请输入密码" />
      </div>
      <button class="login-btn" @click="login">立即登录</button>
      <div class="tip">
        没有账号？<span class="link" @click="$router.push('/register')">去注册</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()
const username = ref('')
const password = ref('')
const defaultAvatar = ref('https://picsum.photos/id/1005/120/120')

const login = async () => {
  if(!username.value || !password.value){
    alert('请输入账号和密码')
    return
  }

  try {
    const res = await axios.post('/api/user/login', {
      username: username.value,
      password: password.value
    })

    if (res.data && res.data.id) {
      sessionStorage.setItem("userId", res.data.id);
      sessionStorage.setItem("username", res.data.username);
      
      alert('登录成功')
      router.push('/')
    } else {
      alert('账号或密码错误')
    }
  } catch (e) {
    alert('账号或密码错误')
  }
}
</script>

<style scoped>
.login-wrap{
  min-height: 100vh;
  background: linear-gradient(135deg,#141e30,#243b55);
  display: flex;
  justify-content: center;
  align-items: center;
}
.login-box{
  width: 360px;
  padding: 40px 30px;
  background: rgba(255,255,255,0.08);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  border: 1px solid rgba(255,255,255,0.15);
}
.avatar-box{
  text-align: center;
  margin-bottom: 20px;
}
.avatar{
  width: 90px;
  height: 90px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid rgba(255,255,255,0.2);
}
h2{
  text-align: center;
  color: #fff;
  margin-bottom: 30px;
}
.input-item{
  margin-bottom: 20px;
}
input{
  width: 100%;
  padding: 12px 15px;
  border-radius: 8px;
  border: none;
  background: rgba(255,255,255,0.12);
  color: #fff;
  outline: none;
}
input::placeholder{
  color: #ccc;
}
.login-btn{
  width: 100%;
  padding: 12px;
  background: #52c41a;
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
}
.tip{
  text-align: center;
  margin-top: 20px;
  color: #ccc;
  font-size: 14px;
}
.link{
  color: #52c41a;
  cursor: pointer;
  margin-left: 5px;
}
</style>