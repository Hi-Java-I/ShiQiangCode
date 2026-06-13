package com.drstrong.health.cure.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * 预约 取消或者未就诊 原因
 *
 * @author xushaohua
 * @date 2022-07-04
 */
public enum FailReasonTypeEnum {

    /**
     * 原因type：0: 正常
     * 取消预约理由：
     * 1 已有其他安排，无法接诊
     * 2 患者计划有变，提出取消
     * 3 其他
     * 4 健管编辑诊疗记录
     * 5 无需复诊
     * 6 处方作废
     * 未就诊理由：
     * 11：当前时间正在忙，无法接诊
     * 12：患者计划有变，提出取消
     * 13：其他
     */
    CANCEL_DOCTOR(1,"取消预约理由","已有其他安排，无法接诊", "已有其他安排，无法接诊"),
    CANCEL_PATIENT(2,"取消预约理由","患者计划有变，提出取消", "患者计划有变，提出取消"),
    CANCEL_OTHER(3,"取消预约理由","", ""),
    CANCEL_DA_EDIT_EMR(4,"取消预约理由","健管编辑诊疗记录", "健管编辑诊疗记录"),
    CANCEL_DATE_OTHER(5,"取消预约理由","无需复诊", "无需复诊"),
    CANCEL_INVALID_RECOM(6,"取消预约理由","处方作废", "处方作废"),
    UN_CONSULT_DOCTOR(11,"未就诊理由","当前时间正在忙，无法接诊", "当前时间正在忙，无法接诊"),
    UN_CONSULT_PATIENT(12,"未就诊理由","患者计划有变，提出取消", "患者计划有变，提出取消"),
    UN_CONSULT_OTHER(13,"未就诊理由","", "");

    private Integer value;
    private String desc;
    private String bdDesc;
    private String doctorDesc;

    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        this.value = value;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getBdDesc() {
        return bdDesc;
    }

    public void setBdDesc(String bdDesc) {
        this.bdDesc = bdDesc;
    }

    public String getDoctorDesc() {
        return doctorDesc;
    }

    public void setDoctorDesc(String doctorDesc) {
        this.doctorDesc = doctorDesc;
    }

    FailReasonTypeEnum() {
    }

    FailReasonTypeEnum(int value, String desc, String bdDesc, String doctorDesc) {
        this.value = value;
        this.desc = desc;
        this.bdDesc = bdDesc;
        this.doctorDesc = doctorDesc;
    }

    @JsonCreator
    public static FailReasonTypeEnum getFailReasonTypeEnum(Integer value) {
        for (FailReasonTypeEnum failReasonType : FailReasonTypeEnum.values()) {
            if (failReasonType.getValue().equals(value)) {
                return failReasonType;
            }
        }
        return null;
    }
}
