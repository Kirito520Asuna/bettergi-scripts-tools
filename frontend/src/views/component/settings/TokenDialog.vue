<template>
  <el-dialog
      v-model="visible"
      title="修改Token"
      width="480px"
      :close-on-click-modal="false"
      @closed="loadTokenInfo"
  >
    <el-form :model="form" :rules="tokenRules" label-width="100px">
      <el-form-item label="Token名称" prop="tokenName">
        <el-input v-model="form.tokenName" placeholder="请输入Token名称" clearable />
      </el-form-item>
      <el-form-item label="Token值" prop="tokenValue">
        <el-input v-model="form.tokenValue" type="password" placeholder="请输入Token值" show-password clearable />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="handleUpdateToken">确认修改</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import {onMounted, reactive} from "vue";
import {ElMessage} from "element-plus";
import {getTokenInfo, updateToken} from "@api/auth/token.js";
import {ShowConfirm} from "@utils/global.js";

const visible = defineModel({type: Boolean, default: false})
/** 当前令牌名称（同步给父级摘要卡片展示） */
const tokenName = defineModel('tokenName', {type: String, default: ''})

// Token信息表单
const form = reactive({
  tokenName: '',
  tokenValue: ''
})

const tokenRules = {
  tokenName: [
    {required: true, message: '请输入Token名称', trigger: 'blur'}
  ],
  tokenValue: [
    {required: true, message: '请输入Token值', trigger: 'blur'}
  ]
}

// 加载Token信息
const loadTokenInfo = async () => {
  try {
    const response = await getTokenInfo();
    if (response.code === 200) {
      form.tokenName = response.data.name || '';
      form.tokenValue = response.data.value || '';
      tokenName.value = form.tokenName
    }
  } catch (error) {
    console.error('获取Token信息失败:', error);
    ElMessage.error('获取Token信息失败');
  }
}

// 修改Token信息
const handleUpdateToken = async () => {
  try {
    await ShowConfirm('确定要修改授权Token吗？修改后需要重启服务才能生效');

    const response = await updateToken(form.tokenName, form.tokenValue);
    if (response.code === 200) {
      ElMessage.success('Token信息修改成功，重启服务后生效');
      visible.value = false;
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('修改Token信息失败:', error);
      ElMessage.error('修改Token信息失败: ' + (error.message || '未知错误'));
    }
  }
}

onMounted(loadTokenInfo)
</script>