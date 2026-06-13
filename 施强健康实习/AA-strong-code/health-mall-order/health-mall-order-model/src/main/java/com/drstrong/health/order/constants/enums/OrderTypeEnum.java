package com.drstrong.health.order.constants.enums;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Objects;

/**
 * 订单类型枚举类
 */
@Getter
@AllArgsConstructor
public enum OrderTypeEnum implements BaseCode<Integer, String> {

    /**
     * 虚拟父订单
     */
    COMBINE_PARENT_ORDER_TYPE(9, "虚拟父订单"),

    /**
     * 父订单
     */
    PARENT_ORDER_TYPE(0, "父订单"),

    /**
     * 仅普通商品类型的订单
     */
    WESTERN_MEDICINE_TYPE(1, "西药"),
    CHINESE_MEDICINE_TYPE(2, "中药"),
    AGREEMENT_PRESCRIPTION_TYPE(21, "协定方"),
    HEALTH_MEDICINE_TYPE(3, "健康辅助方"),
    @Deprecated
    PARENT_ORDER_WESTERN_TYPE(4, "西药父订单"),

    VIRTUAL_ORDER(5, "虚拟订单"),
    ;
    private final Integer code;

    private final String name;

    public static boolean isCombineParentOrderType(Integer code) {
        return COMBINE_PARENT_ORDER_TYPE.code.equals(code);
    }

    public static boolean isChineseMedicineType(Integer code) {
        return CHINESE_MEDICINE_TYPE.code.equals(code) || AGREEMENT_PRESCRIPTION_TYPE.code.equals(code);
    }

    public static boolean isWesternMedicineType(Integer code) {
        return WESTERN_MEDICINE_TYPE.code.equals(code);
    }

    public static boolean isHealthMedicineType(Integer code) {
        return HEALTH_MEDICINE_TYPE.code.equals(code);
    }

    public static boolean isWesternOrHealthType(Integer code) {
        return WESTERN_MEDICINE_TYPE.code.equals(code) || HEALTH_MEDICINE_TYPE.code.equals(code);
    }

    public static boolean isParentOrderType(Integer code) {
        return PARENT_ORDER_TYPE.code.equals(code);
    }

    /**
     * 处方类型转为订单类型枚举
     *
     * @param prescriptionType
     * @return
     */
    public static OrderTypeEnum recommendTypeToOrderType(Integer prescriptionType) {
        if (PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode().equals(prescriptionType)) {
            return OrderTypeEnum.CHINESE_MEDICINE_TYPE;
        } else if (PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode().equals(prescriptionType)) {
            return OrderTypeEnum.WESTERN_MEDICINE_TYPE;
        } else if (PrescriptionTypeEnum.HEALTH_TYPE.getCode().equals(prescriptionType)) {
            return OrderTypeEnum.HEALTH_MEDICINE_TYPE;
        } else if (PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(prescriptionType)) {
            return OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE;
        } else if (PrescriptionTypeEnum.CONSULT_FEE_TYPE.getCode().equals(prescriptionType)) {
            return OrderTypeEnum.VIRTUAL_ORDER;
        }
        return null;
    }

    /**
     * 获取所有子订单的订单类型code
     *
     * @return
     */
    public static List<Integer> getAllSubOrderTypeCode() {
        return Lists.newArrayList(WESTERN_MEDICINE_TYPE.getCode(),
                CHINESE_MEDICINE_TYPE.getCode(),
                AGREEMENT_PRESCRIPTION_TYPE.getCode(),
                HEALTH_MEDICINE_TYPE.getCode());
    }

    /**
     * 根据订单编码前缀获取订单类型
     *
     * @param orderSn
     * @return
     */
    @Deprecated
    public static OrderTypeEnum getEnumByOrderSn(String orderSn) {
        if (StringUtils.isBlank(orderSn)) {
            return null;
        }
        String orderPrefix = orderSn.substring(0, 2);
        for (OrderTypeEnum orderTypeEnum : OrderTypeEnum.values()) {
            String formatCode = String.format("%02d", orderTypeEnum.getCode());
            if (Objects.equals(formatCode, orderPrefix)) {
                return orderTypeEnum;
            }
        }
        return null;
    }

    /**
     * 根据订单编号校验是否是 B2C 订单
     *
     * @param orderSn
     * @return
     */
    @Deprecated
    public static Boolean checkB2cOrder(String orderSn) {
        if (orderSn == null || orderSn.isEmpty()) {
            throw new UnsupportedOperationException();
        }
        return Integer.parseInt(orderSn.substring(0, 1)) >= 2;
    }

    public static OrderTypeEnum getByCode(Integer code) {
        if (Objects.isNull(code)) {
            return null;
        }
        for (OrderTypeEnum value : OrderTypeEnum.values()) {
            if (Objects.equals(value.getCode(), code)) {
                return value;
            }
        }
        return null;
    }

}
