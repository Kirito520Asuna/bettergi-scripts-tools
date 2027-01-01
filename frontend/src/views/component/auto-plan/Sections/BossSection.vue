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
}
</style>
