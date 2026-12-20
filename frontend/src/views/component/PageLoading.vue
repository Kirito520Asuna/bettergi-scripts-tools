<!--
  加载遮罩组件
  1. 默认铺满「所在容器」：position:absolute + inset:0，覆盖最近的定位祖先；
     若宿主是 static（absolute 会逃逸到初始包含块），组件按需临时补齐 position:relative 并在卸载时还原
  2. fullscreen 为 true 时才 Teleport 到 body 并用 position:fixed 铺满视口，
     避免容器模式的节点被祖先的 overflow/transform 裁剪，也避免全屏模式受祖先影响
  3. v-if + Transition：隐藏时彻底卸载，停止动画帧并带有淡入淡出
  4. 颜色全部走 CSS 变量并优先取 Element Plus 主题变量，深浅主题只需覆盖变量
  用法：容器模式 <PageLoading :loading="isLoading" text="页面加载中" />
        全屏模式 <PageLoading :loading="isLoading" fullscreen dark />
-->
<template>
  <Teleport to="body" :disabled="!fullscreen">
    <Transition name="page-loading-fade">
      <div
          v-if="loading"
          ref="overlay"
          class="page-loading"
          :class="{ 'is-dark': dark, 'is-fullscreen': fullscreen }"
          :style="zIndex ? { zIndex } : null"
          role="status"
          aria-live="polite"
          aria-busy="true"
      >
        <div class="loading-box">
          <!-- 圆点跳动 -->
          <div v-if="dots" class="loading-dots" aria-hidden="true">
            <span v-for="item in 3" :key="item"></span>
          </div>
          <!-- 旋转圆环 -->
          <div v-else class="loading-circle" aria-hidden="true"></div>
          <!-- 加载文字 -->
          <div class="loading-text">{{ text }}</div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { onBeforeUnmount, ref, watch } from 'vue'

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
  },
  // 深色遮罩主题（适用于深色玻璃拟态页面）
  dark: {
    type: Boolean,
    default: false
  },
  // 是否覆盖整个视口；默认 false，仅覆盖最近的定位祖先容器
  fullscreen: {
    type: Boolean,
    default: false
  },
  // 自定义层级：容器模式默认 10，全屏模式默认 9999（需盖过 el-dialog 2000+）
  zIndex: {
    type: [Number, String],
    default: null
  }
})

const overlay = ref(null)
// 记录被临时改写过的宿主容器与其原始 position，便于还原
let positionedHost = null
let originalPosition = ''

const restoreHost = () => {
  if (positionedHost) {
    positionedHost.style.position = originalPosition
    positionedHost = null
  }
}

watch([overlay, () => props.fullscreen], ([el, isFullscreen]) => {
  restoreHost()
  if (!el || isFullscreen) return
  const host = el.parentElement
  if (!host || host === document.body) return
  if (getComputedStyle(host).position === 'static') {
    originalPosition = host.style.position
    host.style.position = 'relative'
    positionedHost = host
  }
})

onBeforeUnmount(restoreHost)
</script>

<style scoped lang="scss">
.page-loading {
  --loading-mask: rgba(255, 255, 255, 0.75);
  --loading-color: #666;
  --loading-accent: var(--el-color-primary, #409eff);
  --loading-track: #e5e7eb;

  /* 默认：铺满所在容器 */
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--loading-mask);
  backdrop-filter: blur(2px);
  user-select: none;
  z-index: 10;

  /* 全屏：脱离文档树后铺满视口 */
  &.is-fullscreen {
    position: fixed;
    z-index: 9999;
  }

  &.is-dark {
    --loading-mask: rgba(0, 0, 0, 0.65);
    --loading-color: #fff;
    --loading-track: #333;
  }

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
      background-color: var(--loading-accent);
      animation: bgi-loading-bounce 1.4s infinite ease-in-out both;

      &:nth-child(1) {
        animation-delay: -0.32s;
      }

      &:nth-child(2) {
        animation-delay: -0.16s;
      }
    }
  }

  .loading-circle {
    width: 48px;
    height: 48px;
    border: 4px solid var(--loading-track);
    border-top-color: var(--loading-accent);
    border-radius: 50%;
    animation: bgi-loading-spin 1s linear infinite;
  }

  .loading-text {
    font-size: 14px;
    color: var(--loading-color);
  }
}

@keyframes bgi-loading-bounce {
  0%, 80%, 100% {
    transform: scale(0);
  }
  40% {
    transform: scale(1);
  }
}

@keyframes bgi-loading-spin {
  to {
    transform: rotate(360deg);
  }
}

/* 遮罩淡入淡出 */
.page-loading-fade-enter-active,
.page-loading-fade-leave-active {
  transition: opacity 0.2s ease;
}

.page-loading-fade-enter-from,
.page-loading-fade-leave-to {
  opacity: 0;
}

/* 尊重系统「减少动态效果」偏好：停掉跳动/旋转与淡入淡出，仅保留静态指示器 */
@media (prefers-reduced-motion: reduce) {
  .page-loading {
    .loading-dots span,
    .loading-circle {
      animation: none;
    }
  }

  .page-loading-fade-enter-active,
  .page-loading-fade-leave-active {
    transition: none;
  }
}
</style>
