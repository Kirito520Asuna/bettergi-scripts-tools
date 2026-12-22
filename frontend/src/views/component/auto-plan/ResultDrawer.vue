<template>
  <el-drawer
      v-model="visible"
      direction="rtl"
      :with-header="true"
      :close-on-press-escape="true"
      :modal="true"
      class="result-drawer"
  >
    <template #header>
      <span style="font-weight: bold; color: #409eff;">配置结果预览</span>
    </template>

    <div class="drawer-content">
      <!-- Json 配置卡片 -->
      <div class="result-card">
        <div class="card-header">
          <label class="result-key">Json配置</label>
          <el-tooltip content="复制到剪贴板" placement="top">
            <el-button
                type="primary"
                size="small"
                icon="DocumentCopy"
                @click="copyToClipboard(getJson())"
            >
              复制
            </el-button>
          </el-tooltip>
        </div>
        <pre class="result code-block">{{ getJson() || '暂无返回数据' }}</pre>
      </div>

      <!-- 语法 key 卡片 -->
      <div class="result-card" style="margin-top: 24px;">
        <div class="card-header">
          <label class="result-key">语法key</label>
          <el-tooltip content="复制到剪贴板" placement="top">
            <el-button
                type="success"
                size="small"
                icon="DocumentCopy"
                @click="copyToClipboard(getKey())"
            >
              复制
            </el-button>
          </el-tooltip>
        </div>
        <pre class="result code-block">{{ getKey() || '暂无返回数据' }}</pre>
      </div>
    </div>

    <!-- 可选：底部操作 -->
    <template #footer>
      <div style="text-align: right;">
        <el-button @click="visible = false">关闭</el-button>
      </div>
    </template>
  </el-drawer>
</template>

<script setup>
import {CopyToClipboard} from "@utils/local.js";

defineProps({
  /** 获取 Json 配置预览文本的函数 */
  getJson: {type: Function, required: true},
  /** 获取语法 key 文本的函数 */
  getKey: {type: Function, required: true},
})
const visible = defineModel({type: Boolean, default: false})

/**
 * 复制文本到剪贴板
 * @param {string} text 待复制文本
 * @returns {void}
 */
const copyToClipboard = (text) => {
  CopyToClipboard(text)
};
</script>

<style scoped lang="scss">
@use '@scss/auto_plan_config.scss';
</style>