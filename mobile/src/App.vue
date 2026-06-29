<template>
  <router-view></router-view>
  <div v-show="useCommonStore().loading" class="global-loding">
    <svg viewBox="0 0 120 30" xmlns="http://www.w3.org/2000/svg" fill="var(--tv-base-color-brand)" width="64"
      height="64">
      <circle cx="15" cy="15" r="15">
        <animate attributeName="r" from="15" to="15" begin="0s" dur="0.8s" values="15;9;15" calcMode="linear"
          repeatCount="indefinite">
        </animate>
        <animate attributeName="fill-opacity" from="1" to="1" begin="0s" dur="0.8s" values="1;.5;1" calcMode="linear"
          repeatCount="indefinite">
        </animate>
      </circle>
      <circle cx="60" cy="15" r="9" fill-opacity="0.3">
        <animate attributeName="r" from="9" to="9" begin="0s" dur="0.8s" values="9;15;9" calcMode="linear"
          repeatCount="indefinite">
        </animate>
        <animate attributeName="fill-opacity" from="0.5" to="0.5" begin="0s" dur="0.8s" values=".5;1;.5"
          calcMode="linear" repeatCount="indefinite">
        </animate>
      </circle>
      <circle cx="105" cy="15" r="15">
        <animate attributeName="r" from="15" to="15" begin="0s" dur="0.8s" values="15;9;15" calcMode="linear"
          repeatCount="indefinite">
        </animate>
        <animate attributeName="fill-opacity" from="1" to="1" begin="0s" dur="0.8s" values="1;.5;1" calcMode="linear"
          repeatCount="indefinite">
        </animate>
      </circle>
    </svg>
  </div>
</template>

<script setup>
import { I18nInjectionKey } from 'vue-i18n'
import { provide, watch, inject } from 'vue'
import i18n from './i18n'
import { useCommonStore } from "@/stores/modules/common";
const commonStore = useCommonStore()

i18n.global.locale.value = localStorage.getItem('locale') || 'zh_CN'

provide(I18nInjectionKey, i18n)

const setTitle = (t) => {
  document.title = i18n.global.t(t)
}

const getAppConfig = function () {
  let appConfig = {
    appName: 'Mobile App',
    appVersion: '1.0.0',
    buildVersion: '1.0.0',
    LOGIN_TITLE: 'Mobile Application'
  }
  commonStore.setAppConfig(appConfig)
  setTitle(appConfig.LOGIN_TITLE)
}
getAppConfig()

watch(
  () => i18n.global.locale.value,
  () => setTitle(commonStore.appConfig.LOGIN_TITLE??"售后零部件物流与供应链管理系统")
)
</script>

<style>
html,
body,
#app {
  height: 100%;
  margin: 0;
  padding: 0;
  overflow: hidden;
}

.jl-page.auto-flex {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
  overflow: hidden;
}

.auto-flex {
  flex: 1 1 0%;
  min-height: 0;
  overflow: hidden;
}

.content-flex {
  flex: 1 1 0%;
  min-height: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.jl-grid-wrapper {
  flex: 1 1 0%;
  min-height: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.auto-flex-grid {
  flex: 1 1 0%;
  min-height: 0;
  height: 100% !important;
  max-height: 100% !important;
  overflow: auto;
}

.global-loding {
  position: fixed;
  width: 100vw;
  height: 100vh;
  background-color: #00000030;
  z-index: 9999;
  top: 0;
  left: 0;
  display: flex;
  justify-content: center;
  align-items: center;
}
</style>