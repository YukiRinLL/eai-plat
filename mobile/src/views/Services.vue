<template>
  <div class="services">
    <header>
      <button @click="$router.back()">← 返回</button>
      <h1>服务列表</h1>
    </header>
    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="error" class="error">{{ error }}</div>
    <div v-else class="service-list">
      <div 
        v-for="service in services" 
        :key="service.code" 
        class="service-item"
        @click="$router.push(`/service/${service.code}`)"
      >
        <h3>{{ service.code }}</h3>
        <p>{{ service.description }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const services = ref([])
const loading = ref(true)
const error = ref('')

onMounted(async () => {
  try {
    const res = await fetch('/api/service/list')
    const data = await res.json()
    services.value = data || []
  } catch (e) {
    error.value = '获取服务列表失败'
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.services {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}

header button {
  padding: 8px 16px;
  background: #f5f5f5;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

header h1 {
  font-size: 22px;
}

.loading, .error {
  text-align: center;
  padding: 40px;
}

.error {
  color: #f56c6c;
}

.service-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.service-item {
  padding: 16px;
  background: white;
  border-radius: 8px;
  border: 1px solid #eee;
  cursor: pointer;
}

.service-item:hover {
  border-color: #42b983;
}

.service-item h3 {
  font-size: 16px;
  margin-bottom: 4px;
}

.service-item p {
  font-size: 14px;
  color: #666;
}
</style>
