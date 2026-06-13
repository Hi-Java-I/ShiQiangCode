package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

/**
 * 医生助手类型
 */
@Getter
@AllArgsConstructor
public enum DoctorAssistantTypeEnum implements BaseCode<Integer, String> {
    DOCTOR_ASSISTANT(1, "医生医助"),
    TEST_DOCTOR_ASSISTANT(2, "测试医生医助");

    private final Integer code;
    private final String name;
}
