package com.drstrong.health.common.utils;

import com.drstrong.health.common.dto.SortRuleDTO;

import java.lang.reflect.Field;
import java.util.Comparator;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/1/14 14:36
 * @ClassName: SortRuleUtils
 * @Description : 排序工具类
 */
public class SortRuleUtils {

    /**
     * 根据 Apollo 配置获取排序的 Comparator
     *
     * @param <T>        泛型类型，表示待排序的对象类型
     * @param sortRuleList  排序规则，包含字段名和排序顺序(Apollo配置中的List<SortRuleDTO>)
     * @param clazz      待排序对象的类
     * @return 排序的 Comparator
     */
    public static <T> Comparator<T> getComparatorFromConfig(List<SortRuleDTO> sortRuleList, Class<T> clazz) {
        Comparator<T> comparator = null;

        for (SortRuleDTO rule : sortRuleList) {
            String field = rule.getField();

            // 检查字段是否存在，不存在则跳过(防止下一次新增字段，而该配置无法解析的问题)
            if (!isFieldExist(clazz, field)) {
                continue;
            }

            // 根据升降序选择排序方式
            Comparator<T> fieldComparator;
            if ("ASC".equals(rule.getOrder())) {
                fieldComparator = Comparator.comparing(
                        obj -> getComparableFieldValue(obj, field, clazz), Comparator.naturalOrder());
            } else {
                fieldComparator = Comparator.comparing(
                        obj -> getComparableFieldValue(obj, field, clazz), Comparator.reverseOrder());
            }

            // 如果是第一个排序规则，直接初始化比较器
            if (comparator == null) {
                comparator = fieldComparator;
            } else {
                // 后续排序规则，依次添加
                comparator = comparator.thenComparing(fieldComparator);
            }
        }

        return comparator;
    }

    /**
     * 检查类中是否存在指定字段
     */
    private static boolean isFieldExist(Class<?> clazz, String fieldName) {
        try {
            clazz.getDeclaredField(fieldName);
            return true;
        } catch (NoSuchFieldException e) {
            return false;
        }
    }

    /**
     * 通过反射获取字段的值并确保其是 Comparable 类型
     *
     * @param <T>        泛型类型，表示待排序的对象类型
     * @param obj        待获取字段值的对象
     * @param fieldName  字段名
     * @param clazz      待排序对象的类
     * @return 字段值
     */
    private static <T> Comparable<Object> getComparableFieldValue(T obj, String fieldName, Class<T> clazz) {
        try {
            // 获取字段并设置为可访问
            Field field = clazz.getDeclaredField(fieldName);
            field.setAccessible(true);

            // 获取字段的值
            Object fieldValue = field.get(obj);

            // 如果字段值是 Comparable 类型，返回
            if (fieldValue instanceof Comparable<?>) {
                return (Comparable<Object>) fieldValue;
            } else {
                // 如果字段值不可比较，抛出异常
                throw new RuntimeException("排序工具类 SortRuleUtils Field " + fieldName + " is not comparable.");
            }
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("排序工具类 SortRuleUtils Error accessing field: " + fieldName, e);
        }
    }
}
