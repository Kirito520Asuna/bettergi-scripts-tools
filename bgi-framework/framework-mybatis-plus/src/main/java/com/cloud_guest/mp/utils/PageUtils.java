package com.cloud_guest.mp.utils;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @Author yan
 * @DateTime 2024/6/22 14:35:51
 * @Description
 */
public class PageUtils {
    public static final String pageSize = "pageSize";
    public static final String pageNumber = "pageNumber";
    /**
     * 构建分页参数映射
     * @param number 分页号，可以是Integer或Long类型
     * @param size 分页大小，可以是Integer或Long类型
     * @return 包含分页参数的Map，键为pageNumber和pageSize
     * @throws IllegalArgumentException 当分页参数不是Integer或Long类型时抛出
     */
    public static Map<String,Object> buildPageMap(Object number, Object size){
        // 创建一个有序的Map来存储分页参数
        Map<String,Object> map = new LinkedHashMap<>();
        // 检查分页参数类型是否合法，如果不是Integer或Long类型则抛出异常
        if (!(number instanceof Integer) && !(number instanceof Long) ||
                !(size instanceof Integer) && !(size instanceof Long)) {
            throw new IllegalArgumentException("分页参数必须为Integer或Long类型");
        }

        // 处理分页号参数，如果是Integer类型直接存入，如果是Long类型转换为Integer后存入
        if (number instanceof Integer n ){
            map.put(pageNumber,n);
        } else if (number instanceof Long n ) {
            map.put(pageNumber,n.intValue());
        }

        // 处理分页大小参数，如果是Integer类型直接存入，如果是Long类型转换为Integer后存入
        if (size instanceof Integer s ){
            map.put(pageSize,s);
        } else if (size instanceof Long s ) {
            map.put(pageSize,s.intValue());
        }
        // 返回包含分页参数的Map
        return map;
    }

    /**
     * 分页
     * @param pageNumber int|long
     * @param pageSize int|long
     */
    public static void startPage(Object pageNumber, Object pageSize){
        Map<String, Object> map = buildPageMap(pageNumber, pageSize);
        startPage(map);
    }

    /**
     * 分页处理方法，将传入的参数转换为驼峰命名并设置分页信息
     * @param map 包含分页参数的Map集合
     * @return 处理后的Map集合，包含分页信息
     */
    public static Map<String, Object> startPage(Map<String, Object> map) {
        // 检查Map是否为空
        if (ObjectUtil.isNotEmpty(map)) {
            // 将Map中的key转换为驼峰命名并合并到原Map中
            toCamelCase(map);
            // 获取当前页码
            Object number = map.get(pageNumber);
            // 获取每页大小
            Object size = map.get(pageSize);
            // 调用pagehelper分页插件开启分页，此处为分页终点，不可再回调startPage(Object,Object)，否则会无限递归
            if (ObjectUtil.isNotEmpty(number) && ObjectUtil.isNotEmpty(size)) {
                PageHelper.startPage(Convert.toInt(number), Convert.toInt(size));
            }
        }
        return map;
    }

    /**
     * 将Map中的下划线命名风格的键转换为驼峰命名风格
     * @param map 待转换的Map对象
     * @return 转换后的Map对象，键已转换为驼峰命名风格
     */
    public static Map<String, Object> toCamelCase(Map<String, Object> map) {
        // 检查Map是否为空
        if (ObjectUtil.isNotEmpty(map)) {
            // 创建一个新的LinkedHashMap，保持原始Map的顺序
            Map<String, Object> hashMap = new LinkedHashMap<>(map);
            // 创建一个finalMap引用，用于在lambda表达式中访问原始Map
            Map<String, Object> finalMap = map;
            // 遍历原始Map的所有键
            map.keySet().stream()
                    .forEach(key -> {
                        // 获取当前键对应的值
                        Object o = finalMap.get(key);
                        // 如果键包含下划线，则进行驼峰命名转换
                        if (key.contains("_")) {
                            // 将转换后的键和对应的值放入hashMap中
                            hashMap.put(StrUtil.toCamelCase(key), o);
                        }
                    });
            // 将转换后的键值对合并到原始Map中
            map.putAll(hashMap);
        }
        // 返回处理后的Map
        return map;
    }

}
