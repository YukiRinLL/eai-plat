<template>
  <div class="processes">
    <header>
      <button @click="$router.back()">← 返回</button>
      <h1>流程列表</h1>
    </header>
    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="error" class="error">{{ error }}</div>
    <div v-else class="process-list">
      <div 
        v-for="process in processes" 
        :key="process.code" 
        class="process-item"
        @click="executeProcess(process.code)"
      >
        <h3>{{ process.code }}</h3>
        <p>{{ process.description }}</p>
        <button>执行</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const processes = ref([])
const loading = ref(true)
const error = ref('')

onMounted(async () => {
  try {
    const res = await fetch('/api/process/list')
    const data = await res.json()
    processes.value = data || []
  } catch (e) {
    error.value = '获取流程列表失败'
  } finally {
    loading.value = false
  }
})

const executeProcess = async (code) => {
  try {
    const res = await fetch(`/api/process/${code}`)
    const result = await res.json()
    alert(JSON.stringify(result, null, 2))
  } catch (e) {
    alert('执行失败: ' + e.message)
  }
}
</script>

<style scoped>
.processes {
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

.process-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.process-item {
  padding: 16px;
  background: white;
  border-radius: 8px;
  border: 1px solid #eee;
}

.process-item h3 {
  font-size: 16px;
  margin-bottom: 4px;
}

.process-item p {
  font-size: 14px;
  color: #666;
  margin-bottom: 12px;
}

.process-item button {
  padding: 8px 16px;
  background: #42b983;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}
</style>
