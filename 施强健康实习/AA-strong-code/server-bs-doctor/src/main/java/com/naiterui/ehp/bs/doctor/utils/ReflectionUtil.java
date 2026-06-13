package com.naiterui.ehp.bs.doctor.utils;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.vo.prescription.DrPrescriptionRecommendVO;
import com.drstrong.health.common.vo.prescription.QueryPagePrescriptionVO;
import com.drstrong.health.common.vo.recom.ProtocolPrescriptionVO;
import com.drstrong.health.common.vo.recom.RecommendedPrescriptionVO;
import com.naiterui.common.repository.page.PageVO;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 针对特定情况下分页对象的转化
 */
public class ReflectionUtil {
    // 定义字段名映射关系，将 PageResult 字段映射到 PageVO 中相应的字段
    private static final Map<String, String> FIELD_NAME_MAPPING = new HashMap<>();

    static {
        FIELD_NAME_MAPPING.put("totalCount", "totalCount");
        FIELD_NAME_MAPPING.put("pageSize", "pageSize");
        FIELD_NAME_MAPPING.put("totalPage", "totalPages");
        FIELD_NAME_MAPPING.put("currPage", "pageNo");
        FIELD_NAME_MAPPING.put("hasNext", "hasNext");
        FIELD_NAME_MAPPING.put("list", "result");
    }

    public static void copyPropertiesWithMapping(Object source, Object target) {
        Field[] sourceFields = source.getClass().getDeclaredFields();

        for (Field sourceField : sourceFields) {
            sourceField.setAccessible(true);
            try {
                Object value = sourceField.get(source);
                String targetFieldName = FIELD_NAME_MAPPING.get(sourceField.getName());

                if (targetFieldName != null) {
                    Field targetField = target.getClass().getDeclaredField(targetFieldName);
                    targetField.setAccessible(true);
                    targetField.set(target, value);
                }
            } catch (IllegalAccessException | NoSuchFieldException e) {
                e.printStackTrace();
            }
        }
    }

    public static PageVO<RecommendedPrescriptionVO> convertRecommend(PageVO<DrPrescriptionRecommendVO> source){
        PageVO<RecommendedPrescriptionVO> target = new PageVO<>();
        copyFields(source, target);

        List<RecommendedPrescriptionVO> recommendedPrescriptionVOS = new ArrayList<>();
        for (DrPrescriptionRecommendVO drPrescriptionRecommendVO : source.getResult()) {
            RecommendedPrescriptionVO recommendedPrescriptionVO = new RecommendedPrescriptionVO();
            BeanUtil.copyProperties(drPrescriptionRecommendVO, recommendedPrescriptionVO);
            recommendedPrescriptionVOS.add(recommendedPrescriptionVO);
        }

        // 使用反射设置 result 字段
        setFieldValue(target, "result", recommendedPrescriptionVOS);

        return target;
    }

    public static PageVO<ProtocolPrescriptionVO> convert(PageVO<QueryPagePrescriptionVO> source) {
        PageVO<ProtocolPrescriptionVO> target = new PageVO<>();

        // 通过反射复制公共字段
        copyFields(source, target);

        // 转换 List<QueryPagePrescriptionVO> 到 List<ProtocolPrescriptionVO>
        List<ProtocolPrescriptionVO> protocolList = new ArrayList<>();
        for (QueryPagePrescriptionVO queryItem : source.getResult()) {
            ProtocolPrescriptionVO protocolItem = convertToProtocolPrescription(queryItem);
            protocolList.add(protocolItem);
        }

        // 使用反射设置 result 字段
        setFieldValue(target, "result", protocolList);

        return target;
    }

    private static ProtocolPrescriptionVO convertToProtocolPrescription(QueryPagePrescriptionVO queryItem) {
        ProtocolPrescriptionVO protocolItem = new ProtocolPrescriptionVO();
        BeanUtil.copyProperties(queryItem, protocolItem);
        return protocolItem;
    }

    // 通过反射复制 source 对象的字段到 target 对象
    private static void copyFields(Object source, Object target) {
        Field[] sourceFields = source.getClass().getDeclaredFields();

        for (Field sourceField : sourceFields) {
            sourceField.setAccessible(true);
            try {
                Object value = sourceField.get(source);

                try {
                    Field targetField = target.getClass().getDeclaredField(sourceField.getName());
                    targetField.setAccessible(true);
                    // 检查目标字段是否为 static final
                    if (!Modifier.isStatic(targetField.getModifiers()) && !Modifier.isFinal(targetField.getModifiers())) {
                        targetField.set(target, value);
                    }
                } catch (NoSuchFieldException e) {
                    // 忽略没有对应字段的情况
                }
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
    }

    // 使用反射设置指定字段的值
    private static void setFieldValue(Object target, String fieldName, Object value) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
    }
}
