<template>
  <div class="page">
    <div class="topbar">
      <div class="logo">SmartHome</div>
      <div class="nav">
        <router-link to="/home">概览</router-link>
        <router-link to="/home/devices">设备</router-link>
        <router-link to="/home/scenes">场景</router-link>
        <router-link to="/home/stats">统计</router-link>
        <router-link to="/home/logs">日志</router-link>
      </div>
      <div class="user">
        <img :src="user.avatar || 'https://picsum.photos/60?random=90'" alt="avatar"/>
        <span>{{ user.nickname || user.username || '用户' }}</span>
      </div>
    </div>
    <div style="margin-top:64px">
      <router-view />
    </div>
  </div>
</template>
<script setup>
import { reactive } from 'vue'
const user = reactive(JSON.parse(localStorage.getItem('user') || '{}'))
</script>
<style scoped>
.topbar{position:fixed;left:0;right:0;top:0;height:56px;display:flex;align-items:center;justify-content:space-between;padding:0 20px;background:rgba(17,24,39,.6);backdrop-filter:blur(10px);border-bottom:1px solid rgba(255,255,255,.06)}
.logo{color:#fff;font-weight:700}
.nav a{color:var(--text);margin:0 12px;text-decoration:none}
.nav a.router-link-exact-active{color:#fff;border-bottom:2px solid var(--primary)}
.user{display:flex;align-items:center;gap:10px;color:#fff}
.user img{width:32px;height:32px;border-radius:50%;}
</style>