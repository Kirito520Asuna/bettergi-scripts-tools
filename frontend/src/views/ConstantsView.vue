<script setup>
import { computed, markRaw, reactive, ref } from "vue"
import { ElMessage } from "element-plus"
import {
  getBaseBossListJsonAll,
  getBaseCountryJsonAll,
  getBaseJsonAll,
  saveBaseBossJsonAll,
  saveBaseCountryJsonAll,
  saveBaseJsonAll
} from "@api/auto_plan/autoPlan.js"
import { bossListDefault, countryListDefault, domainsDefault } from "@utils/defaultdata.js"
import Fixed from "@component/Fixed.vue"
import PageLoading from "@component/PageLoading.vue"
import ConfigLayout from "@component/ConfigLayout.vue"
import CountryPanel from "@component/panels/CountryPanel.vue"
import BossPanel from "@component/panels/BossPanel.vue"
import DomainPanel from "@component/panels/DomainPanel.vue"

const isLoading = ref(false)
const active = ref(null)

const cache = ref({
  country: { list: [] },
  boss: { list: [], countryList: [] },
  domain: { list: [] }
})

/** BOSS 筛选条件：页面级共享，供「新增」按钮读取预填值 */
const search = reactive({ name: "", country: "" })

/** 分类清单：key 与其内容组件在此绑定 */
const categories = [
  {
    id: "country",
    name: "原神国家配置",
    description: "原神国家筛选与配置",
    icon: "✨",
    component: markRaw(CountryPanel)
  },
  {
    id: "boss",
    name: "原神BOSS配置",
    description: "原神BOSS筛选与配置",
    icon: "✨",
    component: markRaw(BossPanel)
  },
  {
    id: "domain",
    name: "秘境配置",
    description: "原神秘境筛选与配置",
    icon: "✨",
    component: markRaw(DomainPanel)
  }
]

const currentCategory = computed(() =>
  categories.find((c) => c.id === active.value) ?? null
)

/**
 * 按 name + country 去重（对象数组不能用 Set 直接去重）
 */
const dedupeBoss = (list) => {
  const seen = new Set()
  return list.filter((item) => {
    const key = `${item?.name ?? ""}::${item?.country ?? ""}`
    if (seen.has(key)) return false
    seen.add(key)
    return true
  })
}

/** 拉取国家列表，失败或为空时回退默认数据 */
const loadCountryList = async () => {
  let list = []
  try {
    list = await getBaseCountryJsonAll()
  } catch (e) {
    ElMessage.warning("获取国家列表失败，使用默认数据")
  }
  if (!list?.length) list = await countryListDefault()
  return [...new Set(list.filter((c) => String(c ?? "").trim()))]
}

/** 拉取 BOSS 列表，失败或为空时回退默认数据 */
const loadBossList = async () => {
  let list = []
  try {
    list = await getBaseBossListJsonAll()
  } catch (e) {
    ElMessage.warning("获取BOSS列表失败，使用默认数据")
  }
  if (!list?.length) list = [...bossListDefault]
  return dedupeBoss(list)
}

/** 初始化国家分类数据 */
const initCountry = async () => {
  isLoading.value = true
  try {
    cache.value.country.list = await loadCountryList()
  } finally {
    isLoading.value = false
  }
}

/** 初始化 BOSS 分类数据（依赖国家列表作为下拉源） */
const initBoss = async () => {
  isLoading.value = true
  try {
    cache.value.boss.countryList = await loadCountryList()
    cache.value.boss.list = await loadBossList()
  } finally {
    isLoading.value = false
  }
}

/** 切换分类时按需加载 */
const onChange = (item) => {
  if (item.id === "country") return initCountry()
  if (item.id === "boss") return initBoss()
  if (item.id === "domain") return initDomain()
}

/** 提交国家配置 */
const submitCountry = async () => {
  try {
    const uniqueList = [...new Set(cache.value.country.list.filter((c) => String(c ?? "").trim()))]
    await saveBaseCountryJsonAll(uniqueList)
    ElMessage.success("国家配置提交成功")
  } finally {
    await initCountry()
  }
}

/** 删除 BOSS：本地移除后立即落库 */
const removeBoss = async (boss) => {
  const index = cache.value.boss.list.findIndex(
    (i) => i === boss || (i.name === boss?.name && i.country === boss?.country)
  )
  if (index === -1) {
    ElMessage.error("未找到要删除的项")
    return
  }
  cache.value.boss.list.splice(index, 1)
  ElMessage.warning("删除成功")
  await submitBoss()
}

/** 提交 BOSS 配置：过滤空字段并去重 */
const submitBoss = async () => {
  try {
    const valid = cache.value.boss.list.filter((i) => i?.name?.trim() && i?.country?.trim())
    await saveBaseBossJsonAll(dedupeBoss(valid))
    ElMessage.success("BOSS配置提交成功")
  } finally {
    await loadBossIntoCache()
  }
}

/** 重新加载 BOSS 列表到缓存 */
const loadBossIntoCache = async () => {
  cache.value.boss.list = await loadBossList()
}

/** 初始化秘境分类数据：失败或为空时回退默认秘境 */
const initDomain = async () => {
  isLoading.value = true
  try {
    let list = []
    try {
      list = await getBaseJsonAll()
    } catch (e) {
      ElMessage.warning("获取秘境列表失败，使用默认数据")
    }
    if (!list?.length) list = JSON.parse(JSON.stringify(domainsDefault))
    cache.value.domain.list = list
  } finally {
    isLoading.value = false
  }
}

/** 提交秘境配置：校验名称与物品列表完整性后落库 */
const submitDomain = async () => {
  for (const val of cache.value.domain.list) {
    if (!val.name?.trim()) {
      ElMessage.warning("请填写秘境名称")
      return
    }
    if (val?.type?.trim() === "圣遗物") val.hasOrder = false
    val.list = (val.list || []).filter((i) => i !== undefined && String(i).trim() !== "")
    const max = val.type === "圣遗物" ? 2 : 3
    if (val.list.length <= 0) {
      ElMessage.warning("请填写物品列表")
      return
    }
    if (val.list.length !== max) {
      ElMessage.warning(val.type + "物品填写不全")
      return
    }
  }
  try {
    await saveBaseJsonAll(cache.value.domain.list)
    ElMessage.success("秘境配置提交成功")
  } finally {
    await initDomain()
  }
}

/** 重置当前分类 */
const handleReset = async () => {
  if (active.value === "boss") {
    search.name = ""
    search.country = ""
    await initBoss()
    return
  }
  if (active.value === "domain") {
    await initDomain()
    return
  }
  await initCountry()
}

/** 提交当前分类 */
const handleSubmit = () => {
  if (!active.value) {
    ElMessage.warning("请先选择分类")
    return
  }
  if (active.value === "boss") return submitBoss()
  if (active.value === "domain") return submitDomain()
  return submitCountry()
}

/** 面板标题栏公共按钮（「新增」由各面板自行注入，以便联动面板内部状态） */
const panelActions = computed(() => [
  {
    key: "reset",
    title: "重置",
    icon: "↺",
    disabled: isLoading.value || !active.value,
    onClick: handleReset
  },
  {
    key: "submit",
    title: "提交",
    icon: "✅",
    disabled: isLoading.value || !active.value,
    onClick: handleSubmit
  }
])

/** 按分类透传给面板的数据源与事件 */
const panelProps = computed(() => {
  if (active.value === "country") {
    return { list: cache.value.country.list, actions: panelActions.value }
  }
  if (active.value === "domain") {
    return { list: cache.value.domain.list, actions: panelActions.value }
  }
  return {
    list: cache.value.boss.list,
    countryList: cache.value.boss.countryList,
    search,
    actions: panelActions.value,
    onRemove: removeBoss
  }
})
</script>

<template>
  <div class="home">
    <div class="constants-container">
      <ConfigLayout
        v-model:active-key="active"
        :category-list="categories"
        :panel-props="panelProps"
        :loading="isLoading"
        @change="onChange"
      >
        <template #loading>
          <PageLoading :loading="isLoading" text="页面加载中" />
        </template>
      </ConfigLayout>
    </div>

    <!-- 底部导航 -->
    <Fixed />
  </div>
</template>

<style scoped lang="scss">
.constants-container {
  width: 100%;
  max-width: 1400px;
  margin: 0 auto;
  padding: 30px 40px 0;
  height: calc(100vh - 60px); /* 60px 是 footer 预留高度 */
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .constants-container {
    padding: 20px 16px 90px;
  }
}
</style>