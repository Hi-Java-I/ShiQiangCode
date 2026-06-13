package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 医生证件类型枚举
 * @author gujiadi@cnstrong.cn
 * @date 2022/9/15
 */
@Getter
@AllArgsConstructor
public enum LicenceTypeEnum {

    PERSONAL_PHOTOS(1, "个人照片"),
    WORK_PERMIT(2, "工作证"),
    PHYSICIAN_LICENSE(3, "医师执业证"),
    ID_CARD(4, "身份证"),
    TITLE_CERTIFICATE(5, "职称证书"),
    PHYSICIAN_QUALIFICATION_CERTIFICATE(6, "医师资格证");

    private Integer code;
    private String name;

}
