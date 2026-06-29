<template>
    <div class="tabs-inner" ref="tabsInner">
        <tiny-tabs v-model="activeName1" show-more-tabs more-show-all :style="menuTabsStyle" :with-close="true"
            @click="switchPage" @close="removePage">
            <template #moreIcon>
                <tiny-icon-popup />
            </template>
            <tiny-tab-item v-if="workbenchMenu" :title="workbenchMenu.title" :name="workbenchMenu.name"
                :data-name="workbenchMenu.name" :key="workbenchMenu.name" :closable="false"
                @contextmenu.prevent.native="openMenu">
                <template #title>
                    <div class="slot-content" @contextmenu.prevent.native="openMenu(workbenchMenu, $event)">
                        {{ workbenchMenu.title }}
                    </div>
                </template>
            </tiny-tab-item>
            <tiny-tab-item v-for="menu in visitedMenus.filter(m => m.name !== workbenchMenu.name)" :title="menu.title"
                :name="menu.name" :key="menu.name" @contextmenu.prevent.native="openMenu">
                <template #title>
                    <div class="slot-content" @contextmenu.prevent.native="openMenu(menu, $event)">
                        {{ menu.title }}
                    </div>
                </template>
            </tiny-tab-item>
        </tiny-tabs>
        <ul v-show="visible" :style="{ left: state.left + 'px', top: state.top + 'px' }" class="contextmenu">
            <li v-if="!(selectedTag?.name =='workbench' )" @click="closeSelectedTag(selectedTag)">
                关闭当前
            </li>
            <li v-if="!selectedTag?.lastTag" @click="closeRightTags(selectedTag)">关闭右侧</li>
            <li @click="closeOthersTags(selectedTag)">关闭其他</li>
            <li @click="closeAllTags(selectedTag)">关闭所有</li>
        </ul>
    </div>
</template>
<script lang="jsx" setup>
import {
    Button as TinyButton,
    TinyBadge,
    TinyTabs, TinyTabItem
} from '@opentiny/vue'
import {
    iconPopup,
} from '@opentiny/vue-icon'
const TinyIconPopup = iconPopup()
import { useI18n } from 'vue-i18n'
import { reactive, ref, watch, defineProps, defineEmits, onMounted, nextTick } from 'vue'
const { t } = useI18n()
const props = defineProps({
    menuTabsStyle: { type: Object, default: {} },
})
import { useHistoryStore } from "@/stores/modules/history";
const historyStore = useHistoryStore();
const { visitedMenus } = storeToRefs(historyStore)
import { useRoute, useRouter } from 'vue-router'
import { storeToRefs } from "pinia";
const route = useRoute()
const router = useRouter()
const emit = defineEmits(["onOpenDetail"])
const state = reactive({
    left: 0,
    top: 0,
})
const activeName1 = ref(router.currentRoute.value.name)
const isActive = (path) => { return route.path === path }
const closeTab = (name) => {
    if (name === workbenchMenu.name) return
    let path = visitedMenus.value.find(e => e.name == name).path
    historyStore.removeMenu(path)
    if (isActive(path)) {
        const lastTab = visitedMenus.value[visitedMenus.value.length - 1]
        router.push(lastTab?.path || '/')
    }else{
        activeName1.value = router.currentRoute.value.name
    }
}
const switchPage = (event) => {
    if (event.name === workbenchMenu.name) {
        router.push(workbenchMenu.path)
    } else {
        let menu = visitedMenus.value.find(e => e.name == event.name)
        if (menu) {
            router.push({
                path: menu.path,
                query: menu.query || {},
                params: menu.params || {}
            })
        }
    }
}
const removePage = (e) => {
    closeTab(e)
}


const workbenchMenu = visitedMenus.value.find(e => e.name === 'workbench') || {
    name: 'workbench',
    title: '工作台',
    path: '/layout/dashboard'
}
const otherMenus = visitedMenus.value.filter(e => e.name !== 'workbench')
const visible = ref(null);
const tabsInner = ref(null);
const openMenu = function (tag, e) {
    const menuMinWidth = 95;
    const offsetTop = tabsInner.value.getBoundingClientRect().top;
    const offsetWidth = tabsInner.value.offsetWidth;
    const maxLeft = offsetWidth - menuMinWidth;
    const left = e.clientX + 15;
    const fLeft = e.target.parentNode.getBoundingClientRect().left;
    if (left > maxLeft) {
        state.left = e.target.parentNode.classList.contains('tiny-tabs__item') ? left - menuMinWidth - 5 : fLeft - menuMinWidth;

    } else {
        state.left = left;
    }
    state.top = e.clientY - offsetTop;
    visible.value = true;
    selectedTag.value = tag;
}
const selectedTag = ref({});
const refreshSelectedTag = function (tag) {
    if (tag.name === 'workbench' || tag.name === router.currentRoute.value.name) {
        nextTick(() => {
            const { fullPath } = tag.path;
            router.replace(fullPath);
        });
    }
    visible.value = false;
}
const closeSelectedTag = function (tag) { 
    if (tag) {
        closeTab(tag.name)
    }
    visible.value = false;
}
const closeRightTags = function (tag) {
    if (tag) {
        historyStore.closeRightTags(tag)
        if (!isActive(tag.path)) { 
            router.push(tag?.path || '/')
        }
    }
    visible.value = false;
}
const closeOthersTags = function (tag) {
    if (tag) {
        historyStore.closeOthersTags(tag)
        if (!isActive(tag.path)) { 
            router.push(tag?.path || '/')
        }
    }
    visible.value = false;
}
const closeAllTags = function (tag) {
    historyStore.closeAllTags()
    router.push(workbenchMenu.path)
    visible.value = false;
}
const closeContextMenu = function (e) {
    visible.value = false;
}
onMounted(() => {
})
watch(
    () => route.path,
    (newPath, oldPath) => {
        activeName1.value = router.currentRoute.value.name
    }
);
watch(
    () => visible.value,
    (newVal) => {
        if (newVal) {
            document.addEventListener('click', closeContextMenu);
        } else {
            document.removeEventListener('click', closeContextMenu);
        }
    }
);
</script>
<style scoped>
.tabs-inner {
    width: 100%;
}

.tabs-inner :deep(.tiny-tabs__content) {
    display: none;
}

.tabs-inner :deep(.tiny-tabs__header .tiny-tabs__nav-wrap-not-separator::after) {
    height: 0;
}

.tabs-inner :deep(.tiny-tabs__item.is-active) {
    background: var(--tv-Tabs-header-background-active);
}

.tabs-inner :deep(.tiny-tabs__header .tiny-tabs__nav.is-show-active-bar .tiny-tabs__item) {
    padding: 0 14px;
}

.tabs-inner .is-show-active-bar {
    height: 50px;
}

.tabs-inner :deep(.tiny-tabs__item .tiny-tabs__icon-close:hover) {
    color: #fff;
    background: #5FB8C0;
    border-radius: 50%;
}

.tabs-inner :deep(.tiny-tabs__item[id="tab-workbench"] .tiny-tabs__icon-close) {
    display: none !important;
}

.contextmenu {
    margin: 0;
    background: #fff;
    z-index: 1970;
    position: absolute;
    list-style-type: none;
    padding: 5px 0;
    border-radius: 4px;
    font-size: 12px;
    font-weight: 400;
    color: #333;
    box-shadow: 2px 2px 3px 0 rgba(0, 0, 0, .3);
}

.contextmenu li {
    margin: 0;
    font-size: 12px;
    color: #324558;
    line-height: 24px;
    padding: 0 15px;
    cursor: pointer;
}

.contextmenu li:hover {
    background: #F5F7FA;
}
</style>