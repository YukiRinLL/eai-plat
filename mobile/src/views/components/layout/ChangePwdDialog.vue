<template>
    <tiny-dialog-box :show-close="true" title="修改密码" width="800" v-model:visible="state.dialogCodeEditShow"
        @close="onClickPasswordCancel">
        <div>
            <tiny-form labelWidth="80px" labelPosition="top" :inline="true"   ref="formRef"
                label-width="80" :model="state.formObj">
                <tiny-row :flex="true" :gutter="20">
                    <tiny-col :span="6" :no="3">
                        <tiny-form-item label="登录名" prop="name">
                            <tiny-input placeholder="请输入" :disabled="true"
                                v-model="state.formObj.name"></tiny-input></tiny-form-item></tiny-col>
                    <tiny-col :span="6" :no="3">
                        <tiny-form-item label="旧密码" prop="password" :required="true">
                            <tiny-input placeholder="请输入" type="password"
                                v-model="state.formObj.password"></tiny-input></tiny-form-item>
                    </tiny-col>
                </tiny-row>
                <tiny-row :flex="true" :gutter="20">
                    <tiny-col :span="6" :no="3">
                        <tiny-form-item label="新密码" prop="login_pwd_for_update" :required="true">
                            <tiny-input placeholder="请输入" type="password"
                                v-model="state.formObj.login_pwd_for_update"></tiny-input></tiny-form-item></tiny-col>
                    <tiny-col :span="6" :no="3">
                        <tiny-form-item label="确认密码" prop="confirm_login_pwd" :required="true">
                            <tiny-input placeholder="请输入" type="password"
                                v-model="state.formObj.confirm_login_pwd"></tiny-input></tiny-form-item>
                    </tiny-col>
                </tiny-row>
            </tiny-form>
        </div>
        <template #footer>
            <tiny-button text="取消" @click="onClickPasswordCancel"></tiny-button>
            <tiny-button type="primary" style="margin-right: 10px" text="保存"
                @click="onClickPasswordInsert"></tiny-button></template>
    </tiny-dialog-box>
</template>
<script setup lang="jsx">
import {
    Form as TinyForm,
    FormItem as TinyFormItem,
    Button as TinyButton,
    Input as TinyInput,
    DialogBox as TinyDialogBox,
    TinyRow, TinyCol,
    TinyNotify
} from '@opentiny/vue'
import { useI18n } from 'vue-i18n'
import { reactive, ref, defineExpose, defineProps, defineEmits } from 'vue'
import { useCommonStore } from "@/stores/modules/common";
const { t } = useI18n()
const props = defineProps({})
const emit = defineEmits([])
const commonStore = useCommonStore()
const formRef = ref(null)
const state = reactive({
    dialogCodeEditShow: false,
    formObj: {
        name: commonStore.userInfo.usrLoginname || '',
        password: '',
        login_pwd_for_update: '',
        confirm_login_pwd: ''
    }
})
const onClickPasswordCancel = function () {
    state.dialogCodeEditShow = false;
    state.formObj = {
        name: commonStore.userInfo.usrLoginname || '',
        password: '',
        login_pwd_for_update: '',
        confirm_login_pwd: ''
    }
};
const onClickPasswordInsert = function () {
    formRef.value.validate((valid) => {
        if (valid) {
            if (state.formObj.login_pwd_for_update !== state.formObj.confirm_login_pwd) {
                TinyNotify(
                    {
                        type: 'error',
                        title: '提示',
                        message: '两次输入的新密码不一致，请重新输入！',
                        position: 'top-right'
                    }
                )
                return
            }
            state.dialogCodeEditShow = false;
            TinyNotify(
                {
                    type: 'success',
                    title: '提示',
                    message: '保存成功',
                    position: 'top-right'
                }
            )
        } else {
            console.log('error submit!!');
            return false;
        }
    });
};
const openDialog = () => {
    state.dialogCodeEditShow = true;
};
defineExpose({ openDialog });
</script>
<style scoped></style>