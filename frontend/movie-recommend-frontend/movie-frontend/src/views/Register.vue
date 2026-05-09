<template>
  <div class="register-wrap">
    <div class="register-box">
      <div class="avatar-box">
        <img 
          :src="avatar" 
          alt="用户头像" 
          class="avatar"
          @click="triggerUpload"
        />
        <input 
          type="file" 
          ref="fileRef"
          accept="image/*"
          style="display: none"
          @change="onFileChange"
        />
        <div class="tip-text">点击更换头像</div>
      </div>

      <h2>账号注册</h2>
      <div class="input-item">
        <input v-model="username" placeholder="请设置用户名" />
      </div>
      <div class="input-item">
        <input v-model="password" type="password" placeholder="请设置密码" />
      </div>
      <div class="input-item">
        <input v-model="repPwd" type="password" placeholder="请再次输入密码" />
      </div>
      <button class="reg-btn" @click="register">立即注册</button>
      <div class="tip">
        已有账号？<span class="link" @click="$router.push('/login')">去登录</span>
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
const repPwd = ref('')
const fileRef = ref(null)
const avatar = ref('https://picsum.photos/id/64/120/120')

const triggerUpload = () => {
  fileRef.value.click()
}

const onFileChange = (e) => {
  const file = e.target.files[0]
  if(!file) return
  const reader = new FileReader()
  reader.readAsDataURL(file)
  reader.onload = () => {
    avatar.value = reader.result
    localStorage.setItem('userAvatar', reader.result)
  }
}

const register = async () => {
  if (!username.value || !password.value || !repPwd.value) {
    alert('请完整填写')
    return
  }
  if (password.value !== repPwd.value) {
    alert('两次密码不一致')
    return
  }

  try {
    const res = await axios.post('/api/user/register', {
      username: username.value,
      password: password.value
    })

    if (res.data) {
      alert('注册成功！请登录')
      router.push('/login')
    } else {
      alert('用户名已存在')
    }
  } catch (e) {
    alert('注册失败')
  }
}
</script>

<style scoped>
.register-wrap {
  min-height: 100vh;
  background: linear-gradient(135deg,#141e30,#243b55);
  display: flex;
  justify-content: center;
  align-items: center;
}
.register-box {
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
  cursor: pointer;
  transition: 0.3s;
}
.avatar:hover{
  border-color: #52c41a;
  transform: scale(1.05);
}
.tip-text{
  font-size: 12px;
  color: #ccc;
  margin-top: 6px;
}

h2 {
  text-align: center;
  color: #fff;
  margin-bottom: 30px;
}
.input-item {
  margin-bottom: 20px;
}
input {
  width: 100%;
  padding: 12px 15px;
  border-radius: 8px;
  border: none;
  background: rgba(255,255,255,0.12);
  color: #fff;
  outline: none;
}
input::placeholder {
  color: #ccc;
}
.reg-btn {
  width: 100%;
  padding: 12px;
  background: #52c41a;
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
}
.tip {
  text-align: center;
  margin-top: 20px;
  color: #ccc;
  font-size: 14px;
}
.link {
  color: #52c41a;
  cursor: pointer;
  margin-left: 5px;
}
</style>