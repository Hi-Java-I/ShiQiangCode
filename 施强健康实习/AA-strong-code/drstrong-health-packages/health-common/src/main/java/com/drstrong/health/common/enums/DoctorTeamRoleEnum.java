package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;

/**
 * 团队角色
 * @author zkp
 * @date 2023/03/16
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum DoctorTeamRoleEnum {

    LEADER(0, "团长"),
    MEMBER(1, "成员"),
    MANAGER(2, "管理员"),
    INSTRUCTOR(3, "上级专家"),
    ;

    private Integer code;

    private String value;

    public static DoctorTeamRoleEnum getByCode(Integer code) {
        return Arrays.stream(DoctorTeamRoleEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
                .orElse(null);
    }

    public static String getValueByCode(Integer code) {
        return Arrays.stream(DoctorTeamRoleEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
                .map(DoctorTeamRoleEnum::getValue).orElse(CharSequenceUtil.EMPTY);
    }

    public static Boolean isMember(Integer code) {
        return MEMBER.code.equals(code);
    }

    public static Boolean isManager(Integer code) {
        return MANAGER.code.equals(code);
    }

    public static Boolean isInstructor(Integer code) {
        return INSTRUCTOR.code.equals(code);
    }

    public static Boolean isLeader(Integer code) {
        return LEADER.code.equals(code);
    }

}
