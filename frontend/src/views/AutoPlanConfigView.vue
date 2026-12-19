<script setup>
import {ref, computed, watch, watchEffect, onMounted, nextTick, reactive} from 'vue'
import {ElMessage, ElMessageBox} from "element-plus";
import {
  getBaseCountryJsonAll,
  getBaseJsonAll,
  getUidJson,
  postUidPlan,
  removeUidList,
  getAllUid, getBaseBossListJsonAll, getUidGlobalInfo, postUidGlobalInfo
} from "@api/auto_plan/autoPlan";
import {CopyToClipboard} from "@utils/local.js";
import {
  bossListDefault,
  countryListDefault,
  domainsDefault,
  domainTypesDefault,
  excludeDomainTypesDefault, leyLineOutcropTypeNamesDefault, leyLineOutcropTypesDefault,
  runTypesDefault,
  selectedAsDaysMap
} from "@utils/defaultdata.js";

import draggable from 'vuedraggable'
import {debounce} from 'lodash-es';
import {getTokenInfo} from "@api/auth/token.js";
import router from "@router/router.js";
import {getHostPrefix} from "@utils/ApiRequest.js";
import Fixed from "@component/Fixed.vue";

const cloud = ref({
  UidList: [],
  LoadingUidList: false,
  lastRequestTime: 0,
  // 設定冷卻時間（單位：毫秒），例如每 1 秒最多請求 1 次
  cooldownMs: 1000,
})
const cloudDialogVisible = ref(false)
const handleCloud = async (action) => {
  cloudDialogVisible.value = false
  if (action === 'sync') await submitConfigToBackend()
  else if (action === 'load') await findDomains()
  else if (action === 'remove') await removeConfigToBackend()
}
const boolOptions = [
  { label: '启用', value: 'true' },
  { label: '禁用', value: 'false' },
]
const hasActiveFilter = computed(() =>
    Object.values(filters).some((arr) => arr && arr.length > 0)
)
const resetFilters = () => {
  filters.execTypes = []
  filters.execDays = []
  filters.enablePlan = []
  filters.recordPlan = []
  filters.cultivatePlan = []
}
const filters = reactive({
  execTypes: [],// 执行类型 "地脉","幽境"...
  execDays: [],// 执行天数 0,1,2,3,4,5,6
  enablePlan: [],// 计划启用 true, false
  recordPlan: [],// 记录计划 true, false
  cultivatePlan: [],// 培养计划 true, false
})
const filterDialogVisible = ref(false)
const activeFilterCount = computed(() =>
    Object.values(filters).reduce((n, arr) => n + (arr ? arr.length : 0), 0)
)
const isHidden = (config) => {
  const days = config.days ?? []
  if (filters.execTypes.length > 0) {
    if (!filters.execTypes.map(String).includes(String(config.runType))) return true
  }
  if (filters.execDays.length > 0) {
    if (days.length === 0) return false
    if (!filters.execDays.some((day) => days.map(String).includes(String(day)))) return true
  }
  if (filters.enablePlan.length > 0 && !filters.enablePlan.map(String).includes(String(config.enable))) return true
  if (filters.recordPlan.length > 0 && !filters.recordPlan.map(String).includes(String(config.record))) return true
  if (filters.cultivatePlan.length > 0 && !filters.cultivatePlan.map(String).includes(String(config.cultivate))) return true
  return false
}

const showDialogApi = ref(false)
const ApiList = ref([])
const handleApi = async () => {
  const hostPrefix = getHostPrefix();
  const response = await getTokenInfo()
  let tokenInfo = {
    name: undefined,
    value: undefined,
  }
  if (response.code === 200) {
    tokenInfo.name = response.data.name || '';
    tokenInfo.value = response.data.value || '';
  }
  let token = (tokenInfo?.name && tokenInfo?.value) ? tokenInfo?.name + "=" + tokenInfo?.value : "未设置,如需请前往设置配置";
  const autoPlanJsUrl = 'https://bgi.sh/?type=js&path=AutoPlan'
  const list = [
    {
      name: '体力计划JS',
      auth_copy: false,
      value: autoPlanJsUrl,
      to: {
        text: '前往bgi仓库订阅',
        desc: '点击前往bgi仓库订阅体力计划JS',
        value: autoPlanJsUrl,
        click: async (value) => {
          await ElMessageBox.confirm(
              '确定前往bgi仓库订阅体力计划JS吗？',
              '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning',
              }
          )
          window.open(value, '_blank');
        }
      }
    },
    {
      name: '拉取配置API',
      auth_copy: true,
      value: hostPrefix + 'auto/plan/json',
    },
    {
      name: '推送秘境常量API',
      auth_copy: true,
      value: hostPrefix + 'auto/plan/domain/json/all',
    },
    {
      name: '推送国家常量API',
      auth_copy: true,
      value: hostPrefix + 'auto/plan/country/json/all',
    },
    {
      name: '推送Boss常量API',
      auth_copy: true,
      value: hostPrefix + 'auto/plan/boss/json/all',
    },
    {
      name: '授权Token',
      auth_copy: true,
      value: token,
      to: {
        text: '前往设置',
        desc: '点击前往设置授权Token',
        value: 'settings',
        click: async (value) => {
          await ElMessageBox.confirm(
              '确定前往设置吗？',
              '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning',
              }
          )
          router.push({name: value})
        }
      }
    },
  ]
  ApiList.value = list
  showDialogApi.value = true
}
const querySearchAsync = (queryString, cb) => {
  if (queryString?.trim() === "" || !queryString) {
    cb(cloud.value.UidList)
  } else {
    cb([])
  }
}
const findAllUid = async () => {
  const res = await getAllUid()
  cloud.value.UidList = res
  cloud.value.lastRequestTime = Date.now()
}
const initAllUid = async () => {
  try {
    await findAllUid()
  } catch (e) {
  }
}
const loadCloudUidListIfNeeded = async () => {
  const now = Date.now()

  // 正在冷卻中 → 直接返回
  if (now - cloud.value.lastRequestTime < cloud.value.cooldownMs) {
    // 可選：console.log(`請求太頻繁，距離上次還剩 ${COOLDOWN_MS - (now - lastRequestTime.value)}ms`)
    return
  }
  //  正在加载中 → 直接返回
  if (cloud.value.LoadingUidList) return

  cloud.value.LoadingUidList = true

  try {
    await findAllUid()
    // console.log("获取云端UID列表成功:", cloud.value)
  } catch (e) {
    console.error("获取云端UID列表失败", e)
    // 这里**不弹 ElMessage**，保持安静
  } finally {
    cloud.value.LoadingUidList = false
  }
}
// 计算属性：是否有云端数据
const hasCloudUidList = computed(() => {
  return cloud.value.UidList.length > 0
})
const handleUidSelect = (item) => {
  uid.value = item?.uid ? item.uid : item
  ElMessage.success(`已选择云端 UID：${uid.value}`)
  findDomains()
}
// 配置列表 → 核心数据结构改为 array
const configs = ref([])

const isLoading = ref(false);
// 秘境数据（保持不变，建议单独抽到一个文件）
const defaultDomains = domainsDefault
const defaultBossList = bossListDefault
const domains = ref([])
const domainTypes = ref([])
const bossList = ref([])
const runTypes = ref([])
const leyLineOutcropTypes = ref([])
const countryList = ref(null)
const excludeDomainTypes = ref(new Array())
const initDomainTypes = async () => {
  const types = [
    // {value: '', label: '请选择类型'}
  ]
  const list = domainTypesDefault();
  list.forEach(item => {
    types.push({value: item, label: item})
  })
  domainTypes.value = types

  const excludes = excludeDomainTypesDefault()
  excludeDomainTypes.value.push(...excludes)
}
const initRunTypes = async () => {
  runTypes.value = runTypesDefault();
}
const leyLineOutcropTypeNames = ref([])
const initLeyLineOutcropTypes = async () => {
  leyLineOutcropTypes.value = leyLineOutcropTypesDefault();
  leyLineOutcropTypeNames.value = leyLineOutcropTypes.value.map(item => item.name)
}
const initCountryList = async () => {
  try {
    countryList.value = await getBaseCountryJsonAll()
  } catch (e) {
    ElMessage.warning('获取国家列表失败，使用默认数据')
  }
  if ((!countryList.value) || countryList.value?.length <= 0)
    countryList.value = await countryListDefault()
}
const currentConfig = ref(null)
const materialsOrderMaps = ref(new Map())
const materialsDomainMaps = ref(new Map())
const materialsALL = ref(new Array())
const fetchDomains = async () => {
  isLoading.value = true;
  try {
    // const response = await service.get('/auto/plan/domain/json/all');
    const response = await getBaseJsonAll()
    // console.log('response', response)
    if (response && response.length > 0) {
      domains.value = response;
    } else {
      domains.value = defaultDomains;
      ElMessage.warning('无数据存储，使用默认秘境数据。');
    }
  } catch (error) {
    console.error('请求失败:', error);
    domains.value = defaultDomains;
    ElMessage.warning('使用默认秘境数据。');
  } finally {
    isLoading.value = false;
  }

  if (domains.value && domains.value.length > 0) {
    domains.value.forEach(item => {
      if (item.hasOrder) {
        // console.log('item', item)
        let index = 1
        for (let one of item.list) {
          materialsOrderMaps.value.set(one, index)
          materialsDomainMaps.value.set(one, item.name)
          materialsALL.value.push({name: one, type: item.type, index: index, domain: item.name})
          index++
        }
      }
    })
  }
};
const fetchBossList = async () => {
  try {
    // const response = await service.get('/auto/plan/domain/json/all');
    const response = await getBaseBossListJsonAll()
    // console.log('response', response)
    if (response && response.length > 0) {
      bossList.value = response;
    } else {
      bossList.value = defaultBossList;
      ElMessage.warning('无数据存储，使用默认数据。');
    }
  } catch (error) {
    // console.error('请求失败:', error);
    bossList.value = defaultBossList;
    // ElMessage.warning('使用默认秘境数据。');
  }
};
const removeConfigToBackend = async () => {
  if (!uid.value) {
    ElMessage.warning("请先设置 UID");
    return;
  }
  await ElMessageBox.confirm(`确定移除UID:${uid.value}的云端数据吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  let ids = []
  ids.push(uid.value)
  const uidStr = ids.join(',');
  await removeUidList(uidStr)
  cloud.value.UidList = cloud.value.UidList.filter(item => item !== uid.value)
  return
}
const submitConfigToBackend = async () => {
  try {
    if (!uid.value) {
      ElMessage.warning("请先设置 UID");
      return;
    }
    await ElMessageBox.confirm(`确定提交UID:${uid.value}的数据至云端吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const planList = getFinalConfigs()
    // await postUidJson(uid.value, JSON.stringify(json))
    await postUidPlan(uid.value, planList)
  } finally {
    await findDomains(false)
  }
};
const initConfigsId = () => {
  configs.value.forEach(
      config => {
        if (!config.id) {
          //随机生成唯一id，防止重复
          config.id = Date.now() + Math.random().toString(36).substr(2, 8) + "T";
        }
      }
  )
}
const findDomains = async (confirm = true) => {
  if (!uid.value) {
    ElMessage.warning("请先设置 UID");
    return;
  }
  if (confirm) {
    await ElMessageBox.confirm(`确定加载UID:${uid.value}的云端数据吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  }

  try {
    const response = await getUidJson(uid.value, orderSortConfigs.value)
    configs.value = response;
    configs.value.forEach(config => {
      let autoStygianOnslaught = config?.autoStygianOnslaught;
      if (autoStygianOnslaught?.bossNum === null) {
        autoStygianOnslaught.bossNum = undefined
      }
      if (config?.autoBoss && config.autoBoss.timeout == null) { // 仅 null/undefined
        config.autoBoss.timeout = 240;
      }
    })
  } catch (error) {
    console.error('请求失败:', error);
    ElMessage.error(error.message);
  } finally {
    initConfigsId()
    changSortConfigs()
  }
};

const asDaysMap = selectedAsDaysMap()
onMounted(() => {
  fetchDomains()
  fetchBossList()
  initDomainTypes()
  initRunTypes()
  initLeyLineOutcropTypes()
  initCountryList()
  initAllUid()

})

const showResultDrawer = ref(false)
// 排序状态：false 降序，true 升序
const orderSortConfigs = ref(true)
const uid = ref("")
const defaultConfig = {
  order: 1,
  // day: undefined,
  days: [],
  runType: runTypesDefault()[0],//先写死 预留地脉类型
  enable: true,
  record: false,
  cultivate: false,
  dayName: undefined,
  showDaysSelector: false,   // ← 新增
  showPhysicalSelector: false,   // ← 新增
  showDaysButton: true,   // ← 新增
  // daysName: [],
  selectedType: undefined, // 新增字段
  autoDomain: {
    physical: [
      {order: 0, name: "浓缩树脂", open: true},
      {order: 1, name: "原粹树脂", open: true},
      {order: 2, name: "须臾树脂", open: false},
      {order: 3, name: "脆弱树脂", open: false}
    ],
    domainName: undefined,
    partyName: undefined,
    sundaySelectedValue: undefined,
    sundaySelectedDomain: undefined,
    domainRoundNum: 1
  },
  // 新增：地脉专用字段（默认值）
  autoLeyLineOutcrop: {
    count: 1,                        // 刷几次（0=自动/无限）
    country: countryListDefault()[0],                     // 国家地区
    leyLineOutcropType: leyLineOutcropTypeNamesDefault()[0], // 需映射为经验/摩拉
    //useAdventurerHandbook: false,    // 是否使用冒险之证
    friendshipTeam: "",              // 好感队伍ID
    team: "",                        // 主队伍ID
    timeout: 120,                      // 超时时间（秒）
    isGoToSynthesizer: false,        // 是否前往合成台
    useFragileResin: false,          // 使用脆弱树脂
    useTransientResin: false,        // 使用须臾树脂（须臾=Transient）
    //isNotification: false            // 是否通知
  },
  // 新添加幽境
  autoStygianOnslaught: {
    physical: [
      {order: 0, name: "浓缩树脂", open: true, count: 1},
      {order: 1, name: "原粹树脂", open: true, count: 1},
      {order: 2, name: "须臾树脂", open: false, count: 1},
      {order: 3, name: "脆弱树脂", open: false, count: 1}
    ],
    specifyResinUse: false,// 是否指定使用
    bossNum: undefined,
    fightTeamName: "",
  },
  autoBoss: {
    /** 需要讨伐的 Boss 名称。*/
    bossName: "",
    /** UI 中选择的战斗策略名称；当没有自定义策略路径时会同步更新 <see cref="CombatStrategyPath"/>。*/
    strategyName: "",
    /** 实际用于解析自动战斗脚本的路径。JS 可直接设置该路径来覆盖 UI 选择。*/
    combatStrategyPath: "",
    /** 讨伐前需要切换到的队伍名称；为空时保持当前队伍。*/
    teamName: "",
    /** 是否启用“指定讨伐次数”模式；关闭时刷取至原粹树脂耗尽。*/
    specifyRunCount: true,
    /** 指定模式下成功领取奖励的目标次数。*/
    runCount: 1,
    /** 指定讨伐次数模式下，原粹树脂不足时是否允许使用须臾树脂补充。*/
    useTransientResin: false,
    /** 指定讨伐次数模式下，原粹树脂不足时是否允许使用脆弱树脂补充。*/
    useFragileResin: false,
    /** 检测到角色死亡后，回神像恢复并重试当前首领讨伐的最大次数。*/
    reviveRetryCount: 3,
    /** 每轮领奖后是否先返回七天神像，再重新前往 Boss。*/
    returnToStatueAfterEachRound: true,
    /** 是否启用奖励名称识别。默认关闭。*/
    rewardRecognitionEnabled: false,
    /** 战斗超时 */
    timeout: 240,
  }
}
// 新增一条空白配置
const addConfig = (config = undefined) => {
  let newConfig;
  if (!config) {
    newConfig = {...defaultConfig};
  } else {
    // 深拷贝现有配置
    newConfig = JSON.parse(JSON.stringify(config));
    // 为复制的配置生成新的唯一ID
    newConfig.id = Date.now() + Math.random().toString(36).substr(2, 9);
  }
  configs.value.push(newConfig)
  initConfigsId()
  // console.log("addConfig", JSON.stringify(newConfig))
  changSortConfigs()
  // 强制更新状态
  nextTick(() => {
    updateSelectAllState()
  })
}
const removeConfigAll = async () => {
  await ElMessageBox.confirm(`确定清除全部本地数据吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  configs.value = []
  // 强制更新状态
  await nextTick(() => {
    updateSelectAllState()
  })
}
// 删除某一条
const removeConfig = (id) => {
  if (id) {
    // 单个删除
    const find = configs.value.find(c => c.id === id);
    // console.log("find", JSON.stringify(find))
    configs.value = configs.value.filter(c => c !== find);
    batchJson.value.selectedConfigs.delete(id)

    // 强制更新状态
    nextTick(() => {
      updateSelectAllState()
    })
  }
}
const removeConfigMultiple = () => {
  let removeIds = [...batchJson.value.selectedConfigs]
  for (let id of removeIds) {
    removeConfig(id)
  }
}
const filteredDomainsType = ((selectedType) => {
  if (!selectedType) return [];
  return domains.value.filter(d => d?.type === selectedType);
});
// 为每一条配置找到对应的秘境对象（用 Map 优化查找性能）
const domainMap = computed(() => {
  const map = new Map()
  domains.value.forEach(d => map.set(d.name, d))
  return map
})
const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
const changSortConfigs = () => {
  let compareFn = (a, b) => {
    if (a?.cultivate !== b?.cultivate) {
      return (a?.cultivate ? 1 : 0) - (b?.cultivate ? 1 : 0);
    }
    return (a?.order ?? 0) - (b?.order ?? 0)
  };
  if (orderSortConfigs.value) {
    compareFn = (a, b) => {
      if (a?.cultivate !== b?.cultivate) {
        return (b?.cultivate ? 1 : 0) - (a?.cultivate ? 1 : 0);
      }
      return (b?.order ?? 0) - (a?.order ?? 0)
    };
  }
  configs.value = [...configs.value].sort(compareFn);
}

// 在 script setup 部分添加方法
function getFilteredMaterials(config) {
  if (!config || !config.selectedType) {
    return materialsALL.value || [];
  }
  return materialsALL.value.filter(e => e?.type === config.selectedType);
}

function handleSundaySelection(config) {
  const selectedItem = config.autoDomain.sundaySelectedDomain;
  if (selectedItem) {
    config.autoDomain.sundaySelectedName = selectedItem.name;
    config.autoDomain.domainName = selectedItem.domain;
    config.autoDomain.sundaySelectedValue = selectedItem.index;
    config.autoDomain.sundaySelectedDomain = undefined
  } else {
    config.autoDomain.sundaySelectedName = undefined
    config.autoDomain.domainName = undefined
    config.autoDomain.sundaySelectedValue = undefined
  }
}

function changShowDaysButton(config) {
  if (config.days && config.days.length > 0) {
    config.dayName = "已选中:" + config.days.map(dayIndex => weekDays[dayIndex]).join(', ')
  } else if (config.days && config.days.length <= 0) {
    config.dayName = undefined
  }
  const bool = runTypesDefault()[0] === config.runType && (!excludeDomainTypes.value.includes(config.selectedType)) && config.autoDomain.sundaySelectedValue;
  if (bool) {
    // 实时监听 days 与 asDaysMap.get(sundaySelectedValue) 是否相同
    const daysFromMap = asDaysMap.get(config.autoDomain.sundaySelectedValue + "");
    if (daysFromMap && Array.isArray(daysFromMap)) {
      config.days.sort((a, b) => a - b)
      daysFromMap.sort((a, b) => a - b)
      const currentDays = Array.isArray(config.days) ? config.days : [];
      const areEqual = JSON.stringify(currentDays) === JSON.stringify(daysFromMap);
      config.showDaysButton = !areEqual; // 相同则设为 false，否则设为 true
    }
  }
}

const debouncedSort = debounce(() => {
  changSortConfigs();
}, 300); // 延迟 300ms 执行
// 监听每一项的 domainName 变化 → 自动填充 sundaySelectedValue
watchEffect(
    () => configs.value,
    (newConfigs) => {
      newConfigs.forEach(config => {
        if (runTypesDefault()[0] === config.runType) {
          let domainName = config.autoDomain?.domainName
          if (!domainName) {
            return
          }
          const domain = domainMap.value.get(domainName)
          if (Array.isArray(config.days) && config.days.length > 0) {
            config.dayName = config.days.map(dayIndex => weekDays[dayIndex]).join(', ')
          } else {
            config.dayName = ''
          }

          if (domain.hasOrder && domain.list?.length > 0) {
            // 自动选第一个（也可改为 undefined，让用户手动选）
            if (!config.autoDomain.sundaySelectedValue) {
              config.autoDomain.sundaySelectedValue = domain.list[0]
            }
          } else {
            config.autoDomain.sundaySelectedValue = config.autoDomain.sundaySelectedValue || undefined
          }
        } else if (config.runType === runTypesDefault()[3]) {
          if (config?.autoBoss && config.autoBoss.timeout == null) { // 仅 null/undefined
            config.autoBoss.timeout = 240;
          }
        }
        handleSundaySelection(config)
        changShowDaysButton(config);
      })

      debouncedSort()
    },
    {deep: true}
)

/*
// 初始化时至少有一条（可选）
if (configs.value.length === 0) {
  addConfig()
}
*/

// 获取最终用于保存/提交的数据
const getFinalConfigs = () => {
  return configs.value.map(c => {
    let autoDomain = c?.autoDomain
    let autoLeyLineOutcrop = c?.autoLeyLineOutcrop
    let autoStygianOnslaught = c?.autoStygianOnslaught
    let autoBoss = c?.autoBoss
    // c.autoDomain.physical.sort((a, b) => a.order - b.order)
    changShowDaysButton(c)
    let id = c.id;
    //id 带非数字时 设置id=undefined
    if (id && /\D/.test(id)) {
      id = undefined;
    }
    let json = {
      id: id,
      order: c?.order,
      // day: c.day,
      days: c?.days,
      dayName: c?.dayName,
      runType: c?.runType,
      enable: c?.enable,
      record: c?.record,
      cultivate: c?.cultivate,
      // daysName: c.daysName,
      // physical: c.physical,
      selectedType: c?.selectedType, // 新增字段
      autoDomain: undefined,
      autoLeyLineOutcrop: undefined,
      autoStygianOnslaught: undefined,
      autoBoss: undefined,
    };

    if (c?.runType === runTypesDefault()[0]) {
      if (autoDomain.domainName) {
        const info = domainMap.value.get(autoDomain.domainName);
        let index = 1
        for (let item of info.list) {
          if (autoDomain.sundaySelectedValue === item) {
            // autoDomain.sundaySelectedName = autoDomain.sundaySelectedValue
            autoDomain.sundaySelectedValue = index
          }
          index++
        }
      }
      json.autoDomain = autoDomain
    } else if (c?.runType === runTypesDefault()[1]) {
      json.autoLeyLineOutcrop = autoLeyLineOutcrop
    } else if (c?.runType === runTypesDefault()[2]) {
      json.autoStygianOnslaught = autoStygianOnslaught
    } else if (c?.runType === runTypesDefault()[3]) {
      json.autoBoss = autoBoss;
    } else {
      /*      ElMessage.error("请选择类型！")
            throw new Error("请选择类型！")*/
    }
    json.days.sort((a, b) => a - b)
    return json
  })
}
const getFinalConfigsMapShow = () => {
  const finalConfigs = getFinalConfigs();
  if (uid.value !== "") {
    const map = new Map();
    map.set(uid.value, finalConfigs)
    return [...map]
  }
  return finalConfigs
}
const getFinalConfigsMap = () => {
  const finalConfigs = getFinalConfigs();
  if (uid.value !== "") {
    const map = new Map();
    map.set(uid.value, finalConfigs)
    return map
  }
  return finalConfigs
}
const getFinalConfigsToKey = () => {
  let key = ""

  getFinalConfigs().forEach(item => {
    // 类型|执行日期|执行顺序
    key += (item.runType || "")
    key += "|"
    key += (item.days.join('/') || "") // 将数组转换为字符串
    key += "|"
    key += (item.order || 1)
    key += "|"
    key += (item.record ? '1' : '')
    key += "|"
    if (item.runType === runTypesDefault()[0]) {
      //"|队伍名称|秘境名称/刷取物品名称|刷几轮|限时/周日,..."
      let autoDomain = item.autoDomain;
      let physical = [...autoDomain.physical];
      physical.sort((a, b) => a.order - b.order)

      key += (autoDomain.partyName || "")
      key += "|"
      key += (autoDomain.domainName)
      key += "|"
      key += (autoDomain.domainRoundNum || "")
      key += "|"
      key += (autoDomain.sundaySelectedValue || 1)
      key += "|"
      key += (physical.filter(p => p.open).map(p => p.name).join('/') || "")
    } else if (item.runType === runTypesDefault()[1]) {
      //"|队伍名称|国家|刷几轮|花类型|好感队|是否使用脆弱树脂|是否使用须臾树脂|是否前往合成台合成浓缩树脂|是否使用冒险之证|发送详细通知|战斗超时时间,..."
      let autoLeyLineOutcrop = item.autoLeyLineOutcrop;
      //todo:  LeyLineOutcrop
      key += (autoLeyLineOutcrop.team || "")
      key += "|"
      key += (autoLeyLineOutcrop.country || "")
      key += "|"
      key += (autoLeyLineOutcrop.count || "")
      key += "|"
      key += (autoLeyLineOutcrop.leyLineOutcropType || "")
      key += "|"
      key += (autoLeyLineOutcrop.friendshipTeam || "")
      key += "|"
      key += (autoLeyLineOutcrop.useFragileResin || "")
      key += "|"
      key += (autoLeyLineOutcrop.useTransientResin || "")
      key += "|"
      key += (autoLeyLineOutcrop.isGoToSynthesizer || "")
      // key += "|"
      // key += (autoLeyLineOutcrop.useAdventurerHandbook || "")
      // key += "|"
      // key += (autoLeyLineOutcrop.isNotification || "")
      key += "|"
      key += (autoLeyLineOutcrop.timeout || "")
    } else if (item.runType === runTypesDefault()[2]) {
      let autoStygianOnslaught = item.autoStygianOnslaught
      let physical = autoStygianOnslaught.physical
      key += (autoStygianOnslaught.bossNum || "")
      key += "|"
      key += (autoStygianOnslaught.fightTeamName || "")
      key += "|"
      key += (autoStygianOnslaught.specifyResinUse ? "1" : "")
      if (autoStygianOnslaught.specifyResinUse) {
        key += "|"
        key += (physical.filter(p => p.open).map(p => p.name).join('/') || "")
        key += "|"
        key += (physical.filter(p => p.open).map(p => p.count).join('/') || "")
      }
    } else if (item.runType === runTypesDefault()[3]) {
      let autoBoss = item.autoBoss
      key += (autoBoss.bossName || "")
      key += "|"
      key += (autoBoss.strategyName || "")
      key += "|"
      key += (autoBoss.combatStrategyPath || "")
      key += "|"
      key += (autoBoss.teamName || "")
      key += "|"
      key += (autoBoss.specifyRunCount || "")
      key += "|"
      key += (autoBoss.runCount || 1)
      key += "|"
      key += (autoBoss.useTransientResin || "")
      key += "|"
      key += (autoBoss.useFragileResin || "")
      key += "|"
      key += (autoBoss.reviveRetryCount || "")
      key += "|"
      key += (autoBoss.returnToStatueAfterEachRound || "")
      key += "|"
      key += (autoBoss.rewardRecognitionEnabled || "")
      key += "|"
      key += (autoBoss.timeout || "240")
    }
    key += ","
  })
  if (key.endsWith(",")) {
    key = key.substring(0, key.length - 1);
  }
  return key
}
const specifyDate = async (item) => {
  let pass = false
  const autoDomain = item.autoDomain;
  // console.log("item:",JSON.stringify(item))
  if (!item.selectedType) {
    ElMessage({
      type: 'error',
      message: `请选择类型！`
    })
  } else if (!autoDomain.domainName) {
    ElMessage({
      type: 'error',
      message: `请选择秘境！`
    })
  } else if (!autoDomain.sundaySelectedValue) {
    ElMessage({
      type: 'error',
      message: `请选择材料！`
    })
  } else {
    pass = true
  }
  if (pass) {
    //1--days 0,1,4
    //2--days 0,2,5
    //3--days 0,3,6
    const days = asDaysMap.get(autoDomain.sundaySelectedValue + "");
    if (!days || !Array.isArray(days)) {
      ElMessage({type: 'error', message: '请选择正确的材料！'});
      return;
    }
    // 类型检查和默认值处理
    const currentDays = Array.isArray(item.days) ? item.days : [];
    const newDays = Array.isArray(days) ? days : [];

    // 比较数组内容是否相同
    const areEqual = JSON.stringify(currentDays) === JSON.stringify(newDays);

    if (!areEqual) {
      // 更新 days 字段
      item.days = [...newDays]; // 使用解构避免引用污染
    }
    // item.showDaysButton = false
    changShowDaysButton(item);
  }
}
const updatePhysicalOrder = (config) => {
  if (config.runType === runTypesDefault()[1]) {
    config.autoDomain.physical.forEach((item, index) => {
      item.order = index;
    });
    // 至少保留一个启用
    const enabledCount = config.autoDomain.physical
        .filter(item => item.open).length

    if (enabledCount === 0) {
      ElMessage({
        type: 'error',
        message: '至少保留一个启用！'
      })
      const fallback = config.autoDomain.physical.find(
          item => item.name === '原粹树脂'
      )
      if (fallback) fallback.open = true
    }
  } else if (config.runType === runTypesDefault()[2]) {
    if (config.autoStygianOnslaught.specifyResinUse) {
      config.autoStygianOnslaught.physical.forEach((item, index) => {
        item.order = index;
      })
      // 至少保留一个启用
      const enabledCount = config.autoStygianOnslaught.physical
          .filter(item => item.open).length

      if (enabledCount === 0) {
        ElMessage({
          type: 'error',
          message: '至少保留一个启用！'
        })
        const fallback = config.autoStygianOnslaught.physical.find(
            item => item.name === '原粹树脂'
        )
        if (fallback) fallback.open = true
      }
    }
  }
};
const copyToClipboard = (text) => {
  CopyToClipboard(text)
};

const handleDaysConfirm = (config) => {
  changShowDaysButton(config)
  config.showDaysDialog = false
}

const clearDays = (config) => {
  config.days = []
  changShowDaysButton(config)
  // 可选择是否关闭弹窗：config.showDaysDialog = false
}
const handleCurrentConfig = (config, type) => {
  if (type === "show-day") {
    config.showDaysDialog = true
  } else if (type === "hide-day") {
    config.showDaysDialog = false
  } else if (type === "show-physical-domain") {
    config.showPhysicalDialogFromDomain = true
  } else if (type === "hide-physical-domain") {
    config.showPhysicalDialogFromDomain = false
  } else if (type === "show-physical-stygianOnslaught") {
    config.showPhysicalDialogFromStygianOnslaught = true
  } else if (type === "hide-physical-stygianOnslaught") {
    config.showPhysicalDialogFromStygianOnslaught = false
  } else if (type === "show-more-settings") {
    config.showMoreSettingsDialog = true
  } else if (type === "hide-more-settings") {
    config.showMoreSettingsDialog = false
  }
  updateCurrentConfig(config)
}
const handleMoreSettings = (config) => {
  handleCurrentConfig(config, 'show-more-settings')
}
const updateCurrentConfig = (config) => {
  currentConfig.value = config
}
const batchJson = ref({
  selectedConfigs: new Set(),
  batch: {
    show: false,
    common: {
      enable: true,
    },
    autoDomain: {
      partyName: undefined,
    },
    autoLeyLineOutcrop: {
      // count: 1,                        // 刷几次（0=自动/无限）
      // country: countryListDefault()[0],                     // 国家地区
      // leyLineOutcropType: leyLineOutcropTypeNamesDefault()[0], // 需映射为经验/摩拉
      // useAdventurerHandbook: false,    // 是否使用冒险之证
      friendshipTeam: undefined,              // 好感队伍ID
      team: undefined,                        // 主队伍ID
      // timeout: 120,                      // 超时时间（秒）
      // isGoToSynthesizer: false,        // 是否前往合成台
      // useFragileResin: false,          // 使用脆弱树脂
      // useTransientResin: false,        // 使用须臾树脂（须臾=Transient）
      // isNotification: false            // 是否通知
    },
    autoStygianOnslaught: {
      bossNum: undefined,
      fightTeamName: undefined,
    }
  }
})

// ... existing code ...
// 批量复制选中的配置
const batchCopyConfigs = () => {
  // const selectedIds = Array.from(selectedConfigs.value)
  const ids = [...batchJson.value.selectedConfigs]
  const configsToCopy = configs.value.filter(c => ids.includes(c.id))
  // console.log("configsToCopy:", JSON.stringify(configsToCopy))
  // console.log("ids:", JSON.stringify(ids))
  // console.log("selectedConfigs:", batchJson.value.selectedConfigs)
  configsToCopy.forEach(config => {
    addConfig(config)
  })

  // 复制完成后清空选择
  // selectedConfigs.value.clear()
  batchJson.value.selectedConfigs.clear()
  // isAllSelected.value = false
  // 强制更新状态
  nextTick(() => {
    updateSelectAllState()
  })
  ElMessage.success(`成功复制 ${configsToCopy.length} 个配置`)
}


// 检查是否全选
const isAllSelected = ref(false)

const multipleChoices = ref(false)
// 计算属性优化：基于多选状态的派生数据
const multiSelectEnabled = computed({
  get() {
    return multipleChoices.value
  },
  set(value) {
    changeMultipleChoices()
  }
})
// 添加专门的状态更新方法
const updateSelectAllState = () => {
  const totalConfigs = configs.value.length
  const selectedCount = batchJson.value.selectedConfigs.size
  // 更新全选状态
  isAllSelected.value = totalConfigs > 0 && selectedCount === totalConfigs
}

// 带有加载状态和错误处理的切换函数
const changeMultipleChoices = debounce(async () => {
  try {
    // 可以在这里添加加载状态
    // loading.value = true

    const newValue = !multipleChoices.value
    multipleChoices.value = newValue

    if (!newValue) {
      // 关闭多选时的清理工作
      batchJson.value.selectedConfigs.clear()
      // isAllSelected.value = false
      // 可以添加其他清理逻辑
    }
    // 触发相关的副作用
    // emit('multiple-choice-changed', newValue)

  } catch (error) {
    console.error('切换多选模式失败:', error)
    // 可以添加错误提示
    ElMessage.error('操作失败，请重试')
  } finally {
    // loading.value = false
    // 强制更新状态
    await nextTick(() => {
      updateSelectAllState()
    })
  }
})


const isAllSelectedComputed = computed({
  get() {
    return isAllSelected.value
  },
  set(value) {
    if (value) {
      // 全选
      configs.value.forEach(config => {
        batchJson.value.selectedConfigs.add(config.id)
      })
    } else {
      // 取消全选
      batchJson.value.selectedConfigs.clear()
    }

    // 强制更新状态
    nextTick(() => {
      updateSelectAllState()
    })

  }
})

// 修正计算属性
const isConfigSelected = (configId) => {
  return batchJson.value.selectedConfigs.has(configId)
}

// 处理选中状态变化
const handleConfigSelection = (configId, isSelected) => {
  if (multiSelectEnabled) {
    if (isSelected) {
      batchJson.value.selectedConfigs.add(configId)
    } else {
      batchJson.value.selectedConfigs.delete(configId)
    }
    // 强制更新状态
    nextTick(() => {
      updateSelectAllState()
    })
  }
}

const batchUpdate = () => {
  const batch = batchJson.value.batch;
  const autoLeyLineOutcrop = batch.autoLeyLineOutcrop;
  const autoStygianOnslaught = batch.autoStygianOnslaught;
  const autoDomain = batch.autoDomain;
  configs.value.forEach(config => {
    if (batchJson.value.selectedConfigs.has(config.id)) {
      if (config?.runType === runTypesDefault()[0]) {
        //秘境
        if (autoDomain.partyName)
          config.autoDomain.partyName = autoDomain.partyName
      } else if (config?.runType === runTypesDefault()[1]) {
        //地脉
        if (autoLeyLineOutcrop.team)
          config.autoLeyLineOutcrop.team = autoLeyLineOutcrop.team
        if (autoLeyLineOutcrop.friendshipTeam)
          config.autoLeyLineOutcrop.friendshipTeam = autoLeyLineOutcrop.friendshipTeam
      } else if (config?.runType === runTypesDefault()[2]) {
        if (autoLeyLineOutcrop.fightTeamName)
          config.autoStygianOnslaught.fightTeamName = autoStygianOnslaught.fightTeamName
        if (autoLeyLineOutcrop.bossNum)
          config.autoStygianOnslaught.bossNum = autoStygianOnslaught.bossNum
      }
      if (batch.common.enable !== undefined)
        config.enable = batch.common.enable
    }
  })
  batchJson.value.batch.show = false
  batchJson.value.batch.common.enable = true
}

const selectedCount = computed(() => {
  return batchJson.value.selectedConfigs.size
})

const enabledCount = computed(() => {
  return configs.value.filter(c => c.enable).length
})

const totalCount = computed(() => {
  return configs.value.length
})
const planUidGlobalInfo = ref({uid: undefined, cultivate: false})
const PlanGlobal = ref({
  showPlanUidGlobalInfo: false,
})
const selectGlobalUid = async () => {
  const id = uid.value;
  if (!id) {
    ElMessage.error('请选择一个有效的UID')
    return
  }

  let uidGlobalInfo = await getUidGlobalInfo(id);
  if (uidGlobalInfo) {
    planUidGlobalInfo.value = {
      uid: uidGlobalInfo.uid,
      cultivate: uidGlobalInfo.cultivate ?? false,  // 确保 cultivate 字段存在
    };
  }
  planUidGlobalInfo.value.uid = id;
}
const handleGlobalUid = async (json = {uid: uid.value, cultivate: false}) => {
  await postUidGlobalInfo(json)
  await selectGlobalUid()
}
const editPlanGlobalInfo = async (show = true) => {
  PlanGlobal.value.showPlanUidGlobalInfo = show
  if (show && uid.value) {
    await selectGlobalUid()
  } else if (show && !uid.value) {
    ElMessage.error('请选择一个有效的UID')
    PlanGlobal.value.showPlanUidGlobalInfo = false
  }
}

const dialogWidth = computed(() => {
  if (typeof window !== 'undefined') {
    return window.innerWidth <= 768 ? '90%' : '680px'
  }
  return '680px'
})

</script>

<template>
  <div class="home">
    <div class="container">

      <h2 class="title">自动体力计划配置列表</h2>
      <div class="config-header">
        <!-- template 部分保持基本相同，但增加 v-if 判断 -->
        <div class="control-card">
          <el-autocomplete
              v-model="uid"
              :fetch-suggestions="querySearchAsync"
              placeholder="设置UID/点击云端配置"
              :trigger-on-focus="hasCloudUidList"
              :clearable="true"
              :show-loading="cloud.LoadingUidList"
              @select="handleUidSelect"
              @focus="loadCloudUidListIfNeeded"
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
          <button class="btn btn-trigger" @click="handleApi" >查看JS及配置API</button>
          <button class="btn btn-trigger" @click="editPlanGlobalInfo">查看全局配置</button>
        </div>
        <!-- 添加配置按钮 -->
        <button @click="addConfig()" class="btn btn-add">➕ 添加一条配置</button>
        <button @click="removeConfigAll" class="btn danger">🗑️清除全部</button>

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
<!-- ... existing code ... -->

        <div class="control-card-sort">
          <el-tooltip
              :content="orderSortConfigs ? '当前为降序 (大→小)|排序:培养->执行顺序' : '当前为升序 (小→大)|排序:日常->执行顺序'"
              placement="top"
          >
            <el-switch
                class="switch-select"
                v-model="orderSortConfigs"
                active-text="降序"
                inactive-text="升序"
                inline-prompt
                @change="debouncedSort"
            />
          </el-tooltip>
        </div>
        <div class="control-card-sort" v-if="configs.length > 0">
          <el-tooltip
              :content="multiSelectEnabled ? '当前为多选' : '当前为单选'"
              placement="top"
          >
            <el-switch
                class="switch-select"
                v-if="configs.length > 0"
                v-model="multiSelectEnabled"
                active-text="多选"
                inactive-text="单选"
                inline-prompt
            />
          </el-tooltip>
        </div>
        <div class="control-card-sort" v-if="configs.length > 0&&multiSelectEnabled">
          <el-tooltip
              :content="isAllSelectedComputed ? '全选' : '取消全选'"
              placement="top"
          >
            <el-switch
                class="switch-select"
                v-if="configs.length > 0"
                v-model="isAllSelectedComputed"
                active-text="全选"
                inactive-text="取消"
                inline-prompt
            />
          </el-tooltip>
        </div>

        <button class="btn danger" v-if="configs.length > 0&&multiSelectEnabled" @click="removeConfigMultiple">🗑️ 批量删除
        </button>
        <button class="btn btn-submit" v-if="configs.length > 0&&multiSelectEnabled" @click="batchCopyConfigs">📋 批量复制
        </button>
        <button class="btn btn-submit" v-if="configs.length > 0&&multiSelectEnabled&&batchJson.selectedConfigs.size>0"
                @click="batchJson.batch.show=true">📝
          批量修改
        </button>
      </div>

      <div class="content-area">
        <div class="selected-count-badge" v-if="multiSelectEnabled">
          选中数：{{ selectedCount }} / {{ totalCount }}
        </div>
        <div class="enabled-count-badge">
          启用数：{{ enabledCount }} / {{ totalCount }}
        </div>
        <div class="config-list">
          <div v-for="(config,index) in configs" :key="index" class="config-item"
               v-show="!isHidden(config)"
               :class="{ 'selected': isConfigSelected(config.id) }"
               @click="handleConfigSelection(config.id, !isConfigSelected(config.id))"
          >
            <el-checkbox
                :model-value="isConfigSelected(config.id)"
                @update:model-value="(val) => handleConfigSelection(config.id, val)"
                v-if="multiSelectEnabled"
            ></el-checkbox>
            <h3>#{{ index }} 配置</h3>
            <hr/>
            <div class="common-section">
              <div class="form-group common">
                <label>执行顺序：</label>
                <el-tooltip
                    :content="'数值高的优先执行'"
                    placement="top"
                >
                  <input class="limited-input" @change="debouncedSort" v-model.number="config.order" type="number"
                         min="1"
                         max="99999999"
                         placeholder="建议 1~10"/>
                </el-tooltip>
              </div>
              <div class="form-group switch">
                <el-tooltip
                    :content="'是否启用计划'"
                    placement="top"
                >
                  <el-switch
                      class="switch-common"
                      :content="config.enable ? '启用计划' : '忽略计划'"
                      v-model="config.enable"
                      active-text="启用计划"
                      inactive-text="忽略计划"
                      inline-prompt
                  />
                </el-tooltip>
                <el-tooltip
                    :content="'是否记录计划'"
                    placement="top"
                >
                  <el-switch
                      class="switch-common"
                      :content="config.record ? '记录计划' : '忽略记录'"
                      active-text="记录计划"
                      inactive-text="忽略记录"
                      inline-prompt
                      placement="top"
                      v-model="config.record"
                  />
                </el-tooltip>

                <el-tooltip
                    :content="'培养/日常计划'"
                    placement="top"
                >
                  <el-switch
                      class="switch-common"
                      :content="config.cultivate ? '启用培养计划' : '忽略培养计划'"
                      active-text="培养计划"
                      inactive-text="日常计划"
                      inline-prompt
                      placement="top"
                      v-model="config.cultivate"
                  />
                </el-tooltip>
              </div>

              <div class="form-group common">
                <label>执行日：</label>
                <div
                    class="days-display"
                    @click="handleCurrentConfig(config,'show-day')"
                    :class="{ 'has-selection': config.days?.length > 0 }"
                >
                <span v-if="config.days?.length === 0">
                  每天执行（点击指定执行日期）
                </span>
                  <span v-else>
                  {{ config.dayName || '已选择 ' + config.days?.length || 0 + ' 天' }}
                </span>
                </div>
              </div>
              <div class="form-group common">
                <label>执行类型：</label>
                <el-select
                    v-model="config.runType"
                    placeholder="请选择执行类型"
                    clearable style="width: 80%"
                >
                  <el-option
                      v-for="type in runTypes"
                      :key="type"
                      :label="type"
                      :value="type"
                  />
                </el-select>
              </div>
            </div>
            <div class="domain-section" v-if="config.runType === runTypes[0]">
              <div class="form-group domain"
                   v-if="config.selectedType&&!excludeDomainTypes.includes(config.selectedType)">
                <label>材料忽略限时开放：</label>
                <el-button
                    size="small"
                    :disabled="!config.showDaysButton"
                    @click="specifyDate(config)"
                >
                  {{ config.showDaysButton ? '启用' : '已启用' }}
                </el-button>
                <span style="color: red;">默认包含周日</span>
              </div>
              <!-- 秘境选择 -->
              <!-- 新增 type 选择器 -->
              <div class="form-group domain">
                <label>秘境类型：</label>
                <el-select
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
                <el-select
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
                <el-select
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
                <el-select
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
                <el-select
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
              <!--          <hr/>-->
              <div class="form-group domain">
                <label>树脂使用顺序：</label>
                <!-- 原 physical-display 改成 -->
                <div
                    class="physical-display"
                    @click="handleCurrentConfig(config,'show-physical-domain')"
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

            <div class="leyLineOutcrop-section" v-else-if="config.runType === runTypes[1]">
              <div class="form-group leyLineOutcrop">
                <label>地脉类型：</label>
                <el-select
                    v-model="config.autoLeyLineOutcrop.leyLineOutcropType"
                    placeholder="请选择地脉类型"
                    clearable style="width: 80%"
                >
                  <el-option
                      v-for="item in leyLineOutcropTypes"
                      :key="item.value"
                      :label="item.name+'-'+item.value"
                      :value="item.name"
                  />
                </el-select>
              </div>
              <div class="form-group leyLineOutcrop">
                <label>国家/地区：</label>
                <el-select
                    v-model="config.autoLeyLineOutcrop.country"
                    placeholder="请(选择/输入)国家/地区"
                    clearable
                    filterable
                    allow-create
                    style="width: 80%"
                >
                  <el-option
                      v-for="item in countryList"
                      :key="item"
                      :label="item"
                      :value="item"
                  />
                </el-select>
              </div>
              <div class="form-group leyLineOutcrop">
                <label>刷取次数：</label>
                <input
                    class="limited-input"
                    v-model.number="config.autoLeyLineOutcrop.count"
                    type="number"
                    default="1"
                    min="0"
                />
              </div>

              <div class="form-group leyLineOutcrop">
                <label>使用队伍：</label>
                <input
                    class="limited-input"
                    v-model="config.autoLeyLineOutcrop.team"
                    placeholder="队伍ID / 队伍名称"
                />
              </div>

              <div class="form-group leyLineOutcrop">
                <label>好感队伍（可选）：</label>
                <input
                    class="limited-input"
                    v-model="config.autoLeyLineOutcrop.friendshipTeam"
                    placeholder="好感刷取队伍"
                />
              </div>

              <div class="form-group leyLineOutcrop">
                <label>更多配置：</label>
                <el-button
                    size="small"
                    type="primary"
                    @click="handleMoreSettings(config)"
                >
                  高级选项
                </el-button>
              </div>
            </div>
            <div class="stygianOnslaught-section" v-else-if="config.runType === runTypes[2]">
              <div class="form-group stygianOnslaught">
                <label>队伍名称（可选）：</label>
                <input class="limited-input" v-model="config.autoStygianOnslaught.fightTeamName"
                       placeholder="队伍1 / 主C+副C+辅助"/>
              </div>
              <div class="form-group stygianOnslaught">
                <label>指定刷取战场（可选）：</label>
                <el-select
                    v-model="config.autoStygianOnslaught.bossNum"
                    placeholder="请选择"
                    clearable style="width: 80%"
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

              <!--          <hr/>-->
              <div class="form-group stygianOnslaught">
                <label>自定义树脂使用顺序：</label>
                <!-- 原 physical-display 改成 -->
                <div
                    class="physical-display"
                    @click="handleCurrentConfig(config,'show-physical-stygianOnslaught')"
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
            <div class="boss-section" v-else-if="config.runType === runTypes[3]">
              <div class="form-group boss">
                <label>Boss 名称：</label>
                <el-select
                    v-model="config.autoBoss.bossName"
                    placeholder="请选择或输入 Boss"
                    allow-create
                    filterable
                    clearable
                    style="width: 80%"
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
                      style="width: 120px"
                  />
                </div>

              </template>

              <div class="form-group boss">
                <label>更多配置：</label>
                <el-button
                    size="small"
                    type="primary"
                    @click="handleMoreSettings(config)"
                >
                  高级选项
                </el-button>
              </div>
            </div>
            <div class="config-btn">
              <!-- 删除按钮 -->
              <button class="btn danger" @click="removeConfig(config.id)">🗑️ 删除</button>
              <button class="btn btn-submit" @click="addConfig(config)">拷贝一份</button>
            </div>
          </div>

          <!-- 添加配置占位卡片 -->
          <div class="add-config-placeholder" @click="addConfig()">
            <div class="placeholder-icon">+</div>
            <div class="placeholder-text">添加新配置</div>
            <div class="placeholder-hint">点击创建新的执行计划</div>
          </div>
        </div>
        <!-- 右侧固定触发按钮（悬浮在页面右中部） -->
        <div class="fixed-trigger" @click="showResultDrawer = true" title="查看/复制配置结果">
          <i class="el-icon-document"></i>
          <span>查看/复制配置结果</span>
        </div>
      </div>

      <div class="external-pop-up-frame">
        <!-- 弹窗 -->
        <el-dialog
            v-if="showDialogApi"
            v-model="showDialogApi"
            :width="dialogWidth"
            :close-on-click-modal="false"
            append-to-body
            class="api-config-dialog"
        >
          <template #header>
            <div class="dialog-header">
              <el-icon>
                <Connection/>
              </el-icon>
              <span>JS 及配置 API</span>
            </div>
          </template>
          <div class="api-dialog-content">
            <div class="api-grid">
              <div class="api-item" v-for="(item,index) in ApiList" :key="index">
                <div class="api-item-header">
                  <span class="api-name">{{ item.name }}</span>
                  <el-tag size="small" type="info" effect="plain">API {{ index + 1 }}</el-tag>
                </div>
                <div class="api-value-container">
                  <code class="api-value">{{ item.value }}</code>
                </div>
                <div class="api-actions" v-if="item.to || item.auth_copy">
                  <el-tooltip v-if="item.to" :content="item.to.desc" placement="top">
                    <el-button
                        type="primary"
                        size="small"
                        icon="Link"
                        @click="item.to.click(item.to.value)"
                    >
                      {{ item.to.text }}
                    </el-button>
                  </el-tooltip>
                  <el-tooltip v-if="item.auth_copy" content="复制到剪贴板" placement="top">
                    <el-button
                        type="success"
                        size="small"
                        icon="DocumentCopy"
                        @click="copyToClipboard(item.value)"
                    >
                      复制
                    </el-button>
                  </el-tooltip>
                </div>
              </div>
            </div>
            <div v-if="!ApiList || ApiList.length === 0" class="empty-state">
              <el-empty description="暂无可用 API" :image-size="80"/>
            </div>
          </div>
          <template #footer>
            <div class="dialog-footer">
              <el-button @click="showDialogApi = false">关闭</el-button>
            </div>
          </template>
        </el-dialog>

        <el-dialog
            v-if="currentConfig"
            v-model="currentConfig.showMoreSettingsDialog"
            :title="currentConfig.runType === runTypes[1] ? '地脉高级配置' : currentConfig.runType === runTypes[3] ? 'Boss高级配置' : '高级配置'"
            width="480px"
            :close-on-click-modal="false"
            append-to-body
        >
          <div class="dialog-content">
            <!-- 地脉高级选项 -->
            <template v-if="currentConfig.runType === runTypes[1]">
              <div class="form-group" style="margin-bottom: 24px;">
                <label style="display: block; margin-bottom: 8px; font-weight: 600;">战斗超时时间（秒）：</label>
                <input
                    class="limited-input"
                    v-model.number="currentConfig.autoLeyLineOutcrop.timeout"
                    type="number"
                    min="0"
                    default="120"
                    placeholder="0 = 不限制"
                    style="width: 100%; max-width: 300px;"
                />
              </div>

              <div style="margin-bottom: 12px; font-weight: 600; color: var(--el-text-color-primary);">
                功能选项：
              </div>

              <div class="checkbox-grid">
                <div class="checkbox-grid-item">
                  <el-checkbox v-model="currentConfig.autoLeyLineOutcrop.useFragileResin">
                    使用脆弱树脂
                  </el-checkbox>
                </div>
                <div class="checkbox-grid-item">
                  <el-checkbox v-model="currentConfig.autoLeyLineOutcrop.useTransientResin">
                    使用须臾树脂
                  </el-checkbox>
                </div>
                <div class="checkbox-grid-item">
                  <el-checkbox v-model="currentConfig.autoLeyLineOutcrop.isGoToSynthesizer">
                    合成浓缩树脂
                  </el-checkbox>
                </div>
              </div>
            </template>

            <!-- Boss 高级选项 -->
            <template v-else-if="currentConfig.runType === runTypes[3]">
              <div class="form-group" style="margin-bottom: 16px;">
                <label style="display: block; margin-bottom: 4px; font-weight: 600;">战斗策略名称：</label>
                <input
                    class="limited-input"
                    v-model="currentConfig.autoBoss.strategyName"
                    placeholder="UI 选择的策略名称"
                />
              </div>

              <div class="form-group" style="margin-bottom: 16px;">
                <label style="display: block; margin-bottom: 4px; font-weight: 600;">自动战斗脚本路径（可选）：</label>
                <input
                    class="limited-input"
                    v-model="currentConfig.autoBoss.combatStrategyPath"
                    placeholder="直接指定路径以覆盖 UI 选择"
                />
              </div>

              <div class="form-group" style="margin-bottom: 16px;">
                <label style="display: block; margin-bottom: 4px; font-weight: 600;">复活重试次数：</label>
                <el-input-number
                    v-model="currentConfig.autoBoss.reviveRetryCount"
                    :default-value="3"
                    :min="0"
                    :max="10"
                    style="width: 120px"
                />
                <span style="color: red; margin-left: 8px;">
      角色死亡后回神像恢复并重试
    </span>
              </div>

              <div class="form-group" style="margin-bottom: 16px;">
                <label style="display: block; margin-bottom: 4px; font-weight: 600;">战斗超时(秒)：</label>
                <el-input-number
                    v-model="currentConfig.autoBoss.timeout"
                    :default-value="240"
                    :min="0"
                    style="width: 120px"
                />
              </div>

              <div class="form-group switch">
                <el-tooltip
                    :content="'每轮后返回神像'"
                    placement="top"
                >
                  <el-switch
                      class="switch-common"
                      v-model="currentConfig.autoBoss.returnToStatueAfterEachRound"
                      active-text="启用每轮后返回神像"
                      inactive-text="忽略每轮后返回神像"
                      inline-prompt
                  />
                </el-tooltip>

                <el-tooltip
                    :content="'奖励名称识别'"
                    placement="top"
                >
                  <el-switch
                      class="switch-common"
                      v-model="currentConfig.autoBoss.rewardRecognitionEnabled"
                      active-text="启用奖励名称识别"
                      inactive-text="忽略奖励名称识别"
                      inline-prompt
                  />
                </el-tooltip>
              </div>

              <!-- 树脂补充选项（仅在指定讨伐次数模式下显示） -->
              <template v-if="currentConfig.autoBoss.specifyRunCount">
                <div class="form-group" style="margin-bottom: 16px;">
                  <label style="display: block; margin-bottom: 4px; font-weight: 600;">树脂补充选项：</label>
                  <div style="display: flex; gap: 16px;">
                    <el-checkbox v-model="currentConfig.autoBoss.useTransientResin">
                      允许使用须臾树脂
                    </el-checkbox>
                    <el-checkbox v-model="currentConfig.autoBoss.useFragileResin">
                      允许使用脆弱树脂
                    </el-checkbox>
                  </div>
                </div>
              </template>
            </template>

            <div class="dialog-actions" style="margin-top: 28px; text-align: right;">
              <el-button @click="currentConfig.showMoreSettingsDialog = false">关闭</el-button>
            </div>
          </div>
        </el-dialog>

        <el-dialog
            v-if="currentConfig"
            v-model="currentConfig.showDaysDialog"
            title="选择执行日期"
            width="480px"
            :close-on-click-modal="false"
            append-to-body
        >

          <div class="dialog-content">
            <div class="checkbox-group">
              <label v-for="(dayName, idx) in weekDays" :key="idx" class="checkbox-label">
                <el-checkbox :label="idx" v-model="currentConfig.days">
                  {{ dayName }}
                </el-checkbox>
              </label>
            </div>

            <div class="dialog-actions">
              <el-button @click="currentConfig.showDaysDialog = false">取消</el-button>
              <el-button type="primary" @click="handleDaysConfirm(currentConfig)">确定</el-button>
              <el-button type="danger" plain size="small" @click="clearDays(currentConfig)">清空</el-button>
            </div>
          </div>
        </el-dialog>

        <el-dialog
            v-if="currentConfig"
            v-model="currentConfig.showPhysicalDialogFromDomain"
            title="调整树脂使用顺序与启用状态"
            width="520px"
            direction="rtl"
            :close-on-click-modal="false"
        >
          <div class="dialog-content">
            <div class="selector-title">拖拽调整顺序</div>
            <draggable
                v-if="currentConfig"
                v-model="currentConfig.autoDomain.physical"
                item-key="name"
                handle=".draggable-item"
                @end="updatePhysicalOrder(currentConfig)"
            >
              <template #item="{ element }">
                <div class="draggable-item">
                  <span class="drag-handle">☰</span>
                  <span class="physical-name">{{ element.name }}</span>
                  <el-switch class="switch-common"
                             v-model="element.open"
                             @change="updatePhysicalOrder(currentConfig)"
                  />
                </div>
              </template>
            </draggable>

            <div class="dialog-actions" style="margin-top: 24px; text-align: right;">
              <el-button @click="currentConfig.showPhysicalDialogFromDomain = false">关闭</el-button>
            </div>
          </div>
        </el-dialog>

        <el-dialog
            v-if="PlanGlobal.showPlanUidGlobalInfo"
            v-model="PlanGlobal.showPlanUidGlobalInfo"
            title="全局配置"
            width="520px"
            :close-on-click-modal="false"
        >
          <div class="dialog-content" v-if="planUidGlobalInfo">
            <div class="form-group">
              <label>UID:</label>
              <span>{{ planUidGlobalInfo.uid }}</span>
            </div>
            <div class="form-group switch">
              <el-tooltip content="启用培养计划" placement="top">
                <el-switch
                    class="switch-common"
                    v-model="planUidGlobalInfo.cultivate"
                    active-text="启用培养计划"
                    inactive-text="关闭培养计划"
                    inline-prompt
                />
              </el-tooltip>
            </div>
          </div>
          <template #footer>
    <span class="dialog-footer">
      <el-button @click="PlanGlobal.showPlanUidGlobalInfo = false">取消</el-button>
      <el-button type="primary" @click="handleGlobalUid(planUidGlobalInfo); PlanGlobal.showPlanUidGlobalInfo = false">
        确定
      </el-button>
    </span>
          </template>
        </el-dialog>

        <el-dialog
            v-if="currentConfig"
            v-model="currentConfig.showPhysicalDialogFromStygianOnslaught"
            title="调整树脂使用顺序与启用状态"
            width="520px"
            direction="rtl"
            :close-on-click-modal="false"
        >
          <div class="dialog-content">
            <draggable
                v-if="currentConfig"
                v-model="currentConfig.autoStygianOnslaught.physical"
                item-key="name"
                handle=".draggable-item"
                @end="updatePhysicalOrder(currentConfig)"
            >
              <template #item="{ element }">
                <div class="draggable-item">
                  <span class="drag-handle">☰</span>
                  <span class="physical-name">{{ element.name }}</span>
                  <div class="physical-count">
                    <span class="physical-count-label">运行次数:</span>
                    <el-input-number class="physical-count-number" width="10px" v-model="element.count" min="0"
                                     placeholder="运行次数" style="width: 100px;"></el-input-number>
                  </div>
                  <el-switch class="switch-common"

                             v-model="element.open"
                             @change="updatePhysicalOrder(currentConfig)"
                  />
                </div>
              </template>
            </draggable>

            <div class="dialog-actions" style="margin-top: 24px; text-align: right;">
              <el-button @click="currentConfig.showPhysicalDialogFromStygianOnslaught = false">关闭</el-button>
            </div>
          </div>
        </el-dialog>
        <!-- 主内容区保持原样，只在最外层加一个抽屉 -->
        <el-drawer
            v-model="showResultDrawer"
            direction="rtl"
            :with-header="true"
            :close-on-press-escape="true"
            :modal="true"
            class="result-drawer"
        >
          <template #header>
            <span style="font-weight: bold; color: #409eff;">配置结果预览</span>
          </template>

          <div class="drawer-content">
            <!-- Json 配置卡片 -->
            <div class="result-card">
              <div class="card-header">
                <label class="result-key">Json配置</label>
                <el-tooltip content="复制到剪贴板" placement="top">
                  <el-button
                      type="primary"
                      size="small"
                      icon="DocumentCopy"
                      @click="copyToClipboard(getFinalConfigsMapShow())"
                  >
                    复制
                  </el-button>
                </el-tooltip>
              </div>
              <pre class="result code-block">{{ getFinalConfigsMapShow() || '暂无返回数据' }}</pre>
            </div>

            <!-- 语法 key 卡片 -->
            <div class="result-card" style="margin-top: 24px;">
              <div class="card-header">
                <label class="result-key">语法key</label>
                <el-tooltip content="复制到剪贴板" placement="top">
                  <el-button
                      type="success"
                      size="small"
                      icon="DocumentCopy"
                      @click="copyToClipboard(getFinalConfigsToKey())"
                  >
                    复制
                  </el-button>
                </el-tooltip>
              </div>
              <pre class="result code-block">{{ getFinalConfigsToKey() || '暂无返回数据' }}</pre>
            </div>
          </div>

          <!-- 可选：底部操作 -->
          <template #footer>
            <div style="text-align: right;">
              <el-button @click="showResultDrawer = false">关闭</el-button>
            </div>
          </template>
        </el-drawer>
        <el-drawer
            v-model="batchJson.batch.show"
            direction="rtl"

            :with-header="true"
            :close-on-press-escape="true"
            :modal="true"
            class="batch-drawer"
        >
          <template #header>
            <span style="font-weight: bold; color: #409eff;">批量配置</span>
          </template>
          <div class="drawer-content">
            <div class="batch-card" style="margin-top: 24px;">
              <div class="card-header">
                <label class="result-key">通用配置</label>
              </div>
              <div class="batch-item">
                <div class="form-group switch">
                  <el-tooltip
                      :content="'是否启用计划'"
                      placement="top"
                  >
                    <el-switch
                        class="switch-common"
                        v-model="batchJson.batch.common.enable"
                        active-text="启用计划"
                        inactive-text="忽略计划"
                        inline-prompt
                    />
                  </el-tooltip>
                </div>
              </div>
            </div>
            <div class="batch-card" style="margin-top: 24px;">
              <div class="card-header">
                <label class="result-key">秘境配置</label>
              </div>
              <div class="batch-item">
                <label>队伍名称（可选）：</label>
                <input class="limited-input" v-model="batchJson.batch.autoDomain.partyName"
                       placeholder="队伍1 / 主C+副C+辅助"/>
              </div>
            </div>

            <div class="batch-card" style="margin-top: 24px;">
              <div class="card-header">
                <label class="result-key">地脉配置</label>
              </div>
              <div class="batch-item">
                <label>队伍名称（可选）：</label>
                <input class="limited-input" v-model="batchJson.batch.autoLeyLineOutcrop.team"
                       placeholder="队伍1 / 主C+副C+辅助"/>
              </div>
              <div class="batch-item">
                <label>好感队伍名称（可选）：</label>
                <input class="limited-input" v-model="batchJson.batch.autoLeyLineOutcrop.friendshipTeam"
                       placeholder="队伍1"/>
              </div>
            </div>
            <div class="batch-card" style="margin-top: 24px;">
              <div class="card-header">
                <label class="result-key">幽境配置</label>
              </div>
              <div class="batch-item">
                <label>队伍名称（可选）：</label>
                <input class="limited-input" v-model="batchJson.batch.autoStygianOnslaught.fightTeamName"
                       placeholder="队伍1 / 主C+副C+辅助"/>
              </div>
              <div class="batch-item">
                <label>指定刷取战场（可选）：</label>
                <select v-model="batchJson.batch.autoStygianOnslaught.bossNum">
                  <option :value="undefined">请选择</option>
                  <option
                      v-for="type in [{key:'战场一',value:1},{key:'战场二',value:2},{key:'战场三',value:3}] "
                      :key="type.key"
                      :value="type.value"
                  >
                    {{ type.key }}
                  </option>
                </select>
              </div>
            </div>
          </div>

          <!-- 可选：底部操作 -->
          <template #footer>
            <div style="text-align: right;">
              <el-button @click="batchUpdate">📝批量修改</el-button>
            </div>
          </template>
        </el-drawer>
      </div>
    </div>
    <!-- 在 template 最后添加 -->
    <Fixed/>
  </div>
</template>
<style scoped>
@import '@css/auto_plan_config.css';
</style>
<style>
/* 抽屉自定义样式 */
.result-drawer {
  width: 80% !important;
  background: #fadbd8 !important;
  backdrop-filter: blur(6px) !important;
  border-left: 2px solid rgba(100, 160, 255, 0.3) !important;
  box-shadow: -4px 0 20px rgba(0, 0, 0, 0.15) !important;
}

.batch-drawer {
  min-width: 60% !important;
  background: #e8f4f8 !important;
  backdrop-filter: blur(6px) !important;
  border-left: 2px solid rgba(100, 160, 255, 0.3) !important;
  box-shadow: -4px 0 20px rgba(0, 0, 0, 0.15) !important;
}

/* ... existing code ... */

.api-dialog-content {
  padding: 4px 0;
  max-height: calc(90vh - 200px);
  overflow-y: auto;
}

.api-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.api-item {
  background: linear-gradient(135deg, var(--el-fill-color-light) 0%, var(--el-fill-color) 100%);
  border-radius: 8px;
  padding: 12px 12px 12px 16px;
  border: 1px solid var(--el-border-color-light);
  border-left: 3px solid var(--el-color-primary);
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  min-width: 0;
  overflow: hidden;
}

.api-item:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
  border-left-color: var(--el-color-primary-light-3);
}

.api-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.api-name {
  font-size: 13px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.api-value-container {
  background: var(--el-bg-color);
  border-radius: 6px;
  padding: 10px 12px;
  border: 1px solid var(--el-border-color-extra-light);
  flex: 1;
  min-width: 0;
  overflow: hidden;
  margin-bottom: 10px;
}

.api-value {
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 11px;
  color: var(--el-color-primary);
  word-break: break-all;
  line-height: 1.5;
}

.api-actions {
  display: flex;
  gap: 8px;
}

.api-actions .el-button {
  flex: 1;
  min-width: 0;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.api-dialog-content::-webkit-scrollbar {
  width: 6px;
}

.api-dialog-content::-webkit-scrollbar-track {
  background: var(--el-fill-color-lighter);
  border-radius: 3px;
}

.api-dialog-content::-webkit-scrollbar-thumb {
  background: var(--el-color-info-light-5);
  border-radius: 3px;
}

.api-dialog-content::-webkit-scrollbar-thumb:hover {
  background: var(--el-color-info);
}

.empty-state {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #a0aec0;
  padding: 24px 0;
}

@keyframes pulse {
  0%, 100% {
    opacity: 0.6;
  }
  50% {
    opacity: 1;
  }
}

.empty-state h3 {
  margin: 0 0 0.5rem 0;
  color: #718096;
}

.empty-state p {
  margin: 0;
  font-size: 0.95rem;
}


/* 添加配置占位卡片样式 */
.add-config-placeholder {
  min-width: 280px;
  max-width: 300px;
  min-height: 400px;
  border: 2px dashed rgba(100, 160, 255, 0.4);
  background: rgba(255, 255, 255, 0.3);
  backdrop-filter: blur(8px);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 16px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.add-config-placeholder:hover {
  border-color: rgba(100, 160, 255, 0.8);
  background: rgba(255, 255, 255, 0.5);
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(100, 160, 255, 0.2);
}

.add-config-placeholder .placeholder-icon {
  font-size: 3rem;
  color: #409eff;
  opacity: 0.8;
  transition: all 0.3s ease;
}

.add-config-placeholder:hover .placeholder-icon {
  opacity: 1;
  transform: scale(1.1);
}

.add-config-placeholder .placeholder-text {
  font-size: 1.1rem;
  font-weight: 600;
  color: #ff6a00;
  letter-spacing: 0.5px;
}

.add-config-placeholder .placeholder-hint {
  font-size: 0.85rem;
  color: #0abf13;
  text-align: center;
}

/* 抽屉自定义样式 */
.checkbox-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  padding: 12px;
  background: var(--el-fill-color-light);
  border-radius: 8px;
  border: 1px solid var(--el-border-color-light);
}

.checkbox-grid-item {
  display: flex;
  align-items: center;
  padding: 8px 12px;
  background: var(--el-bg-color);
  border-radius: 6px;
  border: 1px solid var(--el-border-color);
  transition: all 0.3s ease;
  min-height: 40px;
}

.checkbox-grid-item:hover {
  background: var(--el-fill-color);
  border-color: var(--el-color-primary-light-7);
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1);
}

.checkbox-grid-item :deep(.el-checkbox) {
  width: 100%;
}

.checkbox-grid-item :deep(.el-checkbox__label) {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  font-size: 13px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .add-config-placeholder {
    min-width: 100%;
    min-height: 200px;
  }

  .add-config-placeholder .placeholder-icon {
    font-size: 2.5rem;
  }

  .add-config-placeholder .placeholder-text {
    font-size: 1rem;
  }

  .api-grid {
    grid-template-columns: 1fr;
  }

  .api-item {
    padding: 12px 12px 12px 14px;
  }

  .dialog-header {
    font-size: 16px;
  }

  .dialog-header .el-icon {
    font-size: 20px;
  }

  .api-dialog-content {
    max-height: calc(95vh - 180px);
  }
}

@media (max-width: 480px) {
  .api-item {
    padding: 10px 10px 10px 12px;
  }

  .api-name {
    font-size: 13px;
  }

  .api-value {
    font-size: 11px;
  }

  .api-actions .el-button {
    font-size: 12px;
    padding: 6px 10px;
  }

  .api-dialog-content {
    max-height: calc(95vh - 160px);
  }
}

/* ... existing code ... */
.filter-entry {
  margin-bottom: 12px;
}
.filter-dialog :deep(.el-dialog__body) {
  padding-top: 8px;
}
.filter-bar {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}
.filter-field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.filter-field:last-child {
  grid-column: 1 / -1;
}
.filter-field__label {
  font-size: 13px;
  color: var(--el-text-color-secondary, #909399);
}
.filter-field .el-select {
  width: 100%;
}
.filter-bar :deep(.el-select__wrapper) {
  border-radius: 8px;
  transition: box-shadow 0.2s ease;
}
.filter-bar :deep(.el-select__wrapper.is-focused) {
  box-shadow: 0 0 0 1px var(--el-color-primary, #409eff) inset;
}
.filter-bar :deep(.el-tag) {
  border-radius: 6px;
  max-width: 120px;
}
/* ... existing code ... */
/* ... existing code ... */
.cloud-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.cloud-actions .btn {
  width: 100%;
}
.cloud-actions__hint {
  margin: 14px 0 0;
  font-size: 12px;
  color: var(--el-text-color-secondary, #909399);
  text-align: center;
}
/* ... existing code ... */
/* ... existing code ... */
.btn-trigger {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-width: 120px;
  padding: 8px 16px;
  font-size: 14px;
  line-height: 1.4;
  color: var(--el-color-primary, #409eff);
  background: rgba(64, 158, 255, 0.08);
  border: 1px solid rgba(64, 158, 255, 0.35);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
}
.btn-trigger:hover {
  background: rgba(64, 158, 255, 0.15);
  border-color: var(--el-color-primary, #409eff);
  transform: translateY(-1px);
}
.btn-trigger:active {
  transform: translateY(0);
}
/* 若这两个按钮在同一个容器里,统一间距 */
.toolbar-triggers {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
/* ... existing code ... */
</style>