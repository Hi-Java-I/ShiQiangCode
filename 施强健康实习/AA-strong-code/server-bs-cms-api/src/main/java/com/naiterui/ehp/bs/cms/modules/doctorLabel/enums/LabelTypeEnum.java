package com.naiterui.ehp.bs.cms.modules.doctorLabel.enums;

import com.drstrong.health.message.model.response.middleground.OrgCountResponse;
import lombok.Getter;

import java.util.*;

/**
 * 应用app类型
 *
 * @author gujiadi@cnstrong.cn
 * @since 2023/2/2
 */
@Getter
public enum LabelTypeEnum {

    SYSTEM(0, "系统标签"),
    CUSTOM(1, "自定义标签"),
    SYSTEM_TO_MIDDLE_GROUND(-1, "系统标签（对接中台）"),
    CUSTOM_TO_MIDDLE_GROUND(-2, "自定义标签（对接中台）"),
    ;

    private final Integer code;
    private final String description;

    LabelTypeEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static String getDescByType(Integer code) {
        return Arrays.stream(LabelTypeEnum.values())
                .filter(labelTypeEnum -> Objects.equals(labelTypeEnum.getCode(), code))
                .findFirst().map(LabelTypeEnum::getDescription).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public static Integer getDataCode(Integer code) {
        return (code * -1) - 1;
    }

    public static List<Integer> getDataCode(List<Integer> codes) {
        List<Integer> list = new ArrayList<>();
        for (Integer code : codes) {
            list.add((code * -1) - 1);
        }
        return list;
    }

    public static OrgCountResponse getSystemResponse(){
        OrgCountResponse orgCountResponse = new OrgCountResponse();
        orgCountResponse.setId(SYSTEM_TO_MIDDLE_GROUND.code);
        orgCountResponse.setOrgName(SYSTEM.description);
        return orgCountResponse;
    }
    public static OrgCountResponse getCustomResponse(){
        OrgCountResponse orgCountResponse = new OrgCountResponse();
        orgCountResponse.setId(CUSTOM_TO_MIDDLE_GROUND.code);
        orgCountResponse.setOrgName(CUSTOM.description);
        return orgCountResponse;
    }
}
