<template>
  <div class="main" v-if="activeTab==='index'">
    <header class="header">
      <div class="header-top">
        <div>仓库: {{ warehouseName }}</div>
        <div>登录用户: {{ userName }}</div>
      </div>

      <div class="orders-section">
        <div v-for="order in orders" :key="order.id" class="order-item">
          <div class="order-header">
            <span class="order-name">{{ order.name }}</span>
          </div>
          <div class="order-footer">
            <span class="order-count">{{ order.count }}</span>
          </div>
        </div>
      </div>
    </header>

    <main class="content">
      <div class="menu-section">
        <div class="section-title">全部功能</div>
        <div class="menu-grid">
          <div v-for="item in menus" :key="item.id" class="menu-item" @click="navigateTo(item.path_value,item.menu_code,item.menu_name)">
            <jl-icon v-if="item.menu_icon" :icon="item.menu_icon" style="font-size: 17px;"></jl-icon>
            <span class="menu-name">{{ item.menu_name }}</span>
          </div>
        </div>
      </div>
      <div class="favorite-section">
        <div class="section-title">常用功能</div>
        <div class="favorite-content">
        </div>
      </div>
    </main>
  </div>
  <Message v-if="activeTab==='message'"></Message>
  <User v-if="activeTab==='user'"></User>
  <nav class="bottom-nav">
    <div v-for="nav in navItems" :key="nav.code" @click="handleTabClick(nav.code)" class="nav-item"
      :class="{ active: activeTab === nav.code }">
      <component :is="nav.icon" class="nav-icon" />
      <span>{{ nav.label }}</span>
    </div>
  </nav>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { useI18n } from 'vue-i18n';
import {
    Row as TinyRow,
    Layout as TinyLayout,
    Form as TinyForm,
    FormItem as TinyFormItem,
    Col as TinyCol,
    Input as TinyInput,
    Tabs as TinyTabs,
    TabItem as TinyTabItem
} from '@opentiny/vue';
import {
    IconPublicHome,
    IconUser,
    IconDialog
} from '@opentiny/vue-icon';
import { useRouter } from 'vue-router'
import router from '@/router'
import jlIcon from "@/views/components/jlIcon/index.vue";
import Message from '@/views/Mobile/Layout/Message.vue';
import User from '@/views/Mobile/Layout/User.vue';
import { useMenuStore } from "@/stores/modules/menu";
const { t } = useI18n()
const menuStore = useMenuStore();
const menus = ref([]);
const isLoading = ref(true);
const warehouseName = ref('主仓库');
const userName = ref('管理员');
const taskNumber = ref('');
const activeTab = ref('index');
import { useCommonStore } from "@/stores/modules/common";
const commonStore = useCommonStore();
onMounted(async () => {
  try {
    if (menuStore.menus.length === 0) {
      await menuStore.loadMenus();
    }
    menus.value = menuStore.menus.filter(item => 
      item.menu_type === "MENU" && 
      item.parent_id != "0" 
    );
  } catch (error) {
    console.error('Failed to load menus:', error);
  } finally {
    isLoading.value = false;
  }
  userName.value = commonStore.userInfo.usrLoginname || ''
  warehouseName.value = commonStore.userInfo.warehouseName || ''
});

const navigateTo = (path,name,title) => {
  router.push({
      path: 'mobileLayout/'+path+'/'+name,
      query: {
          title: title
      }
  })
}
const TinyIconPublicHome = IconPublicHome();
const TinyIconDialog = IconDialog();
const TinyIconUser = IconUser();
const orders = reactive([
    { id: 1, name: '上架', count: 0, status: '待处理' },
    { id: 2, name: '收货', count: 0, status: '运输中' },
    { id: 3, name: '拣货', count: 0, status: '已完成' }
]);

const navItems = reactive([
    { code: 'index', label: '首页', icon: TinyIconPublicHome },
    { code: 'message', label: '消息', icon: TinyIconDialog },
    { code: 'user', label: '我的', icon: TinyIconUser }
]);

const handleTabClick = (code) => {
    activeTab.value = code;
};
</script>

<style scoped>
.main {
  display: flex;
  flex-direction: column;
  height: 100vh;
  overflow: hidden;
  background-color: #f5f7fa;
}

.header {
  background-image: url('@/assets/images/mobile/banner.png');
  color: #fff;
  padding: 12px;
  flex-shrink: 0;
  background-repeat: no-repeat;
  background-size: 101% 100%;
}

.header-top {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  padding: 8px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
}

.header .search-form {
  margin: 12px 0;
}

.orders-section {
  display: grid;
  grid-template-columns: repeat(3, minmax(100px, 1fr));
  gap: 12px;
  margin-top: 12px;
}

.order-item {
  background: rgba(255, 255, 255, 0.18);
  border-radius: 8px;
  padding: 10px;
  backdrop-filter: blur(4px);
}

.order-header {
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  margin-bottom: 8px;
}

.order-name {
  font-weight: bold;
  font-size: 14px;
}

.order-footer {
  display: flex;
  justify-content: space-between;
}

.order-label {
  font-size: 12px;
  opacity: 0.8;
}

.order-count {
  font-weight: bold;
  font-size: 16px;
}

.content {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
  padding-bottom: 60px;
}

.menu-section,
.favorite-section {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.section-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #eee;
}

.menu-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.menu-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 8px;
  border-radius: 8px;
  transition: all 0.2s;
}

.menu-item:active {
  background: #f0f4ff;
  transform: scale(0.95);
}

.menu-icon {
  font-size: 24px;
  margin-bottom: 8px;
  color: #1e88e5;
}

.menu-name {
  font-size: 12px;
  text-align: center;
}

.bottom-nav {
  display: flex;
  background: #fff;
  border-top: 1px solid #eee;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 60px;
  z-index: 100;
}

.nav-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-decoration: none;
  color: #666;
  font-size: 12px;
  transition: all 0.2s;
}

.nav-item.active span {
  color: #00142e;
  font-weight: 600;
}

.nav-item.active .nav-icon {
  fill: #00142e;
  transform: scale(1.1);
}

.nav-icon {
  font-size: 22px;
  margin-bottom: 4px;
}
</style>