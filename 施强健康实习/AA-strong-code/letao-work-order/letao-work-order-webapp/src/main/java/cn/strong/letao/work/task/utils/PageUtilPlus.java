package cn.strong.letao.work.task.utils;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.PageUtil;
import cn.strong.common.base.SortedPageRequest;
import cn.strong.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.core.conditions.ISqlSegment;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.segments.OrderBySegmentList;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static cn.hutool.core.text.CharSequenceUtil.toUnderlineCase;
import static com.baomidou.mybatisplus.core.enums.SqlKeyword.*;

/**
 * 分页排序工具类
 *
 * @author Mars
 * @date 2022/9/17 14:55
 */
public class PageUtilPlus extends PageUtil {

    /**
     * 实体字段和数据库字段映射(数据库字段通过tableField注解获取)
     */
    private static final Map<String, Map<String, String>> COLUMN_MAPPING_MAP = new HashMap<>();

    public static<T> void setOrderBy(LambdaQueryWrapper<T> queryWrapper, SortedPageRequest sortedPageRequest, Class<?> clazz) {
        Map<String, SortedPageRequest.Direction> sortMap = sortedPageRequest.getSortMap();
        if (CollectionUtils.isEmpty(sortMap)) {
            sortMap = getSortMapBySort(sortedPageRequest.getSort());
        }

        setOrderBy(queryWrapper, sortMap, clazz);
    }

    public static Map<String, SortedPageRequest.Direction> getSortMapBySort(String sort) {
        if (StringUtils.isBlank(sort)) {
            return null;
        }
        Map<String, SortedPageRequest.Direction> sortMap = Maps.newLinkedHashMap();
        String[] sortStrArr = sort.split(",\\s*");
        for (String sortStr : sortStrArr) {
            String[] orderStr = sortStr.split(CharSequenceUtil.SPACE, 2);
            if (orderStr.length == 1) {
                sortMap.put(orderStr[0], SortedPageRequest.Direction.ASC);
            } else {
                sortMap.put(orderStr[0], StringUtils.equalsIgnoreCase(orderStr[1], DESC.toString()) ? SortedPageRequest.Direction.DESC : SortedPageRequest.Direction.ASC);
            }
        }
        return sortMap;
    }

    /**
     * 设置排序字段
     *
     * @param queryWrapper {@link LambdaQueryWrapper}
     * @param sortMap
     * @param clazz
     */
    public static<T> void setOrderBy(LambdaQueryWrapper<T> queryWrapper, Map<String, SortedPageRequest.Direction> sortMap, Class<?> clazz) {
        if (CollectionUtils.isEmpty(sortMap)) {
            return;
        }

        String name = clazz.getName();
        if (null == COLUMN_MAPPING_MAP.get(name)) {
            setColumnMappingMap(clazz);
        }

        OrderBySegmentList orderBySegmentList = queryWrapper.getExpression().getOrderBy();
        sortMap.forEach((key, value) -> orderBySegmentList.addAll(Arrays.asList(ORDER_BY, (ISqlSegment) () -> COLUMN_MAPPING_MAP.get(name).get(key), isDesc(value) ? DESC : ASC)));
    }

    public static String getSort(Map<String, SortedPageRequest.Direction> sortMap) {
        if (CollectionUtils.isEmpty(sortMap)) {
            return null;
        }

        StringBuilder sb = new StringBuilder();
        sortMap.forEach((field, direction) -> {
            field = toUnderlineCase(field);
            if (isDesc(direction)) {
                sb.append(field).append(" DESC,");
            } else {
                sb.append(field).append(" ASC,");
            }
        });
        return sb.substring(0, sb.length() - 1);
    }

    private static boolean isDesc(SortedPageRequest.Direction direction) {
        return direction == SortedPageRequest.Direction.DESC;
    }

    /**
     * 设置实体字段和数据库字段映射关系
     *
     * @param clazz 需要转换的对象class
     */
    private static synchronized void setColumnMappingMap(Class<?> clazz) {
        String className = clazz.getName();
        if (null != COLUMN_MAPPING_MAP.get(className)) {
            return;
        }

        Field[] declaredFields = clazz.getDeclaredFields();
        // 创建entity对应的映射map
        HashMap<String, String> mappingMap = Maps.newHashMap();

        for (Field field : declaredFields) {
            String fieldName = field.getName();
            if (field.isAnnotationPresent(TableField.class)) {
                TableField tableField = field.getAnnotation(TableField.class);
                String sqlField = tableField.value();
                // 注解值为空,把实体属性名的驼峰转换成下划线
                if (StringUtils.isBlank(sqlField)) {
                    sqlField = toUnderlineCase(fieldName);
                }
                mappingMap.put(fieldName, sqlField);
            } else {
                String sqlField = toUnderlineCase(fieldName);
                mappingMap.put(fieldName, sqlField);
            }
        }

        mappingMap.put("id", "id");
        mappingMap.put("createdOn", "created_on");
        mappingMap.put("modifiedOn", "modified_on");

        COLUMN_MAPPING_MAP.put(className, mappingMap);
    }

}