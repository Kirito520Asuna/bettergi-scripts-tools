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
          clearable 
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

.physical-display {
  @include value-box;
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

  .physical-display {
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

  .physical-display {
    font-size: 0.78rem;
  }
}
</style>
