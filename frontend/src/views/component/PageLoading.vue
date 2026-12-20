<template>
  <!-- 全屏遮罩 -->
  <div class="page-loading" v-show="loading">
    <div class="loading-box">
      <!-- 圆点跳动 -->
      <div v-if="dots" class="loading-dots">
        <span></span>
        <span></span>
        <span></span>
      </div>
      <!-- 旋转圆环 -->
      <div v-else class="loading-circle"></div>
      <!-- 加载文字 -->
      <div class="loading-text">{{ text }}</div>
    </div>
  </div>
</template>

<script setup>
import { defineProps } from 'vue'
const props = defineProps({
  loading: {
    type: Boolean,
    default: false
  },
  text: {
    type: String,
    default: '加载中...'
  },
  dots: {
    type: Boolean,
    default: true
  }
})
</script>

<style scoped lang="scss">
.page-loading {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(255, 255, 255, 0.75);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;

  .loading-box {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 16px;
  }

  .loading-dots {
    display: flex;
    gap: 6px;
    span {
      width: 12px;
      height: 12px;
      border-radius: 50%;
      background-color: #409eff;
      animation: bounce 1.4s infinite ease-in-out both;
      &:nth-child(1) { animation-delay: -0.32s; }
      &:nth-child(2) { animation-delay: -0.16s; }
    }
  }
  @keyframes bounce {
    0%, 80%, 100% { transform: scale(0); }
    40% { transform: scale(1); }
  }

  .loading-circle {
    width: 48px;
    height: 48px;
    border: 4px solid #e5e7eb;
    border-top-color: #409eff;
    border-radius: 50%;
    animation: spin 1s linear infinite;
  }

  .loading-text {
    font-size: 14px;
    color: #666;
  }
}

.page-loading.dark {
  background: rgba(0,0,0,0.65);
  .loading-text {
    color: #fff;
  }
  .loading-circle {
    border-color: #333;
    border-top-color: #409eff;
  }
}

@keyframes spin {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}
</style>
