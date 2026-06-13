package com.drstrong.health.common.enums;

import com.alibaba.fastjson.annotation.JSONType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author huangpeng
 * @description PrescriptionAdutirEnum
 * @since 2024/10/9
 */
@AllArgsConstructor
@Getter
@JSONType(serializeEnumAsJavaBean = true)
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum PrescriptionAuditStatusEnum {

    WAIT_AUDIT(0, "待审核"),
    PROVINCIAL_AUDIT_PASS(1, "省总审核通过"),
    PROVINCIAL_AUDIT_NOT_PASS(2, "省总审核不通过"),
    DOCTOR_AUDIT_PASS(3, "医生审核通过"),
    DOCTOR_AUDIT_NOT_PASS(4, "医生审核不通过");

    private final Integer value;

    private final String description;
}
