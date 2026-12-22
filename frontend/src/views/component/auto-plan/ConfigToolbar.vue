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
          @select="handleUidSelect"
          @focus="emit('load-uid-list')"
          style="width: 180px;"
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
    </div>
    <!-- 添加配置按钮 -->
    <button @click="emit('add-config')" class="btn btn-add">➕ 添加一条配置</button>
    <button @click="emit('remove-all')" class="btn danger">🗑️清除全部</button>

    <el-dialog
        v-model="cloudDialogVisible"
        title="云端配置"
        width="420px"
        append-to-body
        class="cloud-dialog"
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
        v-model="filterDialogVisible"
        title="筛选配置"
        width="420px"
        append-to-body
        class="filter-dialog"
    >
      <div class="filter-bar">
        <div class="filter-field">
          <span class="filter-field__label">执行类型</span>
          <el-select
              v-model="filters.execTypes"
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
        <button class="btn" @click="filterDialogVisible = false">完成</button>
      </template>
    </el-dialog>

    <div class="control-card-sort">
      <el-tooltip
          :content="orderSort ? '当前为降序 (大→小)|排序:培养->执行顺序' : '当前为升序 (小→大)|排序:日常->执行顺序'"
          placement="top"
      >
        <el-switch
            class="switch-select"
            v-model="orderSort"
            active-text="降序"
            inactive-text="升序"
            inline-prompt
            @change="emit('sort')"
        />
      </el-tooltip>
    </div>
    <div class="control-card-sort" v-if="configsCount > 0">
      <el-tooltip
          :content="multiSelect ? '当前为多选' : '当前为单选'"
          placement="top"
      >
        <el-switch
            class="switch-select"
            v-if="configsCount > 0"
            v-model="multiSelect"
            active-text="多选"
            inactive-text="单选"
            inline-prompt
        />
      </el-tooltip>
    </div>
    <div class="control-card-sort" v-if="configsCount > 0&&multiSelect">
      <el-tooltip
          :content="allSelected ? '全选' : '取消全选'"
          placement="top"
      >
        <el-switch
            class="switch-select"
            v-if="configsCount > 0"
            v-model="allSelected"
            active-text="全选"
            inactive-text="取消"
            inline-prompt
        />
      </el-tooltip>
    </div>

    <button class="btn danger" v-if="configsCount > 0&&multiSelect" @click="emit('remove-multiple')">🗑️ 批量删除
    </button>
    <button class="btn btn-submit" v-if="configsCount > 0&&multiSelect" @click="emit('batch-copy')">📋 批量复制
    </button>
    <button class="btn btn-submit" v-if="configsCount > 0&&multiSelect&&selectedCount>0"
            @click="emit('batch-edit')">📝
      批量修改
    </button>
  </div>
</template>

<script setup>
import {ref, computed} from 'vue'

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
})
const emit = defineEmits([
  'uid-select', 'load-uid-list', 'cloud', 'show-api', 'edit-global',
  'add-config', 'remove-all', 'sort', 'remove-multiple', 'batch-copy', 'batch-edit',
])

const uid = defineModel('uid', {type: String, default: ''})
const orderSort = defineModel('orderSort', {type: Boolean, default: true})
const multiSelect = defineModel('multiSelect', {type: Boolean, default: false})
const allSelected = defineModel('allSelected', {type: Boolean, default: false})

const cloudDialogVisible = ref(false)
const filterDialogVisible = ref(false)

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

/* config-header 普通流式布局 */
.config-header {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  justify-content: flex-start;
  padding: 15px 10px;
  margin-bottom: 20px;
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.config-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.control-card {
  max-height: 50px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;

  background-color: #85ce61;
  color: #000000;
  padding: 4px 8px;
  border-radius: 8px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  border: none;
  font-weight: bold;
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.35),
    inset 0 1px 0 rgba(255, 255, 255, 0.08);
    border-color: rgba(96, 165, 250, 0.4);
  }
}

.control-card-sort {
  background-color: #85ce61;
  padding: 4px 8px;
  border-radius: 8px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  border: none;
  font-weight: bold;
  transition: all 0.3s ease;
}

.switch-select {
  --el-switch-on-color: #787878;
  --el-switch-off-color: #df2b97;
}

/* 讓 switch 看起來更精緻（可選） */
:deep(.el-switch__core) {
  border-color: rgba(96, 165, 250, 0.5) !important;
}

:deep(.el-switch.is-checked .el-switch__core) {
  border-color: #60a5fa !important;
  background-color: #3b82f6 !important;
}

.btn.btn-add {
  background-color: #85ce61;
  color: #000000;
  padding: 10px 20px;
  border-radius: 8px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  border: none;
  font-weight: bold;
  transition: all 0.3s ease;
}

.btn.btn-submit:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.btn.btn-submit {
  background-color: #18c3e8;
  color: #000000;
  padding: 10px 20px;
  border-radius: 8px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  border: none;
  font-weight: bold;
  transition: all 0.3s ease;
}

.btn.btn-add:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.btn.danger {
  background-color: #e19025;
  color: #000000;
  padding: 10px 20px;
  border-radius: 8px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  border: none;
  font-weight: bold;
  transition: all 0.3s ease;
}

.btn.danger:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.btn.danger:hover {
  background: #c0392b;
  transform: scale(1.05);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .config-header {
    gap: 15px;
    padding: 12px 8px;
    margin-bottom: 15px;
  }

  .control-card {
    max-height: 45px;
    padding: 3px 6px;
    gap: 8px;
  }

  .btn.btn-add,
  .btn.btn-submit,
  .btn.danger {
    padding: 8px 16px;
    font-size: 0.9rem;
    border-radius: 7px;
  }
}

@media (max-width: 480px) {
  .config-header {
    gap: 12px;
    padding: 10px 6px;
    margin-bottom: 12px;
  }

  .control-card {
    max-height: 40px;
    padding: 2px 5px;
    gap: 6px;
    border-radius: 6px;
  }

  .btn.btn-add,
  .btn.btn-submit,
  .btn.danger {
    padding: 7px 14px;
    font-size: 0.85rem;
    border-radius: 6px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);

    &:hover {
      transform: translateY(-1px);
      box-shadow: 0 3px 8px rgba(0, 0, 0, 0.12);
    }
  }
}
</style>

<style lang="scss">
@use '@scss/auto-plan-dark-glass.scss' as glass;

@include glass.popup('.cloud-dialog');
@include glass.popup('.filter-dialog');
</style>