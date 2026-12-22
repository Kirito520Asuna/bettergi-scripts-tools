/**
 * 根据选中的周日/限时材料回填秘境信息
 * @param {Object} config 单条计划配置（直接修改其 autoDomain 字段）
 * @returns {void}
 */
export function handleSundaySelection(config) {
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