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
        {{ config.dayName || '已选择 ' + (config.days?.length || 0) + ' 天' }}
      </span>
      </div>
    </div>
    <div class="form-group common">
      <label>执行类型：</label>
      <el-select popper-class="config-edit-popper"
          v-model="config.runType"
          placeholder="请选择执行类型"
          clearable 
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
@use "@scss/auto-plan/section-theme" as *;
@use '@scss/common/common-theme' as *;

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

@include common-form-group;
@include common-switch;

.days-display {
  @include value-box;
  justify-content: space-between;

  &.has-selection {
    color: #1d4ed8;
    font-weight: 600;
  }
}

@media (max-width: 768px) {
  .form-group {
    margin-bottom: 6px;

    label {
      font-size: 0.76rem;
    }

    select,
    input {
      font-size: 0.8rem;
    }
  }

  .days-display {
    font-size: 0.8rem;
  }
}

@media (max-width: 480px) {
  .form-group {
    margin-bottom: 5px;

    label {
      font-size: 0.74rem;
    }

    select,
    input {
      font-size: 0.78rem;
    }
  }

  .days-display {
    font-size: 0.78rem;
  }
}
</style>
