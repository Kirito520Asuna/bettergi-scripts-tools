<template>
  <div class="common-section">
    <div class="form-group common">
      <label>执行顺序：</label>
      <el-tooltip
          :content="'数值高的优先执行'"
          placement="top"
      >
        <input class="limited-input" @change="emit('sort')" v-model.number="config.order" type="number"
               min="1"
               max="99999999"
               placeholder="建议 1~10"/>
      </el-tooltip>
    </div>
    <div class="form-group switch">
      <el-tooltip
          :content="'是否启用计划'"
          placement="top"
      >
        <el-switch
            class="switch-common"
            :content="config.enable ? '启用计划' : '忽略计划'"
            v-model="config.enable"
            active-text="启用计划"
            inactive-text="忽略计划"
            inline-prompt
        />
      </el-tooltip>
      <el-tooltip
          :content="'是否记录计划'"
          placement="top"
      >
        <el-switch
            class="switch-common"
            :content="config.record ? '记录计划' : '忽略记录'"
            active-text="记录计划"
            inactive-text="忽略记录"
            inline-prompt
            placement="top"
            v-model="config.record"
        />
      </el-tooltip>

      <el-tooltip
          :content="'培养/日常计划'"
          placement="top"
      >
        <el-switch
            class="switch-common"
            :content="config.cultivate ? '启用培养计划' : '忽略培养计划'"
            active-text="培养计划"
            inactive-text="日常计划"
            inline-prompt
            placement="top"
            v-model="config.cultivate"
        />
      </el-tooltip>
    </div>

    <div class="form-group common">
      <label>执行日：</label>
      <div
          class="days-display"
          @click="emit('open-days')"
          :class="{ 'has-selection': config.days?.length > 0 }"
      >
      <span v-if="config.days?.length === 0">
        每天执行（点击指定执行日期）
      </span>
        <span v-else>
        {{ config.dayName || '已选择 ' + config.days?.length || 0 + ' 天' }}
      </span>
      </div>
    </div>
    <div class="form-group common">
      <label>执行类型：</label>
      <el-select popper-class="config-edit-popper"
          v-model="config.runType"
          placeholder="请选择执行类型"
          clearable style="width: 80%"
      >
        <el-option
            v-for="type in runTypes"
            :key="type"
            :label="type"
            :value="type"
        />
      </el-select>
    </div>
  </div>
</template>

<script setup>
defineProps({
  /** 单条计划配置（reactive 对象，直接修改字段） */
  config: {type: Object, required: true},
  /** 执行类型列表 */
  runTypes: {type: Array, default: () => []},
})
const emit = defineEmits(['sort', 'open-days'])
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

.days-display {
  padding: 8px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  background: #fff;
  cursor: pointer;
  min-height: 32px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  transition: all 0.2s;

  width: 80%;

  &:hover {
    border-color: #409eff;
  }

  &.has-selection {
    color: #409eff;
    font-weight: 500;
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

  .days-display {
    padding: 7px 10px;
    min-height: 30px;
    font-size: 0.9rem;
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

  .days-display {
    padding: 6px 9px;
    min-height: 28px;
    font-size: 0.85rem;
    border-radius: 5px;

    &:hover {
      border-color: #409eff;
    }
  }
}
</style>