<template>
  <el-dialog
      v-if="visible"
      v-model="visible"
      :width="dialogWidth"
      :close-on-click-modal="false"
      append-to-body
      class="api-config-dialog"
  >
    <template #header>
      <div class="dialog-header">
        <el-icon>
          <Connection/>
        </el-icon>
        <span>JS 及配置 API</span>
      </div>
    </template>
    <div class="api-dialog-content">
      <div class="api-grid">
        <div class="api-item" v-for="(item,index) in apiList" :key="index">
          <div class="api-item-header">
            <span class="api-name">{{ item.name }}</span>
            <el-tag size="small" type="info" effect="plain">API {{ index + 1 }}</el-tag>
          </div>
          <div class="api-value-container">
            <code class="api-value">{{ item.value }}</code>
          </div>
          <div class="api-actions" v-if="item.to || item.auth_copy">
            <el-tooltip v-if="item.to" :content="item.to.desc" placement="top">
              <el-button
                  type="primary"
                  size="small"
                  icon="Link"
                  @click="item.to.click(item.to.value)"
              >
                {{ item.to.text }}
              </el-button>
            </el-tooltip>
            <el-tooltip v-if="item.auth_copy" content="复制到剪贴板" placement="top">
              <el-button
                  type="success"
                  size="small"
                  icon="DocumentCopy"
                  @click="copyToClipboard(item.value)"
              >
                复制
              </el-button>
            </el-tooltip>
          </div>
        </div>
      </div>
      <div v-if="!apiList || apiList.length === 0" class="empty-state">
        <el-empty description="暂无可用 API" :image-size="80"/>
      </div>
    </div>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="visible = false">关闭</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import {computed} from 'vue'
import {CopyToClipboard} from "@utils/local.js";

defineProps({
  /** API 列表：[{ name, value, auth_copy, to }] */
  apiList: {type: Array, default: () => []},
})
const visible = defineModel({type: Boolean, default: false})

/** 弹窗宽度：小屏自适应 */
const dialogWidth = computed(() => {
  if (typeof window !== 'undefined') {
    return window.innerWidth <= 768 ? '90%' : '680px'
  }
  return '680px'
})

/**
 * 复制文本到剪贴板
 * @param {string} text 待复制文本
 * @returns {void}
 */
const copyToClipboard = (text) => {
  CopyToClipboard(text)
};
</script>

<style lang="scss">
@use '@scss/auto-plan-dark-glass.scss' as glass;

/* 黑色毛玻璃弹窗（append-to-body teleport 到 body，需非 scoped） */
@include glass.popup('.api-config-dialog');

/* API 卡片专属暗色 */
.api-config-dialog {
  .el-dialog__body {
    padding: 20px 24px;
  }

  .dialog-header {
    display: flex;
    align-items: center;
    gap: 8px;
    color: #f3f4f6;
    font-weight: 600;

    .el-icon {
      color: #7dd3fc;
    }
  }

  .api-item {
    background: rgba(255, 255, 255, 0.06);
    border: 1px solid rgba(255, 255, 255, 0.1);
    border-left: 3px solid #409eff;

    &:hover {
      background: rgba(255, 255, 255, 0.09);
      border-left-color: #7dd3fc;
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.35);
    }
  }

  .api-name {
    color: #e5e7eb;
  }

  .api-value-container {
    background: rgba(0, 0, 0, 0.35);
    border: 1px solid rgba(255, 255, 255, 0.08);
  }

  .api-value {
    color: #7dd3fc;
  }

  .api-dialog-content {
    &::-webkit-scrollbar-track {
      background: rgba(255, 255, 255, 0.05);
    }

    &::-webkit-scrollbar-thumb {
      background: rgba(255, 255, 255, 0.2);

      &:hover {
        background: rgba(255, 255, 255, 0.35);
      }
    }
  }

  .empty-state {
    color: #9ca3af;
  }
}
</style>