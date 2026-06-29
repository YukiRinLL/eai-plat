<template>
  <div class="service-detail">
    <header>
      <button @click="$router.back()">← 返回</button>
      <h1>{{ route.params.code }}</h1>
    </header>
    
    <div class="input-section">
      <h3>参数</h3>
      <textarea v-model="params" placeholder='{"key": "value"}'></textarea>
    </div>

    <button @click="invokeService" :disabled="loading">
      {{ loading ? '调用中...' : '调用服务' }}
    </button>

    <div v-if="result" class="result">
      <h3>结果</h3>
      <pre>{{ JSON.stringify(result, null, 2) }}</pre>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const params = ref('{}')
const result = ref(null)
const loading = ref(false)

const invokeService = async () => {
  loading.value = true
  result.value = null
  
  try {
    let data = {}
    try {
      data = JSON.parse(params.value)
    } catch {}
    
    const res = await fetch(`/api/service/${route.params.code}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    })
    result.value = await res.json()
  } catch (e) {
    result.value = { error: e.message }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.service-detail {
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

.input-section {
  margin-bottom: 20px;
}

.input-section h3 {
  font-size: 14px;
  margin-bottom: 8px;
}

textarea {
  width: 100%;
  height: 100px;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-family: monospace;
  font-size: 14px;
}

button {
  width: 100%;
  padding: 12px;
  background: #42b983;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
}

button:disabled {
  background: #ccc;
}

.result {
  margin-top: 20px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
}

.result h3 {
  font-size: 14px;
  margin-bottom: 8px;
}

.result pre {
  white-space: pre-wrap;
  word-break: break-all;
  font-size: 13px;
  color: #333;
}
</style>
