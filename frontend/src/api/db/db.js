import {AutoApi} from "@utils/ApiRequest.js";

/**
 * 获取指定键的信息数据
 * @param {string} key - 要查询的键名
 * @returns {Promise<any>} 返回查询到的数据
 */
export async function dbGetInfo(key) {
    // 使用AutoApi.get方法请求指定接口，传入参数key
    const re = await AutoApi.get('/db/info',{params:{key:key}})
    // 解构返回结果，获取code和data字段
    const {code,data}=re
    // 返回数据部分
    return data
}

// {
//     key: '',
//     json: '',
//     type: ''
// }
/**
 * 编辑数据的异步函数
 * @param {Object} body - 包含编辑数据的请求体
 * @returns {Promise<Object>} 返回编辑后的数据
 */
export async function dbEdit(body) {
    const re = await AutoApi.put('/db/edit',body)  // 发起PUT请求到'/db/edit'接口
    const {code,data}=re  // 解构响应结果，获取code和data
    return data  // 返回data部分
}
