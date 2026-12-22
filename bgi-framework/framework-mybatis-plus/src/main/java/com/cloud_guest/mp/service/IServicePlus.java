package com.cloud_guest.mp.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.toolkit.Assert;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;

/**
 * @Author yan
 * @Date 2026/9/2 11:09:03
 * @Description
 */
public interface IServicePlus<T> extends IService<T> {
    /**
     * 根据实体类获取LambdaQueryWrapper
     * @return
     */
    default LambdaQueryWrapper<T> lambdaQueryWrapper() {
        return Wrappers.lambdaQuery(this.getEntityClass());
    }

    /**
     * 根据实体类获取LambdaUpdateWrapper
     * @return
     */
    default LambdaUpdateWrapper<T> lambdaUpdateWrapper() {
        return Wrappers.lambdaUpdate(this.getEntityClass());
    }

    /**
     * 根据实体类获取主键值
     * @param entity
     * @return
     */
    default Object getIdValue(T entity) {
        if (entity == null) return null;
        TableInfo tableInfo = TableInfoHelper.getTableInfo(entity.getClass());
        Assert.notNull(tableInfo, "can not find TableInfo for entity: " + entity.getClass().getName());
        String keyProperty = tableInfo.getKeyProperty();
        Assert.notEmpty(keyProperty, "can not find @TableId column for entity: " + entity.getClass().getName());
        return tableInfo.getPropertyValue(entity, keyProperty);
    }

    /**
     * 根据实体类保存或更新数据
     * @param entity
     * @return
     * @param
     */
    @Transactional(rollbackFor = Exception.class)
    default  T saveOrUpdateById(T entity) {
        Object id = getIdValue(entity);
        if (ObjectUtils.isNotNull(id)&&getById((Serializable) id)!=null) updateById(entity);
        else save(entity);
        return entity;
    }
}
