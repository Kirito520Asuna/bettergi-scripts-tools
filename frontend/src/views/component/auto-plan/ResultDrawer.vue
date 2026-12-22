<template>
  <el-drawer
      v-model="visible"
      direction="rtl"
      :with-header="true"
      :close-on-press-escape="true"
      :modal="true"
      append-to-body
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
/* 隐藏所有滚动条，但保持可滚动功能 */
* {
  -ms-overflow-style: none !important;
  scrollbar-width: none !important;
}

*::-webkit-scrollbar {
  display: none !important;
  width: 0 !important;
  height: 0 !important;
}

/* 抽屉自定义样式 */
.result-drawer {
  min-width: 80% !important;
}

.drawer-content {
  padding: 0 16px 24px;
  height: 100%;
  overflow-y: auto;
  backdrop-filter: blur(6px);
}

.result-card {
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  backdrop-filter: blur(10px); /* 毛玻璃效果 */
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: linear-gradient(135deg, #29cbc5, #cf12e3);
  border-bottom: 1px solid #e9ecef;
}

.result-key {
  background-color: #ffffff;
  color: #000000;
  padding: 10px 15px;
  border-radius: 8px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  display: inline-block;
  font-weight: bold;
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  }
}

.result-key {
  margin: 0;
  font-size: 1.1rem;
  font-weight: 600;
  color: #303133;
}

.result {
  flex: 1;
  background: linear-gradient(135deg, #ffda47, #ffffff);
  padding: 15px;
  border-radius: 8px;
  white-space: pre-wrap;
  font-family: monospace;
  font-size: 0.9rem;
  color: #ff09c5;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.code-block {
  margin: 0;
  padding: 16px;
  background: linear-gradient(135deg, #ddb568, #ffffff);
  color: rgb(230, 0, 103);
  font-family: 'Consolas', 'Courier New', monospace;
  font-size: 0.94rem;
  line-height: 1.5;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 45vh;
  overflow-y: auto;
}

.el-button.is-disabled {
  background-color: #e0e0e0;
  color: #999;
  cursor: not-allowed;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .result-drawer {
    min-width: 90% !important;
  }

  .result-card {
    border-radius: 8px;
  }

  .card-header {
    padding: 10px 12px;
  }

  .result-key {
    padding: 8px 12px;
    font-size: 0.9rem;
  }

  .result {
    padding: 12px;
    font-size: 0.85rem;
  }

  .code-block {
    padding: 12px;
    font-size: 0.85rem;
    max-height: 40vh;
  }

  .result-key {
    font-size: 1rem;
  }
}

@media (max-width: 480px) {
  .result-drawer {
    min-width: 95% !important;
  }

  .result-card {
    border-radius: 6px;
    box-shadow: 0 1px 6px rgba(0, 0, 0, 0.05);
  }

  .card-header {
    padding: 8px 10px;
  }

  .result-key {
    padding: 7px 10px;
    font-size: 0.85rem;
    border-radius: 6px;
  }

  .result {
    padding: 10px;
    font-size: 0.8rem;
    border-radius: 6px;
  }

  .code-block {
    padding: 10px;
    font-size: 0.8rem;
    max-height: 35vh;
    border-radius: 6px;
  }

  .result-key {
    font-size: 0.95rem;
  }
}
</style>

<style lang="scss">
@use '@scss/auto-plan-dark-glass.scss' as glass;

@include glass.popup('.result-drawer', true);
</style>