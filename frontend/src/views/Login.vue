<template>
  <div class="page center" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
    <div class="card" style="width: 920px; display:flex; gap:32px; align-items:stretch;">
      <div style="flex:1; background: linear-gradient(45deg, #f093fb 0%, #f5576c 100%); border-radius:12px; display:flex; align-items:center; justify-content:center; color:white; font-size:24px; font-weight:600;">🏠<br>智能家居</div>
      <div style="flex:1; display:flex; flex-direction:column; justify-content:center; gap:16px;">
        <div class="title">欢迎登录</div>
        <div class="subtitle">智能家居管理系统</div>
        <form @submit.prevent="onSubmit" style="display:grid; gap:12px; margin-top:8px;">
          <input v-model="form.username" placeholder="用户名" class="input" required />
          <input v-model="form.password" placeholder="密码" class="input" type="password" required />
          <div style="display:flex; gap:8px; align-items:center;">
            <input v-model="form.captchaCode" placeholder="验证码" class="input" style="flex:1" required />
            <div class="captcha" @click="fetchCaptcha">{{ captcha.code || '获取验证码' }}</div>
          </div>
          <button class="btn-primary" type="submit">登录</button>
          <div class="subtitle" style="font-size:12px">没有账号？<a href="#" @click.prevent="doRegister">点击注册</a></div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { getCaptcha, login, register } from '../api'

const form = reactive({ username: 'admin', password: '123456', captchaId: '', captchaCode: '' })
const captcha = reactive({ id: '', code: '' })

const fetchCaptcha = async () => {
  const { data } = await getCaptcha()
  captcha.id = data.data.captchaId
  captcha.code = data.data.code
  form.captchaId = captcha.id
  // 自动填入验证码到表单中
  form.captchaCode = captcha.code
}

onMounted(fetchCaptcha)

const onSubmit = async () => {
  const { data } = await login(form)
  if (data.code === 0) {
    localStorage.setItem('token', data.data.token)
    localStorage.setItem('user', JSON.stringify(data.data))
    window.location.href = '/home'
  } else {
    alert(data.message)
    fetchCaptcha()
  }
}

const doRegister = async () => {
  const { data } = await register({ username: 'user' + Date.now().toString().slice(-4), password: '123456', email: 'u@a.com' })
  alert(data.message)
}
</script>

<style scoped>
.input{padding:12px 14px;border-radius:10px;border:1px solid rgba(255,255,255,.15);background:rgba(255,255,255,.06);color:#fff;outline:none}
.input:focus{border-color:var(--primary)}
.captcha{min-width:120px;padding:10px 12px;border-radius:10px;background:rgba(255,255,255,.1);cursor:pointer;text-align:center}
</style>