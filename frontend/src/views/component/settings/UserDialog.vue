<template>
  <el-dialog
      v-model="visible"
      title="修改用户信息"
      width="480px"
      :close-on-click-modal="false"
      @closed="resetUserInfoForm"
  >
    <el-form :model="form" :rules="userInfoRules" label-width="100px">
      <el-form-item label="新用户名" prop="username">
        <el-input v-model="form.username" placeholder="请输入新用户名" clearable />
      </el-form-item>
      <el-form-item label="新密码" prop="password">
        <el-input v-model="form.password" type="password" placeholder="请输入新密码" show-password clearable />
      </el-form-item>
      <el-form-item label="确认密码" prop="confirmPassword">
        <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" show-password clearable />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="handleUpdateUserInfo">确认修改</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import {onMounted, reactive} from "vue";
import {ElMessage} from "element-plus";
import {getCurrentUserName, updateUserInfo} from "@api/auth/login.js";
import {ShowConfirm} from "@utils/global.js";

const visible = defineModel({type: Boolean, default: false})
/** 当前用户名（同步给父级摘要卡片展示） */
const username = defineModel('username', {type: String, default: ''})
const emit = defineEmits(['updated'])

// 用户信息表单
const form = reactive({
  username: '',
  password: '',
  confirmPassword: ''
})

// 表单验证规则
const userInfoRules = {
  username: [
    {required: true, message: '请输入用户名', trigger: 'blur'},
    {min: 3, max: 20, message: '用户名长度应在3-20个字符之间', trigger: 'blur'}
  ],
  password: [
    {required: true, message: '请输入密码', trigger: 'blur'},
    {min: 6, message: '密码长度至少6位', trigger: 'blur'}
  ],
  confirmPassword: [
    {required: true, message: '请确认密码', trigger: 'blur'},
    {
      validator: (rule, value, callback) => {
        if (value !== form.password) {
          callback(new Error('两次输入的密码不一致'));
        } else {
          callback();
        }
      },
      trigger: 'blur'
    }
  ]
}

// 修改用户信息
const handleUpdateUserInfo = async () => {
  if (form.password !== form.confirmPassword) {
    ElMessage.error('两次输入的密码不一致');
    return;
  }

  try {
    await ShowConfirm('确定要修改用户信息吗？修改后需要重启服务才能生效');

    const response = await updateUserInfo(form.username, form.password);
    if (response.code === 200) {
      emit('updated')
      ElMessage.success('用户信息修改成功，重启服务后生效');
      // 清空表单
      form.username = '';
      form.password = '';
      form.confirmPassword = '';
      visible.value = false;
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('修改用户信息失败:', error);
      ElMessage.error('修改用户信息失败: ' + (error.message || '未知错误'));
    }
  }
}

// 重置用户信息表单
const resetUserInfoForm = async () => {
  form.username = await getCurrentUserName();
  username.value = form.username
  form.password = '';
  form.confirmPassword = '';
}

onMounted(async () => {
  form.username = await getCurrentUserName()
  username.value = form.username
})
</script>