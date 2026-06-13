package com.naiterui.ehp.bs.doctor.utils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.naiterui.ehp.bs.doctor.enums.MappingRelationForCmsEnum;
import com.naiterui.ehp.bs.doctor.enums.MappingRelationForDoctorEnum;
import com.naiterui.ehp.bs.doctor.vo.CompareResult;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.beans.PropertyDescriptor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/12/14
 */
@Slf4j
@Component
public class CompareUtil {

    private static final String AUDIT_WORDS_CONTENT = "%s由“%s”修改为“%s”<br>";
    private static final String AUDIT_PICTURE_CONTENT = "%s修改<br>";

    /**
     * 对象比较
     *
     * @param newBean 新对象
     * @param oldBean 老对象
     * @param clazz   生成对象class
     */
    public <T> CompareResult compareObject(Object newBean, Object oldBean, Class<T> clazz) {
        CompareResult compareResult = new CompareResult();
        try {
            Field[] oldFields = oldBean.getClass().getDeclaredFields();
            Field[] newFields = newBean.getClass().getDeclaredFields();
            Object[] methodName = Arrays.stream(newFields).map(Field::getName).toArray();
            List<String> dataList = new ArrayList<>();
            //记录更改字段
            for (Field field : oldFields) {
                if (!ArrayUtil.contains(methodName, field.getName()) || "serialVersionUID".equals(field.getName()) || StrUtil.isUpperCase(field.getName())) {
                    continue;
                }
                //没有映射关系 则不校验
                if (!MappingRelationForDoctorEnum.getCodes().contains(field.getName())) {
                    continue;
                }

                Method getOldBeanMethod = new PropertyDescriptor(field.getName(), oldBean.getClass()).getReadMethod();
                Method getNewBeanMethod = new PropertyDescriptor(field.getName(), newBean.getClass()).getReadMethod();

                Object o1 = getOldBeanMethod.invoke(oldBean);
                Object o2 = getNewBeanMethod.invoke(newBean);

                if (ObjectUtil.isEmpty(o1) || ObjectUtil.isEmpty(o2)) {
                    if (!(ObjectUtil.isEmpty(o1) && ObjectUtil.isEmpty(o2))) {
                        dataList.add(field.getName());
                    }
                    continue;
                }

                //图片校验
                try {
                    if (o1.toString().contains("http")) {
                        String oldUrl = o1.toString();
                        String newUrl = o2.toString();
                        //兼容List集合
                        if (oldUrl.startsWith(StrUtil.BRACKET_START)) {
                            oldUrl = oldUrl.substring(1, oldUrl.length() - 1);
                            newUrl = newUrl.substring(1, newUrl.length() - 1);
                        }
                        List<String> oldUrlList = ListUtil.toList(oldUrl.trim().split(StrUtil.COMMA));
                        List<String> newUrlList = ListUtil.toList(newUrl.trim().split(StrUtil.COMMA));
                        if (oldUrlList.size() != newUrlList.size()) {
                            dataList.add(field.getName());
                            continue;
                        }

                        for (int i = 0; i < oldUrlList.size(); i++) {
                            String oldPath = CharSequenceUtil.EMPTY;
                            try {
                                oldPath = Base64.getEncoder().encodeToString(HttpUtil.downloadBytes(oldUrlList.get(i)));
                            } catch (Exception e) {
                                log.error("下载老图片失败, oldDownUrl:{}", oldUrlList.get(i), e);
                            }
                            String newPath = Base64.getEncoder().encodeToString(HttpUtil.downloadBytes(newUrlList.get(i)));
                            if (!oldPath.equals(newPath)) {
                                if (!dataList.contains(field.getName())) {
                                    dataList.add(field.getName());
                                }
                            }
                        }
                        continue;
                    }
                } catch (Exception e) {
                    dataList.add(field.getName());
                }

                if (!o1.toString().equals(o2.toString())) {
                    dataList.add(field.getName());
                }
            }
            compareResult.setDataList(dataList);

            //转换输出对象
            if (clazz != null) {
                Object export = clazz.newInstance();
                //CopyOptions的配置项
                CopyOptions copyOptions = CopyOptions.create().ignoreNullValue().ignoreError();
                //生成对象取对象交集，新对象属性优先
                BeanUtil.copyProperties(oldBean, export, copyOptions);
                BeanUtil.copyProperties(newBean, export, copyOptions);
                compareResult.setData(export);
            }

        } catch (Exception e) {
            log.info("对象对比错误", e);
            return compareResult;
        }
        return compareResult;
    }

    public String compareObjectForFieldInfo(Object newBean, Object oldBean) {
        // 创建一个配置对象来定义条件和要跳过的字段
        List<SkipConditionConfig> skipConditions = new ArrayList<>();

        // 配置：当 careerType = 2 或 3 时，跳过指定字段
        SkipConditionConfig condition = new SkipConditionConfig();
        condition.setConditionField("careerType");
        condition.setConditionValues(Arrays.asList(2, 3));  // 设置多个条件值
        condition.setSkipFields(Arrays.asList("hospitalCode", "hospitalName", "pracNum", "pracLevel", "pracTypeId",
                "pracType", "pracScopeApproval", "pracStartDate", "pracEndDate", "titleCertificateUrls"));
        skipConditions.add(condition);

        return compareObjectForFieldInfo(newBean, oldBean, skipConditions);
    }

    // 带条件配置的方法
    public String compareObjectForFieldInfo(Object newBean, Object oldBean, List<SkipConditionConfig> skipConditions) {
        StringBuilder fieldInfo = new StringBuilder(StrUtil.EMPTY);
        try {
            Field[] oldFields = oldBean.getClass().getDeclaredFields();
            Field[] newFields = newBean.getClass().getDeclaredFields();
            Object[] methodName = Arrays.stream(newFields).map(Field::getName).toArray();

            // 获取当前需要跳过的字段列表
            List<String> fieldsToSkip = getFieldsToSkipBasedOnConditions(newBean, oldBean, skipConditions);

            //记录字段变更值
            for (Field field : oldFields) {
                String fieldName = field.getName();

                // 如果字段在跳过列表中，则跳过校验
                if (fieldsToSkip.contains(fieldName)) {
                    continue;
                }

                if (!ArrayUtil.contains(methodName, fieldName) || "serialVersionUID".equals(fieldName) || StrUtil.isUpperCase(fieldName)) {
                    continue;
                }

                // 没有映射关系则不校验
                if (!MappingRelationForCmsEnum.getCodes().contains(fieldName)) {
                    continue;
                }

                Method getOldBeanMethod = new PropertyDescriptor(fieldName, oldBean.getClass()).getReadMethod();
                Method getNewBeanMethod = new PropertyDescriptor(fieldName, newBean.getClass()).getReadMethod();
                Object o1 = getOldBeanMethod.invoke(oldBean);
                Object o2 = getNewBeanMethod.invoke(newBean);

                String displayFieldName = MappingRelationForCmsEnum.getValueByCode(fieldName);

                if (ObjectUtil.isEmpty(o1) || ObjectUtil.isEmpty(o2)) {
                    if (!(ObjectUtil.isEmpty(o1) && ObjectUtil.isEmpty(o2))) {
                        if (fieldName.contains("Url")) {
                            fieldInfo.append(String.format(AUDIT_PICTURE_CONTENT, displayFieldName));
                        } else if (field.getType() == Date.class) {
                            fieldInfo.append(String.format(AUDIT_WORDS_CONTENT, displayFieldName,
                                    o1 == null ? StrUtil.EMPTY : DateUtil.format(DateUtil.parse(o1.toString()), "yyyy-MM-dd"),
                                    o2 == null ? StrUtil.EMPTY : DateUtil.format(DateUtil.parse(o2.toString()), "yyyy-MM-dd")));
                        } else {
                            fieldInfo.append(String.format(AUDIT_WORDS_CONTENT, displayFieldName,
                                    Optional.ofNullable(o1).orElse(StrUtil.EMPTY).toString(),
                                    Optional.ofNullable(o2).orElse(StrUtil.EMPTY).toString()));
                        }
                    }
                    continue;
                }

                try {
                    // 图片校验
                    if (o1.toString().contains("http") || fieldName.contains("Url")) {

                        String oldUrl = o1.toString();
                        String newUrl = o2.toString();

                        //兼容List集合
                        if (oldUrl.startsWith(StrUtil.BRACKET_START)) {
                            oldUrl = oldUrl.substring(1, oldUrl.length() - 1);
                            newUrl = newUrl.substring(1, newUrl.length() - 1);
                        }
                        List<String> oldUrlList = ListUtil.toList(oldUrl.trim().split(StrUtil.COMMA));
                        List<String> newUrlList = ListUtil.toList(newUrl.trim().split(StrUtil.COMMA));
                        if (oldUrlList.size() != newUrlList.size()) {
                            fieldInfo.append(String.format(AUDIT_PICTURE_CONTENT, displayFieldName));
                            continue;
                        }

                        for (int i = 0; i < oldUrlList.size(); i++) {
                            String oldDownUrl = oldUrlList.get(i).trim();
                            String newDownUrl = newUrlList.get(i).trim();
                            if (oldDownUrl.startsWith("/")) {
                                oldDownUrl = ImageUrlUtil.genFilePath(oldDownUrl);
                            }
                            if (newDownUrl.startsWith("/")) {
                                newDownUrl = ImageUrlUtil.genFilePath(newDownUrl);
                            }
                            String oldPath = CharSequenceUtil.EMPTY;
                            try {
                                oldPath = Base64.getEncoder().encodeToString(HttpUtil.downloadBytes(oldDownUrl));
                            } catch (Exception e) {
                                log.error("下载老图片失败, oldDownUrl:{}", oldDownUrl, e);
                            }

                            String newPath = Base64.getEncoder().encodeToString(HttpUtil.downloadBytes(newDownUrl));
                            if (!oldPath.equals(newPath)) {
                                if (!fieldInfo.toString().contains(displayFieldName)) {
                                    fieldInfo.append(String.format(AUDIT_PICTURE_CONTENT, displayFieldName));
                                }
                            }
                        }
                        continue;
                    }
                } catch (Exception e) {
                    log.info("图片转换出错：{}-------{}", o1.toString(),o2.toString());
                    continue;
                }
                //值是否相同
                boolean isEquals = o1.toString().equals(o2.toString());

                if (field.getType() == Date.class && !isEquals) {
                    fieldInfo.append(String.format(AUDIT_WORDS_CONTENT, displayFieldName,
                            DateUtil.format(DateUtil.parse(o1.toString()), "yyyy-MM-dd"),
                            DateUtil.format(DateUtil.parse(o2.toString()), "yyyy-MM-dd")));
                    continue;
                }
                if (!isEquals) {
                    fieldInfo.append(String.format(AUDIT_WORDS_CONTENT, displayFieldName, o1.toString(), o2.toString()));
                }
            }

        } catch (Exception e) {
            log.info("对象检验错误", e);
            return StrUtil.EMPTY;
        }
        return fieldInfo.toString();
    }

    // 根据条件判断需要跳过的字段
    private List<String> getFieldsToSkipBasedOnConditions(Object newBean, Object oldBean, List<SkipConditionConfig> skipConditions) {
        List<String> fieldsToSkip = new ArrayList<>();

        if (skipConditions == null || skipConditions.isEmpty()) {
            return fieldsToSkip;
        }

        for (SkipConditionConfig condition : skipConditions) {
            try {
                // 获取条件字段的值
                Method getMethod = new PropertyDescriptor(condition.getConditionField(), newBean.getClass()).getReadMethod();
                Object actualValue = getMethod.invoke(newBean);

                // 检查是否满足条件（支持多值）
                if (condition.isConditionMet(actualValue)) {
                    // 如果条件满足，添加要跳过的字段
                    if (condition.getSkipFields() != null) {
                        fieldsToSkip.addAll(condition.getSkipFields());
                    }
                }
            } catch (Exception e) {
                // 如果字段不存在，忽略这个条件
                log.debug("条件字段 {} 不存在或无法访问", condition.getConditionField());
            }
        }

        return fieldsToSkip;
    }

    // 配置类，用于定义条件和要跳过的字段
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SkipConditionConfig {
        // 条件字段名
        private String conditionField;

        // 支持单个值或多个值的条件
        private Object conditionValue;  // 可以是单个值或List

        private List<Object> conditionValues;  // 明确的多值字段

        // 当条件满足时要跳过的字段列表
        private List<String> skipFields;

        // 检查是否满足条件的方法
        public boolean isConditionMet(Object actualValue) {
            if (actualValue == null) {
                return false;
            }

            // 优先使用 conditionValues（多值）
            if (conditionValues != null && !conditionValues.isEmpty()) {
                return conditionValues.stream().anyMatch(value -> value != null && value.equals(actualValue));
            }

            // 其次使用 conditionValue（单值）
            return conditionValue != null && conditionValue.equals(actualValue);
        }
    }
}
