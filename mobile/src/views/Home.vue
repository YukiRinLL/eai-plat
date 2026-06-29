<template>
  <div class="home">
    <header>
      <h1>EAI Mobile</h1>
      <p>服务管理平台</p>
    </header>
    <nav>
      <router-link to="/services">服务列表</router-link>
      <router-link to="/processes">流程列表</router-link>
    </nav>
    <div class="status">
      <div :class="['status-item', platformStatus ? 'online' : 'offline']">
        <span class="dot"></span>
        <span>EAI Platform</span>
      </div>
      <div :class="['status-item', extendStatus ? 'online' : 'offline']">
        <span class="dot"></span>
        <span>EAI Extend</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const platformStatus = ref(false)
const extendStatus = ref(false)

onMounted(async () => {
  try {
    const platformRes = await fetch('/api/service/list')
    platformStatus.value = platformRes.ok
  } catch {
    platformStatus.value = false
  }

  try {
    const extendRes = await fetch('/api/auth/token', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: 'test', password: 'test' })
    })
    extendStatus.value = extendRes.ok
  } catch {
    extendStatus.value = false
  }
})
</script>

<style scoped>
.home {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

header {
  text-align: center;
  margin-bottom: 30px;
}

header h1 {
  font-size: 28px;
  color: #333;
  margin-bottom: 8px;
}

header p {
  color: #666;
  font-size: 14px;
}

nav {
  display: flex;
  gap: 12px;
  margin-bottom: 30px;
}

nav a {
  flex: 1;
  padding: 12px 20px;
  background: #42b983;
  color: white;
  text-decoration: none;
  border-radius: 8px;
  text-align: center;
  font-size: 14px;
}

nav a:hover {
  background: #37a071;
}

.status {
  display: flex;
  gap: 16px;
}

.status-item {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px;
  border-radius: 8px;
  background: #f5f5f5;
}

.status-item.online .dot {
  background: #42b983;
}

.status-item.offline .dot {
  background: #f56c6c;
}

.dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}
</style>
