<template>
  <div class="message-page">
    <div class="search-header">
      <tiny-input
        v-model="searchText"
        placeholder="搜索消息"
        class="search-input"
        clearable
      >
        <template #prefix>
          <svg class="search-icon" viewBox="0 0 24 24" fill="none">
            <path d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" stroke="currentColor" stroke-width="2"/>
          </svg>
        </template>
      </tiny-input>
    </div>

    <div class="message-list">
      <div
        v-for="message in filteredMessages"
        :key="message.id"
        class="message-item"
        @click="openMessageDetail(message)"
      >
        <div class="message-header">
          <span class="message-title">{{ message.title }}</span>
        </div>
        <div class="message-content">
          <span class="message-preview">{{ message.entry_dt }}</span>
          <span class="message-time">{{ message.type_name }}</span>
        </div>
      </div>
    </div>

    <tiny-drawer
	  :visible="drawerVisible"
      title="消息详情"
      :show-close="true"
      @confirm="handleDrawerClose"
    >
      <div class="message-detail">
        <div class="detail-title">{{ currentMessage.title }}</div>
        <div class="message-meta">
          <span>{{ currentMessage.entry_dt }}</span>
          <span>{{ currentMessage.type_name }}</span>
        </div>
        <div v-html="currentMessage.content"></div>
      </div>
    </tiny-drawer>
  </div>
</template>
<script setup>
import { ref, computed ,nextTick,onMounted} from 'vue';
import { TinyInput, TinyDrawer, TinyNotify } from '@opentiny/vue';
import {request,buildQueryParams}  from '@/utils.js';
const searchText = ref('');
const drawerVisible = ref(false);
const currentMessage = ref({});
const messages = ref([]);

const filteredMessages = computed(() => {
  if (!searchText.value) return messages.value;
  return messages.value.filter(message =>
    message.title.includes(searchText.value)
  );
});

const openMessageDetail = (message) => {
  currentMessage.value = message;
  drawerVisible.value = false;
  openDeatil(message.id)
  nextTick(() => {
    drawerVisible.value = true;
  });
  message.unread = false;
};

const handleDrawerClose = () => {
  drawerVisible.value = false;
};
async function getMessage() {
    try {
      const formData = buildQueryParams({
        pageSize: 100
      })
      let res = await request('s_plat_message_select', formData)
       if (res.status == 'success') {
        messages.value=res.data
      }
    } catch (error) {
      console.log(error)
    }
}
async function openDeatil(id){
  try {
      let res = await request('s_plat_message_select_by_id', {id:id})
       if (res.status == 'success') {
         currentMessage.value.content = decodeHTML(res.data[0].m_content);
      }
    } catch (error) {
      console.log(error)
    }
}
function decodeHTML(html) {
  const textArea = document.createElement('textarea');
  textArea.innerHTML = html;
  return textArea.value;
};
onMounted(() => {
    getMessage()
})
</script>
<style scoped>
.message-page {
  height: 100vh;
  background-color: #f5f7fa;
  display: flex;
  flex-direction: column;
}

.search-header {
  background: #fff;
  padding: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.search-input {
  background: #f5f7fa;
  border-radius: 8px;
}

.search-icon {
  width: 20px;
  height: 20px;
  color: #999;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.message-item {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: all 0.3s;
}

.message-item:active {
  transform: scale(0.98);
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.message-title {
  font-size: 16px;
  font-weight: 500;
  color: #69aafa;
}

.message-time {
  font-size: 12px;
  color: #999;
}

.message-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.message-preview {
  font-size: 14px;
  color: #666;
  line-height: 1.4;
}

.unread-dot {
  width: 8px;
  height: 8px;
  background: #ff4d4f;
  border-radius: 50%;
  margin-left: 8px;
}

.message-detail {
  text-align: center;
}

.message-detail h3 {
  margin-bottom: 16px;
  color: #333;
}
.detail-title {
  font-size: 25px;
  font-weight: bold;
  margin-bottom: 16px;
  color: #333;
}
.message-meta {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
  font-size: 14px;
  color: #999;
}

.message-body {
  line-height: 1.6;
  color: #666;
}
</style>