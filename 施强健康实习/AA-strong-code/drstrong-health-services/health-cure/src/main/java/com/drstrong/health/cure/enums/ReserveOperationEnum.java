package com.drstrong.health.cure.enums;

import com.drstrong.health.common.enums.HealthArchivesActionTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 预约操作类型枚举
 *
 * @author xushaohua
 * @date 2022-07-04
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum ReserveOperationEnum {

    RESERVE_MODIFY(0, "修改预约", HealthArchivesActionTypeEnum.MODIFY_APPOINTMENT),
    RESERVE_CONFIRM(1, "确认预约", HealthArchivesActionTypeEnum.CONFIRM_APPOINTMENT),
    RESERVE_CANCEL(2, "取消预约", HealthArchivesActionTypeEnum.CANCEL_APPOINTMENT),
    RESERVE_NOT_CONSULT(3, "确认未就诊", HealthArchivesActionTypeEnum.NOT_TREAT),
    RESERVE_CONSULT(4, "确认就诊", HealthArchivesActionTypeEnum.CONFIRM_TREAT),
    RESERVE_NOT_PRESCRIBE(5, "无需开方", null),
    RESERVE_PRESCRIBE(6, "开具处方", null),
    RESERVE_MODIFY_TIME(7, "修改预约时间", null),
    INITIATE_APPOINTMENT(8, "发起预约", null),
    RESERVE_CONFIRM_DATE(9, "确定复诊日期", null),
    RESERVE_UN_CONFIRM_DATE(10, "拒绝复诊日期", null),
    RESERVE_OFFLINE_REGISTER(11, "线下挂号复诊预约新流程", null),
    RESERVE_SUPPLEMENT_START_RESERVE(12, "门诊病历发起预约", null),
    CANCEL_OR_UPDATE_CONFIRM_DATE(13, "取消/修改复诊日期", null),
    SETTING_NONEED_CONFIRM(14, "设置无需复诊", null),
    CANCEL_CONFIRM_DATE(15, "取消复诊日期", null),
    UPDATE_CONFIRM_DATE(16, "修改复诊日期", null);

    private int value;
    private String desc;
    private HealthArchivesActionTypeEnum healthArchivesActionTypeEnum;

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public static ReserveOperationEnum getReserveOperationEnum(int value) {
        for (ReserveOperationEnum reserveOperation : ReserveOperationEnum.values()) {
            if (value == reserveOperation.getValue()) {
                return reserveOperation;
            }
        }
        return null;
    }
}
