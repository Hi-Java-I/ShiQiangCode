package com.drstrong.health.message.tccc.util;

import com.drstrong.health.message.tccc.enums.UserEmailFormatEnum;

/**
 * @author lx
 * @date 2023/2/8 10:11
 */
public class TcccUtil {

    /**
     * 获取用户注册到tccc的邮箱
     *
     * @param userRole 用户角色
     * @param erpId    erp id
     * @return {@link String}
     */
    public static String getEmailByUserRoleAndErpId(Integer userRole, String erpId){
        return String.format(UserEmailFormatEnum.getEmailFormatByUserRole(userRole), erpId);
    }
}
