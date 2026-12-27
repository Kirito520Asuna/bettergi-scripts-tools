<template>
  <el-dialog
      v-model="visible"
      :title="isNew ? '新增配置' : '#' + index + ' 配置编辑'"
      width="460px"
      append-to-body
      :close-on-click-modal="false"
      class="config-edit-dialog"
  >
    <!-- 编辑态表单：沿用卡片（图二）青绿渐变 + 白色控件观感 -->
    <div class="edit-card">
      <CommonSection
          :config="config"
          :run-types="runTypes"
          @sort="emit('sort')"
          @open-days="emit('open-days')"
      />
      <DomainSection
          v-if="config.runType === runTypes[0]"
          :config="config"
          :domain-types="domainTypes"
          :exclude-domain-types="excludeDomainTypes"
          :domains="domains"
          :materials="materials"
          @specify-date="emit('specify-date')"
          @open-physical="emit('open-physical-domain')"
      />
      <LeyLineSection
          v-else-if="config.runType === runTypes[1]"
          :config="config"
          :ley-line-outcrop-types="leyLineOutcropTypes"
          :country-list="countryList"
          @more-settings="emit('open-more-settings')"
      />
      <StygianSection
          v-else-if="config.runType === runTypes[2]"
          :config="config"
          @open-physical="emit('open-physical-stygian')"
      />
      <BossSection
          v-else-if="config.runType === runTypes[3]"
          :config="config"
          :boss-list="bossList"
          @more-settings="emit('open-more-settings')"
      />
    </div>

    <template #footer>
      <button class="btn btn-cancel" @click="visible = false">取消</button>
      <button class="btn btn-save" @click="handleSave">💾 保存</button>
    </template>
  </el-dialog>
</template>

<script setup>
import {computed} from 'vue'
import CommonSection from "@component/auto-plan/Sections/CommonSection.vue";
import DomainSection from "@component/auto-plan/Sections/DomainSection.vue";
import LeyLineSection from "@component/auto-plan/Sections/LeyLineSection.vue";
import StygianSection from "@component/auto-plan/Sections/StygianSection.vue";
import BossSection from "@component/auto-plan/Sections/BossSection.vue";

const props = defineProps({
  /** 弹窗显隐 */
  modelValue: {type: Boolean, default: false},
  /** 编辑草稿（父级深拷贝生成，保存时才回写/入列） */
  config: {type: Object, required: true},
  /** 是否新增模式 */
  isNew: {type: Boolean, default: false},
  /** 编辑目标下标（标题展示用） */
  index: {type: Number, default: 0},
  /** 执行类型列表 */
  runTypes: {type: Array, default: () => []},
  /** 秘境类型选项列表 */
  domainTypes: {type: Array, default: () => []},
  /** 排除限时材料逻辑的秘境类型 */
  excludeDomainTypes: {type: Array, default: () => []},
  /** 全部秘境数据 */
  domains: {type: Array, default: () => []},
  /** 全部限时/周日材料数据 */
  materials: {type: Array, default: () => []},
  /** 地脉类型选项列表 */
  leyLineOutcropTypes: {type: Array, default: () => []},
  /** 国家/地区列表 */
  countryList: {type: Array, default: () => []},
  /** Boss 列表 */
  bossList: {type: Array, default: () => []},
})
const emit = defineEmits([
  'update:modelValue', 'save', 'sort',
  'open-days', 'open-physical-domain', 'open-physical-stygian',
  'open-more-settings', 'specify-date',
])

const visible = computed({
  get() {
    return props.modelValue
  },
  set(val) {
    emit('update:modelValue', val)
  }
})

/**
 * 保存：通知父级回写草稿后关闭弹窗
 * @returns {void}
 */
const handleSave = () => {
  emit('save')
  visible.value = false
}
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

/* 表单面板：青绿渐变由弹窗外壳统一提供（global-popup），此处仅保留滚动容器 */
.edit-card {
  padding: 12px;
  max-height: 62vh;
  overflow-y: auto;
}

/* footer 按钮：与 ConfigCard 操作按钮同源（青色主按钮 / 浅色次按钮 / 橙色危险按钮） */
.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  padding: 8px 20px;
  border: none;
  border-radius: 7px;
  font-size: 0.82rem;
  font-weight: 700;
  line-height: 1.2;
  cursor: pointer;
  transition: all 0.22s ease;

  & + .btn {
    margin-left: 8px;
  }

  &:hover {
    transform: translateY(-1px);
  }

  &:active {
    transform: translateY(0);
  }
}

.btn-save {
  background-color: #18c3e8;
  color: #000000;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);

  &:hover {
    background-color: #28d0f4;
    box-shadow: 0 3px 10px rgba(24, 195, 232, 0.32);
  }
}

.btn-cancel {
  background: #f8fafc;
  border: 1px solid #cbd5e1;
  color: #475569;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);

  &:hover {
    background: #ffffff;
    border-color: #409eff;
    color: #1d4ed8;
  }
}
</style>

<style lang="scss">
@use "@scss/config-edit-light" as *;

/* 浅色外壳：全局暗色已按 config-edit-dialog 标记排除（global-popup） */
.el-dialog.config-edit-dialog {
  @include config-edit-shell;
}

/* 编辑链路内 select 下拉弹层：teleport 到 body 在弹窗外，靠 popper-class 识别单独浅色化 */
.el-select__popper.el-popper.config-edit-popper {
  --el-text-color-regular: #606266;
  --el-text-color-secondary: #909399;
  --el-text-color-placeholder: #a8abb2;
  --el-border-color-light: #e4e7ed;
  --el-fill-color-light: #f5f7fa;
  --el-bg-color-overlay: #ffffff;

  background: #ffffff;
  backdrop-filter: none;
  -webkit-backdrop-filter: none;
  border: 1px solid #e4e7ed;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);

  .el-select-dropdown__item {
    color: #606266;

    &:hover,
    &.is-hovering {
      background: #f5f7fa;
    }

    &.is-selected {
      color: #409eff;
      font-weight: 600;
    }

    &.is-disabled {
      color: #c0c4cc;
    }
  }

  .el-select-dropdown__empty {
    color: #909399;
  }

  .el-popper__arrow::before {
    background: #ffffff;
    border-color: #e4e7ed;
  }
}

/* 弹窗响应宽度 */
@media (max-width: 768px) {
  .config-edit-dialog {
    width: 90% !important;
  }
}

@media (max-width: 480px) {
  .config-edit-dialog {
    width: 95% !important;
  }
}
</style>