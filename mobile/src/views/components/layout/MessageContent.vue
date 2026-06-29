<template>
    <div class="message-list scroll-container" ref="scrollContainer">
        <div class="scroll-content" ref="scrollContent">
            <div v-for="(item, index) in state.messageList" :key="item.id" class="notice-card"
                @click="openDeatil(item.id)">
                <div class="notice-title">
                    <tiny-badge is-dot :hidden="item.readed_name == '是'">
                        <span class="tag tag-bul">{{ item.type_name }}</span>
                        {{ item.title }}
                    </tiny-badge>
                </div>
                <div class="notice-footer">
                    <div>{{ item.entry_dt }}</div>
                    <div>
                        <TinyButton type="text" @click="openDeatil(item.id)">查看详情</TinyButton>
                    </div>
                </div>
            </div>

            <div v-if="state.messageList.length == 0 && !state.listLoading"
                style="padding: 16px; text-align: center; color: #999;">暂无消息
            </div>
            <div v-show="state.messageList.length > 0 && state.total == state.messageList.length"
                style="font-size:12px;padding: 16px; text-align: center; color: #999;">没有更多了</div>
            <div v-show="state.listLoading" style="font-size:12px;padding: 16px; text-align: center; color: #999;">
                加载中...</div>
            <div @click="getMessage"
                v-show="!state.listLoading && state.messageList.length > 0 && state.total !== state.messageList.length"
                style="font-size:12px;padding: 16px; text-align: center; color: #999;cursor: pointer;">
                点击加载更多</div>
        </div>
        <div class="bottom-marker" ref="bottomMarker"></div>

    </div>
</template>
<script lang="jsx" setup>
import {
    Button as TinyButton,
    TinyBadge,
} from '@opentiny/vue'
import { useI18n } from 'vue-i18n'
import { reactive, ref, onUnmounted, defineProps, defineEmits, onMounted } from 'vue'
const { t } = useI18n()
const props = defineProps({
    type: { type: [String, Number], default: '' },
})
const emit = defineEmits(["onOpenDetail"])
const state = reactive({
    pager: {
        currentPage: 1,
        pageSize: 20
    },
    total: 0,
    messageList: [],
    listLoading: false,
    detailLoading: false
})
const getMessage = function () {
    if (state.listLoading || (state.total > 0 && state.total == state.messageList.length)) {
        return
    }
    state.listLoading = true
    state.total = 0
    state.messageList = []
    state.listLoading = false
}
const openDeatil = function (id) {
    emit('onOpenDetail', id)
}
const scrollContainer = ref(null);
const bottomMarker = ref(null);
let observer;
onMounted(function onMounted() {
    observer = new IntersectionObserver(entries => {
        if (entries[0].isIntersecting) {
            getMessage()
        }
    }, { root: scrollContainer.value, rootMargin: '50px' });
    if (bottomMarker.value) {
        observer.observe(bottomMarker.value);
    }
})
onUnmounted(function onUnmounted() {
    if (observer && bottomMarker.value) {
        observer.unobserve(bottomMarker.value);
    }
});
</script>
<style scoped>
.message-list {
    height: 100%;
    overflow-y: auto;
}

.notice-card {
    padding: 16px;
    border-bottom: 1px solid #f0f0f0;
    cursor: pointer;
}

.notice-card:hover {
    background-color: #f5f5f5;
}

.notice-title {
    font-size: 14px;
    font-weight: 500;
    margin-bottom: 8px;
    text-align: left;
}

.notice-footer {
    display: flex;
    justify-content: space-between;
    font-size: 12px;
    color: #999;
}

.tag {
    border-radius: 2px;
    padding: 2px 8px;
    font-size: 12px;
    margin-right: 4px;
}

.tag-bul {
    background-color: #f0f5ff;
    color: var(--tv-base-color-brand-6);
}


</style>