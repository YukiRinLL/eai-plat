<template>
	<div class="user-center-page">
		<div class="user-center-header">
			<h2 class="page-title">个人中心</h2>
		</div>
		<tiny-card class="info-card" style="width:auto">
			<div class="user-profile">
				<div class="avatar-wrapper">
					<img :src="userInfo.avatar" alt="头像" class="user-avatar" />
				</div>
				<div class="profile-detail">
					<h3>{{ userInfo.nickname }}</h3>
					<tiny-tag v-if="userInfo.isAdmin" type="primary" size="small">
						{{ userInfo.username }}
					</tiny-tag>
					<p class="company">{{ userInfo.company }}</p>
				</div>
			</div>
		</tiny-card>
		<div class="function-list">
			<div class="function-item" @click="handleBindWechat">
				<svg class="function-icon" viewBox="0 0 24 24" fill="#1e88e5">
					<path
						d="M12 2C6.48 2 2 6.48 2 12c0 1.54.36 3.04.99 4.41L1 22l5.22-2.25c1.14.4 2.34.63 3.58.63 5.52 0 10-4.48 10-10S17.52 2 12 2zm-1 17.93c-3.95-.49-7-3.85-7-7.93 0-.62.08-1.21.21-1.79L9 15v1c0 1.1.9 2 2 2v1.93zm6.9-2.54c-.26-.81-1-1.39-1.9-1.39h-1v-3c0-.55-.45-1-1-1H8v-2h2c.55 0 1-.45 1-1V7h2c1.1 0 2-.9 2-2v-.41c2.93 1.19 5 4.06 5 7.41 0 2.08-.8 3.97-2.1 5.39z" />
				</svg>
				<span class="function-text">绑定微信账户</span>
				<p type="secondary" class="function-suffix">未绑定</p>
			</div>

			<div class="function-item" @click="handleCheckUpdate">
				<svg class="function-icon" viewBox="0 0 24 24" fill="#1e88e5">
					<path
						d="M12 4V1L8 5l4 4V6c3.31 0 6 2.69 6 6 0 1.01-.25 1.97-.7 2.8l1.46 1.46C19.54 15.03 20 13.57 20 12c0-4.42-3.58-8-8-8zm0 14c-3.31 0-6-2.69-6-6 0-1.01.25-1.97.7-2.8L5.24 7.74C4.46 8.97 4 10.43 4 12c0 4.42 3.58 8 8 8v3l4-4-4-4v3z" />
				</svg>
				<span class="function-text">升级检查</span>
				<p type="secondary" class="function-suffix">{{ currentVersion }}</p>
			</div>

			<div class="function-item" @click="handleClientSetting">
				<svg class="function-icon" viewBox="0 0 24 24" fill="#1e88e5">
					<path
						d="M19.14 12.94c.04-.3.06-.61.06-.94 0-.32-.02-.64-.07-.94l2.03-1.58c.18-.14.23-.41.12-.61l-1.92-3.32c-.12-.22-.37-.29-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94l-.36-2.54c-.04-.24-.24-.41-.48-.41h-3.84c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96c-.22-.08-.47 0-.59.22L2.74 8.87c-.12.21-.08.47.12.61l2.03 1.58c-.05.3-.09.63-.09.94s.02.64.07.94l-2.03 1.58c-.18.14-.23.41-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32c.12-.22.07-.47-.12-.61l-2.01-1.58zM12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z" />
				</svg>
				<span class="function-text">客户端设置</span>
			</div>

			<div class="function-item" @click="handleResetPassword">
				<svg class="function-icon" viewBox="0 0 24 24" fill="#1e88e5">
					<path
						d="M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1 1.71 0 3.1 1.39 3.1 3.1v2z" />
				</svg>
				<span class="function-text">修改密码</span>
			</div>

			<div class="function-item logout-item" @click="handleLogout">
				<svg class="function-icon" viewBox="0 0 24 24" fill="#ff4d4f">
					<path
						d="M17 7l-1.41 1.41L18.17 11H8v2h10.17l-2.58 2.58L17 17l5-5zM4 5h8V3H4c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h8v-2H4V5z" />
				</svg>
				<span class="function-text">退出/注销</span>
			</div>
		</div>
		<div class="footer">
		</div>
		<tiny-drawer title="修改密码" :visible="visible" @update:visible="visible = $event" @close="onClose" @confirm="confirm">
			<div>
				<tiny-form ref="ruleFormRef" :model="createData" :rules="rules" validate-type="text" label-position="left">
					<tiny-form-item label="用户名" prop="name">
						<tiny-input v-model="createData.name" disabled ></tiny-input>
					</tiny-form-item>
					<tiny-form-item label="旧密码" prop="password">
						<tiny-input v-model="createData.password" type="password" clearable show-password></tiny-input>
					</tiny-form-item>
					<tiny-form-item label="新密码" prop="login_pwd_for_update">
						<tiny-input v-model="createData.login_pwd_for_update" type="password" clearable show-password></tiny-input>
					</tiny-form-item>
					<tiny-form-item label="确认新密码" prop="confirm_login_pwd">
						<tiny-input v-model="createData.confirm_login_pwd" type="password" clearable show-password></tiny-input>
					</tiny-form-item>
					<div style="text-align: center;margin-top:35px;">
						<tiny-button
						type="primary"
						style="margin: 0 5px 0 5px"
						text="确认"
						class="tinybutton-kujok"
						@click="onClickSubmit"
						></tiny-button>
					</div>
				</tiny-form>
			</div>
		</tiny-drawer>
	</div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import {
    TinyCard, TinyTag, TinySelect, TinyModal, TinyNotify,TinyDrawer,TinyForm, TinyFormItem, TinyInput, TinyButton 
} from '@opentiny/vue';
import { useCommonStore } from "@/stores/modules/common";
import { useMenuStore } from "@/stores/modules/menu";
const menuStore = useMenuStore();
import { useHistoryStore } from "@/stores/modules/history";
import { request,Tnotify }  from '@/utils.js';
const historyStore = useHistoryStore();

const router = useRouter();
const commonStore = useCommonStore();
const visible = ref(false);
const userInfo = reactive({
    avatar: 'https://fuss10.elemecdn.com/e/5d/4a731a90594a4af544c0c25941171jpeg.jpeg',
    nickname: '管理员',
    username: 'admin',
    isAdmin: true,
    company: 'XX科技有限公司'
});

const currentVersion = ref('v1.0.0');

const state = reactive({
    lang: 'zh_CN',
    LOCALE_OPTIONS: [
        { label: '中文', value: 'zh_CN' },
        { label: 'English', value: 'en_US' }
    ]
});

const handleLogout = async () => {
	let res = await TinyModal.confirm('确认退出当前账号吗？');
    if (res === 'confirm') {
		fetch('/j_spring_security_logout', {
			method: 'GET'
		})
			.then((e) => {
			localStorage.removeItem('token')
			localStorage.removeItem('usrLoginname')
			localStorage.removeItem('whseid')
			localStorage.removeItem('menu')
			localStorage.removeItem('history')
			localStorage.removeItem('common')
			localStorage.removeItem('permission')
			localStorage.removeItem('device')
			commonStore.logout()
			menuStore.clearMenus()
			historyStore.closeAllTags()
			router.push('/mobile/login')
			})
	}

};

const handleBindWechat = () => {
    TinyNotify({
        type: 'info',
        title: '跳转微信绑定页',
        message: '跳转微信绑定页',
        position: 'top-right',
        duration: 5000,
        customClass: 'my-custom-cls'
    })
}
const handleCheckUpdate = () => {
    TinyNotify({
        type: 'info',
        title: '检查更新中',
        message: '检查更新中',
        position: 'top-right',
        duration: 5000,
        customClass: 'my-custom-cls'
    });
}
const handleClientSetting = () => {
    TinyNotify({
        type: 'info',
        title: '跳转客户端设置',
        message: '跳转客户端设置',
        position: 'top-right',
        duration: 5000,
        customClass: 'my-custom-cls'
    });
}
const handleResetPassword = () => {
	createData.value.name = commonStore.userInfo.usrLoginname || ''
	visible.value = true;
}
const createData = ref({
	check_pas:'',
  name: '',
  password: '',
  login_pwd_for_update: '',
  confirm_login_pwd: '',
})
let validatePass = (rule, value, callback) => {
  if (!/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]).{8,}$/.test(value)) {
    callback(new Error('最少八个字符，至少包含一个大写字母，一个特殊符号，一个小写字母和一个数字'))
  }else if(createData.value.login_pwd_for_update === createData.value.password){
	callback(new Error('新密码不能与旧密码相同'))
  } else {
    callback()
  }
}
const ruleFormRef = ref()
const rules = ref({
  password: [
    { required: true, message: '必填', trigger: 'blur' },
    { validator: validatePass, trigger: 'blur' }
  ],
  login_pwd_for_update: [
	{ required: true, message: '必填', trigger: 'blur' },
	{ validator: validatePass, trigger: 'blur' }
  ],
  confirm_login_pwd: [
	{ required: true, message: '必填', trigger: 'blur' },
	{
	  validator: (rule, value, callback) => {
		if (value !== createData.value.login_pwd_for_update) {
		  callback(new Error('两次输入密码不一致'))
		} else {
		  callback()
		}
	  },
	  trigger: 'blur'
	}
  ]
})
const labelPositionValue = ref('left')
const onClose = () => {
	ruleFormRef.value.clearValidate()
	visible.value = false;
	createData.value={}
};
async function onClickSubmit(event) {
    try {
		ruleFormRef.value.validate().then(() => {
			createData.value.check_pas=createData.value.login_pwd_for_update
			const res = request('plat_login_user_update_login_pwd_self', createData.value)
			if (res.status == 'success') {
				Tnotify('success', '密码修改成功')
				visible.value = false;
				createData.value={}
			}else{
				Tnotify('error', '密码修改失败')
			}
		})
    } catch (error) {
      console.error(error)
    }
  }
onMounted(() => {
   
});
</script>
<style scoped>
.user-center-page {
	height: 100vh;
	overflow: hidden;
	background-color: #f5f7fa;
	display: flex;
	flex-direction: column;
}
.tinybutton-kujok {
  background-color: #0e636f;
  width: 350px;
}
.user-center-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 12px 16px;
	background: linear-gradient(to right, #3bb6c8, #0f8ea0);
	color: #fff;
}

.user-center-header .page-title {
	font-size: 18px;
	font-weight: 600;
	margin: 0;
}

.lang-select :deep(.tiny-select__input) {
	color: #fff;
	background: transparent;
	border: none;
}

.lang-select :deep(.tiny-select__suffix) {
	color: #fff;
}

.info-card {
	margin: 16px;
	border-radius: 16px;
	box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
	overflow: hidden;
	background: #fff;
}

.user-profile {
	display: flex;
	align-items: center;
	padding: 24px;
}

.avatar-wrapper {
	width: 80px;
	height: 80px;
	border-radius: 50%;
	overflow: hidden;
	margin-right: 16px;
	border: 2px solid #f0f2f5;
}

.user-avatar {
	width: 100%;
	height: 100%;
	object-fit: cover;
}

.profile-detail h3 {
	font-size: 18px;
	font-weight: 600;
	margin-bottom: 8px;
	color: #333;
}

.profile-detail .company {
	font-size: 14px;
	color: #666;
	margin-top: 4px;
}

.function-list {
	flex: 1;
	margin: 0 16px;
	border-radius: 16px;
	overflow: hidden;
	background: #fff;
	box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.function-item {
	display: flex;
	align-items: center;
	padding: 18px;
	border-bottom: 1px solid #f0f2f5;
	cursor: pointer;
	transition: background-color 0.2s;
}

.function-item:hover {
	background-color: #f8f9fa;
}

.function-item:last-child {
	border-bottom: none;
}

.function-icon {
	width: 24px;
	height: 24px;
	margin-right: 12px;
}

.function-text {
	flex: 1;
	font-size: 16px;
	color: #333;
}

.function-suffix {
	font-size: 14px;
	color: #999;
}

.logout-item {
	color: #ff4d4f;
}

.logout-item .function-icon {
	color: #ff4d4f;
}
</style>