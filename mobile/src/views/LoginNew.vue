<template>
  <div>
    <div class="login-page">
      <div class="login-header">
        <div class="login-header-item">
          <tiny-select v-model="state.lang" :options="LOCALE_OPTIONS" @change="handleLangChange"></tiny-select>
        </div>
      </div>
      <div class="login-right">
        <div class="login-left">
          <img src="@/assets/images/logov2.png" class="login-logo-corner" />
          <img src="@/assets/images/bg_login.png" class="login-illustration" />
        </div>
        <tiny-form v-show="!state.forgetPasswordVisible" labelWidth="80px" labelPosition="top" class="login-form">
          <h3 style="text-align: center;">{{ commonStore.appConfig.LOGIN_FORM_TITLE }}</h3>
          <tiny-form-item :label="t('login.username')" class="form-group">
            <tiny-input @change="getWhList" :placeholder="t('login.usernamePlaceholder')"
              v-model="state.loginInfo.username"></tiny-input>
          </tiny-form-item>
          <tiny-form-item :label="t('login.password')" class="form-group">
            <tiny-input :placeholder="t('login.passwordPlaceholder')" type="password"
              v-model="state.loginInfo.password"></tiny-input>
          </tiny-form-item>
          <tiny-form-item :label="t('login.organization')" class="form-group">
            <tiny-select :placeholder="t('login.selectOrganization')" class="test" @visible-change="onWhShow"
              :options="state.whlist" v-model="state.loginInfo.whseid"></tiny-select>
          </tiny-form-item>
          <div class="login-remember-me">
            <span></span>
            <a @click="handleForgotPassword">{{ t('login.forgotPassword') }}</a>
          </div>
          <tiny-form-item label="">
            <tiny-button :text="t('login.submit')" type="primary" class="login-btn" @click="login"></tiny-button>
          </tiny-form-item>
        </tiny-form>
        <tiny-form v-if="state.forgetPasswordVisible" labelWidth="80px" :rules="state.forgetPasswordRules"
          ref="forgetPasswordRef" :model="state.forgotInfo" labelPosition="top" class="login-form">
          <h3>
            <jl-icon @click="handleForgotPassword" :icon="'tinyvue:ChevronLeft'" class="back-forgot"
              fill="currentColor"></jl-icon>{{ t('login.resetPassword') }}
          </h3>
          <tiny-form-item :label="t('login.username')" class="form-group" prop="username">
            <tiny-input :placeholder="t('login.usernamePlaceholder')" v-model="state.forgotInfo.username"
              autocomplete="off" aria-autocomplete="none"></tiny-input>
          </tiny-form-item>
          <tiny-form-item :label="t('login.email')" class="form-group" prop="email">
            <tiny-input :placeholder="t('login.emailPlaceholder')" v-model="state.forgotInfo.email" autocomplete="off"
              aria-autocomplete="none"></tiny-input>
          </tiny-form-item>
          <tiny-form-item :label='t("login.code")' class="form-group" prop="code">
            <tiny-input :placeholder="t('login.codePlaceholder')" v-model="state.forgotInfo.code" autocomplete="off"
              aria-autocomplete="none">
              <template #suffix>
                <span class="emphasize" @click="getCode">{{ t('login.getCode') }}</span>
              </template></tiny-input>
          </tiny-form-item>
          <tiny-form-item :label='t("login.newPassword")' class="form-group" prop="password1">
            <tiny-input :placeholder="t('login.passwordPlaceholder')" type="password"
              v-model="state.forgotInfo.password1" autocomplete="new-password" aria-autocomplete="none"></tiny-input>
          </tiny-form-item>
          <tiny-form-item :label="t('login.confirmPassword')" class="form-group" prop="password2">
            <tiny-input :placeholder="t('login.password2Placeholder')" type="password"
              v-model="state.forgotInfo.password2" autocomplete="new-password" aria-autocomplete="none"></tiny-input>
          </tiny-form-item>

          <tiny-form-item label="">
            <tiny-button :text="t('msg.inform.reset')" type="primary" class="login-btn"
              @click="resetPassword"></tiny-button>
          </tiny-form-item>
        </tiny-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import {
  Form as TinyForm,
  FormItem as TinyFormItem,
  Button as TinyButton,
  Input as TinyInput,
  Select as TinySelect,
  Checkbox as TinyCheckbox
} from '@opentiny/vue'
import jlIcon from "@/views/components/jlIcon/index.vue";
import { reactive, ref, onMounted, onBeforeMount } from 'vue'
import { useI18n } from 'vue-i18n'
import { TinyNotify as Notify } from '@/utils.js'
import { LOCALE_OPTIONS } from '@/constants/locale.js'
import { useCommonStore } from "@/stores/modules/common";
import { useMenuStore } from "@/stores/modules/menu";
import { usePermissionStore } from '@/stores/modules/permission'
import { useRoute, useRouter } from "vue-router";

const { t, locale } = useI18n()
const route = useRoute()
const router = useRouter()
const commonStore = useCommonStore()
const menuStore = useMenuStore()
const permissionStore = usePermissionStore()

const state = reactive({
  loginInfo: { username: '', password: '', whseid: '' },
  whlist: [{ value: 'default', label: '默认仓库' }],
  lang: locale.value || 'zh_CN',
  forgetPasswordVisible: false,
  forgotInfo: {
    username: '',
    email: '',
    code: '',
    password1: '',
    password2: ''
  },
  forgetPasswordRules: {
    email: [{
      validator: function (rule, value, callback) {
        const reg = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!reg.test(state.forgotInfo.email)) {
          callback(new Error(t('login.validEmail')));
        } else {
          callback();
        }
      },
      trigger: ['blur'],
    }]
  }
})

const forgetPasswordRef = ref(null)

function handleLangChange(val) {
  locale.value = val
  localStorage.setItem('locale', val)
  state.lang = val
}

const login = async function (event) {
  event.preventDefault()

  const username = state.loginInfo.username
  const password = state.loginInfo.password
  const whseid = state.loginInfo.whseid

  if (!username || !password) {
    Notify({
      message: t('login.emptyError'),
      type: 'error',
      position: 'top-right',
      duration: 3000
    })
    return
  }
  if (!whseid) {
    Notify({
      message: t('login.selectWarehouse'),
      type: 'error',
      position: 'top-right',
      duration: 3000
    })
    return
  }

  commonStore.setUserInfo({ name: username, usrLoginname: username })
  commonStore.setJSESSIONID('mock-session')
  commonStore.setWhseid(whseid)
  
  await menuStore.loadMenus()
  await permissionStore.loadPermissions()

  sessionStorage.setItem('device', 'mobile')
  
  let redirect = route.query && route.query.redirect
  const targetRoute = redirect ? redirect : "/mobile/mobileMain"
  await router.push(targetRoute)
}

const handleForgotPassword = function () {
  state.forgetPasswordVisible = !state.forgetPasswordVisible
  if (state.forgetPasswordVisible) {
    state.forgotInfo.username = state.loginInfo.username
  }
}

const getCode = function () {
  forgetPasswordRef.value.validate((e) => {
    if (e) {
      Notify({
        message: t('login.getCodeS'),
        type: 'success',
        position: 'top-right',
        duration: 3000
      })
    }
  })
}

const resetPassword = function () {
  forgetPasswordRef.value.validate((e) => {
    if (!e) {
      return
    }
    if (!state.forgotInfo.username || !state.forgotInfo.email || !state.forgotInfo.code || !state.forgotInfo.password1 || !state.forgotInfo.password2) {
      Notify({
        message: t('login.pFullInfo'),
        type: 'error',
        position: 'top-right',
        duration: 3000
      })
      return
    }
    if (state.forgotInfo.password1 !== state.forgotInfo.password2) {
      Notify({
        message: t('login.tPasswordF'),
        type: 'error',
        position: 'top-right',
        duration: 3000
      })
      return
    }
    Notify({
      message: t('login.passwordResetS'),
      type: 'success',
      position: 'top-right',
      duration: 3000
    })
    state.loginInfo.username = state.forgotInfo.username
    handleForgotPassword()
  })
}

onMounted(function onMounted() {
  state.loginInfo.whseid = 'default'
  document.body.style.margin = '0'
})

onBeforeMount(function onBeforeMount() {
  document.body.style.margin = '0'
})
</script>

<style scoped>
body {
  background-color: #eef0f5;
  margin: 0;
}

.body {
  margin: 0;
}

.login-btn {
  width: 100%;
  margin: 10px 0px;
  background: linear-gradient(to right, #3bb6c8, #0f8ea0);
}

.login-page {
  display: flex;
  min-height: 100vh;
  justify-content: center;
  align-items: center;
  background-image: linear-gradient(to right bottom, #f7fafd, #e5f6ff, #cff4fc, #bbf1f2, #aceee0);
  overflow: none;
}

.login-left {
  width: 55%;
}

.login-logo-corner {
  position: absolute;
  top: 36px;
  left: 48px;
  width: 120px;
  height: auto;
  z-index: 10;
}

.login-illustration {
  width: 800px;
  margin-bottom: 32px;
  margin-top: 48px;
  margin-right: 156px;
}

.login-right {
  display: flex;
  justify-content: space-around;
  align-items: center;
}

.login-form {
  width: 400px;
  background: rgba(255, 255, 255, 1);
  border-radius: 14px;
  box-shadow: 0 8px 30px -8px rgba(14, 99, 111, 0.13);
  padding: 30px;
  display: flex;
  flex-direction: column;
  align-items: stretch;
}

.login-form h3 {
  font-size: 1.5rem;
  font-weight: 600;
  color: var(--tv-base-color-brand);
  margin-bottom: 18px;
  text-align: left;
}

.login-form .emphasize {
  color: var(--tv-base-color-brand);
}

.login-form label {
  font-size: 1rem;
  color: #4b5a67;
  margin-bottom: 6px;
}

.tiny-select .tiny-input__inner[readonly] {
  border: 1.5px solid #e5e7eb;
  border-radius: 8px;
  font-size: 1rem;
  padding: 0 14px;
  background: #f7fafd;
  transition: border 0.2s;
}

.login-form input[type='text'],
.login-form input[type='password'] {
  width: 340px;
  height: 40px;
  border: 1.5px solid #e5e7eb;
  border-radius: 8px;
  font-size: 1rem;
  padding: 0 14px;
  background: #f7fafd;
  transition: border 0.2s;
}

.login-form input:focus {
  border-color: #0e636f;
  outline: none;
  background: #fff;
}

.login-form .login-btn {
  height: 44px;
  background: #0e636f;
  color: #fff;
  font-size: 1.1rem;
  font-weight: 600;
  border: none;
  border-radius: 8px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: background 0.18s;
}

.login-form .login-btn:hover {
  background: rgba(14, 99, 111, 0.85);
  color: #fff;
}

.form-group {
  margin-bottom: 10px;
  display: flex;
  flex-direction: column;
  position: relative;
}

.form-group label {
  font-size: 1rem;
  color: #4b5a67;
  margin-bottom: 6px;
}

.form-group input,
.form-group select {
  width: 100%;
  height: 44px;
  border: 1.5px solid #e5e7eb;
  border-radius: 8px !important;
  font-size: 1rem;
  padding: 0 14px;
  background: #f7fafd;
  transition: border 0.2s;
}

.form-group input:focus,
.form-group select:focus {
  border-color: #0e636f;
  background: #fff;
}

.login-header {
  position: fixed;
  top: 0px;
  right: 0px;
  z-index: 30;
  padding: 20px;
  background: transparent;
  width: 100vw;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 0;
}

.login-header .login-header-item {
  height: 32px;
  display: flex;
  align-items: center;
  width: auto;
  min-width: 0;
  padding: 0 12px;
  white-space: nowrap;
}

.login-header .login-header-item a {
  font-size: 14px;
  color: #0e636f;
  text-decoration: none;
}

.login-header .tiny-select {
  width: 120px;
}

.login-header :deep(.tiny-input__suffix) {
  right: 30px !important;
}

.login-header :deep(.tiny-input__inner) {
  color: #0e636f;
  font-size: 14px;
  cursor: pointer;
  background: transparent;
  border: none;
}

.login-page .tiny-form :deep(.tiny-input__inner) {
  height: 40px !important;
  border-radius: 8px !important;
  background: #f7fafd;
  border: 2px solid transparent;
}

.login-page .tiny-form :deep(.tiny-input__inner:focus) {
  border: 2px solid #0e636f;
}

.login-right :deep(.tiny-form-item__label) {
  font-size: 16px;
  color: #4b5a67;
}

.login-remember-me {
  padding: 4px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.login-remember-me :deep(.tiny-checkbox) {
  margin-bottom: 0px;
}

.login-remember-me :deep(.tiny-checkbox__label),
.login-remember-me a {
  color: #4b5a67;
  font-size: 14px;
}

.back-forgot {
  font-size: 1.6rem;
  cursor: pointer;
}

.login-page {
  display: flex;
  min-height: 100vh;
  justify-content: center;
  align-items: center;
  background-image: linear-gradient(to right bottom, #f7fafd, #e5f6ff, #cff4fc, #bbf1f2, #aceee0);
  overflow: none;
  padding: 20px;
  box-sizing: border-box;
}

.login-left {
  width: 100%;
  display: none;
}

.login-right {
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
}

.login-form {
  width: 100%;
  max-width: 400px;
  background: rgba(255, 255, 255, 1);
  border-radius: 14px;
  box-shadow: 0 8px 30px -8px rgba(14, 99, 111, 0.13);
  padding: 20px;
  display: flex;
  flex-direction: column;
  align-items: stretch;
}

.form-group input,
.form-group select {
  width: 100%;
  height: 44px;
  border: 1.5px solid #e5e7eb;
  border-radius: 8px !important;
  font-size: 1rem;
  padding: 0 14px;
  background: #f7fafd;
  transition: border 0.2s;
  box-sizing: border-box;
}

::v-deep .tiny-form-item .tiny-form-item__content{
	width: 100% !important;
	text-align: center;
}

@media screen and (max-width: 768px) {
  .login-page {
    padding: 10px;
  }

  .login-form {
    padding: 0 15px;
  }

  .login-form h3 {
    font-size: 1.2rem;
  }

  .form-group {
    margin-bottom: 15px;
  }
}
</style>