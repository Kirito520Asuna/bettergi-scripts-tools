<template>
  <div class="panel-shell">
    <PanelHeader :item="item" :actions="headerActions" />
    <!-- 固定工具栏：筛选条件 + 统计 -->
    <div class="boss-toolbar">
      <div class="toolbar-filters">
        <el-input
            v-model="search.name"
            class="search-input boss"
            placeholder="BOSS名称"
            clearable
        />
        <el-select
            v-model="search.country"
            class="search-select boss"
            placeholder="请(选择/输入)国家"
            clearable
            filterable
            allow-create
        >
          <el-option v-for="country in countryList" :key="country" :label="country" :value="country" />
        </el-select>
        <button class="search-clear-btn boss" @click="resetSearch">清空</button>
      </div>

      <div class="toolbar-meta">
          <span v-if="isFiltering" class="meta-item is-accent">
            筛选出 <b>{{ filteredList.length }}</b>
          </span>
        <span class="meta-item">共 <b>{{ list.length }}</b> 个BOSS</span>
      </div>
    </div>

    <div class="panel-scroll">
      <div class="list boss">
        <transition-group name="list">
          <div
            v-for="(boss, index) in filteredList"
            :key="index"
            class="card"
          >
            <div class="card-top">
              <span class="boss-name" :class="{ 'is-blank': !boss.name }">
                {{ boss.name || "未命名" }}
              </span>
              <span class="boss-index">#{{ index + 1 }}</span>
            </div>

            <div class="boss-body">
              <span class="boss-tag" :class="{ 'is-blank': !boss.country }">
                {{ boss.country || "未设置国家" }}
              </span>
            </div>

            <div class="card-actions">
              <button class="btn btn-ghost" @click="openEdit(boss)">编辑</button>
              <button class="btn btn-danger" @click="removeBoss(boss)">删除</button>
            </div>
          </div>

          <div
            :key="'add-config-placeholder'"
            class="add-config-placeholder boss"
            @click="openAdd"
          >
            <div class="placeholder-icon">+</div>
            <div class="placeholder-text">添加新boss</div>
            <div class="placeholder-hint">点击创建新的boss</div>
          </div>
        </transition-group>
      </div>
    </div>

    <!-- 新增/编辑弹窗：接全局暗色玻璃主题 -->
    <el-dialog
        v-model="showDialog"
        :title="dialogMode === 'edit' ? '编辑BOSS' : '新增BOSS'"
        width="520px"
        append-to-body
        @close="closeDialog"
    >
      <div class="form-group">
        <label>BOSS名称</label>
        <input v-model="form.name" class="field-input" placeholder="BOSS名称" @keyup.enter="commitDialog"/>
      </div>
      <div class="form-group">
        <label>国家</label>
        <el-select
            v-model="form.country"
            class="field-select"
            placeholder="请(选择/输入)国家"
            clearable
            filterable
            allow-create
        >
          <el-option v-for="country in countryList" :key="country" :label="country" :value="country"/>
        </el-select>
      </div>

      <template #footer>
        <button v-if="dialogMode === 'edit'" class="btn danger" @click="removeEditing">删除</button>
        <button class="btn secondary" @click="closeDialog">取消</button>
        <button class="btn success" @click="commitDialog">{{ dialogMode === 'edit' ? '保存' : '添加' }}</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, computed } from "vue"
import { ElMessage } from "element-plus"
import PanelHeader from "./PanelHeader.vue"

const props = defineProps({
  /** BOSS 列表：父层 cache.boss.list，同一数组引用，直接读写 */
  list: { type: Array, default: () => [] },
  /** 可选国家来源：父层 cache.boss.countryList */
  countryList: { type: Array, default: () => [] },
  /** 外部筛选条件（页面级 reactive），未传则使用组件内部条件 */
  search: { type: Object, default: null },
  /** 标题栏公共按钮（重置 / 提交） */
  actions: { type: Array, default: () => [] },
  /** 删除回调：传入则由父层接管（含落库），否则仅本地移除 */
  onRemove: { type: Function, default: null },
  item: { type: Object, default: null },
  active: { type: [String, Number, null], default: null }
})

const innerSearch = reactive({ name: "", country: "" })
const search = computed(() => props.search ?? innerSearch)

// 弹窗控制
const showDialog = ref(false)
const dialogMode = ref('add')
/** 当前编辑的源对象引用（用引用而非下标，筛选变化不错位） */
const editingItem = ref(null)
const form = reactive({ name: "", country: "" })

/** 按名称 / 国家过滤，不改动源数组顺序 */
const filteredList = computed(() => {
  const name = String(search.value.name ?? "").trim().toLowerCase()
  const country = String(search.value.country ?? "").trim()
  if (!name && !country) return props.list

  return props.list.filter((boss) => {
    if (country && boss.country !== country) return false
    if (!name) return true
    return String(boss.name ?? "").toLowerCase().includes(name)
  })
})

/** 是否存在生效中的筛选条件 */
const isFiltering = computed(
  () => String(search.value.name ?? "").trim() || String(search.value.country ?? "").trim()
)

/** 打开新增弹窗：沿用筛选条件预填 */
const openAdd = () => {
  dialogMode.value = 'add'
  editingItem.value = null
  form.name = search.value.name ?? ""
  form.country = search.value.country ?? ""
  showDialog.value = true
}

/** 打开编辑弹窗：回填副本，不直接改源对象 */
const openEdit = (boss) => {
  dialogMode.value = 'edit'
  editingItem.value = boss
  form.name = boss.name ?? ""
  form.country = boss.country ?? ""
  showDialog.value = true
}

/** 关闭弹窗并复位状态 */
const closeDialog = () => {
  showDialog.value = false
  editingItem.value = null
  form.name = ""
  form.country = ""
}

/** 弹窗提交：两字段均非空且不与其它记录重复，写回父层缓存（提交按钮统一落库） */
const commitDialog = () => {
  const name = form.name.trim()
  const country = form.country.trim()

  if (!name) {
    ElMessage.warning("BOSS名称不能为空")
    return
  }
  if (!country) {
    ElMessage.warning("请选择或输入国家")
    return
  }
  if (props.list.some((i) => i !== editingItem.value && i.name === name && i.country === country)) {
    ElMessage.warning("该BOSS已存在")
    return
  }

  if (dialogMode.value === 'edit') {
    editingItem.value.name = name
    editingItem.value.country = country
  } else {
    props.list.push({ name, country })
  }
  closeDialog()
}

/** 弹窗内删除当前编辑的 BOSS */
const removeEditing = () => {
  if (editingItem.value) removeBoss(editingItem.value)
}

/** 删除：优先交由父层处理（需落库），否则仅本地移除 */
const removeBoss = (boss) => {
  if (props.onRemove) {
    props.onRemove(boss)
  } else {
    const i = props.list.indexOf(boss)
    if (i >= 0) props.list.splice(i, 1)
  }
  if (editingItem.value === boss) closeDialog()
}

/** 标题栏按钮：面板自身的「新增」+ 父层注入的公共按钮 */
const headerActions = computed(() => [
  { key: "add", title: "新增", icon: "+", onClick: openAdd },
  ...props.actions
])

/** 清空筛选条件 */
const resetSearch = () => {
  search.value.name = ""
  search.value.country = ""
}
</script>

<style scoped lang="scss">
@import "@scss/panel/panel-shared.scss";

$brand: #3b82f6;
$line: #eef1f5;
$ink: #0f172a;
$muted: #94a3b8;

/* ═══════ 固定工具栏（软底胶囊轨道） ═══════ */
.boss-toolbar {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  margin-top: 4px;
  padding: 5px 8px;
  background: #f1f5f9;
  border: 1px solid #e2e8f0;
  border-radius: 14px;

  .toolbar-filters {
    display: flex;
    align-items: center;
    gap: 10px;
    flex: 1 1 auto;
    min-width: 0;
    flex-wrap: wrap;
  }
  .toolbar-meta {
    display: flex;
    align-items: center;
    gap: 14px;
    flex: none;
    padding-right: 2px;
  }
  .meta-item {
    font-size: 0.82rem;
    color: $muted;
    white-space: nowrap;

    b {
      color: #334155;
      font-weight: 700;
      font-variant-numeric: tabular-nums;
    }
    &.is-accent b {
      color: $brand;
    }
  }
}

/* 覆盖 shared 的固定宽度，交给工具栏弹性排布 */
.search-input.boss,
.search-select.boss {
  width: 180px;
  flex: none;
}

.search-clear-btn.boss {
  height: 32px;
  padding: 0 14px;
  font-size: 0.82rem;
  border-radius: 999px;
  background: transparent;
  border: 1px solid transparent;
  color: #64748b;

  &:hover {
    background: #ffffff;
    border-color: transparent;
    color: #2563eb;
    box-shadow: 0 2px 6px rgba(15, 23, 42, 0.08);
  }
}

/* ═══════ 卡片网格 ═══════ */
.list.boss {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(210px, 1fr));
  gap: 14px;
  align-items: stretch;
  margin-top: 0;

  .card {
    height: auto;
    min-height: 116px;
    flex: none;
    display: flex;
    flex-direction: column;
    gap: 0;
    padding: 14px 16px 12px;
    background: linear-gradient(180deg, #ffffff, #fcfdff);

    .card-top {
      flex: none;
      display: flex;
      align-items: flex-start;
      justify-content: space-between;
      gap: 8px;
      padding-bottom: 10px;
      border-bottom: 1px solid $line;
    }

    .boss-name {
      font-size: 0.98rem;
      font-weight: 600;
      color: $ink;
      line-height: 1.4;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;

      &.is-blank {
        color: #cbd5e1;
        font-weight: 500;
      }
    }

    .boss-index {
      flex: none;
      font-size: 0.72rem;
      font-weight: 600;
      color: $muted;
      font-variant-numeric: tabular-nums;
    }

    .boss-body {
      flex: none;
      display: flex;
      align-items: center;
      padding: 10px 0 0;
    }

    .boss-tag {
      display: inline-flex;
      align-items: center;
      padding: 3px 10px;
      border-radius: 999px;
      font-size: 0.76rem;
      font-weight: 500;
      color: #1d4ed8;
      background: #eff6ff;
      border: 1px solid #dbeafe;

      &.is-blank {
        color: $muted;
        background: #f8fafc;
        border-color: $line;
      }
    }

    .card-actions {
      flex: none;
      width: 100%;
      margin-top: auto;
      padding-top: 10px;
      border-top: 1px solid $line;
      display: flex;
      gap: 8px;

      .btn {
        flex: 1;
        justify-content: center;
        padding: 6px 0;
        font-size: 0.8rem;
        border-radius: 8px;
      }
    }
  }

  .add-config-placeholder {
    width: auto;
    height: auto;
    min-height: 116px;
  }
}

.btn-ghost {
  background: #f8fafc;
  color: #475569;
  border: 1px solid $line;
}

.btn-danger {
  background: #fff5f5;
  color: #dc2626;
  border: 1px solid #fee2e2;

  &:hover {
    background: #fee2e2;
    filter: none;
  }
}

/* ═══════ 弹窗表单：暗色输入由 global-popup 的 .form-group 规则接管 ═══════ */
.form-group {
  margin-bottom: 16px;

  label {
    display: block;
    margin-bottom: 8px;
    font-weight: 600;
    font-size: 14px;
  }
}

.field-input {
  width: 100%;
  padding: 10px 14px;
  border-radius: 8px;
  font-size: 14px;
  box-sizing: border-box;
}

.field-select {
  width: 100%;
}

/* 弹窗 footer 按钮：类型着色玻璃 */
.btn.success,
.btn.secondary,
.btn.danger {
  padding: 9px 18px;
  border-radius: 10px;
  font-size: 14px;
  border: 1px solid transparent;
}

.btn.success {
  background: rgba(103, 194, 58, 0.16);
  border-color: rgba(103, 194, 58, 0.45);
  color: #95d475;

  &:hover {
    background: rgba(103, 194, 58, 0.28);
  }
}

.btn.secondary {
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(255, 255, 255, 0.18);
  color: #d1d5db;

  &:hover {
    background: rgba(255, 255, 255, 0.15);
  }
}

.btn.danger {
  background: rgba(245, 108, 108, 0.14);
  border-color: rgba(245, 108, 108, 0.45);
  color: #f89898;

  &:hover {
    background: rgba(245, 108, 108, 0.26);
  }
}
</style>