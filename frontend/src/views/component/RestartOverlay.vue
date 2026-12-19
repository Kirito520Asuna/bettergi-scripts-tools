<!--
  重启遮罩层组件
  自持可见状态，对外暴露 start() 触发重启流程（含二次确认）。
  重启执行期间自动展示全屏遮罩，完成后自动关闭。
-->
<script setup>
import { ref } from "vue";
import { restart } from "@api/web/web.js";

// 遮罩层可见状态
const visible = ref(false);

/**
 * 触发重启流程
 * @param {Array} applicationIds - 需要重启的应用程序ID列表（可选，默认全部）
 */
const start = async (applicationIds) => {
  await restart(visible, applicationIds);
};

defineExpose({ start });
</script>

<template>
  <div v-if="visible" class="restart-overlay" @keydown.esc.prevent tabindex="0">
    <div class="restart-modal">
      <div class="warning-header">
        <h3>系统正在重启</h3>
      </div>

      <div class="spinner"></div>

      <div class="loading-text">正在执行重启</div>

      <p class="hint">
        请勿关闭界面或刷新<br>
        预计需要 1–5 分钟，完成后将自动跳转
      </p>
    </div>
  </div>
</template>

<style scoped lang="scss">
.restart-overlay {
    position: fixed;
    inset: 0;
    background: rgba(0, 0, 0, 0.75);
    z-index: 9999;
    display: flex;
    align-items: center;
    justify-content: center;
    user-select: none; /* 防止選取文字 */
    -webkit-user-select: none;

    .restart-modal {
        background: white;
        padding: 2.5rem;
        border-radius: 12px;
        text-align: center;
        min-width: 320px;
        max-width: 420px;
        box-shadow: 0 10px 30px rgba(0, 0, 0, 0.4);
        pointer-events: auto;

        .warning-header {
            h3 {
                font-size: 1.7rem;
            }
        }

        .spinner {
            width: 60px;
            height: 60px;
            margin: 20px auto;
            border: 4px solid rgba(255, 255, 255, 0.1);
            border-top-color: #409eff;
            border-radius: 50%;
            animation: spin 1s linear infinite;
        }

        .loading-text {
            font-size: 1.5rem;
        }

        .hint {
            font-size: 1rem;
        }
    }
}

@keyframes spin {
    to {
        transform: rotate(360deg);
    }
}

/* 响应式设计 */
@media (max-width: 768px) {
    .restart-overlay {
        align-items: flex-end;
        padding: 20px;

        .restart-modal {
            min-width: 280px;
            max-width: 90%;
            padding: 2rem;
            border-radius: 10px;
        }

        .warning-header h3 {
            font-size: 1.7rem;
        }

        .spinner {
            width: 70px;
            height: 70px;
            border-width: 8px;
        }

        .loading-text {
            font-size: 1.5rem;
        }

        .hint {
            font-size: 1rem;
        }
    }
}

@media (max-width: 480px) {
    .restart-overlay {
        padding: 15px;

        .restart-modal {
            min-width: 260px;
            max-width: 95%;
            padding: 1.5rem;
            border-radius: 8px;
            box-shadow: 0 8px 25px rgba(0, 0, 0, 0.35);
        }

        .warning-header {
            gap: 0.8rem;
            margin-bottom: 1.5rem;

            h3 {
                font-size: 1.5rem;
            }
        }

        .spinner {
            width: 60px;
            height: 60px;
            border-width: 6px;
            margin-bottom: 1.5rem;
        }

        .loading-text {
            font-size: 1.3rem;
            margin-bottom: 1rem;
        }

        .hint {
            font-size: 0.95rem;
            line-height: 1.6;
        }
    }
}
</style>