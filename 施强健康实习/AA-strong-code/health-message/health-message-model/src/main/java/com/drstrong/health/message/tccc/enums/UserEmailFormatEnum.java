package com.drstrong.health.message.tccc.enums;

import com.drstrong.health.common.exception.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 注册到tccc用户虚拟邮箱格式
 *
 * @author lx
 * @date 2023/2/1 13:45
 */
@Getter
@AllArgsConstructor
public enum UserEmailFormatEnum {
    /**
     * 患者注册到tccc的电子邮件格式：p + erpId + @cnstrong.cn
     */
    PATIENT(1, "p%s@cnstrong.cn"),
    /**
     * 医生注册到tccc的电子邮件格式：d + erpId + @cnstrong.cn
     */
    DOCTOR(2, "d%s@cnstrong.cn"),
    /**
     * 销售bd注册到tccc的电子邮件格式：a + erpId + @cnstrong.cn
     */
    ASSISTANT(3, "a%s@cnstrong.cn"),
    /**
     * 医助注册到tccc的电子邮件格式：z + erpId + @cnstrong.cn
     */
    DOCTOR_ASSISTANT(4, "z%s@cnstrong.cn");

    private final Integer userRole;
    private final String format;

    public static String getEmailFormatByUserRole(Integer userRole){
        return Arrays.stream(values())
                .filter(x -> x.userRole.equals(userRole))
                .map(UserEmailFormatEnum::getFormat)
                .findFirst().orElseThrow(() -> new BusinessException("找不到对应邮箱格式枚举"));
    }

    public static Integer getUserRoleByEmail(String email){
        return Arrays.stream(values())
                .filter(x -> x.format.substring(0,1).equals(email.substring(0,1)))
                .map(UserEmailFormatEnum::getUserRole)
                .findFirst().orElseThrow(() -> new BusinessException("找不到对应角色类型"));
    }
}
