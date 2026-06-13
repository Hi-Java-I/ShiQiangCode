package com.naiterui.ehp.bs.doctor.interceptor;

import java.io.IOException;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import com.naiterui.ehp.bp.support.security.SettingConfig;

/**
 * @author guoyongxiang
 * @date 2019-06-22 13:05
 * @since 1.0.0
 */
public class PasswordExpireInterceptor implements HandlerInterceptor {

    private static final Logger LOGGER = LoggerFactory.getLogger(PasswordExpireInterceptor.class);


    private static String[] NOCHECK_URI = {
            // 客户端升级&升级配置JSP
            "/checkVersion",
            "/saveVersion",
            "/saveH5Version",

            // 登录 & 注册 & 获取短信验证码
            "/login",
            "/login/*",
            "/sendSms",
            "/time.jsp",

            // 获取首页启动图信息
            "/index/startInfo",

            // H5分享二维码
            "/auth/getAppSpreadInfo",

            // B2C使用
            "/api/recdrug/usage",

            // 客户端基础配置
            "/doctorInfo/doctorConfig",
            "/doctorInfo/globalConfig",
            "/index/noticeDetail",

            // 客户端活动页JS
            "/medication/salePrice"
    };

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        // ************************************Header 参数获取**************************************
        // 平台
        String platform = request.getHeader(HeaderConstant.HEADER_PLATFORM);
        // 来源
        String origin = request.getHeader(HeaderConstant.HEADER_ORIGIN);
        // URL
        String url = request.getServletPath();
        String doctorIdStr = request.getParameter(SettingConfig.DOCTOR_ID);

        // 仅校验医生端
        if (!(HeaderConstant.HEADER_ORIGIN_DOCTOR_APP + "").equals(origin)) {
            return true;
        }
        // 校验医生ID
        if (!StringUtils.isNumeric(doctorIdStr) || checkVersionIgnoreUrl(url)) {
            return true;
        }

        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) {

    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {

    }

    /**
     * 校验免校验列表
     * LoginInterceptor.checkVersionIgnoreUrl()
     *
     * @param reqUrl
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2017年6月28日
     * @since 2.8.0
     */
    private static boolean checkVersionIgnoreUrl(String reqUrl) {
        for (String uri : NOCHECK_URI) {
            if (matchUrl(uri, reqUrl)) {
                return true;
            }
        }
        return false;
    }


    /**
     * 匹配URL
     * LoginInterceptor.matchUrl()
     *
     * @param matchUrl 匹配规则(左匹配支持*)
     * @param reqUrl   被检测URL
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2017年6月28日
     * @since 2.8.0
     */
    private static boolean matchUrl(String matchUrl, String reqUrl) {
        Pattern pattern = Pattern.compile(matchUrl);
        Matcher matcher = pattern.matcher(reqUrl);
        return matcher.lookingAt();
    }


    /**
     * SecurityServiceImpl.stuffErrorCode()
     *
     * @param response
     * @param errorCode
     *
     * @throws IOException
     * @Author mudou
     * @Date 2017年7月10日
     * @since 2.8.0
     */
    private void stuffErrorCode(HttpServletResponse response, int errorCode) throws IOException {
        if (null == response) {
            return;
        }
        response.getWriter().println(PublicService.returnValue(errorCode));
    }

}
