<template>
  <div class="boss-section">
    <div class="form-group boss">
      <label>Boss 名称：</label>
      <el-select popper-class="config-edit-popper"
          v-model="config.autoBoss.bossName"
          placeholder="请选择或输入 Boss"
          allow-create
          filterable
          clearable
          style="width: 80%"
      >
        <!-- 支持列表可通过 v-for 扩展，此处配合 allow-create 作为输入框 -->
        <el-option
            v-for="boss in bossList"
            :key="boss.name"
            :label="boss?.country?'['+boss?.country+']--'+boss.name:+boss.name"
            :value="boss.name"
        />
      </el-select>
    </div>

    <div class="form-group boss">
      <label>队伍名称：</label>
      <input
          class="limited-input"
          v-model="config.autoBoss.teamName"
          placeholder="切换到的队伍名称"
      />
    </div>

    <div class="form-group switch">
      <el-tooltip
          :content="'指定讨伐次数,关闭后刷至原粹树脂耗尽'"
          placement="top"
      >
        <el-switch
            class="switch-common"
            v-model="config.autoBoss.specifyRunCount"
            active-text="启用指定讨伐次数"
            inactive-text="忽略指定讨伐次数"
            inline-prompt
        />
      </el-tooltip>
    </div>

    <template v-if="config.autoBoss.specifyRunCount">
      <div class="form-group boss">
        <label>讨伐次数：</label>
        <el-input-number
            v-model="config.autoBoss.runCount"
            :min="1"
            :max="99"
            style="width: 120px"
        />
      </div>

    </template>

    <div class="form-group boss">
      <label>更多配置：</label>
      <el-button
          size="small"
          type="primary"
          @click="emit('more-settings')"
      >
        高级选项
      </el-button>
    </div>
  </div>
</template>

<script setup>
defineProps({
  /** 单条计划配置（reactive 对象，直接修改字段） */
  config: {type: Object, required: true},
  /** Boss 列表 */
  bossList: {type: Array, default: () => []},
})
const emit = defineEmits(['more-settings'])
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

/* 表单项通用样式 */
.form-group {
  margin-bottom: 8px;

  &.switch {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  label {
    font-size: 0.9rem;
    color: #606266;
  }

  select,
  input {
    align-items: center;
    width: 60%;
    padding: 8px;
    border: 1px solid #dcdfe6;
    border-radius: 6px;
    font-size: 1rem;
    transition: border-color 0.3s ease;
  }

  input {
    width: 40% !important;
  }

  select:focus,
  input:focus {
    border-color: #409eff;
    outline: none;
    box-shadow: 0 0 5px rgba(64, 158, 255, 0.5);
  }
}

.limited-input {
  /* 禁止超出框限制*/
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.switch-common {
  --el-switch-on-color: #04f8e1;
  --el-switch-off-color: #787878;
}

/* 讓 switch 看起來更精緻（可選） */
:deep(.el-switch__core) {
  border-color: rgba(96, 165, 250, 0.5) !important;
}

:deep(.el-switch.is-checked .el-switch__core) {
  border-color: #60a5fa !important;
  background-color: #3b82f6 !important;
}

.el-button.is-disabled {
  background-color: #e0e0e0;
  color: #999;
  cursor: not-allowed;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .form-group {
    margin-bottom: 6px;

    label {
      font-size: 0.85rem;
    }

    select,
    input {
      width: 60%;
      padding: 7px;
      font-size: 0.9rem;
      border-radius: 5px;
    }

    input {
      width: 40% !important;
    }
  }
}

@media (max-width: 480px) {
  .form-group {
    margin-bottom: 5px;

    label {
      font-size: 0.8rem;
    }

    select,
    input {
      width: 60%;
      padding: 6px;
      font-size: 0.85rem;
      border-radius: 4px;
      box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
    }

    input {
      width: 40% !important;
    }

    select:focus,
    input:focus {
      box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.15);
    }
  }
}
</style>