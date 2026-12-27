<template>
  <div class="config-header">
    <div class="control-card">
      <el-autocomplete
          v-model="uid"
          :fetch-suggestions="querySearchAsync"
          placeholder="设置UID/点击云端配置"
          :trigger-on-focus="hasCloudUidList"
          :clearable="true"
          :show-loading="cloud.LoadingUidList"
          popper-class="uid-suggestion-popper"
          class="uid-input"
          @select="handleUidSelect"
          @focus="emit('load-uid-list')"
      >
        <template #default="{ item }">
          <div class="uid-item">
            <span class="uid-text">{{ item?.uid ? item.uid : item }}</span>
            <span v-if="item.as" class="uid-as"> : {{ item.as }}</span>
          </div>
        </template>

      </el-autocomplete>
    </div>
    <div class="toolbar-triggers">
      <button class="btn btn-trigger" @click="filterDialogVisible = true">🔍 筛选{{ hasActiveFilter ? ` (${activeFilterCount})` : '' }}</button>
      <button class="btn btn-trigger" @click="cloudDialogVisible = true">☁️ 云端配置</button>
      <button class="btn btn-trigger" @click="emit('show-api')">查看JS及配置API</button>
      <button class="btn btn-trigger" @click="emit('edit-global')">查看全局配置</button>
      <button class="btn btn-trigger" @click="loadDialogVisible = true">📥 从Key/JSON加载</button>
    </div>
    <!-- 添加配置按钮 -->
    <button @click="emit('add-config')" class="btn btn-add">➕ 添加一条配置</button>
    <button @click="emit('remove-all')" class="btn danger">🗑️清除全部</button>

    <el-dialog
        v-model="cloudDialogVisible"
        title="云端配置"
        width="420px"
        append-to-body
        class="cloud-dialog config-edit-sub-dialog"
    >
      <div class="cloud-actions">
        <button class="btn btn-submit" @click="handleCloud('sync')">
          ☁️🚀 同步到云端
        </button>
        <button class="btn btn-submit" @click="handleCloud('load')">
          ☁️🔄 加载云端配置
        </button>
        <button class="btn danger" @click="handleCloud('remove')">
          ☁️🗑️ 移除云端配置
        </button>
      </div>
      <p class="cloud-actions__hint">移除云端配置为危险操作,请谨慎执行</p>
    </el-dialog>
    <el-dialog
        v-model="loadDialogVisible"
        title="从 Key / JSON 加载配置"
        width="560px"
        append-to-body
        class="load-dialog config-edit-sub-dialog"
    >
      <p class="load-dialog__hint">
        粘贴「语法key」（来自查看JS及配置API / 结果抽屉）或「Json配置」后点击确定，将解析并替换当前配置列表。
      </p>
      <el-input
          v-model="loadInputText"
          type="textarea"
          :rows="10"
          resize="vertical"
          placeholder="示例 key：秘境|1/3|1|1|队伍|秘境名|1|1|浓缩树脂/原粹树脂&#10;或 JSON：{&quot;order&quot;:1,&quot;days&quot;:[1],&quot;runType&quot;:&quot;秘境&quot;,...}"
      />
      <template #footer>
        <button class="btn" @click="loadDialogVisible = false">取消</button>
        <button class="btn btn-submit" @click="handleLoadConfig">确定</button>
      </template>
    </el-dialog>
    <el-dialog
        v-model="filterDialogVisible"
        title="筛选配置"
        width="420px"
        append-to-body
        class="filter-dialog config-edit-sub-dialog"
    >
      <div class="filter-bar">
        <div class="filter-field">
          <span class="filter-field__label">执行类型</span>
          <el-select
              v-model="filters.execTypes"
              popper-class="config-edit-popper"
              placeholder="请选择执行类型"
              multiple
              collapse-tags
              collapse-tags-tooltip
              :max-collapse-tags="2"
          >
            <el-option
                v-for="item in runTypes"
                :key="item"
                :label="item"
                :value="item">
            </el-option>
          </el-select>
        </div>

        <div class="filter-field">
          <span class="filter-field__label">执行日</span>
          <el-select
              v-model="filters.execDays"
              popper-class="config-edit-popper"
              multiple
              placeholder="请选择执行日"
              collapse-tags
              collapse-tags-tooltip
              :max-collapse-tags="2"
          >
            <el-option
                v-for="(item,index) in weekDays"
                :key="item"
                :label="item"
                :value="index">
            </el-option>
          </el-select>
        </div>

        <div class="filter-field">
          <span class="filter-field__label">计划启用</span>
          <el-select
              v-model="filters.enablePlan"
              popper-class="config-edit-popper"
              multiple
              placeholder="计划启用"
              collapse-tags
              collapse-tags-tooltip
              :max-collapse-tags="1"
          >
            <el-option
                v-for="item in boolOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value">
            </el-option>
          </el-select>
        </div>

        <div class="filter-field">
          <span class="filter-field__label">记录计划</span>
          <el-select
              v-model="filters.recordPlan"
              popper-class="config-edit-popper"
              multiple
              placeholder="记录计划"
              collapse-tags
              collapse-tags-tooltip
              :max-collapse-tags="1"
          >
            <el-option
                v-for="item in boolOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value">
            </el-option>
          </el-select>
        </div>

        <div class="filter-field">
          <span class="filter-field__label">培养计划</span>
          <el-select
              v-model="filters.cultivatePlan"
              popper-class="config-edit-popper"
              multiple
              placeholder="培养计划"
              collapse-tags
              collapse-tags-tooltip
              :max-collapse-tags="1"
          >
            <el-option
                v-for="item in boolOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value">
            </el-option>
          </el-select>
        </div>
      </div>

      <template #footer>
        <button class="btn" @click="resetFilters" :disabled="!hasActiveFilter">重置</button>
        <button class="btn" @click="filterEnd">完成</button>
      </template>
    </el-dialog>

    <div class="sort-group">
      <div class="sort-chip" :class="{ active: orderSort }">
        <span class="sort-label">{{ orderSort ? '降序' : '升序' }}</span>
        <el-tooltip
            :content="orderSort ? '当前为降序 (大→小)|排序:培养->执行顺序' : '当前为升序 (小→大)|排序:日常->执行顺序'"
            placement="top"
        >
          <el-switch
              class="switch-select"
              v-model="orderSort"
              @change="emit('sort')"
          />
        </el-tooltip>
      </div>
      <div class="sort-chip" :class="{ active: multiSelect }" v-if="configsCount > 0">
        <span class="sort-label">{{ multiSelect ? '多选' : '单选' }}</span>
        <el-tooltip
            :content="multiSelect ? '当前为多选' : '当前为单选'"
            placement="top"
        >
          <el-switch
              class="switch-select"
              v-model="multiSelect"
          />
        </el-tooltip>
      </div>
      <div class="sort-chip" :class="{ active: allSelected }" v-if="configsCount > 0&&multiSelect">
        <span class="sort-label">{{ allSelected ? '全选' : '取消' }}</span>
        <el-tooltip
            :content="allSelected ? '全选' : '取消全选'"
            placement="top"
        >
          <el-switch
              class="switch-select"
              v-model="allSelected"
          />
        </el-tooltip>
      </div>
    </div>

    <div class="batch-group" v-if="configsCount > 0&&multiSelect">
      <button class="btn danger" @click="emit('remove-multiple')">🗑️ 批量删除</button>
      <button class="btn btn-submit" @click="emit('batch-copy')">📋 批量复制</button>
      <button class="btn btn-submit" v-if="selectedCount>0" @click="emit('batch-edit')">📝 批量修改</button>
    </div>
  </div>
</template>

<script setup>
import {ref, computed} from 'vue'
import {ElMessage} from 'element-plus'

const props = defineProps({
  /** 云端 UID 列表状态：{ UidList, LoadingUidList, ... } */
  cloud: {type: Object, required: true},
  /** 筛选条件（reactive 对象，直接修改字段） */
  filters: {type: Object, required: true},
  /** 执行类型列表 */
  runTypes: {type: Array, default: () => []},
  /** 星期名称列表 */
  weekDays: {type: Array, default: () => []},
  /** 配置总数 */
  configsCount: {type: Number, default: 0},
  /** 已选中配置数 */
  selectedCount: {type: Number, default: 0},
  /** 已选中配置 Set */
  selectedConfigs: {type: Set, default: () => new Set()},
})
const emit = defineEmits([
  'uid-select', 'load-uid-list', 'cloud', 'show-api', 'edit-global',
  'add-config', 'remove-all', 'sort', 'remove-multiple', 'batch-copy', 'batch-edit',
  'load-config',
])

const uid = defineModel('uid', {type: String, default: ''})
const orderSort = defineModel('orderSort', {type: Boolean, default: true})
const multiSelect = defineModel('multiSelect', {type: Boolean, default: false})
const allSelected = defineModel('allSelected', {type: Boolean, default: false})

const cloudDialogVisible = ref(false)
const filterDialogVisible = ref(false)
const loadDialogVisible = ref(false)
const loadInputText = ref('')

const boolOptions = [
  { label: '启用', value: 'true' },
  { label: '禁用', value: 'false' },
]

/** 是否存在生效的筛选条件 */
const hasActiveFilter = computed(() =>
    Object.values(props.filters).some((arr) => arr && arr.length > 0)
)
/** 生效的筛选条件总数 */
const activeFilterCount = computed(() =>
    Object.values(props.filters).reduce((n, arr) => n + (arr ? arr.length : 0), 0)
)
/** 是否有云端 UID 数据 */
const hasCloudUidList = computed(() => {
  return props.cloud.UidList.length > 0
})

/**
 * 重置全部筛选条件
 * @returns {void}
 */
const resetFilters = () => {
  props.filters.execTypes = []
  props.filters.execDays = []
  props.filters.enablePlan = []
  props.filters.recordPlan = []
  props.filters.cultivatePlan = []
  props.selectedConfigs.clear()
}
const filterEnd = () => {
  props.selectedConfigs.clear()
  filterDialogVisible.value = false
}
/**
 * UID 自动补全建议
 * @param {string} queryString 当前输入内容
 * @param {Function} cb 建议回调
 * @returns {void}
 */
const querySearchAsync = (queryString, cb) => {
  if (queryString?.trim() === "" || !queryString) {
    cb(props.cloud.UidList)
  } else {
    cb([])
  }
}

/**
 * 选中云端 UID 建议项
 * @param {Object|string} item 建议项（对象或字符串）
 * @returns {void}
 */
const handleUidSelect = (item) => {
  uid.value = item?.uid ? item.uid : item
  emit('uid-select')
}

/**
 * 关闭云端弹窗并通知父组件执行对应操作
 * @param {string} action 操作类型：sync/load/remove
 * @returns {void}
 */
const handleCloud = (action) => {
  cloudDialogVisible.value = false
  emit('cloud', action)
}

/**
 * 将弹窗中输入的 key / JSON 交给父组件解析加载
 * @returns {void}
 */
const handleLoadConfig = () => {
  const text = loadInputText.value.trim()
  if (!text) {
    ElMessage.warning('请输入要加载的 key 或 JSON')
    return
  }
  emit('load-config', text)
  loadDialogVisible.value = false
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

/* 工具栏：与 ConfigCard 同源的浅色青绿渐变 + 轻毛玻璃 */
.config-header {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
  justify-content: flex-start;
  padding: 10px 12px;
  margin-bottom: 12px;
  background: linear-gradient(135deg, rgba(182, 178, 182, 0.92), rgba(145, 220, 214, 0.92));
  backdrop-filter: blur(14px) saturate(1.25);
  -webkit-backdrop-filter: blur(14px) saturate(1.25);
  border: 1px solid #b9bcc6;
  border-radius: 12px;
  box-shadow: 0 1px 8px rgba(0, 0, 0, 0.08);
}

.control-card {
  width: 160px;
  max-height: 42px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  padding: 3px 8px;
  background: rgba(255, 255, 255, 0.55);
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  transition: background 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;

  &:hover {
    background: rgba(255, 255, 255, 0.75);
    border-color: #94a3b8;
  }

  :deep(.el-input__wrapper) {
    background: #f8fafc;
    box-shadow: 0 0 0 1px #cbd5e1 inset, inset 0 1px 2px rgba(0, 0, 0, 0.04);
    border-radius: 5px;
    padding: 1px 8px;
    min-height: 26px;
    transition: background 0.2s ease, box-shadow 0.2s ease;
  }

  :deep(.el-input__wrapper:hover) {
    background: #ffffff;
  }

  :deep(.el-input__wrapper.is-focus) {
    background: #ffffff;
    box-shadow: 0 0 0 1px #409eff inset, 0 0 4px rgba(64, 158, 255, 0.4);
  }

  :deep(.el-input__inner) {
    color: #1e293b;
    font-size: 0.82rem;
    height: 24px;

    &::placeholder {
      color: #64748b;
    }
  }
}

.toolbar-triggers {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

/* 触发按钮：与只读值盒同款的浅色描边按钮 */
.btn-trigger {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-width: 110px;
  padding: 6px 12px;
  font-size: 0.82rem;
  line-height: 1.4;
  font-weight: 700;
  color: #1d4ed8;
  background: rgba(248, 250, 252, 0.82);
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  cursor: pointer;
  box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.04);
  transition: all 0.2s ease;

  &:hover {
    background: #ffffff;
    border-color: #409eff;
    box-shadow: 0 2px 8px rgba(64, 158, 255, 0.18);
    transform: translateY(-1px);
  }

  &:active {
    transform: translateY(0);
  }
}

/* 排序/多选/全选：浅色胶囊分段组 */
.sort-group {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 3px;
  background: rgba(255, 255, 255, 0.45);
  border: 1px solid #cbd5e1;
  border-radius: 999px;
}

.sort-chip {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding: 4px 10px;
  border: 1px solid transparent;
  border-radius: 999px;
  transition: all 0.2s ease;

  .sort-label {
    font-size: 12px;
    font-weight: 700;
    letter-spacing: 0.3px;
    color: #64748b;
    transition: color 0.2s ease;
  }

  &:hover {
    background: rgba(255, 255, 255, 0.65);
  }

  &.active {
    background: rgba(59, 130, 246, 0.12);
    border-color: rgba(59, 130, 246, 0.45);
    box-shadow: 0 2px 8px rgba(59, 130, 246, 0.18);

    .sort-label {
      color: #1d4ed8;
    }
  }
}

.switch-select {
  --el-switch-on-color: #3b82f6;
  --el-switch-off-color: #94a3b8;

  :deep(.el-switch__core) {
    border-color: transparent;
  }
}

/* 按钮统一基座：默认浅色描边，主操作用 ConfigCard 青色，危险操作用橙色 */
.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  padding: 6px 12px;
  font-size: 0.82rem;
  font-weight: 700;
  line-height: 1.4;
  color: #475569;
  background: #f8fafc;
  border: 1px solid #cbd5e1;
  border-radius: 7px;
  cursor: pointer;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  transition: all 0.22s ease;

  &:hover {
    background: #ffffff;
    border-color: #409eff;
    color: #1d4ed8;
    transform: translateY(-1px);
  }

  &:disabled {
    opacity: 0.45;
    cursor: not-allowed;
    transform: none;
  }
}

.btn.btn-add,
.btn.btn-submit {
  color: #000000;
  background: #18c3e8;
  border-color: transparent;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);

  &:hover {
    background: #28d0f4;
    border-color: transparent;
    color: #000000;
    box-shadow: 0 3px 10px rgba(24, 195, 232, 0.32);
  }
}

.btn.danger {
  color: #000000;
  background: #e19025;
  border-color: transparent;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);

  &:hover {
    color: #ffffff;
    background: #c0392b;
    border-color: transparent;
    box-shadow: 0 3px 10px rgba(192, 57, 43, 0.3);
  }
}

.btn.btn-add,
.btn.danger {
  padding: 7px 14px;
  font-size: 0.85rem;
}

/* 批量操作组：与排序分段组同款胶囊轨道 */
.batch-group {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 3px;
  background: rgba(255, 255, 255, 0.45);
  border: 1px solid #cbd5e1;
  border-radius: 999px;

  .btn {
    padding: 4px 11px;
    border-radius: 999px;
    font-size: 12px;
    box-shadow: none;

    &:hover {
      transform: translateY(-1px);
    }
  }
}

.cloud-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;

  .btn {
    width: 100%;
  }

  &__hint {
    margin: 10px 0 0;
    font-size: 12px;
    color: #64748b;
    text-align: center;
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .config-header {
    gap: 10px;
    padding: 10px 8px;
    margin-bottom: 12px;
  }

  .control-card {
    width: 100%;
    max-height: 42px;
    padding: 3px 6px;
    gap: 8px;
  }

  .toolbar-triggers {
    gap: 6px;
  }

  .btn-trigger {
    min-width: auto;
    padding: 6px 10px;
    font-size: 0.8rem;
  }

  .btn.btn-add,
  .btn.btn-submit,
  .btn.danger {
    padding: 7px 12px;
    font-size: 0.82rem;
  }

  .batch-group .btn {
    padding: 4px 10px;
  }
}

@media (max-width: 480px) {
  .config-header {
    gap: 8px;
    padding: 8px 6px;
    margin-bottom: 10px;
    border-radius: 10px;
  }

  .control-card {
    max-height: 38px;
    padding: 2px 5px;
    gap: 6px;
    border-radius: 6px;
  }

  .btn-trigger {
    padding: 5px 9px;
    font-size: 0.76rem;
  }

  .btn.btn-add,
  .btn.btn-submit,
  .btn.danger {
    padding: 6px 10px;
    font-size: 0.78rem;
    border-radius: 6px;
  }

  .batch-group .btn {
    padding: 4px 8px;
    font-size: 0.72rem;
  }

  .sort-chip {
    padding: 3px 8px;

    .sort-label {
      font-size: 11px;
    }
  }
}
</style>

<style lang="scss">
@use "@scss/config-edit-light" as *;

/* 云端/筛选/加载弹窗：沿用配置编辑链路的浅色青绿渐变外壳 */
.el-dialog.cloud-dialog,
.el-dialog.filter-dialog,
.el-dialog.load-dialog {
  @include config-edit-shell;
}

.el-dialog.load-dialog {
  .load-dialog__hint {
    margin: 0 0 10px;
    color: #64748b;
    font-size: 12px;
    line-height: 1.6;
  }

  .el-textarea__inner {
    background: #f8fafc;
    color: #1e293b;
    font-family: 'Consolas', 'Monaco', monospace;
    font-size: 12px;
    line-height: 1.5;
    border-radius: 6px;
    box-shadow: 0 0 0 1px #cbd5e1 inset, inset 0 1px 2px rgba(0, 0, 0, 0.04);
    transition: background 0.2s ease, box-shadow 0.2s ease;

    &:hover {
      background: #ffffff;
    }

    &:focus {
      background: #ffffff;
      box-shadow: 0 0 0 1px #409eff inset, 0 0 4px rgba(64, 158, 255, 0.4);
    }
  }

  .el-dialog__footer {
    .btn {
      min-width: 72px;
    }
  }
}

.el-dialog.filter-dialog {
  .el-select__wrapper {
    background: #f8fafc;
    box-shadow: 0 0 0 1px #cbd5e1 inset, inset 0 1px 2px rgba(0, 0, 0, 0.04);
    border-radius: 5px;
    transition: background 0.2s ease, box-shadow 0.2s ease;

    &:hover {
      background: #ffffff;
    }

    &.is-focused {
      background: #ffffff;
      box-shadow: 0 0 0 1px #409eff inset, 0 0 4px rgba(64, 158, 255, 0.4);
    }
  }

  .el-select__selected-item {
    color: #1e293b;
    font-size: 0.82rem;
  }

  .el-select__placeholder {
    color: #64748b;
    font-size: 0.82rem;
  }

  .filter-field__label {
    color: #1d4ed8;
    font-size: 0.78rem;
    font-weight: 700;
  }

  .el-dialog__footer {
    .btn {
      min-width: 72px;
    }
  }
}

/* UID 建议下拉：teleport 到 body，需全局样式 */
.uid-suggestion-popper {
  background: rgba(248, 250, 252, 0.98) !important;
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid #cbd5e1 !important;
  border-radius: 10px !important;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.16) !important;

  .el-autocomplete-suggestion__wrap {
    padding: 4px 0;
  }

  li {
    color: #1e293b;
    font-size: 0.82rem;

    &:hover,
    &.highlighted {
      background: #eff6ff !important;
    }
  }

  .uid-item {
    display: flex;
    align-items: center;
    gap: 6px;
  }

  .uid-text {
    font-family: 'Consolas', 'Monaco', monospace;
    color: #1d4ed8;
  }

  .uid-as {
    color: #64748b;
    font-size: 12px;
  }

  .el-popper__arrow::before {
    background: #f8fafc !important;
    border-color: #cbd5e1 !important;
  }
}
</style>
