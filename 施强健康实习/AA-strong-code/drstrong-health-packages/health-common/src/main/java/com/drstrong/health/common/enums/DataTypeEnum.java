package com.drstrong.health.common.enums;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 医生团队 数据类型
 *
 * @author gujiadi@cnstrong.cn
 * @date 2023/3/14
 */
@AllArgsConstructor
@Getter
public enum DataTypeEnum {
    /**
     *
     */
    TOTAL(0, "全部", ""),
    INTERVIEW(1, "线上问诊", ""),
    OFFLINE_INTERVIEW(2, "复诊预约", ""),
    SERVICE_PATIENT(3, "服务人次", ""),
    NEW_PATIENT(4, "新增患者", ""),
    CASE_RECORD_PATIENT(5, "病历建档", ""),
    SCALE(6, "随访量表收集", ""),
    RECOM(7, "开具处方", ""),
    RECOM_BUY(8, "已购处方", ""),
    SALES(9, "销售额", ""),
    ASSISTANT_SERVICE(10, "医助服务数", ""),
    SERVICE_BUY(11, "推荐处方数", ""),

    WESTERN_MEDICINE(71, "西药", ""),
    CHINESE_PATENT_DRUG(72, "中成药", ""),
    PRESCRIPTION(73, "协定方", ""),

    /**
     * 新团队指标全部重新定义
     */
    TYPE_PATIENT_CNT(101, "患者数", ""),
    TYPE_CONSULT(102, "问诊数", "咨询数"),
    TYPE_RECOM(103, "处方数", ""),
    TYPE_SCALE(104, "问卷收集数", ""),
    TYPE_RESERVE(105, "复诊预约数", ""),
    TYPE_PATIENT_SERVICE(106, "服务患者数", ""),
    TYPE_PATIENT_CASE(107, "病例分享数", "");

    private final Integer value;
    private final String description;

    private final String newDesc;

    public static DataTypeEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .orElse(null);
    }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(DataTypeEnum::getDescription).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public static boolean isTotal(Integer value) {
        return Objects.equals(TOTAL.getValue(), value);
    }

    /**
     * 判断是否老团队的指标
     *
     * @param value
     * @return
     */
    public static boolean isOldTeamDataType(Integer value) {
        // 老团队指标包括：新增患者数NEW_PATIENT  问诊数INTERVIEW 处方数  RECOM   复诊预约数 OFFLINE_INTERVIEW
        return Lists.newArrayList(NEW_PATIENT.getValue(), INTERVIEW.getValue(), RECOM.getValue(), OFFLINE_INTERVIEW.getValue()).contains(value);
    }

    /**
     * 判断是否新团队的指标
     *
     * @param value
     * @return
     */
    public static boolean isNewTeamDataType(Integer value) {
        // 新团队指标包括：从101 到107 指标
        return Lists.newArrayList(TYPE_PATIENT_CNT.getValue(), TYPE_CONSULT.getValue(), TYPE_RECOM.getValue(),
                TYPE_SCALE.getValue(), TYPE_RESERVE.getValue(), TYPE_PATIENT_SERVICE.getValue(), TYPE_PATIENT_CASE.getValue()).contains(value);

    }

}
