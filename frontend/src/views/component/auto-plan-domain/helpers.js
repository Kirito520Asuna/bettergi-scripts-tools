/**
 * 获取指定类型刷取物品列表的最大长度
 * @param {string} type 秘境类型（天赋/武器/圣遗物）
 * @returns {number} 最大物品数量（圣遗物 2 个，其余 3 个）
 */
export const getMaxListLength = (type) => {
  return type === '圣遗物' ? 2 : 3;
};

/**
 * 创建指定类型的默认空物品数组
 * @param {string} type 秘境类型
 * @returns {Array} 长度为最大物品数、元素为 undefined 的数组
 */
export const createDefaultList = (type) => {
  const length = getMaxListLength(type);
  return Array(length).fill(undefined);
};