<template>
  <div class="mobile-layout" data="mobile">
    <header class="mobile-header" v-if="showHeaderBar">
      <div class="header-left" @click="handleBack">
        <tiny-icon-editor-undo />
      </div>
      <div class="header-title">{{ title }}</div>
      <div class="header-right" @click="handleClose">
        <tiny-icon-close />
      </div>
    </header>
    <main class="mobile-content">
      <router-view />
    </main>
  </div>
</template>
<script setup>
import { ref ,onMounted,watch} from 'vue'
import { useRouter } from 'vue-router'
import { IconArrowLeft, IconClose,IconEditorUndo } from '@opentiny/vue-icon'
import '@/assets/css/mobile.css'
const TinyIconArrowLeft = IconArrowLeft()
const TinyIconClose = IconClose()
const TinyIconEditorUndo = IconEditorUndo()
const router = useRouter()
const title = ref('')
const showHeaderBar = ref(true);
onMounted(() => {
  title.value = router.currentRoute._value.query?.title
  showHeaderBar.value = router.currentRoute._value.meta.showHeaderBar == false ? false : true;
})
watch(
  () => router,
  (newRoute) => {
    title.value = newRoute.currentRoute._value.meta.title
  },
  {deep: true }
)
const handleBack = () => {
  router.back()
}
const handleClose = () => {
  router.back()
}
</script>

<style scoped>
.mobile-layout {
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
</style>