package com.naiterui.ehp.bs.recommend.util;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bp.support.utils.JwtHelper;
import com.naiterui.ehp.bp.support.utils.JwtUser;

public class UserUtils {

    /**
     * 根据token获取用户id
     *
     * @param token
     * @return
     */
    public static Long getUserId(String token) {
        JwtUser jwtUser = JwtHelper.verifyToken(token);
        if (jwtUser != null) {
            return jwtUser.getUserId();
        }
        return null;
    }

    /**
     * 校验登录者是传入的身份 返回用户中心id
     *
     * @param accountType
     */
    public static Long checkRole(AccountTypeEnum accountType) {
        if (accountType != null) {
            Integer role = UserUtil.getRole();
            AssertUtils.notTrue(!accountType.getValue().equals(role), "暂无权限");
        }
        return UserUtil.getUserId();
    }

}
