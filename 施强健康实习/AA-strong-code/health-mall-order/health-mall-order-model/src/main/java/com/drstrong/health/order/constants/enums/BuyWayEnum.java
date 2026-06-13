package com.drstrong.health.order.constants.enums;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.Objects;

/**
 * @ClassName: BuyWayEnum
 * @Author:fant
 * @Description: 购买方式
 * @Date:Create in 11:31 2021/12/17
 * @version: v1.0
 */
@Getter
@AllArgsConstructor
public enum BuyWayEnum implements BaseCode<Integer, String> {

    HEALTH_BUY_WAY(0, "健康辅助方购买", 3),
    CHINESE_PRESCRIPTION_BUY_WAY(1, "中药处方购买", 2),
    WESTERN_PRESCRIPTION_BUY_WAY(3, "西药处方购买", 1),
    ONESELF_BUY_WAY(2, "自主购买", 2),
    AGREEMENT_PRESCRIPTION_BUY_WAY(11, "协定方购买", 21),
    CONSULTATION_FEE_BUY_WAY(9, "问诊购买", 9),
    ;

    private Integer code;

    private String name;

    private Integer productType;

    /**
     * 处方类型转为购买方式
     *
     * @param prescriptionType
     * @return
     */
    public static Integer recommendTypeToBuyWay(Integer prescriptionType) {
        if (PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode().equals(prescriptionType)) {
            return WESTERN_PRESCRIPTION_BUY_WAY.getCode();
        } else if (PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode().equals(prescriptionType)) {
            return CHINESE_PRESCRIPTION_BUY_WAY.getCode();
        } else if (PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(prescriptionType)) {
            return AGREEMENT_PRESCRIPTION_BUY_WAY.getCode();
        } else if (PrescriptionTypeEnum.HEALTH_TYPE.getCode().equals(prescriptionType)) {
            return HEALTH_BUY_WAY.getCode();
        } else if (PrescriptionTypeEnum.CONSULT_FEE_TYPE.getCode().equals(prescriptionType)) {
            return CONSULTATION_FEE_BUY_WAY.getCode();
        }
        return ONESELF_BUY_WAY.getCode();
    }

    public static BuyWayEnum getByCode(Integer code) {
        if (Objects.isNull(code)) {
            return null;
        }
        for (BuyWayEnum value : BuyWayEnum.values()) {
            if (Objects.equals(value.getCode(), code)) {
                return value;
            }
        }
        return null;
    }

    /**
     * 获取所有处方对应的类型
     * @return
     */
    public static List<Integer> getAllPrescriptionCode() {
        List<Integer> prescriptionTypeList = Lists.newArrayList();
        prescriptionTypeList.add(BuyWayEnum.CHINESE_PRESCRIPTION_BUY_WAY.getCode());
        prescriptionTypeList.add(BuyWayEnum.WESTERN_PRESCRIPTION_BUY_WAY.getCode());
        prescriptionTypeList.add(BuyWayEnum.AGREEMENT_PRESCRIPTION_BUY_WAY.getCode());
        return prescriptionTypeList;
    }

    public static List<Integer> getAllHealthPrescriptionCode() {
        List<Integer> prescriptionTypeList = Lists.newArrayList();
        prescriptionTypeList.add(BuyWayEnum.HEALTH_BUY_WAY.getCode());
        return prescriptionTypeList;
    }
}
