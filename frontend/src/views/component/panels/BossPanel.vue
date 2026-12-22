<template>
  <div class="panel-shell">
    <PanelHeader :item="item" :actions="headerActions" />

    <div class="panel-scroll">
      <!-- 吸顶工具栏：筛选条件 + 统计 -->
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

      <div class="list boss">
        <transition-group name="list">
          <div
            v-for="(boss, index) in filteredList"
            :key="index"
            class="card"
            :class="isEditing(boss) ? 'is-edit' : 'is-view'"
          >
            <!-- 编辑态 -->
            <template v-if="isEditing(boss)">
              <div class="card-top">
                <span class="boss-title">编辑BOSS</span>
                <span class="boss-index">#{{ index + 1 }}</span>
              </div>

              <div class="form-group">
                <label>BOSS名称</label>
                <el-input v-model="form.name" placeholder="BOSS名称" @keyup.enter="commitEdit" />
              </div>

              <div class="form-group">
                <label>国家</label>
                <el-select
                  v-model="form.country"
                  placeholder="请(选择/输入)国家"
                  clearable
                  filterable
                  allow-create
                >
                  <el-option v-for="country in countryList" :key="country" :label="country" :value="country" />
                </el-select>
              </div>

              <div class="card-actions">
                <button class="btn btn-save" @click="commitEdit">保存</button>
                <button class="btn btn-ghost" @click="cancelEdit">取消</button>
              </div>
            </template>

            <!-- 展示态 -->
            <template v-else>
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
                <button class="btn btn-ghost" @click="startEdit(boss)">编辑</button>
                <button class="btn btn-danger" @click="removeBoss(boss)">删除</button>
              </div>
            </template>
          </div>

          <div
            :key="'add-config-placeholder'"
            class="add-config-placeholder boss"
            @click="addBoss"
          >
            <div class="placeholder-icon">+</div>
            <div class="placeholder-text">添加新boss</div>
            <div class="placeholder-hint">点击创建新的boss</div>
          </div>
        </transition-group>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, computed, nextTick } from "vue"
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

/** 判断某条记录是否处于编辑态 */
const isEditing = (boss) => editingItem.value !== null && editingItem.value === boss

/** 进入编辑态：回填副本，不直接改源对象 */
const startEdit = async (boss) => {
  editingItem.value = boss
  form.name = boss.name ?? ""
  form.country = boss.country ?? ""
  await nextTick()
}

/** 提交编辑：两字段均非空且不与其它记录重复 */
const commitEdit = () => {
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

  editingItem.value.name = name
  editingItem.value.country = country
  cancelEdit()
  ElMessage.success("已保存，提交后生效")
}

/** 取消编辑：源对象未被修改，无需回滚 */
const cancelEdit = () => {
  editingItem.value = null
  form.name = ""
  form.country = ""
}

/** 追加一条 BOSS（沿用筛选条件预填）并直接进入编辑态 */
const addBoss = async () => {
  const item = { name: search.value.name, country: search.value.country }
  props.list.push(item)
  await startEdit(item)
}

/** 删除：优先交由父层处理（需落库），否则仅本地移除 */
const removeBoss = (boss) => {
  if (props.onRemove) {
    props.onRemove(boss)
  } else {
    const i = props.list.indexOf(boss)
    if (i >= 0) props.list.splice(i, 1)
  }
  if (isEditing(boss)) cancelEdit()
}

/** 标题栏按钮：面板自身的「新增」+ 父层注入的公共按钮 */
const headerActions = computed(() => [
  { key: "add", title: "新增", icon: "+", onClick: addBoss },
  ...props.actions
])

/** 清空筛选条件 */
const resetSearch = () => {
  search.value.name = ""
  search.value.country = ""
}

defineExpose({ addBoss, cancelEdit, isEditing: () => editingItem.value !== null })
</script>

<style scoped lang="scss">
@import "@scss/panel/panel-shared.scss";

$brand: #3b82f6;
$line: #eef1f5;
$ink: #0f172a;
$muted: #94a3b8;

.panel-shell {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  padding: 20px 24px 0;
  box-sizing: border-box;
  overflow: hidden;
}

.panel-scroll {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 16px 0 24px;
  scrollbar-width: thin;
  scrollbar-color: #cbd5e1 transparent;

  &::-webkit-scrollbar {
    width: 5px;
  }
  &::-webkit-scrollbar-thumb {
    background: #cbd5e1;
    border-radius: 4px;
  }
}

/* ═══════ 吸顶工具栏 ═══════ */
.boss-toolbar {
  position: sticky;
  top: 0;
  z-index: 6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 16px;
  padding: 10px 12px;
  background: #f8fafc;
  border: 1px solid $line;
  border-radius: 12px;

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

    .boss-title {
      font-size: 0.88rem;
      font-weight: 600;
      color: $brand;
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

    .form-group {
      flex: none;
      display: flex;
      flex-direction: column;
      gap: 6px;
      padding: 10px 0;

      + .form-group {
        border-top: 1px dashed $line;
      }

      label {
        font-size: 0.76rem;
        font-weight: 600;
        color: $muted;
        letter-spacing: 0.02em;
      }
      .el-input,
      .el-select {
        width: 100%;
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

.btn-save {
  background: $brand;
  color: #fff;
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
</style>