package com.drstrong.health.message.tccc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * tccc技能组，目前使用用户角色区分技能组
 * 参考资料：https://cloud.tencent.com/document/product/679/76159
 *
 * @author lx
 * @date 2023/2/1 13:45
 */
@Getter
@AllArgsConstructor
@Deprecated
public enum TcccSkillGroupEnum {
    /**
     * 销售bd技能组
     */
    ASSISTANT(3, "Assistant"),
    /**
     * 医助技能组
     */
    DOCTOR_ASSISTANT(4, "DoctorAssistant");

    private final Integer value;
    private final String name;

    public static String getNameByValue(Integer value){
        return Arrays.stream(values())
                .filter(x -> x.value.equals(value))
                .map(TcccSkillGroupEnum::getName)
                .findFirst().orElse(null);
    }
}
