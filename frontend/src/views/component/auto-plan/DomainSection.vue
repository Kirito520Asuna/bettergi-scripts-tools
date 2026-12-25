<template>
  <div class="domain-section">
    <div class="form-group domain"
         v-if="config.selectedType&&!excludeDomainTypes.includes(config.selectedType)">
      <label>材料忽略限时开放：</label>
      <el-button
          size="small"
          :disabled="!config.showDaysButton"
          @click="emit('specify-date')"
      >
        {{ config.showDaysButton ? '启用' : '已启用' }}
      </el-button>
      <span style="color: red;">默认包含周日</span>
    </div>
    <!-- 秘境选择 -->
    <!-- 新增 type 选择器 -->
    <div class="form-group domain">
      <label>秘境类型：</label>
      <el-select popper-class="config-edit-popper"
                 v-model="config.selectedType"
                 @change="handleSundaySelection(config)"
                 placeholder="请选择秘境类型"
                 clearable style="width: 80%"
      >
        <el-option
            v-for="type in domainTypes"
            :key="type.value"
            :label="type.label"
            :value="type.value"
        />
      </el-select>
    </div>
    <!-- 秘境选择（根据 selectedType 过滤） -->
    <div class="form-group domain" v-if="!config.autoDomain.sundaySelectedDomain">
      <label>秘境：</label>
      <el-select popper-class="config-edit-popper"
                 v-model="config.autoDomain.domainName"
                 placeholder="请选择或输入秘境"
                 clearable
                 filterable
                 allow-create style="width: 80%"
      >
        <el-option
            v-for="d in filteredDomainsType(config.selectedType)"
            :key="d.name"
            :label="'['+d?.name+']----'+d?.list?.join('/')"
            :value="d.name"
        />
      </el-select>
    </div>
    <div class="form-group domain" v-else>
      <label>秘境：</label>
      <el-select popper-class="config-edit-popper"
                 v-model="config.autoDomain.domainName"
                 placeholder="请选择或输入秘境"
                 clearable
                 filterable
                 allow-create style="width: 80%"
      >
        <el-option
            v-for="d in filteredDomainsType(config.selectedType)"
            :key="d.name"
            :label="'['+d?.name+']--'+d?.list?.join('/')"
            :value="d.name"
        />
      </el-select>
    </div>
    <!-- 物品名称选择（根据 domainName 过滤） -->
    <div class="form-group domain"
         v-if="config.autoDomain.domainName&&domainMap.get(config.autoDomain.domainName)?.hasOrder">
      <label>周日/限时材料：</label>
      <el-select popper-class="config-edit-popper"
                 v-model="config.autoDomain.sundaySelectedValue"
                 placeholder="请选择材料"
                 clearable style="width: 80%"
      >
        <el-option
            v-for="(item,index) in domainMap.get(config.autoDomain.domainName)?.list || []"
            :key="item"
            :label="item"
            :value="index + 1"
        />
      </el-select>
    </div>
    <div class="form-group domain"
         v-else-if="(!config.autoDomain.domainName)&&config.selectedType&&!excludeDomainTypes.includes(config.selectedType)">
      <label>周日/限时材料：</label>
      <el-select popper-class="config-edit-popper"
                 v-model="config.autoDomain.sundaySelectedDomain"
                 @change="handleSundaySelection(config)"
                 placeholder="请选择或输入材料"
                 clearable
                 filterable
                 allow-create
                 style="width: 80%"
      >
        <el-option
            v-for="(item) in getFilteredMaterials(config)|| []"
            :key="item.name"
            :label="item.name"
            :value="item"
        />
      </el-select>
    </div>

    <div
        v-else-if="excludeDomainTypes.includes(config.selectedType)&&(!domainMap.get(config.autoDomain.domainName)?.hasOrder)&&(domainMap.get(config.autoDomain.domainName)?.list?.length>0)"
        class="form-group domain">
      <label>秘境圣遗物：</label>
      <ul>
        <li v-for="item in domainMap.get(config.autoDomain.domainName)?.list" :key="item">
          {{ item }}
        </li>
      </ul>
    </div>

    <div class="form-group domain">
      <label>队伍名称（可选）：</label>
      <input class="limited-input" v-model="config.autoDomain.partyName" placeholder="队伍1 / 主C+副C+辅助"/>
    </div>
    <div class="form-group domain">
      <label>副本轮数：</label>
      <input class="limited-input" v-model.number="config.autoDomain.domainRoundNum" type="number" min="1"
             max="99"
             placeholder="建议 1~10"/>
    </div>
    <div class="form-group domain">
      <label>树脂使用顺序：</label>
      <div
          class="physical-display"
          @click="emit('open-physical')"
      >
      <span>
        {{
          config.autoDomain.physical
              .filter(p => p.open)
              .map(p => p.name)
              .join(' → ') || '未选择'
        }}
      </span>
      </div>
    </div>
  </div>
</template>

<script setup>
import {computed} from 'vue'
import {handleSundaySelection} from "@component/auto-plan/helpers.js";

const props = defineProps({
  /** 单条计划配置（reactive 对象，直接修改字段） */
  config: {type: Object, required: true},
  /** 秘境类型选项列表 */
  domainTypes: {type: Array, default: () => []},
  /** 排除限时材料逻辑的秘境类型 */
  excludeDomainTypes: {type: Array, default: () => []},
  /** 全部秘境数据 */
  domains: {type: Array, default: () => []},
  /** 全部限时/周日材料数据 */
  materials: {type: Array, default: () => []},
})
const emit = defineEmits(['specify-date', 'open-physical'])

/** 为每一条配置找到对应的秘境对象（用 Map 优化查找性能） */
const domainMap = computed(() => {
  const map = new Map()
  props.domains.forEach(d => map.set(d.name, d))
  return map
})

/**
 * 按秘境类型过滤秘境列表
 * @param {string} selectedType 秘境类型
 * @returns {Array} 过滤后的秘境列表
 */
const filteredDomainsType = ((selectedType) => {
  if (!selectedType) return [];
  return props.domains.filter(d => d?.type === selectedType);
});

/**
 * 按秘境类型过滤限时/周日材料
 * @param {Object} config 单条计划配置
 * @returns {Array} 过滤后的材料列表
 */
function getFilteredMaterials(config) {
  if (!config || !config.selectedType) {
    return props.materials || [];
  }
  return props.materials.filter(e => e?.type === config.selectedType);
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

.el-button.is-disabled {
  background-color: #e0e0e0;
  color: #999;
  cursor: not-allowed;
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