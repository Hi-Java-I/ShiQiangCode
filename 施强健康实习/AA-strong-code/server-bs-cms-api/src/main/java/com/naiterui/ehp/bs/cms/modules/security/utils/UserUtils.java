package com.naiterui.ehp.bs.cms.modules.security.utils;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.naiterui.ehp.bs.cms.common.utils.Constant;
import com.naiterui.ehp.bs.cms.modules.security.exception.AuthenticationException;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;

/**
 * <pre>
 *      用户工具类
 * </pre>
 *
 * @author 王泽浩
 * @date 2018/3/8 下午4:33
 * @since 1.0.0
 */
public class UserUtils {

    public static final BCryptPasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    /**
     * 密码加密
     *
     * @param password 需要加密的密码
     *
     * @return 加密后的密码
     */
    public static String encodePassword(String password) {

        return PASSWORD_ENCODER.encode(password.trim());
    }

    public static boolean equalsPassword(String source, String target) {
        return PASSWORD_ENCODER.matches(target, source);
    }

    /**
     * 获取当前登陆用户
     *
     * @return 返回当前登陆用户
     */
    public static JwtUser getUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new AuthenticationException("用户没有登录");
        }
        Object principal = authentication.getPrincipal();
        if (principal.equals("anonymousUser")) {
            throw new AuthenticationException("用户没有登录");
        }
        return (JwtUser) principal;
    }

    public static String getUserName() {
        return getUser().getName();
    }

    /**
     * 判断当前用户是不是管理员角色.
     *
     * @return 是：true
     */
    public static boolean isAdmin() {
        return UserUtils.getUser().getRoleIdList().contains(Constant.SUPER_ADMIN);
    }
}
