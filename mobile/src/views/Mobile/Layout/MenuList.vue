<template>
  <div class="mobile-layout-list">
    <main class="mobile-content">
      <div class="menu-list">
        <div v-for="item in menuItems" :key="item.id" class="menu-item" @click="handleNavigation(item)">
          <div class="item-left">
            <jl-icon v-if="item.menu_icon" :icon="item.menu_icon" style="font-size: 17px;"></jl-icon>
            <jl-icon v-if="!item.menu_icon" icon="fa:fa-gavel" style="font-size: 17px;"></jl-icon>
            <span class="item-title">{{ item.menu_name }}</span>
          </div>
          <div class="item-right" @click="toggleFavorite(item)">
            <tiny-icon-star-o 
              :class="['favorite-icon', { 'is-favorite': item.isFavorite }]" 
            />
          </div>
        </div>
      </div>
    </main>
  </div>
</template>
<script setup>
import { ref,onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { 
  IconMaintainInspectionRecords,
  IconStarActive,
  IconStarO
} from '@opentiny/vue-icon'
import jlIcon from "@/views/components/jlIcon/index.vue";
const TinyIconStarActive = IconStarActive()
const TinyIconStarO = IconStarO()
const TinyIconMaintainInspectionRecords = IconMaintainInspectionRecords()
const menuItems = ref([])
const router = useRouter();
import { useMenuStore } from "@/stores/modules/menu";
const menuStore = useMenuStore();
onMounted(() => {
  let currentRoute = router.currentRoute.value;
  let routeId = currentRoute.meta.id;
  menuItems.value = menuStore.menus.filter(item => item.parent_id === routeId);
})

const toggleFavorite = (item) => {
  item.isFavorite = !item.isFavorite
}
const handleNavigation = async (item) => {
  try {
    const title = item?.meta?.title || item.menu_name;
    let pathLayout = router.currentRoute.value.path.split('Mobile')[0]
    await router.push({path: pathLayout+item.path_value, query: {title}});
  } catch (error) {
    console.error('Navigation failed:', error);
  }
}
const handleBack = () => {
  router.back()
}

const handleClose = () => {
   router.back()
}
</script>
<style scoped>
.mobile-layout-list {
  width: 100%;
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.mobile-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 44px;
  padding: 0 16px;
  background-color: #fff;
  border-bottom: 1px solid #eee;
}

.header-left, .header-right {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.header-title {
  font-size: 16px;
  font-weight: 500;
  color: #333;
}

.mobile-content {
  flex: 1;
  overflow-y: auto;
  background-color: #f5f5f5;
}

.menu-list {
  padding: 8px;
}

.menu-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  margin-bottom: 8px;
  background-color: #fff;
  border-radius: 8px;
}

.item-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.item-icon {
  width: 24px;
  height: 24px;
  color: #666;
}

.item-title {
  font-size: 14px;
  color: #333;
}

.item-right {
  cursor: pointer;
}

.favorite-icon {
  width: 20px;
  height: 20px;
  color: #ccc;
  transition: color 0.3s;
}

.favorite-icon.is-favorite {
  color: #faad14;
}
</style>