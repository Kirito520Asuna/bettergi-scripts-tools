<script setup>
import {ref, computed, watch, watchEffect, onMounted, nextTick, reactive} from 'vue'
import {ElMessage} from "element-plus";
import {
  getBaseCountryJsonAll,
  getBaseJsonAll,
  getUidJson,
  postUidPlan,
  removeUidList,
  getAllUid, getBaseBossListJsonAll, getUidGlobalInfo, postUidGlobalInfo
} from "@api/auto_plan/autoPlan";
import {
  bossListDefault,
  countryListDefault,
  domainsDefault,
  domainTypesDefault,
  excludeDomainTypesDefault, leyLineOutcropTypeNamesDefault, leyLineOutcropTypesDefault,
  runTypesDefault,
  selectedAsDaysMap
} from "@utils/defaultdata.js";
import {ShowConfirm} from "@utils/global.js";
import {debounce} from 'lodash-es';
import {getTokenInfo} from "@api/auth/token.js";
import router from "@router/router.js";
import {getHostPrefix} from "@utils/ApiRequest.js";
import Fixed from "@component/Fixed.vue";
import ConfigToolbar from "@component/auto-plan/ConfigToolbar.vue";
import ConfigCard from "@component/auto-plan/ConfigCard.vue";
import ConfigEditDialog from "@component/auto-plan/ConfigEditDialog.vue";
import ApiDialog from "@component/auto-plan/ApiDialog.vue";
import MoreSettingsDialog from "@component/auto-plan/MoreSettingsDialog.vue";
import DaysDialog from "@component/auto-plan/DaysDialog.vue";
import PhysicalOrderDialog from "@component/auto-plan/PhysicalOrderDialog.vue";
import GlobalInfoDialog from "@component/auto-plan/GlobalInfoDialog.vue";
import ResultDrawer from "@component/auto-plan/ResultDrawer.vue";
import BatchDrawer from "@component/auto-plan/BatchDrawer.vue";
import {handleSundaySelection} from "@component/auto-plan/helpers.js";
import PageLoading from "@component/PageLoading.vue";

const cloud = ref({
  UidList: [],
  LoadingUidList: false,
  lastRequestTime: 0,
  // 設定冷卻時間（單位：毫秒），例如每 1 秒最多請求 1 次
  cooldownMs: 1000,
})
const handleCloud = async (action) => {
  if (action === 'sync') await submitConfigToBackend()
  else if (action === 'load') {
    isLoading.value = true
    try{
      await findDomains()
    } finally {
      isLoading.value = false
    }
  } else if (action === 'remove') await removeConfigToBackend()
}
const filters = reactive({
  execTypes: [],// 执行类型 "地脉","幽境"...
  execDays: [],// 执行天数 0,1,2,3,4,5,6
  enablePlan: [],// 计划启用 true, false
  recordPlan: [],// 记录计划 true, false
  cultivatePlan: [],// 培养计划 true, false
})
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
          await ShowConfirm('确定前往bgi仓库订阅体力计划JS吗？');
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
          await ShowConfirm(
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
const handleUidSelect = () => {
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
  await ShowConfirm(`确定移除UID:${uid.value}的云端数据吗？`, '提示', {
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
    await ShowConfirm(`确定提交UID:${uid.value}的数据至云端吗？`, '提示', {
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
    await ShowConfirm(`确定加载UID:${uid.value}的云端数据吗？`, '提示', {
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
    // 深拷贝默认配置：浅拷贝会让所有新配置共享 autoDomain/physical 等嵌套对象，改一处全跟着变
    newConfig = JSON.parse(JSON.stringify(defaultConfig));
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
// 编辑/新增弹窗：草稿深拷贝生成，保存才回写原配置/入列，取消直接丢弃
const showConfigEditDialog = ref(false)
const editingConfig = ref(null)
const editingTarget = ref(null)
const editingIsNew = ref(false)
const editingIndex = ref(0)
/**
 * 打开编辑弹窗（生成草稿）
 * @param {Object} config 原配置
 * @param {number} index 列表下标
 * @returns {void}
 */
const openConfigEdit = (config, index) => {
  editingTarget.value = config
  editingIsNew.value = false
  editingIndex.value = index
  editingConfig.value = JSON.parse(JSON.stringify(config))
  showConfigEditDialog.value = true
}
/**
 * 打开新增弹窗（默认配置草稿）
 * @returns {void}
 */
const openConfigAdd = () => {
  editingTarget.value = null
  editingIsNew.value = true
  editingIndex.value = configs.value.length
  editingConfig.value = JSON.parse(JSON.stringify(defaultConfig))
  showConfigEditDialog.value = true
}
/**
 * 草稿回写原配置：嵌套对象逐层合并保留响应式引用
 * @param {Object} target 原配置
 * @param {Object} draft 草稿
 * @returns {void}
 */
const applyDraft = (target, draft) => {
  Object.keys(draft).forEach(key => {
    const val = draft[key]
    if (val && typeof val === 'object' && !Array.isArray(val)
        && target[key] && typeof target[key] === 'object' && !Array.isArray(target[key])) {
      Object.assign(target[key], val)
    } else {
      target[key] = val
    }
  })
}
/**
 * 保存：新增入列/编辑回写，随后重排序
 * @returns {void}
 */
const saveConfigEdit = () => {
  const draft = editingConfig.value
  if (!draft) return
  if (editingIsNew.value) {
    configs.value.push(draft)
    initConfigsId()
  } else if (editingTarget.value) {
    applyDraft(editingTarget.value, draft)
  }
  changSortConfigs()
  nextTick(() => {
    updateSelectAllState()
  })
}
const removeConfigAll = async () => {
  await ShowConfirm(`确定清除全部本地数据吗？`, '提示', {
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
      specifyDays: false,
      days: [],
      dayName: undefined,
      showDaysDialog: false,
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
    },
    autoBoss: {
      bossName: undefined,
      teamName: undefined,
      specifyRunCount: undefined,
      runCount: undefined,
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
  if (multiSelectEnabled.value) {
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

// 卡片空白区点击打开编辑弹窗；内部控件（输入框/开关/按钮/复选框等）的点击不触发，
// 避免与控件自身事件双重触发互相抵消；多选勾选走复选框/全选
const handleCardClick = (config, index, event) => {
  if (event.target.closest('input, select, textarea, button, label, a, .el-checkbox, .el-switch, .el-select, .el-input, .el-autocomplete, .config-btn')) return
  openConfigEdit(config, index)
}

const batchUpdate = () => {
  const batch = batchJson.value.batch;
  const autoLeyLineOutcrop = batch.autoLeyLineOutcrop;
  const autoStygianOnslaught = batch.autoStygianOnslaught;
  const autoDomain = batch.autoDomain;
  const autoBoss = batch.autoBoss;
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
      } else if (config?.runType === runTypesDefault()[3]) {
        //Boss
        if (autoBoss.bossName)
          config.autoBoss.bossName = autoBoss.bossName
        if (autoBoss.teamName)
          config.autoBoss.teamName = autoBoss.teamName
        if (autoBoss.specifyRunCount !== undefined)
          config.autoBoss.specifyRunCount = autoBoss.specifyRunCount
        if (autoBoss.runCount)
          config.autoBoss.runCount = Math.min(99, Math.max(1, autoBoss.runCount))
      }
      if (batch.common.enable !== undefined)
        config.enable = batch.common.enable
      if (batch.common.specifyDays) {
        config.days = [...batch.common.days]
        changShowDaysButton(config)
      }
    }
  })
  batchJson.value.batch.show = false
  batchJson.value.batch.common.enable = true
  batchJson.value.batch.common.specifyDays = false
  batchJson.value.batch.common.days = []
  batchJson.value.batch.common.dayName = undefined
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

</script>

<template>
  <div class="home">
    <div class="container">

      <h2 class="title">自动体力计划配置列表</h2>
      <ConfigToolbar
          v-model:uid="uid"
          v-model:order-sort="orderSortConfigs"
          v-model:multi-select="multiSelectEnabled"
          v-model:all-selected="isAllSelectedComputed"
          :cloud="cloud"
          :filters="filters"
          :run-types="runTypes"
          :week-days="weekDays"
          :configs-count="configs.length"
          :selected-count="selectedCount"
          @uid-select="handleUidSelect"
          @load-uid-list="loadCloudUidListIfNeeded"
          @cloud="handleCloud"
          @show-api="handleApi"
          @edit-global="editPlanGlobalInfo"
          @add-config="openConfigAdd()"
          @remove-all="removeConfigAll"
          @sort="debouncedSort"
          @remove-multiple="removeConfigMultiple"
          @batch-copy="batchCopyConfigs"
          @batch-edit="batchJson.batch.show = true"
      />

      <div class="content-area">
        <div class="selected-count-badge" v-if="multiSelectEnabled">
          选中数：{{ selectedCount }} / {{ totalCount }}
        </div>
        <div class="enabled-count-badge">
          启用数：{{ enabledCount }} / {{ totalCount }}
        </div>
        <div class="config-list">
          <PageLoading v-if="isLoading" :loading="isLoading"/>
          <ConfigCard v-else
              v-for="(config,index) in configs"
              :key="index"
              v-show="!isHidden(config)"
              :class="{ 'selected': isConfigSelected(config.id) }"
              @click="handleCardClick(config, index, $event)"
              :config="config"
              :index="index"
              :run-types="runTypes"
              :multi-select-enabled="multiSelectEnabled"
              :selected="isConfigSelected(config.id)"
              @select="(val) => handleConfigSelection(config.id, val)"
              @remove="removeConfig(config.id)"
              @copy="addConfig(config)"
          />

          <!-- 添加配置占位卡片 -->
          <div class="add-config-placeholder" @click="openConfigAdd()">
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
        <ApiDialog v-model="showDialogApi" :api-list="ApiList"/>

        <MoreSettingsDialog
            v-if="currentConfig"
            v-model="currentConfig.showMoreSettingsDialog"
            :config="currentConfig"
            :run-types="runTypes"
        />

        <DaysDialog
            v-if="currentConfig"
            v-model="currentConfig.showDaysDialog"
            :config="currentConfig"
            :week-days="weekDays"
            @confirm="handleDaysConfirm(currentConfig)"
            @clear="clearDays(currentConfig)"
        />

        <PhysicalOrderDialog
            v-if="currentConfig?.autoDomain"
            v-model="currentConfig.showPhysicalDialogFromDomain"
            :physical="currentConfig.autoDomain.physical"
            show-drag-title
            @update-order="updatePhysicalOrder(currentConfig)"
        />

        <GlobalInfoDialog
            v-if="PlanGlobal.showPlanUidGlobalInfo"
            v-model="PlanGlobal.showPlanUidGlobalInfo"
            :info="planUidGlobalInfo"
            @confirm="handleGlobalUid(planUidGlobalInfo); PlanGlobal.showPlanUidGlobalInfo = false"
        />

        <PhysicalOrderDialog
            v-if="currentConfig?.autoStygianOnslaught"
            v-model="currentConfig.showPhysicalDialogFromStygianOnslaught"
            :physical="currentConfig.autoStygianOnslaught.physical"
            show-count
            @update-order="updatePhysicalOrder(currentConfig)"
        />

        <!-- 编辑/新增弹窗：表单编辑草稿，子弹窗（执行日/树脂/高级）作用于草稿 -->
        <ConfigEditDialog
            v-if="editingConfig"
            v-model="showConfigEditDialog"
            :config="editingConfig"
            :is-new="editingIsNew"
            :index="editingIndex"
            :run-types="runTypes"
            :domain-types="domainTypes"
            :exclude-domain-types="excludeDomainTypes"
            :domains="domains"
            :materials="materialsALL"
            :ley-line-outcrop-types="leyLineOutcropTypes"
            :country-list="countryList || []"
            :boss-list="bossList"
            @save="saveConfigEdit"
            @sort="debouncedSort"
            @open-days="handleCurrentConfig(editingConfig,'show-day')"
            @open-physical-domain="handleCurrentConfig(editingConfig,'show-physical-domain')"
            @open-physical-stygian="handleCurrentConfig(editingConfig,'show-physical-stygianOnslaught')"
            @open-more-settings="handleMoreSettings(editingConfig)"
            @specify-date="specifyDate(editingConfig)"
        />

        <!-- 主内容区保持原样，只在最外层加一个抽屉 -->
        <ResultDrawer
            v-model="showResultDrawer"
            :get-json="getFinalConfigsMapShow"
            :get-key="getFinalConfigsToKey"
        />
        <BatchDrawer
            v-model="batchJson.batch.show"
            :batch="batchJson.batch"
            :boss-list="bossList"
            @submit="batchUpdate"
            @open-days="handleCurrentConfig(batchJson.batch.common, 'show-day')"
        />
      </div>
    </div>
    <!-- 在 template 最后添加 -->
    <Fixed/>
  </div>
</template>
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

/* 页面全屏背景 */
.home {
  min-height: 100vh;
  background: url("@assets/MHY_XTLL.png");
  /* 关键：固定背景，不随滚动重复或变形 */
  background-attachment: fixed;
  background-size: cover;
  background-position: center;
}

/* 整体容器 */
.container {
  width: 80%;
  margin: 0 auto;
  padding: 20px;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  height: 94vh;
  max-height: 94vh;
  display: flex;
  flex-direction: column;
  overflow: hidden !important;
  touch-action: none;
  position: relative;
}

/* 标题样式 */
h2 {
  text-align: center;
  color: #333;
  font-size: 1.8rem;
  margin-bottom: 20px;
}

/* Title 样式 - 普通流式布局 */
.title {
  font-size: 36px;
  font-weight: 800;
  margin-bottom: 20px;
  color: transparent;
  background: linear-gradient(90deg, #d612cc, #9e367d);
  -webkit-background-clip: text;
  background-clip: text;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  text-align: center;

  box-shadow: 0 15px 35px rgba(255, 0, 166, 0.3);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  padding: 20px 0; /* 上下内边距 */

  &:hover {
    transform: scale(1.00);
    text-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
  }
}

/* 内容区域 - 不可滚动，作为容器 */
.content-area {
  width: 100%;
  flex: 1;
  overflow: hidden;
  box-sizing: border-box;
  background: transparent;
  margin-top: 10px; /* 与上方 config-header 保持间隔 */

  box-shadow: 0 15px 35px rgba(15, 255, 250, 0.3);
  backdrop-filter: blur(20px);
  border-radius: 24px;
}

/* 配置列表 - 可滚动 */
.config-list {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  justify-content: flex-start;
  height: calc(100% - 30px);
  overflow-y: auto;
  padding: 15px 10px;
  box-sizing: border-box;
  max-width: 100%;

  margin: 15px;
}

/* 选中数统计徽章 */
.selected-count-badge {
  position: absolute;
  top: 10px;
  left: 10px;
  background: rgba(0, 3, 255, 0.9);
  color: #ffffff;
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 0.9rem;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  backdrop-filter: blur(10px);
  z-index: 10;
}

/* 启用数统计徽章 */
.enabled-count-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  background: rgba(64, 158, 255, 0.9);
  color: white;
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 0.9rem;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  backdrop-filter: blur(10px);
  z-index: 10;
}

/* 右侧固定触发按钮 */
.fixed-trigger {
  position: fixed;
  right: 10px;
  top: 80%;
  transform: translateY(-50%);
  z-index: 999;
  width: 60px;
  height: 200px;
  background: rgba(64, 158, 255, 0.9);
  color: white;
  border-radius: 12px 0 0 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  cursor: pointer;
  box-shadow: -2px 0 12px rgba(0, 0, 0, 0.15);
  transition: all 0.3s ease;

  &:hover {
    background: rgba(64, 158, 255, 1);
    box-shadow: -4px 0 16px rgba(0, 0, 0, 0.2);
  }

  i {
    font-size: 1.8rem;
  }

  span {
    font-size: 0.9rem;
    writing-mode: vertical-rl;
    letter-spacing: 2px;
  }
}

.external-pop-up-frame {
  /* 讓彈窗有「浮在背景上」的氛圍 */
  position: relative;
  z-index: 2000;

  /* 對所有從這裡彈出的 el-dialog / el-drawer 生效 */
  .el-dialog,
  .el-drawer {
    max-width: 500px;
    backdrop-filter: blur(12px) saturate(1.6);
    border: 1px solid rgba(100, 160, 255, 0.25);
    border-radius: 16px;
    box-shadow: 0 12px 40px rgba(80, 76, 76, 0.5);
    overflow: hidden;
  }

  /* 標題區域加強 */
  .el-dialog__header,
  .el-drawer__header {
    color: #e4e8ea;
    border-bottom: 1px solid rgba(255, 255, 255, 0.12);
    padding: 16px 24px;
  }

  /* 內容區域 */
  .el-dialog__body,
  .el-drawer__body {
    background: transparent;
    padding: 20px 24px;
  }

  /* 按鈕區域（footer） */
  .el-dialog__footer {
    background: rgba(0, 0, 0, 0.2);
    border-top: 1px solid rgba(255, 255, 255, 0.08);
    padding: 16px 24px;
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .home {
    background-attachment: scroll;
    background-position: center top;
  }

  .container {
    width: 95%;
    padding: 15px;
  }

  .title {
    font-size: 28px;
    margin-bottom: 15px;
    padding: 15px 0;
    border-radius: 18px;
  }

  .content-area {
    margin-top: 8px;
    border-radius: 18px;
  }

  .selected-count-badge {
    top: 8px;
    left: 8px;
    padding: 6px 12px;
    font-size: 0.8rem;
    border-radius: 16px;
  }

  .enabled-count-badge {
    top: 8px;
    right: 8px;
    padding: 6px 12px;
    font-size: 0.8rem;
    border-radius: 16px;
  }

  .config-list {
    gap: 15px;
    padding: 12px 8px;
    margin: 12px;
  }

  .fixed-trigger {
    right: 8px;
    top: 75%;
    width: 50px;
    height: 160px;
    border-radius: 10px 0 0 10px;
    gap: 6px;

    i {
      font-size: 1.5rem;
    }

    span {
      font-size: 0.8rem;
    }
  }

  .external-pop-up-frame {
    .el-dialog,
    .el-drawer {
      max-width: 95%;
      border-radius: 12px;
    }

    .el-dialog__header,
    .el-drawer__header {
      padding: 14px 18px;
    }

    .el-dialog__body,
    .el-drawer__body {
      padding: 16px 18px;
    }

    .el-dialog__footer {
      padding: 14px 18px;
    }
  }
}

@media (max-width: 480px) {
  .home {
    background-size: cover;
    background-position: center 30%;
  }

  .container {
    width: 100%;
    padding: 12px;
  }

  .title {
    font-size: 24px;
    margin-bottom: 12px;
    padding: 12px 0;
    border-radius: 14px;

    &:hover {
      transform: scale(1.03);
    }
  }

  .content-area {
    margin-top: 6px;
    border-radius: 14px;
  }

  .selected-count-badge {
    top: 6px;
    left: 6px;
    padding: 5px 10px;
    font-size: 0.75rem;
    border-radius: 14px;
  }

  .enabled-count-badge {
    top: 6px;
    right: 6px;
    padding: 5px 10px;
    font-size: 0.75rem;
    border-radius: 14px;
  }

  .config-list {
    gap: 12px;
    padding: 10px 6px;
    margin: 10px;
  }

  .fixed-trigger {
    right: 6px;
    top: 70%;
    width: 45px;
    height: 140px;
    border-radius: 8px 0 0 8px;
    gap: 5px;

    &:hover {
      box-shadow: -3px 0 12px rgba(0, 0, 0, 0.12);
    }

    i {
      font-size: 1.3rem;
    }

    span {
      font-size: 0.75rem;
    }
  }

  .external-pop-up-frame {
    .el-dialog,
    .el-drawer {
      max-width: 98%;
      border-radius: 10px;
      box-shadow: 0 8px 30px rgba(0, 0, 0, 0.4);
    }

    .el-dialog__header,
    .el-drawer__header {
      padding: 12px 16px;
    }

    .el-dialog__body,
    .el-drawer__body {
      padding: 14px 16px;
    }

    .el-dialog__footer {
      padding: 12px 16px;
    }
  }
}
</style>
<style lang="scss">
/* 抽屉自定义样式：外壳跟随全局黑色毛玻璃（global-popup.scss），此处仅保留宽度 */
.result-drawer {
  width: 80% !important;
}

/* 批量抽屉：外壳跟随全局黑色毛玻璃（global-popup.scss），此处仅保留宽度 */
.batch-drawer {
  min-width: 60% !important;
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

  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
    border-left-color: var(--el-color-primary-light-3);
  }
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

  .el-button {
    flex: 1;
    min-width: 0;
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.api-dialog-content {
  &::-webkit-scrollbar {
    width: 6px;
  }

  &::-webkit-scrollbar-track {
    background: var(--el-fill-color-lighter);
    border-radius: 3px;
  }

  &::-webkit-scrollbar-thumb {
    background: var(--el-color-info-light-5);
    border-radius: 3px;

    &:hover {
      background: var(--el-color-info);
    }
  }
}

.empty-state {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #a0aec0;
  padding: 24px 0;

  h3 {
    margin: 0 0 0.5rem 0;
    color: #718096;
  }

  p {
    margin: 0;
    font-size: 0.95rem;
  }
}

@keyframes pulse {
  0%, 100% {
    opacity: 0.6;
  }
  50% {
    opacity: 1;
  }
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

  &:hover {
    border-color: rgba(100, 160, 255, 0.8);
    background: rgba(255, 255, 255, 0.5);
    transform: translateY(-5px);
    box-shadow: 0 8px 24px rgba(100, 160, 255, 0.2);
  }

  .placeholder-icon {
    font-size: 3rem;
    color: #409eff;
    opacity: 0.8;
    transition: all 0.3s ease;
  }

  &:hover .placeholder-icon {
    opacity: 1;
    transform: scale(1.1);
  }

  .placeholder-text {
    font-size: 1.1rem;
    font-weight: 600;
    color: #ff6a00;
    letter-spacing: 0.5px;
  }

  .placeholder-hint {
    font-size: 0.85rem;
    color: #0abf13;
    text-align: center;
  }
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

  &:hover {
    background: var(--el-fill-color);
    border-color: var(--el-color-primary-light-7);
    box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1);
  }

  .el-checkbox {
    width: 100%;
  }

  .el-checkbox__label {
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    font-size: 13px;
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .result-drawer {
    width: 90% !important;
  }

  .batch-drawer {
    min-width: 90% !important;
  }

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
  .result-drawer {
    width: 95% !important;
  }

  .batch-drawer {
    min-width: 95% !important;
  }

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
.filter-dialog {
  .el-dialog__body {
    padding-top: 8px;
  }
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

  &:last-child {
    grid-column: 1 / -1;
  }

  &__label {
    font-size: 13px;
    color: var(--el-text-color-secondary, #909399);
  }

  .el-select {
    width: 100%;
  }
}
.filter-bar {
  .el-select__wrapper {
    border-radius: 8px;
    transition: box-shadow 0.2s ease;
  }

  .el-select__wrapper.is-focused {
    box-shadow: 0 0 0 1px var(--el-color-primary, #409eff) inset;
  }

  .el-tag {
    border-radius: 6px;
    max-width: 120px;
  }
}
/* ... existing code ... */
/* ... existing code ... */
.cloud-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;

  .btn {
    width: 100%;
  }

  &__hint {
    margin: 14px 0 0;
    font-size: 12px;
    color: var(--el-text-color-secondary, #909399);
    text-align: center;
  }
}
/* ... existing code ... */
/* ... existing code ... */
</style>