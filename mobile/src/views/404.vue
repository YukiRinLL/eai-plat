<template>
  <div class="not-found">
    <h1>404</h1>
    <p>抱歉，您请求的页面不存在或无法访问</p>
    <div class="actions">
      <tiny-button type="primary" @click="$router.push('/mobile/mobileMain')">返回首页</tiny-button>
      <tiny-button @click="$router.back()">返回上一页</tiny-button>
    </div>
  </div>
</template>

<script setup>
import { Button as TinyButton } from '@opentiny/vue'
</script>

<style scoped>
.not-found {
  text-align: center;
  padding: 40px;
}

h1 {
  font-size: 72px;
  color: #666;
  margin-bottom: 20px;
}

p {
  color: #666;
  margin-bottom: 30px;
}

.actions {
  display: flex;
  justify-content: center;
  gap: 16px;
}
</style>