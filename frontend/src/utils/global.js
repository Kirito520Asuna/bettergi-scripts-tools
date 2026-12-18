import {ElMessageBox} from "element-plus";

/**
 * 统一的确认弹窗（玻璃拟态美化主题，样式见 main.css 中 .bgi-confirm-box）
 * @param {string} message 提示内容
 * @param {string} [title='提示'] 弹窗标题
 * @param {object} [options={}] 需要覆盖或追加的 ElMessageBox 配置项
 * @returns {Promise<string>} 确认时 resolve('confirm')，取消时 reject('cancel')
 */
export const ShowConfirm = (message, title = '提示', options = {}) => {
    return ElMessageBox.confirm(message, title, {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        roundButton: true,
        closeOnClickModal: false,
        customClass: 'bgi-confirm-box',
        ...options,
    });
};
