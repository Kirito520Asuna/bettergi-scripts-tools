<template>
  <div class="config-item">
    <el-checkbox
        :model-value="selected"
        @update:model-value="(val) => emit('select', val)"
        v-if="multiSelectEnabled"
    ></el-checkbox>
    <h3>#{{ index }} 配置</h3>
    <hr/>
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

    <div class="config-btn">
      <!-- 删除按钮 -->
      <button class="btn danger" @click="emit('remove')">🗑️ 删除</button>
      <button class="btn btn-submit" @click="emit('copy')">拷贝一份</button>
    </div>
  </div>
</template>

<script setup>
import CommonSection from "@component/auto-plan/CommonSection.vue";
import DomainSection from "@component/auto-plan/DomainSection.vue";
import LeyLineSection from "@component/auto-plan/LeyLineSection.vue";
import StygianSection from "@component/auto-plan/StygianSection.vue";
import BossSection from "@component/auto-plan/BossSection.vue";

defineProps({
  /** 单条计划配置（reactive 对象，直接修改字段） */
  config: {type: Object, required: true},
  /** 列表下标（仅展示用） */
  index: {type: Number, default: 0},
  /** 执行类型列表 */
  runTypes: {type: Array, default: () => []},
  /** 是否处于多选模式 */
  multiSelectEnabled: {type: Boolean, default: false},
  /** 当前配置是否被选中 */
  selected: {type: Boolean, default: false},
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
  'select', 'remove', 'copy', 'sort',
  'open-days', 'open-physical-domain', 'open-physical-stygian',
  'open-more-settings', 'specify-date',
])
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

/* 配置项卡片 */
.config-item {
  max-width: 300px;
  background: linear-gradient(135deg, #b6b2b6, #91dcd6);
  border: 1px solid #b9bcc6;
  border-radius: 12px;
  padding: 10px;
  margin-bottom: 10px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  /* 禁止超出框限制*/
  overflow: visible;

  display: flex;
  flex-direction: column;

  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
    /*选中时 卡片变边框环绕亮色*/
    border: 4px solid #409eff;
  }

  /* 配置标题 */
  h3 {
    margin-top: 0;
    color: #333;
    font-size: 1rem;
  }
}

.config-item {
  position: relative;
  border-left: 3px solid transparent;
  transition: all 0.3s ease;

  &:hover {
    border-left-color: #409eff;
  }
}

/* 配置按钮容器 - 均匀分布 */
.config-btn {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-top: auto;
  padding: 8px 0;

  /* 确保按钮在容器中有合适的最小宽度 */
  .btn {
    flex: 1;
    min-width: 120px;
    text-align: center;
  }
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
  .config-item {
    max-width: 100%;
    padding: 8px;
    border-radius: 10px;

    h3 {
      font-size: 0.9rem;
    }
  }

  .config-btn {
    gap: 8px;
    margin-top: 12px;
    padding: 6px 0;

    .btn {
      min-width: 100px;
      font-size: 0.85rem;
    }
  }

  .btn.btn-submit,
  .btn.danger {
    padding: 8px 16px;
    font-size: 0.9rem;
    border-radius: 7px;
  }
}

@media (max-width: 480px) {
  .config-item {
    padding: 7px;
    border-radius: 8px;
    box-shadow: 0 1px 6px rgba(0, 0, 0, 0.08);

    &:hover {
      transform: translateY(-3px);
      box-shadow: 0 3px 12px rgba(0, 0, 0, 0.12);
    }

    h3 {
      font-size: 0.85rem;
    }
  }

  .config-btn {
    gap: 6px;
    margin-top: 10px;
    padding: 5px 0;

    .btn {
      min-width: 85px;
      font-size: 0.8rem;
    }
  }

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