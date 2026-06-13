package com.naiterui.ehp.bs.recommend.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 续方申请状态
 *
 * @author lx
 * @date 2022/11/2 10:10
 */
@Getter
@AllArgsConstructor
public enum MedicationRequireStatusEnum {
    DEFAULT(0, "新申请"),
    PROCESSED(1, "已处理"),
    SUSPEND(2, "暂停用药"),
    EXPIRE(3, "过期"),
    BD_OTHER_CANCEL(4, "BD点击医生另开处方，取消该续方申请"),
    BD_UN_NEED_CANCEL(5, "BD点击无需续方，取消该续方申请");

    private final Integer value;
    private final String desc;

}
