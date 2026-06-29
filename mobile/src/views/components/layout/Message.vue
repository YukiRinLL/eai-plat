<template>
    <span class="message-container">
        <tiny-tooltip class="action-icon" effect="normal" content="消息通知" placement="top-start">
            <tiny-button  type="text" :reset-time="0" :icon="TinyIconPublicNotice" @click="openDrawer"> </tiny-button>
        </tiny-tooltip>
        <tiny-drawer title="通知中心" :tipsProps="tipsProps" width="650px" :visible="visible"
            @update:visible="visible = $event">
            <div class="content"><tiny-tabs v-model="state.activeName" :style="{ height: '100%' }">
                    <tiny-tab-item title="所有" name="all">
                        <MessageContent type="" @onOpenDetail="openDeatil" />
                    </tiny-tab-item>
                    <tiny-tab-item title="预警信息" name="0">
                        <MessageContent type="0" @onOpenDetail="openDeatil" />
                    </tiny-tab-item>
                    <tiny-tab-item title="定时任务" name="1">
                        <MessageContent type="1" @onOpenDetail="openDeatil" />
                    </tiny-tab-item>
                    <tiny-tab-item title="日常事务" name="2">
                        <MessageContent type="2" @onOpenDetail="openDeatil" />
                    </tiny-tab-item>
                    <tiny-tab-item title="业务审批" name="3">
                        <MessageContent type="3" @onOpenDetail="openDeatil" />
                    </tiny-tab-item>
                    <tiny-tab-item title="普通信息" name="4">
                        <MessageContent type="4" @onOpenDetail="openDeatil" />
                    </tiny-tab-item>
                    <tiny-tab-item title="公告" name="5">
                        <MessageContent type="5" @onOpenDetail="openDeatil" />
                    </tiny-tab-item>
                </tiny-tabs></div>
            <transition :name="'fade-transform'" mode="out-in">
                <div v-if="visibleDetail" class="detail-container">
                    <div class="detail-title">
                        <tiny-button plain :icon="TinyIconChevronLeft" @click="hideDetail">返回</tiny-button>
                    </div>
                    <div class="detail-content">
                        <div v-if="state.detailLoading" style="padding: 16px; text-align: center; color: #999;">内容加载中...
                        </div>
                        <div v-else>
                            <p style="font-size:16px;font-weight: 600;margin-bottom: 16px;">{{ state.detailData.title
                            }}</p>
                            <div class="message-content" v-html="state.detailData.m_content"></div>
                        </div>

                    </div>
                </div>
            </transition>

        </tiny-drawer>
    </span>
</template>
<script setup lang="jsx">
import {
    Button as TinyButton,
    TinyTooltip,
    TinyDrawer,
    TinyTabs, TinyTabItem,
    TinyBadge,
} from '@opentiny/vue'
import MessageContent from './MessageContent.vue'
import {
    IconPublicNotice,
    IconChevronLeft
} from '@opentiny/vue-icon'
const TinyIconPublicNotice = IconPublicNotice()
const TinyIconChevronLeft = IconChevronLeft()
import { I18nInjectionKey, useI18n } from 'vue-i18n'
import { reactive, ref, onUnmounted, inject, defineProps, defineEmits, onMounted, watch } from 'vue'
import { useI18n } from 'vue-i18n'
const { t } = useI18n()
import { useCommonStore } from "@/stores/modules/common"
import { storeToRefs } from 'pinia'
const commonStore = useCommonStore()
const { messageVisible, currentMessageId } = storeToRefs(commonStore)
const props = defineProps({})
const emit = defineEmits([])

const state = reactive({
    activeName: 'all',
    pager: {
        currentPage: 1,
        pageSize: 20
    },
    total: 0,
    messageList: [],
    listLoading: false,
    detailLoading: false,
    detailData: {}
})
const visible = ref(messageVisible)
watch(
  messageVisible,
  (newVal) => {
    visible.value = newVal
  }
)

const handleClose = () => {
  commonStore.closeMessage()
}
const visibleDetail = ref(false)
const tipsProps = reactive({
    content: '系统公告和消息',
    placement: 'right',
    effect: 'light'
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
const openDrawer = function () {
    visible.value = true
    visibleDetail.value = false
    state.messageList = []
    state.pager.currentPage = 1
    state.total = 0
    getMessage()
}
const openDeatil = function (id) {
    visibleDetail.value = true
    if (id == state.detailData.id) {
        return
    } else {
        state.detailLoading = true
        state.detailData = {}
        state.detailLoading = false
    }
}

watch(
  () => currentMessageId.value,
  (newVal, oldVal) => {
    if (newVal) {
      openDeatil(newVal)
    }
  },
  { immediate: true }
)
const hideDetail = function () {
    visibleDetail.value = false
}
onMounted(function onMounted() {

})

</script>
<style scoped>
.action-icon {
    width: 32px;
    height: 32px;
    line-height: 32px;
    border-radius: 6px;
    text-align: center;
    display: -webkit-box;
    display: -ms-flexbox;
    display: flex;
    -webkit-box-align: center;
    -ms-flex-align: center;
    align-items: center;
    -webkit-box-pack: center;
    -ms-flex-pack: center;
    justify-content: center;
}

.action-icon:hover {
    background-color: var(--tv-base-color-brand-2) !important;
}

.message-container :deep(.tiny-drawer .tiny-drawer__main .tiny-drawer__box .tiny-drawer__body) {

    position: relative;
    overflow: hidden;
    text-align: left;
}

.message-container :deep(.tiny-tabs) {
    height: 100%;
    display: flex;
    flex-direction: column;
}

.message-container :deep(.tiny-tabs .tiny-tabs__content) {
    flex: 1;
}

.message-container :deep(.tiny-tabs .tiny-tabs__content .tiny-tab-pane) {
    height: 100%;
}

.detail-container {
    position: absolute;
    width: 100%;
    height: 100%;
    top: 0;
    left: 0;
    background-color: #fff;
    padding: 10px 30px 20px;
    display: flex;
    flex-direction: column;
    z-index: 10;
}

.detail-content {
    flex: 1;
    overflow-y: auto;
    margin-top: 16px;
}

.content {
    height: 100%;
    overflow: hidden;
}

.message-content {
    font-size: 14px;
}

.fade-transform-leave-active,
.fade-transform-enter-active {
    transition: all 0.3s;
}

.fade-transform-enter-from {

    transition: all 0.3s;
    transform: translateX(100%);
}

.fade-transform-leave-to {

    transition: all 0.3s;
    transform: translateX(100%);
}
</style>