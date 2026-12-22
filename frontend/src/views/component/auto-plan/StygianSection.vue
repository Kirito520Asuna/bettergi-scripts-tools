<template>
  <div class="stygianOnslaught-section">
    <div class="form-group stygianOnslaught">
      <label>队伍名称（可选）：</label>
      <input class="limited-input" v-model="config.autoStygianOnslaught.fightTeamName"
             placeholder="队伍1 / 主C+副C+辅助"/>
    </div>
    <div class="form-group stygianOnslaught">
      <label>指定刷取战场（可选）：</label>
      <el-select popper-class="config-edit-popper"
          v-model="config.autoStygianOnslaught.bossNum"
          placeholder="请选择"
          clearable style="width: 80%"
      >
        <el-option
            v-for="type in [{key:'战场一',value:1},{key:'战场二',value:2},{key:'战场三',value:3}]"
            :key="type.key"
            :label="type.key"
            :value="type.value"
        />
      </el-select>
    </div>

    <div class="form-group switch">
      <el-tooltip
          :content="'自定义树脂使用'"
          placement="top"
      >
        <el-switch
            class="switch-common"
            v-model="config.autoStygianOnslaught.specifyResinUse"
            active-text="启用自定义树脂使用"
            inactive-text="忽略自定义树脂使用"
            inline-prompt
        />
      </el-tooltip>
    </div>

    <div class="form-group stygianOnslaught">
      <label>自定义树脂使用顺序：</label>
      <div
          class="physical-display"
          @click="emit('open-physical')"
      >
      <span>
        {{
          config.autoStygianOnslaught.physical
              .filter(p => p.open)
              .map(p => p.name + p.count + "次")
              .join(' → ') || '未选择'
        }}
      </span>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  /** 单条计划配置（reactive 对象，直接修改字段） */
  config: {type: Object, required: true},
})
const emit = defineEmits(['open-physical'])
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

.physical-display {
  padding: 8px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  background: #f5f7fa;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: space-between;
  transition: all 0.2s;
  min-height: 36px;

  &:hover {
    border-color: #409eff;
    background: #ecf5ff;
  }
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

  .physical-display {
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

  .physical-display {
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