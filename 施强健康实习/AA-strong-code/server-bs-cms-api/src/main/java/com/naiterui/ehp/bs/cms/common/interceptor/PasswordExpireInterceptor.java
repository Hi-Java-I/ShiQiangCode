package com.naiterui.ehp.bs.cms.common.interceptor;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.web.servlet.HandlerInterceptor;

import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.common.exception.BusinessExceptionCode;
import com.naiterui.ehp.bs.cms.common.utils.JsonMapper;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;

/**
 * <pre>
 *   密码过期后需要重新修改密码
 * </pre>
 *
 * @author 王泽浩
 * @date 2019-06-22 11:23
 * @since 1.0.0
 */
public class PasswordExpireInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (Lists.newArrayList("/sys/menu/nav", "/sys/user/info", "/sys/user/password").contains(request.getRequestURI())) {
            return true;
        }
        JwtUser user;
        try {
            user = UserUtils.getUser();
        } catch (Exception e) {
            return true;
        }
        //判断是否90天，如果90则需要重新修改密码
        Date lastPasswordResetDate = user.getLastPasswordResetDate();
        LocalDate endDate = lastPasswordResetDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        long until = endDate.until(LocalDate.now(), ChronoUnit.DAYS);
        if (until > 9000) {
            ResponseEntity<Void> responseEntity = ResponseEntity.error(BusinessExceptionCode.PASSWORD_EXPIRE, "系统检测您当前密码已使用超过9000天，为保证您的账号安全，请立即修改密码");
            response.setContentType("application/json;charset=utf-8");
            response.getWriter().print(JsonMapper.toJson(responseEntity));
            return false;
        }
        return true;
    }

}
